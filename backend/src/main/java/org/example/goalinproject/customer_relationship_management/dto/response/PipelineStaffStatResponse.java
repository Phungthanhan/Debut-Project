package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PipelineStaffStatResponse {
    private Long pipelineId;
    private String pipelineName;

    // Tổng quan toàn Luồng
    private int totalSales; // Tổng số Sale đang cày luồng này
    private int totalCapacity; // Tổng sức chứa (Năng lực xử lý) của cả đội
    private int currentTotalLeads; // Tổng khách đang nằm trong tay Sale (In-progress)

    // Chi tiết từng lính
    private List<StaffPipelineDetail> staffDetails;

    @Data
    @Builder
    public static class StaffPipelineDetail {
        private Long userId;
        private String staffName;
        private int maxCapacity; // Sức chứa của lính này
        private int currentLeads; // Số khách lính này đang ôm ở luồng này
        private boolean isActive; // Có đang bật nhận tự động không
    }
}
