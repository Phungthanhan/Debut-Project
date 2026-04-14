package org.example.goalinproject.profiles_roles.dto.response;

import java.time.LocalDateTime;

public class FeedbackDashboardProjection {

    public interface ClassStat {
        Long getId();
        String getName();
        String getType(); // Lớp học hoặc Workshop
        Integer getTotalFeedbacks();
        Double getAvgRating();
    }

    public interface InstructorStat {
        Long getId();
        String getName();
        String getRole();
        Integer getTotalFeedbacks();
        Double getAvgRating();
    }

    public interface RecentFeedback {
        Long getId();
        String getStudentName();
        String getTargetName(); // Tên lớp hoặc Tên GV
        Double getRating();
        LocalDateTime getDate();
    }
    public interface InstructorRecentFeedback {
        String getStudentName();
        String getCourseTitle();
        Double getRating();
        String getComment();
    }
}
