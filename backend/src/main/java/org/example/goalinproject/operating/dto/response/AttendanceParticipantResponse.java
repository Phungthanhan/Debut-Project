package org.example.goalinproject.operating.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceParticipantResponse {

    @JsonProperty("student_id")
    private Long studentId;

    @JsonProperty("student_name")
    private String studentName;

    @JsonProperty("avatar")
    private String avatar;

    @JsonProperty("is_checked_in")
    private Boolean isCheckedIn; // true: Đã điểm danh, false: Chưa

    @JsonProperty("note")
    private String note; // Ghi chú (VD: Đi muộn, Về sớm...)

    @JsonProperty("phone")
    private String phone;

    @JsonProperty("email")
    private String email;

    @JsonProperty("has_check_in_history")
    private Boolean hasCheckInHistory;
}