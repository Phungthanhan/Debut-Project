package org.example.goalinproject.operating.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty; // <-- Import cái này
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyScheduleResponse {
    private Long id;

    @JsonProperty("type")
    private String type;

    @JsonProperty("class_name") // Map thành class_name cho Frontend
    private String className;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("start_time") // <-- QUAN TRỌNG: Sửa dòng này
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("end_time")   // <-- QUAN TRỌNG: Sửa dòng này
    private LocalDateTime endTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    @JsonProperty("teacher_name") // Map thành teacher_name
    private String teacherName;

    @Enumerated(EnumType.STRING)
    @JsonProperty("operator_status") // Map thành operator_status
    private EOperatorStatus operatorStatus;

    @JsonProperty("schedule_status") // Map thành schedule_status
    private String scheduleStatus;

    @JsonProperty("recording_url") // 🔥 Bổ sung để đẩy ra Frontend
    private String recordingUrl;

    @JsonProperty("meeting_link") // 🔥 Thêm dòng này
    private String meetingLink;
}