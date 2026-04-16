package org.example.goalinproject.class_preparation.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassInsightResponse {

    @JsonProperty("class_info")
    private ClassInfo classInfo;

    @JsonProperty("demographics")
    private Demographics demographics;

    @JsonProperty("psychometric_stats")
    private PsychometricStats psychometricStats;

    @JsonProperty("conversion_metrics")
    private ConversionMetrics conversionMetrics; // Null nếu là Coaching

    @JsonProperty("coaching_health")
    private CoachingHealth coachingHealth; // Null nếu là Workshop/Public

    @JsonProperty("student_context")
    private StudentContext studentContext;

    @Data
    @Builder
    public static class StudentContext {
        @JsonProperty("student_name")
        private String studentName;

        @JsonProperty("disc_type")
        private String discType;

        @JsonProperty("holland_code")
        private String hollandCode;
    }

    // --- INNER CLASSES ---

    @Data
    @Builder
    public static class ClassInfo {
        private Long id;
        private String name;
        private String type; // WORKSHOP | PUBLIC | COACHING
        @JsonProperty("session_topic")
        private String sessionTopic;

        @JsonProperty("current_session")
        private int currentSession;

        @JsonProperty("total_sessions")
        private int totalSessions;
    }

    @Data
    @Builder
    public static class Demographics {
        @JsonProperty("total_participants")
        private Integer totalParticipants;

        @JsonProperty("grade_distribution")
        private Map<String, Double> gradeDistribution; // VD: "GRADE_12": 59.5
    }

    @Data
    @Builder
    public static class PsychometricStats {
        @JsonProperty("dominant_disc")
        private String dominantDisc; // D, I, S, hoặc C

        @JsonProperty("disc_distribution")
        private Map<String, Double> discDistribution; // VD: "D": 15.0
    }

    @Data
    @Builder
    public static class ConversionMetrics {
        @JsonProperty("hot_leads_count")
        private Integer hotLeadsCount;

        @JsonProperty("conversion_probability")
        private String conversionProbability; // HIGH, MEDIUM, LOW
    }

    @Data
    @Builder
    public static class CoachingHealth {
        @JsonProperty("avg_mood_score")
        private Double avgMoodScore;

        @JsonProperty("progress_status")
        private String progressStatus; // ON_TRACK, BEHIND
    }
}