package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class PipelineAssignRequest {
    // 🌟 THAY VÌ CHỈ TRUYỀN ID, BÂY GIỜ TRUYỀN CẢ LIST OBJECT KÈM SỨC CHỨA
    private List<PipelineConfigDto> pipelines;

    private String danglingAction; // RETURN_TO_POOL, REASSIGN, KEEP
    private Long newAssigneeId;

    @Data
    public static class PipelineConfigDto {
        private Long pipelineId;
        private Integer maxCapacity; // Sức chứa riêng cho luồng này
    }
}
