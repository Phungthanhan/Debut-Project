package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class CrmTemplateResponse {
    private Long id;
    private String name;
    private String type;
    private String channel;
    private String content;
    private List<String> requiredVariables;
    private String providerTemplateId;
    private String subject;
    private Boolean isActive;
    private LocalDateTime lastSyncedAt;
    private LocalDateTime createdAt;
}
