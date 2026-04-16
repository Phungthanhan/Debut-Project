package org.example.goalinproject.class_service_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class AvailabilityCheckResponse {
    private Boolean isAvailable;
    private String message;
    private List<String> conflictingDetails; // Danh sách các buổi bị trùng
}