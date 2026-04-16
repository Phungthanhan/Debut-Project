package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class LeadLostRequest {
    private Long lostReasonId;
    private String note;
}
