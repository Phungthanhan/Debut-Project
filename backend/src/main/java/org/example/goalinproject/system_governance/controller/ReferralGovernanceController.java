package org.example.goalinproject.system_governance.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ReferralCampaign;
import org.example.goalinproject.entity.ReferralRewardRule;
import org.example.goalinproject.repository.ReferralCampaignRepository;
import org.example.goalinproject.repository.ReferralRewardRuleRepository;
import org.example.goalinproject.system_governance.dto.request.RewardRuleRequest;
import org.example.goalinproject.system_governance.service.ReferralGovernanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
// Đảm bảo khớp với URL Frontend đang gọi
@RequestMapping("/admin")
@RequiredArgsConstructor
public class ReferralGovernanceController {

    // Inject Repositories để lấy dữ liệu nhanh cho GET (Read-only)
    private final ReferralCampaignRepository campaignRepo;
    private final ReferralRewardRuleRepository ruleRepo;

    // Inject Service để xử lý logic phức tạp cho POST/PUT/DELETE
    private final ReferralGovernanceService governanceService;

    // ========================================================
    // 1. API Lấy danh sách Chiến dịch
    // ========================================================
    @GetMapping("/referral-campaigns")
    public ResponseEntity<?> getAllCampaigns() {
        List<ReferralCampaign> campaigns = campaignRepo.findAll();
        // Trả về theo chuẩn ApiResponse của dự án bạn
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Success")
                .result(campaigns)
                .build());
    }

    // ========================================================
    // 2. API Lấy danh sách Quy tắc theo ID Chiến dịch
    // ========================================================
    @GetMapping("/referral-rules")
    public ResponseEntity<?> getRulesByCampaign(@RequestParam Long campaignId) {
        List<ReferralRewardRule> rules = ruleRepo.findByCampaignId(campaignId);
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Success")
                .result(rules)
                .build());
    }

    // ========================================================
    // 3. API Tạo mới Quy tắc
    // ========================================================
    @PostMapping("/referral-rules")
    public ResponseEntity<?> createRule(@RequestBody RewardRuleRequest request) {
        // Hàm createRewardRule này chúng ta đã viết ở file ReferralGovernanceServiceImpl hôm trước
        return ResponseEntity.ok(governanceService.createRewardRule(request));
    }

    // ========================================================
    // 4. API Cập nhật Quy tắc
    // ========================================================
    @PutMapping("/referral-rules/{id}")
    public ResponseEntity<?> updateRule(@PathVariable Long id, @RequestBody RewardRuleRequest request) {
        // Hàm updateRewardRule này chúng ta đã viết ở file ReferralGovernanceServiceImpl hôm trước
        return ResponseEntity.ok(governanceService.updateRewardRule(id, request));
    }

    // ========================================================
    // 5. API Vô hiệu hóa (Xóa mềm) Quy tắc
    // ========================================================
    @DeleteMapping("/referral-rules/{id}")
    public ResponseEntity<?> deleteRule(@PathVariable Long id) {
        // Hàm deleteRewardRule này chúng ta đã viết ở file ReferralGovernanceServiceImpl hôm trước
        return ResponseEntity.ok(governanceService.deleteRewardRule(id));
    }
}