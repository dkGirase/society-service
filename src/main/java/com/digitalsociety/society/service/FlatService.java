package com.digitalsociety.society.service;

import com.digitalsociety.society.dto.request.CreateFlatRequest;
import com.digitalsociety.society.dto.request.UpdateFlatRequest;
import com.digitalsociety.society.dto.response.FlatResponse;
import com.digitalsociety.society.dto.response.PagedResponse;

public interface FlatService {
    FlatResponse createFlat(CreateFlatRequest request);
    FlatResponse updateFlat(Long flatId, UpdateFlatRequest request);
    FlatResponse getFlatById(Long flatId);
    PagedResponse<FlatResponse> getFlatsBySociety(Long societyId, int page, int size);
    PagedResponse<FlatResponse> getAllFlats(int page, int size);
    void deleteFlat(Long flatId);

}