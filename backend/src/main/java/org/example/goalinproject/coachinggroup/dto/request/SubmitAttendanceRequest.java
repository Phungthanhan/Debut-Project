package org.example.goalinproject.coachinggroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.example.goalinproject.coachinggroup.enums.AttendanceStatus;
import java.util.List;

@Data
public class SubmitAttendanceRequest {
    @JsonProperty("attendances")
    private List<AttendanceItem> attendances;

    @Data
    public static class AttendanceItem {
        @JsonProperty("student_id")
        private Long studentId;

        @JsonProperty("status")
        private AttendanceStatus status; // Enum: PRESENT, ABSENT...

        @JsonProperty("note")
        private String note;
    }
}
