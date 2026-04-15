package org.example.goalinproject.lms.service;

import org.example.goalinproject.lms.dto.response.AffiliateDropdownResponse;
import org.example.goalinproject.lms.dto.response.BadgeResponse;
import org.example.goalinproject.lms.dto.response.LeaderboardResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AffiliateGamificationService {

    // Hàm lõi: Cộng/Trừ điểm cho CTV
    void addExp(Long userId, Integer amount, String reason);

    // Hàm lấy BXH đa năng (truyền vào "DAY", "WEEK", "MONTH", "YEAR" hoặc "ALL")
    List<LeaderboardResponse> getLeaderboard(String period);

    // 🔥 MODULE HUY HIỆU
    // 1. Trao huy hiệu cho User
    void awardBadge(Long userId, Integer badgeId);

    // 2. Lấy danh sách huy hiệu User đang sở hữu
    List<BadgeResponse> getUserBadges(Long userId);
    List<AffiliateDropdownResponse> getAffiliateDropdownList();
    // ==========================================
    // API DÀNH CHO ADMIN
    // ==========================================
    List<org.example.goalinproject.lms.dto.response.BadgeResponse> getAllBadges();
    org.example.goalinproject.lms.dto.response.BadgeResponse createBadge(org.example.goalinproject.lms.dto.request.BadgeRequest request);
    org.example.goalinproject.lms.dto.response.BadgeResponse updateBadge(Integer badgeId, org.example.goalinproject.lms.dto.request.BadgeRequest request);
    void deleteBadge(Integer badgeId);
    void manuallyAwardBadge(Long userId, Integer badgeId);
}