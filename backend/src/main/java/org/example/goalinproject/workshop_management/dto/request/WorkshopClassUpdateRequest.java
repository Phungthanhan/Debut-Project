package org.example.goalinproject.workshop_management.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WorkshopClassUpdateRequest {
    private LocalDateTime startDate;
    private BigDecimal price;
    private String location; // Link meeting hoặc địa chỉ
    private Integer maxStudents;
}
