package org.example.goalinproject.lms.dto.request;

import lombok.Data;

@Data
public class BadgeRequest {
    private String name;
    private String description;
    private String iconUrl;
    private String triggerType;
    private String triggerValue;
}