package com.digitalsociety.society.dto.request;

import com.digitalsociety.society.enums.FlatType;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateFlatRequest {

    @NotNull(message = "Society ID is required")
    private Long societyId;

    @NotBlank(message = "Flat number is required")
    @Size(max = 10)
    private String flatNumber;

    @Size(max = 20)
    private String blockName;

    @Min(value = 0, message = "Floor number cannot be negative")
    private Integer floorNumber;

    @NotNull(message = "Flat type is required")
    private FlatType flatType;

    @Min(value = 0, message = "Parking slots cannot be negative")
    @Max(value = 10, message = "Parking slots cannot exceed 10")
    private Integer parkingSlots;
}