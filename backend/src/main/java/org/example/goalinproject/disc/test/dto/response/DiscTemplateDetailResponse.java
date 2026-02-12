package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class DiscTemplateDetailResponse {
    private Long id;
    private String title;
    private String description;
    private Integer totalQuestions;          // Tính toán từ DB
    private Integer estimatedDurationMinutes; // Tính toán logic (vd: 30s/câu)
    private BigDecimal price;
}
