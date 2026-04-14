package org.example.goalinproject.system_governance.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.system_governance.dto.request.*;
import org.example.goalinproject.system_governance.dto.response.*;
import org.example.goalinproject.system_governance.service.AuditLogService;
import org.example.goalinproject.system_governance.service.ReferralGovernanceService;
import org.example.goalinproject.utils.Helper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReferralGovernanceServiceImpl implements ReferralGovernanceService {

    private final ReferralCodeRepository referralCodeRepository;
    private final ReferralCampaignRepository campaignRepository;
    private final ReferralRewardRuleRepository ruleRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Override
    public ResponseObject<?> getReferralCodes(String search, Boolean isActive, int page, int limit) {
        Pageable pageable = Helper.createPageable(page, limit, "id", "desc");
        Page<ReferralCode> codes = referralCodeRepository.search(search, isActive, pageable);

        // Map sang DTO nếu cần thiết để lấy tên Owner
        // Code này giả định repository đã trả về entity ReferralCode
        return new ResponseObject<>(codes, HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> toggleReferralCode(Long id) {
        ReferralCode code = referralCodeRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));
        code.setIsActive(!Boolean.TRUE.equals(code.getIsActive()));
        referralCodeRepository.save(code);

        auditLogService.logAction("TOGGLE_REF_CODE", "ReferralCode", id, !code.getIsActive(), code.getIsActive());
        return new ResponseObject<>(null, HttpStatus.OK, "Toggled");
    }

    @Override
    public ResponseObject<?> getCampaigns(Boolean isActive, int page, int limit) {
        Pageable pageable = Helper.createPageable(page, limit, "id", "desc");
        return new ResponseObject<>(campaignRepository.findAllByFilters(isActive, pageable), HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> createCampaign(CampaignRequest request) {
        ReferralCampaign c = new ReferralCampaign();
        c.setName(request.getName());
        c.setDescription(request.getDescription());
        c.setIsActive(request.getIsActive());
        // Parse String to LocalDateTime (Giả sử frontend gửi ISO string)
        if(request.getStartAt() != null) c.setStartAt(LocalDateTime.parse(request.getStartAt()));
        if(request.getEndAt() != null) c.setEndAt(LocalDateTime.parse(request.getEndAt()));

        campaignRepository.save(c);
        auditLogService.logAction("CREATE_CAMPAIGN", "ReferralCampaign", c.getId(), null, c.getName());
        return new ResponseObject<>(c, HttpStatus.CREATED, "Created");
    }

    @Override
    @Transactional
    public ResponseObject<?> updateCampaign(Long id, CampaignRequest request) {
        ReferralCampaign c = campaignRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        c.setName(request.getName());
        c.setDescription(request.getDescription());
        c.setIsActive(request.getIsActive());
        if(request.getStartAt() != null) c.setStartAt(LocalDateTime.parse(request.getStartAt()));
        if(request.getEndAt() != null) c.setEndAt(LocalDateTime.parse(request.getEndAt()));

        campaignRepository.save(c);
        return new ResponseObject<>(c, HttpStatus.OK, "Updated");
    }

    @Override
    @Transactional
    public ResponseObject<?> deleteCampaign(Long id) {
        campaignRepository.deleteById(id);
        auditLogService.logAction("DELETE_CAMPAIGN", "ReferralCampaign", id, "Exist", "Deleted");
        return new ResponseObject<>(null, HttpStatus.OK, "Deleted");
    }

    @Override
    public ResponseObject<?> getRewardRules(Long campaignId) {
        return new ResponseObject<>(ruleRepository.findByCampaignId(campaignId), HttpStatus.OK, "Success");
    }

    // 1. TẠO MỚI RULE CHO CHIẾN DỊCH
    @Override
    @Transactional
    public ResponseObject<?> createRewardRule(RewardRuleRequest request) {
        // Kiểm tra Campaign có tồn tại không
        campaignRepository.findById(request.getCampaignId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        ReferralRewardRule newRule = ReferralRewardRule.builder()
                .campaignId(request.getCampaignId())
                .beneficiaryType(request.getBeneficiaryType())
                .rewardType(request.getRewardType())
                .rewardValue(request.getRewardValue())
                .conditionJson(request.getConditionJson())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        ruleRepository.save(newRule);

        auditLogService.logAction("CREATE_RULE", "ReferralRewardRule", newRule.getId(), null, "Tạo Rule mới cho Campaign: " + request.getCampaignId());
        return new ResponseObject<>(newRule, HttpStatus.CREATED, "Tạo Rule thành công");
    }

    // 2. CẬP NHẬT RULE
    @Override
    @Transactional
    public ResponseObject<?> updateRewardRule(Long id, RewardRuleRequest request) {
        ReferralRewardRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // Cập nhật các trường
        if (request.getBeneficiaryType() != null) rule.setBeneficiaryType(request.getBeneficiaryType());
        if (request.getRewardType() != null) rule.setRewardType(request.getRewardType());
        if (request.getRewardValue() != null) rule.setRewardValue(request.getRewardValue());
        if (request.getConditionJson() != null) rule.setConditionJson(request.getConditionJson());
        if (request.getIsActive() != null) rule.setIsActive(request.getIsActive());

        ruleRepository.save(rule);

        auditLogService.logAction("UPDATE_RULE", "ReferralRewardRule", id, null, "Cập nhật Rule");
        return new ResponseObject<>(rule, HttpStatus.OK, "Cập nhật Rule thành công");
    }

    // 3. XÓA RULE (Thường là Soft Delete - Tắt cờ active)
    @Override
    @Transactional
    public ResponseObject<?>deleteRewardRule(Long id) {
        ReferralRewardRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        rule.setIsActive(false); // Soft delete
        ruleRepository.save(rule);

        auditLogService.logAction("DELETE_RULE", "ReferralRewardRule", id, "ACTIVE", "INACTIVE");
        return new ResponseObject<>(null, HttpStatus.OK, "Đã vô hiệu hóa Rule");
    }

    // --- REPORTS ---

    @Override
    public ResponseObject<?> getRevenueSummary(String from, String to, String groupBy) {
        BigDecimal revenue = referralCodeRepository.calculateTotalRevenue();
        BigDecimal commission = referralCodeRepository.calculateTotalCommission();
        Map<String, Object> res = Map.of("revenue", revenue, "commission", commission);
        return new ResponseObject<>(res, HttpStatus.OK, "Success");
    }

    @Override
    public ResponseObject<?> getTopReferrers(int limit, String period) {
        // 1. Lấy data từ DB (Đã sửa SQL an toàn)
        List<Map<String, Object>> stats = referralCodeRepository.getTopReferrersStatsNative(limit);

        // 2. Chuyển đổi dữ liệu cho Frontend
        List<Map<String, Object>> result = new ArrayList<>();
        int rank = 1;

        for (Map<String, Object> stat : stats) {
            Map<String, Object> map = new HashMap<>(stat);

            map.put("rank", rank++);

            // Trích xuất email
            String email = (String) stat.get("email");
            map.put("email", email);

            // Vì bảng users không có tên, ta lấy tạm phần đầu của email làm Tên hiển thị
            String displayName = (email != null && email.contains("@"))
                    ? email.substring(0, email.indexOf("@"))
                    : "Khách ẩn danh";
            map.put("fullName", displayName);

            result.add(map);
        }

        return new ResponseObject<>(result, HttpStatus.OK, "Success");
    }

    @Override
    public ResponseObject<?> getConversionRate(String from, String to) {
        Long clicks = referralCodeRepository.countTotalEvents();
        Long orders = referralCodeRepository.countSuccessfulReferrals();
        double rate = clicks > 0 ? (double) orders / clicks * 100 : 0;

        return new ResponseObject<>(Map.of("clicks", clicks, "orders", orders, "rate", rate), HttpStatus.OK, "Success");
    }
    @Override
    public byte[] exportReferralCsv(String campaignId, String fromDate, String toDate) {
        StringBuilder csvBuilder = new StringBuilder();

        // Thêm BOM (Byte Order Mark) để Excel đọc tiếng Việt không bị lỗi font
        csvBuilder.append("\uFEFF");

        // Header của file CSV
        csvBuilder.append("Mã Giới Thiệu,Người Sở Hữu,Loại Tài Khoản (Role),Số Lượt Dùng,Tổng Hoa Hồng (VNĐ)\n");

        // Lấy danh sách mã (Ở đây đang lấy All, bạn có thể custom thêm filter ngày tháng theo fromDate/toDate nếu cần)
        List<ReferralCode> codes = referralCodeRepository.findAll();

        for (ReferralCode code : codes) {
            // Tìm thông tin User sở hữu mã
            User owner = userRepository.findById(code.getOwnerId()).orElse(null);
            String ownerName = (owner != null && owner.getFullName() != null) ? owner.getFullName() : "Unknown";

            // Tính tổng tiền hoa hồng mã này kiếm được
            BigDecimal commission = referralCodeRepository.sumCommissionByCode(code.getId());
            if (commission == null) {
                commission = BigDecimal.ZERO;
            }

            int usageCount = code.getUsageCount() != null ? code.getUsageCount() : 0;

            // Append từng dòng data
            csvBuilder.append(String.format("%s,%s,%s,%d,%s\n",
                    code.getCode(),
                    ownerName,
                    code.getOwnerRole(),
                    usageCount,
                    commission.toPlainString()
            ));
        }

        // Convert sang mảng byte chuẩn UTF-8 để Controller trả về
        return csvBuilder.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }
}