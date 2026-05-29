package com.digitalsociety.society.service.impl;

import com.digitalsociety.society.client.UserServiceClient;
import com.digitalsociety.society.dto.request.CreateFlatRequest;
import com.digitalsociety.society.dto.request.UpdateFlatRequest;
import com.digitalsociety.society.dto.response.FlatAssignmentResponse;
import com.digitalsociety.society.dto.response.FlatResponse;
import com.digitalsociety.society.dto.response.PagedResponse;
import com.digitalsociety.society.entity.Flat;
import com.digitalsociety.society.entity.Society;
import com.digitalsociety.society.enums.Role;
import com.digitalsociety.society.exception.AccessDeniedException;
import com.digitalsociety.society.exception.FlatNotFoundException;
import com.digitalsociety.society.exception.SocietyNotFoundException;
import com.digitalsociety.society.mapper.FlatMapper;
import com.digitalsociety.society.repository.FlatRepository;
import com.digitalsociety.society.repository.SocietyRepository;
import com.digitalsociety.society.security.AuthorizationService;
import com.digitalsociety.society.security.SocietyUserPrincipal;
import com.digitalsociety.society.service.FlatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class FlatServiceImpl implements FlatService {

    private final FlatRepository       flatRepository;
    private final SocietyRepository    societyRepository;
    private final FlatMapper           flatMapper;
    private final AuthorizationService authorizationService;
    private final UserServiceClient    userServiceClient;

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "flats",              allEntries = true),   // clear all-flats cache
            @CacheEvict(value = "flats_by_society",   allEntries = true)    // clear society flats cache
    })
    public FlatResponse createFlat(CreateFlatRequest request) {
        Long societyId = request.getSocietyId();

        if (!authorizationService.canCreateFlat(societyId)) {
            throw new AccessDeniedException("You are not allowed to create flats in this society");
        }

        Society society = societyRepository.findById(societyId)
                .orElseThrow(() -> new SocietyNotFoundException(societyId));

        if (flatRepository.existsBySocietyIdAndBlockNameAndFlatNumber(
                societyId, request.getBlockName(), request.getFlatNumber())) {
            throw new IllegalArgumentException(
                    "Flat " + request.getFlatNumber() + " already exists in block " + request.getBlockName());
        }

        Flat flat = flatMapper.toEntity(request);
        flat.setSociety(society);

        Flat saved = flatRepository.save(flat);
        log.info("Flat created: id={} societyId={}", saved.getId(), societyId);
        return flatMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @Caching(
            put    = { @CachePut(value = "flats", key = "#flatId") },
            evict  = { @CacheEvict(value = "flats_by_society", allEntries = true) }
    )
    public FlatResponse updateFlat(Long flatId, UpdateFlatRequest request) {
        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new FlatNotFoundException(flatId));

        if (!authorizationService.canUpdateFlat(flat.getSociety().getId())) {
            throw new AccessDeniedException("You are not allowed to update flats in this society");
        }

        // Only flatType and parkingSlots updated — enforced in mapper
        flatMapper.updateEntityFromRequest(request, flat);
        Flat updated = flatRepository.save(flat);
        log.info("Flat updated: id={}", flatId);
        return flatMapper.toResponse(updated);
    }

    @Override
    public FlatResponse getFlatById(Long flatId) {
        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new FlatNotFoundException(flatId));

        SocietyUserPrincipal currentUser = authorizationService.getCurrentUser();
        Role role = currentUser.getRole();

        // SUPER_ADMIN: any flat
        if (role == Role.SUPER_ADMIN) {
            return flatMapper.toResponse(flat);
        }

        // SOCIETY_ADMIN / SECURITY_GUARD: any flat in their own society
        if (role == Role.SOCIETY_ADMIN || role == Role.SECURITY_GUARD) {
            if (!flat.getSociety().getId().equals(currentUser.getSocietyId())) {
                throw new AccessDeniedException("You can only view flats in your own society");
            }
            return flatMapper.toResponse(flat);
        }

        // OWNER / TENANT: only their assigned flat — verified via Feign
        if (role == Role.OWNER || role == Role.TENANT) {
            verifyFlatAssignment(currentUser.getUserId(), flatId, role.name());
            return flatMapper.toResponse(flat);
        }

        throw new AccessDeniedException("You do not have permission to view this flat");
    }

    @Override
    @Cacheable(value = "flats", key = "'all_page_' + #page + '_size_' + #size")
    public PagedResponse<FlatResponse> getAllFlats(int page, int size) {
        // Extra guard — controller @PreAuthorize already blocks non-SUPER_ADMIN
        if (!authorizationService.isSuperAdmin()) {
            throw new AccessDeniedException("Only SUPER_ADMIN can access all flats globally");
        }

        Page<Flat> flatPage = flatRepository.findAll(
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        List<FlatResponse> content = flatPage.getContent()
                .stream()
                .map(flatMapper::toResponse)
                .toList();

        log.info("SUPER_ADMIN fetched all flats - page={} size={} total={}",
                page, size, flatPage.getTotalElements());

        return PagedResponse.<FlatResponse>builder()
                .content(content)
                .page(flatPage.getNumber())
                .size(flatPage.getSize())
                .totalElements(flatPage.getTotalElements())
                .totalPages(flatPage.getTotalPages())
                .last(flatPage.isLast())
                .build();
    }

    // ✅ After — proper scoping per role
    @Override
    @Cacheable(value = "flats_by_society", key = "#societyId + '_page_' + #page + '_size_' + #size")
    public PagedResponse<FlatResponse> getFlatsBySociety(Long societyId, int page, int size) {
        SocietyUserPrincipal currentUser = authorizationService.getCurrentUser();
        Role role = currentUser.getRole();

        if (role == Role.SUPER_ADMIN) {
            // ✅ SUPER_ADMIN: can get any society's flats
        } else if (role == Role.SOCIETY_ADMIN || role == Role.SECURITY_GUARD) {
            // ✅ SOCIETY_ADMIN / SECURITY_GUARD: only their own society
            if (!societyId.equals(currentUser.getSocietyId())) {
                throw new AccessDeniedException("You can only view flats of your own society");
            }
        } else {
            // ❌ OWNER, TENANT, and any other role — blocked entirely
            throw new AccessDeniedException("You do not have permission to list flats");
        }

        Page<Flat> flatPage = flatRepository.findAllBySocietyId(
                societyId,
                PageRequest.of(page, size, Sort.by("blockName", "flatNumber"))
        );

        List<FlatResponse> content = flatPage.getContent()
                .stream()
                .map(flatMapper::toResponse)
                .toList();

        return PagedResponse.<FlatResponse>builder()
                .content(content)
                .page(flatPage.getNumber())
                .size(flatPage.getSize())
                .totalElements(flatPage.getTotalElements())
                .totalPages(flatPage.getTotalPages())
                .last(flatPage.isLast())
                .build();
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "flats",            key = "#flatId"),
            @CacheEvict(value = "flats_by_society", allEntries = true)
    })
    public void deleteFlat(Long flatId) {
        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new FlatNotFoundException(flatId));

        if (!authorizationService.canDeleteFlat(flat.getSociety().getId())) {
            throw new AccessDeniedException("You are not allowed to delete flats in this society");
        }

        flatRepository.delete(flat);
        log.info("Flat deleted: id={}", flatId);
    }


    private void verifyFlatAssignment(String userId, Long flatId, String expectedRole) {
        try {
            FlatAssignmentResponse assignment =
                    userServiceClient.checkAssignment(Long.parseLong(userId), flatId);

            if (!assignment.isAssigned()) {
                throw new AccessDeniedException("You are not assigned to flat id: " + flatId);
            }
            if (!assignment.getResidentType().equalsIgnoreCase(expectedRole)) {
                throw new AccessDeniedException("Your resident type does not match for flat id: " + flatId);
            }
        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Feign call to user-service failed: {}", ex.getMessage());
            throw new AccessDeniedException("Could not verify flat assignment. Please try again.");
        }
    }
}