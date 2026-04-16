package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import org.example.goalinproject.customer_relationship_management.enums.NodeType;

import java.util.List;
import java.util.Map;

@Data
public class CrmCampaignSaveRequest {
    // 1. Thông tin chung của Campaign
    private String name;
    private String description;
    private String triggerType; // TAG_ADDED, SEGMENT_JOINED...
    private String triggerCondition; // ID của Tag hoặc Segment

    private Long exitSegmentId;

    // ID giả của node đầu tiên để backend biết đường set entryNodeId cho Campaign
    private String entryFrontendNodeId;

    // 2. Mảng chứa toàn bộ các Node trong sơ đồ
    private List<CampaignNodeDto> nodes;
    private Boolean isActive; // 🌟 Thêm trường này

    @Data
    public static class CampaignNodeDto {
        private String frontendId; // Bắt buộc: ID sinh ra từ Frontend (UUID)
        private String name;
        private NodeType nodeType;
        private Map<String, Object> configJson;

        // Trỏ đến frontendId của node tiếp theo thay vì ID thực của DB
        private String nextFrontendNodeId;
        private String falseNextFrontendNodeId;
    }
}
