package org.example.goalinproject.user_management.dto.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class AuditLogResponse {
    @JsonProperty("id")
    private Long logId;

    private String action;

    private String details;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("old_value")
    private List<String> oldValue;

    @JsonProperty("new_value")
    private List<String> newValue;

    @JsonProperty("performed_at")
    private LocalDateTime performedAt;

    private String ipAddress;
}