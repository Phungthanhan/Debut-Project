package org.example.goalinproject.mkt_materials.security;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.springframework.stereotype.Component;
import org.springframework.security.core.Authentication;

@Component("mktSecurity")
@RequiredArgsConstructor
public class MktSecurityEvaluator {

    // Inject Repository chứa bảng tiến độ học của LMS vào đây
    // private final AffiliateCourseProgressRepository progressRepository;

    public boolean isGraduated(Authentication authentication) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        // TODO: Viết logic check DB xem user này đã pass bài thi LMS chưa
        // Ví dụ: return progressRepository.existsByUserIdAndStatus(currentUserId, "COMPLETED");

        // Trả về true (Đã tốt nghiệp) hoặc false (Sẽ bị Spring ném lỗi 403 Forbidden)
        return true; // Tạm thời return true để test, bạn ráp logic thật vào đây
    }
}