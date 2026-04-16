package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class CrmSegmentResponse {
    private Long id;
    private String name;
    private String description;
    private Map<String, Object> filtersJson;
    private Boolean isActive;
    private LocalDateTime updatedAt;
    private Long totalLeads;
}
