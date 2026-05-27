package com.digitalsociety.society.client;

import com.digitalsociety.society.dto.response.FlatAssignmentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service")
public interface UserServiceClient {

    @GetMapping("/internal/flat-residents/check-assignment")
    FlatAssignmentResponse checkAssignment(
            @RequestParam Long userId,
            @RequestParam Long flatId
    );
}