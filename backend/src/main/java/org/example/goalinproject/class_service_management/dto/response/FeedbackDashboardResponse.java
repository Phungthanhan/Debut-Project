package org.example.goalinproject.class_service_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder

public class FeedbackDashboardResponse {
    private Overview overview;
    private List<TopItem> topClasses;
    private List<TopItem> topInstructors;
    private List<RecentFeedback> recentFeedbacks;

    @Data @Builder
    public static class Overview {
        private long totalFeedbacks;
        private double avgClassRating;
        private double avgMentorRating;
        private long feedbacksThisMonth;
    }

    @Data @Builder
    public static class TopItem {
        private Long id;
        private String name;
        private String type; // CLASS, COACHING, WORKSHOP, hoặc Vai trò Mentor
        private long totalFeedbacks;
        private double avgRating;
    }

    @Data @Builder
    public static class RecentFeedback {
        private Long id;
        private String studentName;
        private String targetName;
        private double rating;
        private LocalDateTime date;
    }
}
