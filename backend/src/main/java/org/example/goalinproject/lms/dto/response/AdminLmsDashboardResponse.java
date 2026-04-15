// backend/src/main/java/org/example/goalinproject/lms/dto/response/AdminLmsDashboardResponse.java
package org.example.goalinproject.lms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminLmsDashboardResponse {
    // 4 Chỉ số cơ bản cũ
    private long totalLearners;
    private long activeCourses;
    private double completionRate;
    private long totalBadgesAwarded;

    // 🔥 THÊM MỚI TÍNH QUẢN TRỊ
    private long pendingGradingCount; // Số lượng bài thi tự luận chờ chấm điểm
    private long overdueLearnersCount; // Số học viên trễ deadline khóa bắt buộc

    // (Tùy chọn) Danh sách tên các khóa học hot nhất
    private List<CoursePerfomanceDto> topCourses;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CoursePerfomanceDto {
        private String courseName;
        private int enrolledCount;
        private double passRate;
    }
}