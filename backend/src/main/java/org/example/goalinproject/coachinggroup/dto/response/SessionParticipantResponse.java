package org.example.goalinproject.coachinggroup.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SessionParticipantResponse {
    @JsonProperty("student_id")
    private Long studentId;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("avatar")
    private String avatar;

    @JsonProperty("phone")
    private String phone; // Sẽ ẩn số (Masking)

    @JsonProperty("payment_stage")
    private String paymentStage; // FULL_PAID, DEPOSIT_ONLY

    @JsonProperty("insight_data")
    private InsightData insightData;

    @JsonProperty("attendance_stats")
    private String attendanceStats; // VD: "2/8"

    @JsonProperty("note")
    private String note;

    @Data
    @Builder
    public static class InsightData {
        @JsonProperty("pain_point")
        private String painPoint;

        @JsonProperty("topic_interest")
        private String topicInterest;

        @JsonProperty("current_level")
        private String currentLevel;
    }
}
