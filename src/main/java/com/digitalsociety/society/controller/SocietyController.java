package com.digitalsociety.society.controller;

import com.digitalsociety.society.dto.request.CreateSocietyRequest;
import com.digitalsociety.society.dto.request.UpdateSocietyRequest;
import com.digitalsociety.society.dto.response.ApiResponse;
import com.digitalsociety.society.dto.response.PagedResponse;
import com.digitalsociety.society.dto.response.SocietyResponse;
import com.digitalsociety.society.service.SocietyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/societies")
@RequiredArgsConstructor
@Slf4j
public class SocietyController {

    private final SocietyService societyService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SocietyResponse>> createSociety(
            @Valid @RequestBody CreateSocietyRequest request) {
        log.info("POST /api/v1/societies");
        SocietyResponse response = societyService.createSociety(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Society created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOCIETY_ADMIN')")
    public ResponseEntity<ApiResponse<SocietyResponse>> updateSociety(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSocietyRequest request) {
        log.info("PUT /api/v1/societies/{}", id);
        SocietyResponse response = societyService.updateSociety(id, request);
        return ResponseEntity.ok(ApiResponse.success("Society updated successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SocietyResponse>> getSocietyById(@PathVariable Long id) {
        log.info("GET /api/v1/societies/{}", id);
        SocietyResponse response = societyService.getSocietyById(id);
        return ResponseEntity.ok(ApiResponse.success("Society fetched successfully", response));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PagedResponse<SocietyResponse>>> getAllSocieties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /api/v1/societies?page={}&size={}", page, size);
        PagedResponse<SocietyResponse> response = societyService.getAllSocieties(page, size);
        return ResponseEntity.ok(ApiResponse.success("Societies fetched successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSociety(@PathVariable Long id) {
        log.info("DELETE /api/v1/societies/{}", id);
        societyService.deleteSociety(id);
        return ResponseEntity.ok(ApiResponse.success("Society deleted successfully", null));
    }
}