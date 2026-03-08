package org.example.goalinproject.coachinggroup.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MatchedClassInfo {
    @JsonProperty("class_id")
    private Long classId;

    private String name;

    @JsonProperty("schedule_text")
    private String scheduleText; // Lấy từ cột schedule_pattern

    @JsonProperty("coach_name")
    private String coachName;

    @JsonProperty("start_date")
    private String startDate; // Có thể format dd/MM/yyyy
}
