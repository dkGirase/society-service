package com.digitalsociety.society.mapper;

import com.digitalsociety.society.dto.request.CreateParkingRequest;
import com.digitalsociety.society.dto.request.UpdateParkingRequest;
import com.digitalsociety.society.dto.response.ParkingResponse;
import com.digitalsociety.society.entity.Parking;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ParkingMapper {

    @Mapping(target = "flat", ignore = true)       // set manually in service
    Parking toEntity(CreateParkingRequest request);

    @Mapping(source = "flat.id",              target = "flatId")
    @Mapping(source = "flat.flatNumber",      target = "flatNumber")
    @Mapping(source = "flat.blockName",       target = "blockName")
    @Mapping(source = "flat.society.id",      target = "societyId")
    @Mapping(source = "flat.society.name",    target = "societyName")
    ParkingResponse toResponse(Parking parking);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "flat", ignore = true)       // not updatable
    void updateEntityFromRequest(UpdateParkingRequest request, @MappingTarget Parking parking);
}