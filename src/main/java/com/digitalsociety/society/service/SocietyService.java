package com.digitalsociety.society.service;

import com.digitalsociety.society.dto.request.CreateSocietyRequest;
import com.digitalsociety.society.dto.request.UpdateSocietyRequest;
import com.digitalsociety.society.dto.response.PagedResponse;
import com.digitalsociety.society.dto.response.SocietyResponse;

public interface SocietyService {
    SocietyResponse createSociety(CreateSocietyRequest request);
    SocietyResponse updateSociety(Long id, UpdateSocietyRequest request);
    SocietyResponse getSocietyById(Long id);
    PagedResponse<SocietyResponse> getAllSocieties(int page, int size);
    void deleteSociety(Long id);
}