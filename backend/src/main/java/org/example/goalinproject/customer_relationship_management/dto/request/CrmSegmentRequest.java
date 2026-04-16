package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.Map;

@Data
public class CrmSegmentRequest {
    private String name;
    private String description;
    // Ví dụ gửi lên: {"pipelineId": 1, "stageIds": [5,6], "tagIds": [1,2], "daysInactive": 30}
    private Map<String, Object> filtersJson;
    private Boolean isActive;
}
