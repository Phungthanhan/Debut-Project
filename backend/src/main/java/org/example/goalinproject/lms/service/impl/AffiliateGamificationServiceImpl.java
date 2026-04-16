package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.AffiliateBadge;
import org.example.goalinproject.entity.AffiliateExpLog;
import org.example.goalinproject.entity.AffiliateProfile;
import org.example.goalinproject.entity.AffiliateUserBadge;
import org.example.goalinproject.lms.dto.response.AffiliateDropdownResponse;
import org.example.goalinproject.lms.dto.response.BadgeResponse;
import org.example.goalinproject.lms.dto.response.LeaderboardResponse;
import org.example.goalinproject.lms.enums.BadgeTrigger;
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
        List<AffiliateUserBadge> userBadges = userBadgeRepository.findByUserIdOrderByEarnedAtDesc(userId);
        return userBadges.stream().map(ub -> {
            org.example.goalinproject.entity.AffiliateBadge badge = badgeRepository.findById(ub.getBadgeId()).orElse(null);
            if (badge == null) return null;

            return BadgeResponse.builder()
                    .badgeId(badge.getId())
                    .name(badge.getName())
                    .description(badge.getDescription())
                    .iconUrl(badge.getIconUrl())
                    .earnedAt(ub.getEarnedAt())
                    .triggerType(badge.getTriggerType() != null ? badge.getTriggerType().name() : null)
                    .triggerValue(badge.getTriggerValue())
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
                .triggerType(badge.getTriggerType() != null ? badge.getTriggerType().name() : null)
                .triggerValue(badge.getTriggerValue())
                .build()).toList();
    }

    @Override
    @Transactional
    public void addExp(Long userId, Integer amount, String reason) {
        if (amount == null || amount == 0) return;

        // 🔥 SỬA LỖI 1: TỰ ĐỘNG TẠO PROFILE NẾU USER CHƯA CÓ
        AffiliateProfile profile = profileRepository.findByUserId(userId);
        if (profile == null) {
            System.out.println("⚠️ Khởi tạo Profile tự động cho User ID: " + userId);
            profile = AffiliateProfile.builder()
                    .userId(userId)
                    .totalExp(0)
                    .isCompletedIntro(false) // Mặc định chưa tốt nghiệp lộ trình
                    .build();
            // Lưu xuống DB ngay để lấy dòng dữ liệu
            profile = profileRepository.save(profile);
        }

        // 1. Ghi log vào bảng affiliate_exp_logs (Đây là gốc rễ để lên Leaderboard)
        AffiliateExpLog log = AffiliateExpLog.builder()
                .userId(userId)
                .expAmount(amount)
                .reason(reason)
                .build();
        expLogRepository.save(log);

        // 2. Cộng điểm EXP tổng vào Profile
        int currentExp = profile.getTotalExp() != null ? profile.getTotalExp() : 0;
        int newTotalExp = currentExp + amount;
        profile.setTotalExp(newTotalExp);
        profileRepository.save(profile);

        // 🔥 SỬA LỖI 2: CHỐNG ROLLBACK KHI QUÉT LUẬT HUY HIỆU
        // 🔥 BỘ QUÉT LUẬT: CHỐNG TRAP TRANSACTION BẰNG CÁCH CHECK TRƯỚC KHI TRAO
        List<AffiliateBadge> expBadges = badgeRepository.findByTriggerType(BadgeTrigger.EXP_MILESTONE);
        for (AffiliateBadge badge : expBadges) {
            if (badge.getTriggerValue() != null) {
                try {
                    int requiredExp = Integer.parseInt(badge.getTriggerValue());
                    if (newTotalExp >= requiredExp) {
                        // 🌟 KIỂM TRA TRƯỚC KHI GỌI HÀM
                        boolean alreadyHas = userBadgeRepository.existsByUserIdAndBadgeId(userId, badge.getId());
                        if (!alreadyHas) {
                            this.manuallyAwardBadge(userId, badge.getId());
                        }
                    }
                } catch (NumberFormatException e) {
                    // Admin nhập sai chữ vào ô số -> Bỏ qua
                }
            }
        }
    }

    @Override
    @Transactional
    public BadgeResponse createBadge(org.example.goalinproject.lms.dto.request.BadgeRequest request) {
        // Mặc định là trao thủ công (MANUAL) nếu admin không truyền lên
        BadgeTrigger type = request.getTriggerType() != null ?
                BadgeTrigger.valueOf(request.getTriggerType()) : BadgeTrigger.MANUAL;

        org.example.goalinproject.entity.AffiliateBadge badge = org.example.goalinproject.entity.AffiliateBadge.builder()
                .name(request.getName())
                .description(request.getDescription())
                .iconUrl(request.getIconUrl())
                .triggerType(type)
                .triggerValue(request.getTriggerValue())
                .build();

        badge = badgeRepository.save(badge);

        return BadgeResponse.builder()
                .badgeId(badge.getId())
                .name(badge.getName())
                .description(badge.getDescription())
                .iconUrl(badge.getIconUrl())
                .triggerType(badge.getTriggerType().name())
                .triggerValue(badge.getTriggerValue())
                .build();
    }

    @Override
    @Transactional
    public BadgeResponse updateBadge(Integer badgeId, org.example.goalinproject.lms.dto.request.BadgeRequest request) {
        org.example.goalinproject.entity.AffiliateBadge badge = badgeRepository.findById(badgeId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy huy hiệu!"));

        BadgeTrigger type = request.getTriggerType() != null ?
                BadgeTrigger.valueOf(request.getTriggerType()) : BadgeTrigger.MANUAL;

        badge.setName(request.getName());
        badge.setDescription(request.getDescription());
        badge.setIconUrl(request.getIconUrl());
        badge.setTriggerType(type);
        badge.setTriggerValue(request.getTriggerValue());

        badgeRepository.save(badge);

        return BadgeResponse.builder()
                .badgeId(badge.getId())
                .name(badge.getName())
                .description(badge.getDescription())
                .iconUrl(badge.getIconUrl())
                .triggerType(badge.getTriggerType().name())
                .triggerValue(badge.getTriggerValue())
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