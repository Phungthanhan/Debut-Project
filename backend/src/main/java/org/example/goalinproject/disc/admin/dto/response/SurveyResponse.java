package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class SurveyResponse {
    private Long id;
    private String title;
    private Boolean isActive;
    private Instant createdAt;
}
