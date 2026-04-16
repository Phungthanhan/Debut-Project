package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class LeadCreateRequest {
    private Long studentId;
    private Long serviceId;
    private String utmSource;
    private Long pipelineId;
    private String rawName;
    private String rawPhone;
    private String email;
}