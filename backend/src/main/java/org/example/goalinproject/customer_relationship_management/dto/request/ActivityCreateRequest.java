package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class ActivityCreateRequest {
    private String actionType; // CALL, NOTE, EMAIL, MEETING
    private String description;
}
