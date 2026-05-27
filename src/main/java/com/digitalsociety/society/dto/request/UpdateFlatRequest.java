package com.digitalsociety.society.dto.request;

import com.digitalsociety.society.enums.FlatType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateFlatRequest {

    // Only flatType and parkingSlots are updatable — by design
    @NotNull(message = "Flat type is required")
    private FlatType flatType;

    @Min(value = 0, message = "Parking slots cannot be negative")
    @Max(value = 10, message = "Parking slots cannot exceed 10")
    private Integer parkingSlots;
}