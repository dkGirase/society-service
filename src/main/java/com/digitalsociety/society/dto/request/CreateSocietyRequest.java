package com.digitalsociety.society.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateSocietyRequest {

    @NotBlank(message = "Society name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    private String address;

    @Size(max = 50, message = "City must be at most 50 characters")
    private String city;

    @Size(max = 50, message = "State must be at most 50 characters")
    private String state;

    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Invalid pincode format")
    private String pincode;
}