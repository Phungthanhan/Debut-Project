package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class AffiliateDashboardResponse {
    // 1. Chỉ số Học tập
    private Integer totalMandatoryCourses; // Tổng số khóa học bắt buộc
    private Integer completedMandatoryCourses; // Số khóa đã hoàn thành 100%
    private String overallLearningProgress; // Tiến độ tổng ("75%")

    // 2. Chỉ số Thi cử
    private BigDecimal highestQuizScore; // Điểm số cao nhất đạt được
    private Integer passedQuizzesCount; // Số lượng bài test đã đỗ

    // 3. Chỉ số KPI hiện tại
    private BigDecimal currentKpiValue; // Giá trị KPI đạt được (doanh thu/số đơn)
    private String currentRank; // Tên Hạng hiện tại (VD: "Đồng", "Bạc")
}