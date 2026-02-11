package org.example.goalinproject.class_preparation.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrientationProfileResponse {

    @JsonProperty("student_info")
    private StudentInfo studentInfo;

    @JsonProperty("psych_results")
    private PsychResults psychResults;

    @JsonProperty("journey_logs")
    private List<JourneyLogDto> journeyLogs;

    // --- INNER CLASSES ---

    @Data
    @Builder
    public static class StudentInfo {
        private String name;
        private String grade; // "Lớp 12"
        private String school;
        private String avatar;
    }

    @Data
    @Builder
    public static class PsychResults {
        @JsonProperty("disc") // Map sang JSON là "disc"
        private String disc;

        @JsonProperty("holland_code") // Map sang JSON là "holland_code"
        private String hollandCode;   // Có thể null
    }

    @Data
    @Builder
    public static class JourneyLogDto {
        private Long id;
        private LocalDateTime date; // "2026-02-01"

        @JsonProperty("class_type")
        private String classType; // WORKSHOP / COACHING

        @JsonProperty("note_type")
        private String noteType;  // PEDAGOGICAL / SALES_LEAD

        private String note;
        private String author;    // "GV. Nguyen Van A"

        @JsonProperty("is_private")
        private boolean isPrivate;
    }
}
