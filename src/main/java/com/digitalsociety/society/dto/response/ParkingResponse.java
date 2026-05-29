package com.digitalsociety.society.dto.response;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ParkingResponse implements Serializable {
    private Long id;
    private Long flatId;
    private String flatNumber;
    private String blockName;
    private Long societyId;
    private String societyName;
    private String parkingNumber;
    private String vehicleNumber;
    private LocalDateTime createdAt;
}