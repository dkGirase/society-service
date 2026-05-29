package com.digitalsociety.society.service.impl;

import com.digitalsociety.society.client.UserServiceClient;
import com.digitalsociety.society.dto.request.CreateParkingRequest;
import com.digitalsociety.society.dto.request.UpdateParkingRequest;
import com.digitalsociety.society.dto.response.FlatAssignmentResponse;
import com.digitalsociety.society.dto.response.PagedResponse;
import com.digitalsociety.society.dto.response.ParkingResponse;
import com.digitalsociety.society.entity.Flat;
import com.digitalsociety.society.entity.Parking;
import com.digitalsociety.society.enums.Role;
import com.digitalsociety.society.exception.AccessDeniedException;
import com.digitalsociety.society.exception.FlatNotFoundException;
import com.digitalsociety.society.exception.ParkingNotFoundException;
import com.digitalsociety.society.mapper.ParkingMapper;
import com.digitalsociety.society.repository.FlatRepository;
import com.digitalsociety.society.repository.ParkingRepository;
import com.digitalsociety.society.security.AuthorizationService;
import com.digitalsociety.society.security.SocietyUserPrincipal;
import com.digitalsociety.society.service.ParkingService;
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
public class ParkingServiceImpl implements ParkingService {

    private final ParkingRepository    parkingRepository;
    private final FlatRepository       flatRepository;
    private final ParkingMapper        parkingMapper;
    private final AuthorizationService authorizationService;
    private final UserServiceClient    userServiceClient;


    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "parking_by_flat",    allEntries = true),
            @CacheEvict(value = "parking_by_society", allEntries = true),
            @CacheEvict(value = "parking_all",        allEntries = true)
    })
    public ParkingResponse createParking(CreateParkingRequest request) {
        // ✅ Fetch flat WITH parkingList to count existing slots
        Flat flat = flatRepository.findByIdWithParkingList(request.getFlatId())
                .orElseThrow(() -> new FlatNotFoundException(request.getFlatId()));

        Long societyId = flat.getSociety().getId();

        if (!authorizationService.canCreateParking(societyId)) {
            throw new AccessDeniedException("You are not allowed to create parking in this society");
        }

        // ✅ Validate slot limit + block letter match (excludeId = null for create)
        validateParkingConstraints(flat, request.getParkingNumber(), null);

        // ✅ Parking number unique within same society only
        if (parkingRepository.existsByParkingNumberAndSocietyId(
                request.getParkingNumber(), societyId)) {
            throw new IllegalArgumentException(
                    "Parking number '" + request.getParkingNumber() +
                            "' already exists in this society");
        }

        // ✅ Vehicle number unique globally
        if (request.getVehicleNumber() != null &&
                parkingRepository.existsByVehicleNumber(request.getVehicleNumber())) {
            throw new IllegalArgumentException(
                    "Vehicle number '" + request.getVehicleNumber() +
                            "' is already registered to another parking slot");
        }

        Parking parking = parkingMapper.toEntity(request);
        parking.setFlat(flat);

        Parking saved = parkingRepository.save(parking);
        log.info("Parking created: id={} flatId={} societyId={}", saved.getId(), flat.getId(), societyId);
        return parkingMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @Caching(
            put   = { @CachePut(value = "parking", key = "#parkingId") },
            evict = {
                    @CacheEvict(value = "parking_by_flat",    allEntries = true),
                    @CacheEvict(value = "parking_by_society", allEntries = true),
                    @CacheEvict(value = "parking_all",        allEntries = true)
            }
    )
    public ParkingResponse updateParking(Long parkingId, UpdateParkingRequest request) {
        Parking parking = parkingRepository.findById(parkingId)
                .orElseThrow(() -> new ParkingNotFoundException(parkingId));

        Long societyId = parking.getFlat().getSociety().getId();

        if (!authorizationService.canUpdateParking(societyId)) {
            throw new AccessDeniedException("You are not allowed to update parking in this society");
        }

        // ✅ Fetch flat WITH parkingList for slot count validation on update
        Flat flat = flatRepository.findByIdWithParkingList(parking.getFlat().getId())
                .orElseThrow(() -> new FlatNotFoundException(parking.getFlat().getId()));

        // ✅ Validate slot limit + block letter (excludeId = parkingId to exclude self)
        if (request.getParkingNumber() != null) {
            validateParkingConstraints(flat, request.getParkingNumber(), parkingId);
        }

        // ✅ Parking number unique within society — exclude self
        if (request.getParkingNumber() != null &&
                !request.getParkingNumber().equals(parking.getParkingNumber()) &&
                parkingRepository.existsByParkingNumberAndSocietyIdAndIdNot(
                        request.getParkingNumber(), societyId, parkingId)) {
            throw new IllegalArgumentException(
                    "Parking number '" + request.getParkingNumber() +
                            "' already exists in this society");
        }

        // ✅ Vehicle number unique globally — exclude self
        if (request.getVehicleNumber() != null &&
                !request.getVehicleNumber().equals(parking.getVehicleNumber()) &&
                parkingRepository.existsByVehicleNumberAndIdNot(
                        request.getVehicleNumber(), parkingId)) {
            throw new IllegalArgumentException(
                    "Vehicle number '" + request.getVehicleNumber() +
                            "' is already registered to another parking slot");
        }

        parkingMapper.updateEntityFromRequest(request, parking);
        Parking updated = parkingRepository.save(parking);
        log.info("Parking updated: id={}", parkingId);
        return parkingMapper.toResponse(updated);
    }

    @Override
    public ParkingResponse getParkingById(Long parkingId) {
        Parking parking = parkingRepository.findById(parkingId)
                .orElseThrow(() -> new ParkingNotFoundException(parkingId));

        SocietyUserPrincipal currentUser = authorizationService.getCurrentUser();
        Role role = currentUser.getRole();
        Long societyId = parking.getFlat().getSociety().getId();

        switch (role) {
            case SUPER_ADMIN -> {
                // Full access
            }
            case SOCIETY_ADMIN -> {
                if (!societyId.equals(currentUser.getSocietyId())) {
                    throw new AccessDeniedException("You can only view parking in your own society");
                }
            }
            case SECURITY_GUARD -> {
                if (!societyId.equals(currentUser.getSocietyId())) {
                    throw new AccessDeniedException("You can only view parking in your own society");
                }
            }
            case OWNER, TENANT -> {
                // Must be assigned to this flat via Feign
                verifyFlatAssignment(currentUser.getUserId(), parking.getFlat().getId(), role.name());
            }
            default -> throw new AccessDeniedException("You do not have permission to view this parking");
        }

        return parkingMapper.toResponse(parking);
    }

    @Override
    @Cacheable(value = "parking_by_flat", key = "#flatId")
    public List<ParkingResponse> getParkingByFlat(Long flatId) {
        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new FlatNotFoundException(flatId));

        SocietyUserPrincipal currentUser = authorizationService.getCurrentUser();
        Role role = currentUser.getRole();
        Long societyId = flat.getSociety().getId();

        switch (role) {
            case SUPER_ADMIN -> {
                // Full access
            }
            case SOCIETY_ADMIN, SECURITY_GUARD -> {
                if (!societyId.equals(currentUser.getSocietyId())) {
                    throw new AccessDeniedException("You can only view parking in your own society");
                }
            }
            case OWNER, TENANT -> {
                // Must be assigned to this specific flat
                verifyFlatAssignment(currentUser.getUserId(), flatId, role.name());
            }
            default -> throw new AccessDeniedException("You do not have permission to view parking for this flat");
        }

        return parkingRepository.findAllByFlatId(flatId)
                .stream()
                .map(parkingMapper::toResponse)
                .toList();
    }

    @Override
    @Cacheable(value = "parking_by_society", key = "#societyId + '_page_' + #page + '_size_' + #size")
    public PagedResponse<ParkingResponse> getParkingBySociety(Long societyId, int page, int size) {
        SocietyUserPrincipal currentUser = authorizationService.getCurrentUser();
        Role role = currentUser.getRole();

        // OWNER / TENANT cannot list all society parking
        if (role == Role.OWNER || role == Role.TENANT) {
            throw new AccessDeniedException(
                    "OWNER and TENANT cannot list society parking. Use GET /api/v1/parking/flat/{flatId} for your own flat.");
        }

        if (!authorizationService.canReadParkingInSociety(societyId)) {
            throw new AccessDeniedException("You can only view parking in your own society");
        }

        Page<Parking> parkingPage = parkingRepository.findAllBySocietyId(
                societyId,
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return buildPagedResponse(parkingPage, page, size);
    }

    @Override
    @Cacheable(value = "parking_all", key = "'all_page_' + #page + '_size_' + #size")
    public PagedResponse<ParkingResponse> getAllParking(int page, int size) {
        if (!authorizationService.isSuperAdmin()) {
            throw new AccessDeniedException("Only SUPER_ADMIN can access all parking globally");
        }

        Page<Parking> parkingPage = parkingRepository.findAll(
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        log.info("SUPER_ADMIN fetched all parking - page={} size={} total={}",
                page, size, parkingPage.getTotalElements());

        return buildPagedResponse(parkingPage, page, size);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "parking",            key = "#parkingId"),
            @CacheEvict(value = "parking_by_flat",    allEntries = true),
            @CacheEvict(value = "parking_by_society", allEntries = true),
            @CacheEvict(value = "parking_all",        allEntries = true)
    })
    public void deleteParking(Long parkingId) {
        Parking parking = parkingRepository.findById(parkingId)
                .orElseThrow(() -> new ParkingNotFoundException(parkingId));

        Long societyId = parking.getFlat().getSociety().getId();

        if (!authorizationService.canDeleteParking(societyId)) {
            throw new AccessDeniedException("You are not allowed to delete parking in this society");
        }

        parkingRepository.delete(parking);
        log.info("Parking deleted: id={}", parkingId);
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

    private void validateParkingConstraints(Flat flat, String parkingNumber, Long excludeParkingId) {

        // ── 1. Parking slot limit check ──────────────────────────────────────────
        int allocatedSlots = flat.getParkingSlots() == null ? 0 : flat.getParkingSlots();

        if (allocatedSlots == 0) {
            throw new IllegalArgumentException(
                    "Flat '" + flat.getFlatNumber() + "' in block '" + flat.getBlockName() +
                            "' has no parking slots allocated");
        }

        // Count existing parking for this flat (exclude self on update)
        long currentCount = flat.getParkingList() == null ? 0 :
                flat.getParkingList().stream()
                        .filter(p -> excludeParkingId == null || !p.getId().equals(excludeParkingId))
                        .count();

        if (currentCount >= allocatedSlots) {
            throw new IllegalArgumentException(
                    "Flat '" + flat.getFlatNumber() + "' in block '" + flat.getBlockName() +
                            "' already has " + currentCount + "/" + allocatedSlots +
                            " parking slot(s) allocated. Cannot add more.");
        }

        // ── 2. Block/wing letter match check ────────────────────────────────────
        // Parking number format: P{digit}{BLOCK_LETTER}-{number}  e.g. P1A-201
        // Extract the block letter (3rd character) from parking number
        if (parkingNumber != null && flat.getBlockName() != null) {
            if (parkingNumber.length() < 3) {
                throw new IllegalArgumentException(
                        "Invalid parking number format: '" + parkingNumber + "'");
            }

            // Extract letter at index 2 (e.g. "P1A-201" → 'A')
            String parkingBlockLetter = String.valueOf(parkingNumber.charAt(2)).toUpperCase();
            String flatBlockName      = flat.getBlockName().trim().toUpperCase();

            // Support both single letter "A" and full name "Wing-A" / "Block-A"
            // We check if flatBlockName contains or equals the parking block letter
            boolean blockMatches = flatBlockName.equals(parkingBlockLetter)
                    || flatBlockName.endsWith("-" + parkingBlockLetter)
                    || flatBlockName.endsWith(" " + parkingBlockLetter);

            if (!blockMatches) {
                throw new IllegalArgumentException(
                        "Parking number '" + parkingNumber + "' block letter '" + parkingBlockLetter +
                                "' does not match flat's block '" + flat.getBlockName() + "'. " +
                                "Parking number must contain the block letter of its flat. " +
                                "Expected letter: '" + parkingBlockLetter + "' → use format like 'P1" +
                                flatBlockName.substring(flatBlockName.length() - 1) + "-201'");
            }
        }
    }

    private PagedResponse<ParkingResponse> buildPagedResponse(Page<Parking> parkingPage, int page, int size) {
        List<ParkingResponse> content = parkingPage.getContent()
                .stream()
                .map(parkingMapper::toResponse)
                .toList();

        return PagedResponse.<ParkingResponse>builder()
                .content(content)
                .page(parkingPage.getNumber())
                .size(parkingPage.getSize())
                .totalElements(parkingPage.getTotalElements())
                .totalPages(parkingPage.getTotalPages())
                .last(parkingPage.isLast())
                .build();
    }
}