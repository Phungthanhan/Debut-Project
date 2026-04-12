package org.example.goalinproject.profiles_roles.dto.response;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorDashboardResponse {
    private long totalClasses;
    private long activeStudents;
    private double avgRating;
    private int kpiPoints;

    private List<UpcomingClassDTO> upcomingClasses;
    private List<RecentFeedbackDTO> recentFeedbacks;
    private List<WorkshopProposalDTO> workshopProposals;

    @Data
    @Builder
    public static class UpcomingClassDTO {
        private Long id;
        private String title;
        private String time;
        private String date;
        private String type;
        private String status;
    }

    @Data
    @Builder
    public static class RecentFeedbackDTO {
        private String studentName;
        private String courseTitle;
        private double rating;
        private String comment;
    }

    @Data
    @Builder
    public static class WorkshopProposalDTO {
        private Long id;
        private String title;
        private String status;
        private String label;
    }

}
