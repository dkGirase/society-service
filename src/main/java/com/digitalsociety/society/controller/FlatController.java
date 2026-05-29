package com.digitalsociety.society.controller;

import com.digitalsociety.society.dto.request.CreateFlatRequest;
import com.digitalsociety.society.dto.request.UpdateFlatRequest;
import com.digitalsociety.society.dto.response.ApiResponse;
import com.digitalsociety.society.dto.response.FlatResponse;
import com.digitalsociety.society.dto.response.PagedResponse;
import com.digitalsociety.society.service.FlatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/flats")
@RequiredArgsConstructor
@Slf4j
public class FlatController {

    private final FlatService flatService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOCIETY_ADMIN')")
    public ResponseEntity<ApiResponse<FlatResponse>> createFlat(
            @Valid @RequestBody CreateFlatRequest request) {
        log.info("POST /api/v1/flats");
        FlatResponse response = flatService.createFlat(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Flat created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOCIETY_ADMIN')")
    public ResponseEntity<ApiResponse<FlatResponse>> updateFlat(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFlatRequest request) {
        log.info("PUT /api/v1/flats/{}", id);
        FlatResponse response = flatService.updateFlat(id, request);
        return ResponseEntity.ok(ApiResponse.success("Flat updated successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<FlatResponse>>> getAllFlats(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /api/v1/flats?page={}&size={}", page, size);
        PagedResponse<FlatResponse> response = flatService.getAllFlats(page, size);
        return ResponseEntity.ok(ApiResponse.success("All flats fetched successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FlatResponse>> getFlatById(@PathVariable Long id) {
        log.info("GET /api/v1/flats/{}", id);
        FlatResponse response = flatService.getFlatById(id);
        return ResponseEntity.ok(ApiResponse.success("Flat fetched successfully", response));
    }

    @GetMapping("/society/{societyId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOCIETY_ADMIN', 'SECURITY_GUARD')")
    public ResponseEntity<ApiResponse<PagedResponse<FlatResponse>>> getFlatsBySociety(
            @PathVariable Long societyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /api/v1/flats/society/{}", societyId);
        PagedResponse<FlatResponse> response = flatService.getFlatsBySociety(societyId, page, size);
        return ResponseEntity.ok(ApiResponse.success("Flats fetched successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOCIETY_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteFlat(@PathVariable Long id) {
        log.info("DELETE /api/v1/flats/{}", id);
        flatService.deleteFlat(id);
        return ResponseEntity.ok(ApiResponse.success("Flat deleted successfully", null));
    }
}