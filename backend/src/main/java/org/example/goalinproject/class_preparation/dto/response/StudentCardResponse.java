package org.example.goalinproject.class_preparation.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StudentCardResponse {
    @JsonProperty("student_id")
    private Long studentId;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("avatar")
    private String avatar;

    @JsonProperty("grade")
    private String grade;

    @JsonProperty("school_name")
    private String schoolName;

    @JsonProperty("disc_type")
    private String discType;

    @JsonProperty("lead_status")
    private String leadStatus;

    @JsonProperty("attendance_status")
    private String attendanceStatus;

    @JsonProperty("is_hot_lead")
    private boolean isHotLead;

    @JsonProperty("pain_point")
    private String painPoint;
}
