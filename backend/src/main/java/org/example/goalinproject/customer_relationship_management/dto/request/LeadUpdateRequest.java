package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class LeadUpdateRequest {
    private String interestedService;
    private BigDecimal expectedRevenue;
    private LocalDateTime expectedClosingDate;
}
