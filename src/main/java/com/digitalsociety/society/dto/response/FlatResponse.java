package com.digitalsociety.society.dto.response;

import com.digitalsociety.society.enums.FlatType;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class FlatResponse implements Serializable {
    private Long id;
    private Long societyId;
    private String societyName;
    private String flatNumber;
    private String blockName;
    private Integer floorNumber;
    private FlatType flatType;
    private Integer parkingSlots;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}