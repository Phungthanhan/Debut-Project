package org.example.goalinproject.interaction_feedback.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ProgramResponse {
    private Long id;
    private String title;
    private String description;
    private String thumbnail;
    private BigDecimal price;
    private LocalDateTime createdAt;
    private LocalDateTime startDate;
}
