package org.example.goalinproject.enrollment.model.response;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JoinInfoResponse {
    private Long classId;
    private String classTitle;
    private String status;
    private JoinInfoDetail joinInfo;

    @Data
    @Builder
    public static class JoinInfoDetail {
        private String platform;      // Google Meet, Zoom
        private String meetingUrl;    // Link vào học
        private String sessionTitle;  // Tên buổi học
    }
}