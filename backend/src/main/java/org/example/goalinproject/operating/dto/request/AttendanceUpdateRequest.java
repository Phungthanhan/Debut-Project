package org.example.goalinproject.operating.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AttendanceUpdateRequest {
    @JsonProperty("student_id")
    private Long studentId;

    @JsonProperty("is_checked_in")
    private Boolean isCheckedIn;

    @JsonProperty("note")
    private String note;
}
