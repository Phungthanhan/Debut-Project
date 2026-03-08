package org.example.goalinproject.coachinggroup.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class MyClassResponse {
    private Long classId;
    private String className;
    private String mentorName;
    private String topic;

    // Tiến độ học tập
    private int totalSessions;
    private int finishedSessions;

    // Danh sách buổi học
    private List<SessionDTO> sessions;

    @Data
    @Builder
    public static class SessionDTO {
        private Long id;
        private int sessionNumber;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private String status; // SCHEDULED, IN_PROGRESS, COMPLETED
        private String zoomLink;
        private String documentUrl; // Slide, bài tập
        private String recordingUrl; // Video xem lại

        // Trạng thái điểm danh của user (nếu cần hiển thị)
        private String attendanceStatus; // PRESENT, ABSENT
    }
}
