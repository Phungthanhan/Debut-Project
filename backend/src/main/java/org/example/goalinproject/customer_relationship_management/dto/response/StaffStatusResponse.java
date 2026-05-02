package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
@Builder
public class StaffStatusResponse {
    private Long userId;
    private String email;
    private String staffName;
    private Integer maxLeadsCapacity; // Sức chứa tổng cũ (Có thể cân nhắc xóa sau nếu không dùng)
    private Integer currentLeadsCount;
    private Boolean isAutoReceive;

    // 🌟 SỬA DÒNG NÀY: Trả về Object thay vì chỉ Set<Long>
    private List<PipelineCapacityDto> pipelineConfigs;

    @Data
    @Builder
    public static class PipelineCapacityDto {
        private Long pipelineId;
        private Integer maxCapacity;
    }
}
