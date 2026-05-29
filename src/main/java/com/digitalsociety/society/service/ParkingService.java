package com.digitalsociety.society.service;

import com.digitalsociety.society.dto.request.CreateParkingRequest;
import com.digitalsociety.society.dto.request.UpdateParkingRequest;
import com.digitalsociety.society.dto.response.PagedResponse;
import com.digitalsociety.society.dto.response.ParkingResponse;

import java.util.List;

public interface ParkingService {
    ParkingResponse createParking(CreateParkingRequest request);
    ParkingResponse updateParking(Long parkingId, UpdateParkingRequest request);
    ParkingResponse getParkingById(Long parkingId);
    List<ParkingResponse> getParkingByFlat(Long flatId);
    PagedResponse<ParkingResponse> getParkingBySociety(Long societyId, int page, int size);
    PagedResponse<ParkingResponse> getAllParking(int page, int size);
    void deleteParking(Long parkingId);
}