package com.digitalsociety.society.mapper;

import com.digitalsociety.society.dto.request.CreateSocietyRequest;
import com.digitalsociety.society.dto.request.UpdateSocietyRequest;
import com.digitalsociety.society.dto.response.SocietyResponse;
import com.digitalsociety.society.entity.Society;
import org.mapstruct.*;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SocietyMapper {

    Society toEntity(CreateSocietyRequest request);

    SocietyResponse toResponse(Society society);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdateSocietyRequest request, @MappingTarget Society society);
}