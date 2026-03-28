package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LeadExcelRowDto {
    private String rawName;
    private String rawPhone;
    private String rawEmail;
    private String rawSchool;
    private String rawDemand;
    private String rawNote;
}