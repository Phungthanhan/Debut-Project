package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.service.FeedbackDashboardService;
import org.example.goalinproject.repository.FeedbackResponseRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor

public class FeedbackDashboardServiceImpl implements FeedbackDashboardService {
    private final FeedbackResponseRepository responseRepo;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> dashboardData = new HashMap<>();

        // 1. Lấy 4 chỉ số tổng quan (Overview)
        Map<String, Object> overview = new HashMap<>();
        overview.put("totalFeedbacks", responseRepo.countTotalFeedbacks());
        overview.put("feedbacksThisMonth", responseRepo.countFeedbacksThisMonth());

        Double classRating = responseRepo.getAverageClassRating();
        overview.put("avgClassRating", classRating != null ? Math.round(classRating * 10.0) / 10.0 : 0.0);

        Double instructorRating = responseRepo.getAverageInstructorRating();
        overview.put("avgMentorRating", instructorRating != null ? Math.round(instructorRating * 10.0) / 10.0 : 0.0);

        dashboardData.put("overview", overview);

        // 2. Lấy dữ liệu các Bảng (Tables)
        dashboardData.put("topClasses", responseRepo.getTopClasses());
        dashboardData.put("topInstructors", responseRepo.getTopInstructors());
        dashboardData.put("recentFeedbacks", responseRepo.getRecentFeedbacks());

        return dashboardData;
    }
}
