package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;

@Data
public class CoachingSearchRequest {
    private int page = 1;
    private int size = 5;
    private String search;
    private String status;
    private String priceRange;
    private String dateRange;
    private Long studentId;
    private Long instructorId;
    private Long operatorId;
    private String sort = "createdAt,desc";
}
