package com.digitalsociety.society.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateParkingRequest {

    @NotNull(message = "Flat ID is required")
    private Long flatId;

    @NotBlank(message = "Parking number is required")
    @Pattern(
            regexp = "^P[1-9][A-Z]-\\d{3,4}$",
            message = "Parking number must follow the format 'PnW-000' (e.g., P1A-201, P9Z-1002)"
    )
    private String parkingNumber;

    @Pattern(
            regexp = "^[A-Z]{2}[0-9]{2}[A-Z]{2}[0-9]{4}$",
            message = "Invalid vehicle number format. Example: GJ05AB1234"
    )
    private String vehicleNumber;
}