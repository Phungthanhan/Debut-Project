package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTargetType;
import org.example.goalinproject.disc.enums.DiscTestStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class DiscTestResponse {
    private Long id;
    private String code;
    private String title;
    private String description;
    private DiscTargetType targetType;
    private DiscTestStatus status;
    private AccessLevel accessLevel;
    private BigDecimal price;
    private Integer version;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // --- CÁC TRƯỜNG THÊM MỚI ---
    private Boolean hasHollandTest;
    private Long linkedSurveyId;
}