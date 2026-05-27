package com.digitalsociety.society.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlatAssignmentResponse {

    private boolean assigned;

    private String residentType;
}