package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.lms.dto.response.BadgeResponse;
import org.example.goalinproject.lms.dto.response.LeaderboardResponse;
import org.example.goalinproject.lms.service.AffiliateGamificationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lms/gamification")
@RequiredArgsConstructor
public class AffiliateGamificationController {

    private final AffiliateGamificationService gamificationService;

    // =========================================================
    // API: LẤY BẢNG XẾP HẠNG (LEADERBOARD) - DÀNH CHO USER & ADMIN
    // =========================================================
    // Tham số 'period' truyền từ Frontend lên có thể là: DAY, WEEK, MONTH, YEAR, ALL
    @GetMapping("/leaderboard")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<LeaderboardResponse>> getLeaderboard(
            @RequestParam(value = "period", defaultValue = "MONTH") String period) {

        List<LeaderboardResponse> topUsers = gamificationService.getLeaderboard(period);

        return ApiResponse.<List<LeaderboardResponse>>builder()
                .code(1000)
                .message("Lấy bảng xếp hạng thành công!")
                .result(topUsers)
                .build();
    }

    // =========================================================
    // API: LẤY DANH SÁCH HUY HIỆU CỦA TÔI
    // =========================================================
    @GetMapping("/my-badges")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<BadgeResponse>> getMyBadges(
            @CurrentUser User currentUser) {

        // Rút trích ID từ object currentUser
        Long userId = currentUser.getId();

        List<BadgeResponse> myBadges = gamificationService.getUserBadges(userId);

        return ApiResponse.<List<BadgeResponse>>builder()
                .code(1000)
                .message("Lấy danh sách huy hiệu thành công!")
                .result(myBadges)
                .build();
    }
}