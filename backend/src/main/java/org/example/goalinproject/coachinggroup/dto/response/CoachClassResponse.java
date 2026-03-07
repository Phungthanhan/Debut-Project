package org.example.goalinproject.coachinggroup.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CoachClassResponse {
    @JsonProperty("class_id")
    private Long classId;

    @JsonProperty("class_name")
    private String className;

    @JsonProperty("topic")
    private String topic;

    @JsonProperty("schedule_text")
    private String scheduleText; // VD: "Tối Thứ 2"

    @JsonProperty("student_count")
    private Integer studentCount;

    @JsonProperty("status")
    private String status;       // CONFIRMED, IN_PROGRESS

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}
