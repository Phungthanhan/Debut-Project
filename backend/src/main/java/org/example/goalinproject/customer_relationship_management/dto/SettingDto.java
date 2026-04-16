package org.example.goalinproject.customer_relationship_management.dto;

import lombok.Builder;
import lombok.Data;

public class SettingDto {

    @Data
    @Builder
    public static class PipelineDto {
        private Long id;
        private String name;
        private String description;
        private Boolean isActive;
        // Trong class PipelineDto
        private String webhookToken;
    }

    @Data
    @Builder
    public static class StageDto {
        private Long id;
        private Long pipelineId;
        private String name;
        private String color;
        private Integer orderIndex;
        private Integer probability; // Tỉ lệ chốt đơn (0-100)
        private Boolean isWonStage;
        private Boolean isLostStage;
    }

    @Data
    @Builder
    public static class LostReasonDto {
        private Long id;
        private String name;
        private String description;
        private Boolean isActive;
    }
}