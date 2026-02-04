package org.example.goalinproject.disc.test.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.goalinproject.disc.enums.DiscTargetType;
import org.example.goalinproject.disc.enums.ReportStatus;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class DiscReportListResponse {

    @JsonProperty("report_id")
    private Long reportId;

    @JsonProperty("attempt_id")
    private Long attemptId;

    @JsonProperty("user_name")
    private String userName;

    @JsonProperty("email")
    private String email;

    @JsonProperty("dominant_type")
    private String dominantType;

    @JsonProperty("target_type")
    private String targetType;

    private String status;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    // [SỬA LẠI CONSTRUCTOR NÀY]
    public DiscReportListResponse(Long reportId,
                                  Long attemptId,
                                  String userName,
                                  String email,
                                  String dominantType,
                                  // [QUAN TRỌNG]: Tham số này phải là ENUM, không phải String
                                  DiscTargetType targetTypeEnum,
                                  ReportStatus statusEnum,
                                  LocalDateTime createdAt) {
        this.reportId = reportId;
        this.attemptId = attemptId;
        this.userName = userName;
        this.email = email;
        this.dominantType = dominantType;

        // Tự convert Enum -> String ở đây
        this.targetType = (targetTypeEnum != null) ? targetTypeEnum.name() : null;
        this.status = (statusEnum != null) ? statusEnum.name() : null;

        this.createdAt = createdAt;
    }
}