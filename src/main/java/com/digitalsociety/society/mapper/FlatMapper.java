package com.digitalsociety.society.mapper;

import com.digitalsociety.society.dto.request.CreateFlatRequest;
import com.digitalsociety.society.dto.request.UpdateFlatRequest;
import com.digitalsociety.society.dto.response.FlatResponse;
import com.digitalsociety.society.entity.Flat;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FlatMapper {

    @Mapping(target = "society", ignore = true)  // set manually in service
    Flat toEntity(CreateFlatRequest request);

    @Mapping(source = "society.id",   target = "societyId")
    @Mapping(source = "society.name", target = "societyName")
    FlatResponse toResponse(Flat flat);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "flatNumber",  ignore = true)  // not updatable
    @Mapping(target = "blockName",   ignore = true)  // not updatable
    @Mapping(target = "floorNumber", ignore = true)  // not updatable
    @Mapping(target = "society",     ignore = true)  // not updatable
    void updateEntityFromRequest(UpdateFlatRequest request, @MappingTarget Flat flat);
}