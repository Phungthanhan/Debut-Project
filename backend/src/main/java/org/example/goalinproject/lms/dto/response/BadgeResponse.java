package org.example.goalinproject.lms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BadgeResponse {
    private Integer badgeId;
    private String name;
    private String description;
    private String iconUrl;
    private LocalDateTime earnedAt;
    private String triggerType;
    private String triggerValue;
}