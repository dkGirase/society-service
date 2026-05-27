package com.digitalsociety.society.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateSocietyRequest {

    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    private String address;

    @Size(max = 50)
    private String city;

    @Size(max = 50)
    private String state;

    private String pincode;
}