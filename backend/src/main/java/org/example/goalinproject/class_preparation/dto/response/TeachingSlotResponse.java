package org.example.goalinproject.class_preparation.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TeachingSlotResponse {
    private Long id;           // ID điều hướng (classId hoặc sessionId)

    @JsonProperty("sub_id")    // Map sang JSON là "sub_id"
    private Long subId;        // (Optional) slotId

    private String title;      // Tên lớp / Tên phiên
    private String type;       // "CLASS", "WORKSHOP", "COACHING"
    private String status;     // Trạng thái

    @JsonProperty("start_time") // Frontend đang gọi slot.start_time
    private LocalDateTime startTime;

    @JsonProperty("end_time")   // Frontend đang gọi slot.end_time
    private LocalDateTime endTime;

    private String location;       // Link Meeting / Phòng học
    private String subtitle;       // Sĩ số / Tên học viên

    @JsonProperty("dashboard_url") // Frontend đang gọi slot.dashboard_url -> Fix lỗi undefined
    private String dashboardUrl;   // URL để frontend redirect
}