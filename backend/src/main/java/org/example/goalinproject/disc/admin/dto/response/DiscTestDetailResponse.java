package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTargetType;
import org.example.goalinproject.disc.enums.DiscTestStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class DiscTestDetailResponse {
    private Long id;
    private String code;
    private String title;
    private String description;
    private DiscTargetType targetType;
    private AccessLevel accessLevel;
    private DiscTestStatus status;
    private BigDecimal price;
    private Integer version;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // --- CÁC TRƯỜNG THÊM MỚI ---
    private Boolean hasHollandTest;
    private Long linkedSurveyId;

    private List<DiscQuestionResponse> questions;
}