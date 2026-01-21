package org.example.goalinproject.admin.dto.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class AuditLogResponse {
    @JsonProperty("log_id")
    private Long logId;

    private String action;

    @JsonProperty("old_value")
    private List<String> oldValue;

    @JsonProperty("new_value")
    private List<String> newValue;

    @JsonProperty("performed_by")
    private Long performedBy;

    @JsonProperty("performed_by_email")
    private String performedByEmail; // Sẽ lấy từ bảng Users

    @JsonProperty("performed_at")
    private LocalDateTime performedAt;
}