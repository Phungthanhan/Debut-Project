package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class KanbanBoardResponse {
    private Long pipelineId;
    private String pipelineName;
    private List<KanbanColumn> columns;

    @Data
    @Builder
    public static class KanbanColumn {
        private Long stageId;
        private String stageName;
        private String color;
        private Integer probability;

        // Tổng doanh thu dự kiến của TẤT CẢ leads trong cột này (bất kể phân trang)
        private BigDecimal totalExpectedRevenue;

        // Tổng số lượng leads thực tế có trong cột này
        private Long totalLeadsCount;

        // Danh sách 20 leads đầu tiên để vẽ lên UI
        private List<LeadListResponse> leads;
        private Boolean isWonStage;  // 🌟 THÊM DÒNG NÀY
        private Boolean isLostStage; // 🌟 THÊM DÒNG NÀY
    }
}