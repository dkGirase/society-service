package com.digitalsociety.society.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateParkingRequest {

    @Size(max = 20, message = "Parking number must be at most 20 characters")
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