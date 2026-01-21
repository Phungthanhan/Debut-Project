package org.example.goalinproject.admin.dto.response;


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

    @JsonProperty("performed_by")
    private Long performedBy;

    @JsonProperty("performed_by_email")
    private String performedByEmail;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("old_value")
    private List<String> oldValue;

    @JsonProperty("new_value")
    private List<String> newValue;

    @JsonProperty("performed_at")
    private LocalDateTime performedAt;
}