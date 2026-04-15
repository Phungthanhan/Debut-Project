package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.AffiliateExpLog;
import org.example.goalinproject.entity.AffiliateProfile;
import org.example.goalinproject.entity.AffiliateUserBadge;
import org.example.goalinproject.lms.dto.response.AffiliateDropdownResponse;
import org.example.goalinproject.lms.dto.response.BadgeResponse;
import org.example.goalinproject.lms.dto.response.LeaderboardResponse;
import org.example.goalinproject.lms.service.AffiliateGamificationService;
import org.example.goalinproject.repository.AffiliateBadgeRepository;
import org.example.goalinproject.repository.AffiliateExpLogRepository;
import org.example.goalinproject.repository.AffiliateProfileRepository;
import org.example.goalinproject.repository.AffiliateUserBadgeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AffiliateGamificationServiceImpl implements AffiliateGamificationService {

    private final AffiliateExpLogRepository expLogRepository;
    private final AffiliateProfileRepository profileRepository;
    private final AffiliateBadgeRepository badgeRepository;
    private final AffiliateUserBadgeRepository userBadgeRepository;

    @Override
    @Transactional
    public void addExp(Long userId, Integer amount, String reason) {
        if (amount == null || amount == 0) return;

        AffiliateProfile profile = profileRepository.findByUserId(userId);
        if (profile == null) return;

        // 1. Ghi vào sổ lịch sử (Log)
        AffiliateExpLog log = AffiliateExpLog.builder()
                .userId(userId)
                .expAmount(amount)
                .reason(reason)
                .build();
        expLogRepository.save(log);

        // 2. Cập nhật số dư tổng vào Profile
        int currentExp = profile.getTotalExp() != null ? profile.getTotalExp() : 0;
        profile.setTotalExp(currentExp + amount);
        profileRepository.save(profile);

        System.out.println("🎁 GAMIFICATION: User " + userId + " vừa nhận " + amount + " EXP. Lý do: " + reason);
    }

    @Override
    public List<LeaderboardResponse> getLeaderboard(String period) {
        LocalDateTime startDate;
        LocalDateTime now = LocalDateTime.now();

        // Biến hóa mốc thời gian dựa theo tham số Frontend truyền lên
        switch (period != null ? period.toUpperCase() : "MONTH") {
            case "DAY":
                startDate = now.withHour(0).withMinute(0).withSecond(0).withNano(0);
                break;
            case "WEEK":
                startDate = now.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                        .withHour(0).withMinute(0).withSecond(0).withNano(0);
                break;
            case "YEAR":
                startDate = now.with(java.time.temporal.TemporalAdjusters.firstDayOfYear())
                        .withHour(0).withMinute(0).withSecond(0).withNano(0);
                break;
            case "ALL":
                startDate = LocalDateTime.of(2000, 1, 1, 0, 0);
                break;
            case "MONTH":
            default:
                startDate = now.with(java.time.temporal.TemporalAdjusters.firstDayOfMonth())
                        .withHour(0).withMinute(0).withSecond(0).withNano(0);
                break;
        }

        // 🔥 TẠO ĐỐI TƯỢNG PHÂN TRANG (Lấy trang 0, kích thước 10)
        org.springframework.data.domain.Pageable topTen = org.springframework.data.domain.PageRequest.of(0, 10);

        // Truyền topTen vào, Database sẽ tự động dùng lệnh LIMIT 10 cực nhanh
        List<LeaderboardResponse> topUsers = expLogRepository.getTopUsersByDateRange(startDate, topTen);

        // Trả về thẳng luôn, không cần .stream().limit(10) nữa
        return topUsers;
    }


    // ==========================================
    // MODULE HUY HIỆU (BADGES)
    // ==========================================
    @Override
    @Transactional
    public void awardBadge(Long userId, Integer badgeId) {
        // Kiểm tra xem User đã có huy hiệu này chưa. Nếu có rồi thì thôi!
        if (userBadgeRepository.existsByUserIdAndBadgeId(userId, badgeId)) {
            return;
        }

        AffiliateUserBadge userBadge = AffiliateUserBadge.builder()
                .userId(userId)
                .badgeId(badgeId)
                .build();
        userBadgeRepository.save(userBadge);

        System.out.println("🏅 GAMIFICATION: User " + userId + " vừa vinh dự nhận được Huy hiệu ID: " + badgeId);
    }

    @Override
    public List<BadgeResponse> getUserBadges(Long userId) {
        // Lấy lịch sử huy hiệu của User
        List<AffiliateUserBadge> userBadges = userBadgeRepository.findByUserIdOrderByEarnedAtDesc(userId);

        // Map sang DTO để trả về cho Frontend
        return userBadges.stream().map(ub -> {
            org.example.goalinproject.entity.AffiliateBadge badge = badgeRepository.findById(ub.getBadgeId()).orElse(null);
            if (badge == null) return null;

            return BadgeResponse.builder()
                    .badgeId(badge.getId())
                    .name(badge.getName())
                    .description(badge.getDescription())
                    .iconUrl(badge.getIconUrl())
                    .earnedAt(ub.getEarnedAt())
                    .build();
        }).filter(java.util.Objects::nonNull).toList();
    }


    // =========================================================
    // API DÀNH CHO ADMIN: QUẢN LÝ HUY HIỆU
    // =========================================================
    @Override
    public List<BadgeResponse> getAllBadges() {
        return badgeRepository.findAll().stream().map(badge -> BadgeResponse.builder()
                .badgeId(badge.getId())
                .name(badge.getName())
                .description(badge.getDescription())
                .iconUrl(badge.getIconUrl())
                .build()).toList();
    }

    @Override
    @Transactional
    public BadgeResponse createBadge(org.example.goalinproject.lms.dto.request.BadgeRequest request) {
        org.example.goalinproject.entity.AffiliateBadge badge = org.example.goalinproject.entity.AffiliateBadge.builder()
                .name(request.getName())
                .description(request.getDescription())
                .iconUrl(request.getIconUrl())
                .build();
        badge = badgeRepository.save(badge);

        return BadgeResponse.builder()
                .badgeId(badge.getId())
                .name(badge.getName())
                .description(badge.getDescription())
                .iconUrl(badge.getIconUrl())
                .build();
    }

    @Override
    @Transactional
    public BadgeResponse updateBadge(Integer badgeId, org.example.goalinproject.lms.dto.request.BadgeRequest request) {
        org.example.goalinproject.entity.AffiliateBadge badge = badgeRepository.findById(badgeId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy huy hiệu!"));

        badge.setName(request.getName());
        badge.setDescription(request.getDescription());
        badge.setIconUrl(request.getIconUrl());
        badgeRepository.save(badge);

        return BadgeResponse.builder()
                .badgeId(badge.getId())
                .name(badge.getName())
                .description(badge.getDescription())
                .iconUrl(badge.getIconUrl())
                .build();
    }

    @Override
    @Transactional
    public void deleteBadge(Integer badgeId) {
        // Xóa sạch lịch sử user đã nhận huy hiệu này bằng 1 câu Query duy nhất dưới DB
        userBadgeRepository.deleteByBadgeId(badgeId);

        // Sau đó xóa huy hiệu gốc
        badgeRepository.deleteById(badgeId);
    }

    @Override
    @Transactional
    public void manuallyAwardBadge(Long userId, Integer badgeId) {
        if (!badgeRepository.existsById(badgeId)) {
            throw new RuntimeException("Huy hiệu không tồn tại!");
        }
        // Gọi lại hàm trao huy hiệu có sẵn để tận dụng logic check trùng lặp
        this.awardBadge(userId, badgeId);
    }

    public List<AffiliateDropdownResponse> getAffiliateDropdownList() {
        return profileRepository.getAffiliatesForDropdown(); // Hoặc userRepository tùy bạn viết Query ở đâu
    }
}