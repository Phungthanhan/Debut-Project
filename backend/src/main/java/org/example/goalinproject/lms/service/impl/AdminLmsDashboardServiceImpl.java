// backend/src/main/java/org/example/goalinproject/lms/service/impl/AdminLmsDashboardServiceImpl.java
package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.lms.dto.response.AdminLmsDashboardResponse;
import org.example.goalinproject.lms.service.AdminLmsDashboardService;
import org.example.goalinproject.repository.AffiliateCourseRepository;
import org.example.goalinproject.repository.AffiliateProfileRepository;
import org.example.goalinproject.repository.AffiliateUserBadgeRepository;
import org.example.goalinproject.repository.AffiliateQuizAttemptRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminLmsDashboardServiceImpl implements AdminLmsDashboardService {

    private final AffiliateProfileRepository profileRepository;
    private final AffiliateCourseRepository courseRepository;
    private final AffiliateUserBadgeRepository userBadgeRepository;
    private final AffiliateQuizAttemptRepository attemptRepository;

    @Override
    public AdminLmsDashboardResponse getAdminOverviewStats() {
        log.info("Bắt đầu lấy dữ liệu Dashboard LMS Admin (100% Real Data)...");

        // 1. Tổng số nhân sự / CTV (Lấy trong bảng profile)
        long totalLearners = profileRepository.count();

        // 2. Khóa học đang Active (Trạng thái PUBLISHED)
        long activeCourses = courseRepository.countByStatus("PUBLISHED");

        // 3. Tổng huy hiệu đã cấp phát
        long totalBadges = userBadgeRepository.count();

        // 4. Tính Tỷ lệ hoàn thành lộ trình toàn công ty
        long totalAssigned = profileRepository.countByLearningPathIdIsNotNull();
        long completed = profileRepository.countByIsCompletedIntroTrue();

        double completionRate = 0.0;
        if (totalAssigned > 0) {
            completionRate = ((double) completed / totalAssigned) * 100.0;
            // Làm tròn 1 chữ số thập phân (VD: 78.5)
            completionRate = Math.round(completionRate * 10.0) / 10.0;
        }

        // ==========================================
        // 🔥 LOGIC QUẢN TRỊ & CẢNH BÁO
        // ==========================================

        // 5. Bài tự luận chờ chấm điểm
        long pendingGradingCount = attemptRepository.countByStatus("PENDING");

        // 6. Số người trễ hẹn (Overdue)
        // Những người có path_deadline_at < NOW() và is_completed_intro = false
        long overdueLearnersCount = profileRepository.countByPathDeadlineAtBeforeAndIsCompletedIntroFalse(LocalDateTime.now());

        return AdminLmsDashboardResponse.builder()
                .totalLearners(totalLearners)
                .activeCourses(activeCourses)
                .totalBadgesAwarded(totalBadges)
                .completionRate(completionRate)
                .pendingGradingCount(pendingGradingCount)
                .overdueLearnersCount(overdueLearnersCount)
                .build();
    }
}