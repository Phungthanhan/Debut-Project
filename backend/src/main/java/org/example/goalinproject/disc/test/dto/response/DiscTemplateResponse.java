package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DiscTemplateResponse {
    private Long id;
    private String code;
    private String title;
    private String description;
    private BigDecimal price;
    private Integer totalQuestions;    // MapStruct đang tìm trường này
    private Integer estimatedDuration;
    private String targetType; // Trả về String cho FE dễ hiển thị
}
