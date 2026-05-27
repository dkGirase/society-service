package com.digitalsociety.society.service.impl;

import com.digitalsociety.society.dto.request.CreateSocietyRequest;
import com.digitalsociety.society.dto.request.UpdateSocietyRequest;
import com.digitalsociety.society.dto.response.PagedResponse;
import com.digitalsociety.society.dto.response.SocietyResponse;
import com.digitalsociety.society.entity.Society;
import com.digitalsociety.society.exception.AccessDeniedException;
import com.digitalsociety.society.exception.DuplicateSocietyException;
import com.digitalsociety.society.exception.SocietyNotFoundException;
import com.digitalsociety.society.mapper.SocietyMapper;
import com.digitalsociety.society.repository.SocietyRepository;
import com.digitalsociety.society.security.AuthorizationService;
import com.digitalsociety.society.security.SocietyUserPrincipal;
import com.digitalsociety.society.service.SocietyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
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
public class SocietyServiceImpl implements SocietyService {

    private final SocietyRepository societyRepository;
    private final SocietyMapper societyMapper;
    private final AuthorizationService authorizationService;

    @Override
    @Transactional
    // Only SUPER_ADMIN can reach this — enforced in SecurityConfig + controller
    public SocietyResponse createSociety(CreateSocietyRequest request) {
        log.info("Creating society: {}", request.getName());

        if (societyRepository.existsByNameAndCity(request.getName(), request.getCity())) {
            throw new DuplicateSocietyException(request.getName(), request.getCity());
        }

        Society society = societyMapper.toEntity(request);
        Society saved = societyRepository.save(society);
        log.info("Society created with id: {}", saved.getId());

        return societyMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CachePut(value = "societies", key = "#id")
    public SocietyResponse updateSociety(Long id, UpdateSocietyRequest request) {
        log.info("Updating society id: {}", id);

        // SUPER_ADMIN or SOCIETY_ADMIN (own society only)
        if (!authorizationService.canUpdateSociety(id)) {
            throw new AccessDeniedException("You are not allowed to update this society");
        }

        Society society = societyRepository.findById(id)
                .orElseThrow(() -> new SocietyNotFoundException(id));

        societyMapper.updateEntityFromRequest(request, society);
        Society updated = societyRepository.save(society);
        return societyMapper.toResponse(updated);
    }

    @Override
    @Cacheable(value = "societies", key = "#id")
    public SocietyResponse getSocietyById(Long id) {
        log.info("Fetching society by id: {}", id);

        // SUPER_ADMIN can read any; others only their own
        if (!authorizationService.canReadSociety(id)) {
            throw new AccessDeniedException("You are not allowed to view this society");
        }

        Society society = societyRepository.findById(id)
                .orElseThrow(() -> new SocietyNotFoundException(id));

        return societyMapper.toResponse(society);
    }

    @Override
    public PagedResponse<SocietyResponse> getAllSocieties(int page, int size) {
        log.info("Fetching all societies - page: {}, size: {}", page, size);

        SocietyUserPrincipal currentUser = authorizationService.getCurrentUser();

        // Only SUPER_ADMIN can list all societies
        if (!authorizationService.isSuperAdmin()) {
            // For others: return only their own society
            Long societyId = currentUser.getSocietyId();
            if (societyId == null) {
                return PagedResponse.<SocietyResponse>builder()
                        .content(List.of())
                        .page(page).size(size)
                        .totalElements(0).totalPages(0).last(true)
                        .build();
            }
            Society society = societyRepository.findById(societyId)
                    .orElseThrow(() -> new SocietyNotFoundException(societyId));
            return PagedResponse.<SocietyResponse>builder()
                    .content(List.of(societyMapper.toResponse(society)))
                    .page(0).size(1).totalElements(1).totalPages(1).last(true)
                    .build();
        }

        Page<Society> societyPage = societyRepository.findAll(
                PageRequest.of(page, size, Sort.by("createdAt").descending())
        );

        List<SocietyResponse> content = societyPage.getContent()
                .stream()
                .map(societyMapper::toResponse)
                .toList();

        return PagedResponse.<SocietyResponse>builder()
                .content(content)
                .page(societyPage.getNumber())
                .size(societyPage.getSize())
                .totalElements(societyPage.getTotalElements())
                .totalPages(societyPage.getTotalPages())
                .last(societyPage.isLast())
                .build();
    }

    @Override
    @Transactional
    @CacheEvict(value = "societies", key = "#id")
    public void deleteSociety(Long id) {
        log.info("Deleting society id: {}", id);

        // Only SOCIETY_ADMIN of that society can delete
        if (!authorizationService.canDeleteSociety(id)) {
            throw new AccessDeniedException("Only the Society Admin of this society can delete it");
        }

        Society society = societyRepository.findById(id)
                .orElseThrow(() -> new SocietyNotFoundException(id));

        societyRepository.delete(society);
        log.info("Society id: {} deleted successfully", id);
    }
}