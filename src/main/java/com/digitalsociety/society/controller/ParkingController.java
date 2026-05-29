package com.digitalsociety.society.controller;

import com.digitalsociety.society.dto.request.CreateParkingRequest;
import com.digitalsociety.society.dto.request.UpdateParkingRequest;
import com.digitalsociety.society.dto.response.ApiResponse;
import com.digitalsociety.society.dto.response.PagedResponse;
import com.digitalsociety.society.dto.response.ParkingResponse;
import com.digitalsociety.society.service.ParkingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/parking")
@RequiredArgsConstructor
@Slf4j
public class ParkingController {

    private final ParkingService parkingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOCIETY_ADMIN')")
    public ResponseEntity<ApiResponse<ParkingResponse>> createParking(
            @Valid @RequestBody CreateParkingRequest request) {
        log.info("POST /api/v1/parking");
        ParkingResponse response = parkingService.createParking(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Parking created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOCIETY_ADMIN')")
    public ResponseEntity<ApiResponse<ParkingResponse>> updateParking(
            @PathVariable Long id,
            @Valid @RequestBody UpdateParkingRequest request) {
        log.info("PUT /api/v1/parking/{}", id);
        ParkingResponse response = parkingService.updateParking(id, request);
        return ResponseEntity.ok(ApiResponse.success("Parking updated successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ParkingResponse>> getParkingById(@PathVariable Long id) {
        log.info("GET /api/v1/parking/{}", id);
        ParkingResponse response = parkingService.getParkingById(id);
        return ResponseEntity.ok(ApiResponse.success("Parking fetched successfully", response));
    }

    @GetMapping("/flat/{flatId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ParkingResponse>>> getParkingByFlat(
            @PathVariable Long flatId) {
        log.info("GET /api/v1/parking/flat/{}", flatId);
        List<ParkingResponse> response = parkingService.getParkingByFlat(flatId);
        return ResponseEntity.ok(ApiResponse.success("Parking fetched successfully", response));
    }

    @GetMapping("/society/{societyId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PagedResponse<ParkingResponse>>> getParkingBySociety(
            @PathVariable Long societyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /api/v1/parking/society/{}", societyId);
        PagedResponse<ParkingResponse> response = parkingService.getParkingBySociety(societyId, page, size);
        return ResponseEntity.ok(ApiResponse.success("Parking fetched successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<ParkingResponse>>> getAllParking(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /api/v1/parking?page={}&size={}", page, size);
        PagedResponse<ParkingResponse> response = parkingService.getAllParking(page, size);
        return ResponseEntity.ok(ApiResponse.success("All parking fetched successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOCIETY_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteParking(@PathVariable Long id) {
        log.info("DELETE /api/v1/parking/{}", id);
        parkingService.deleteParking(id);
        return ResponseEntity.ok(ApiResponse.success("Parking deleted successfully", null));
    }
}