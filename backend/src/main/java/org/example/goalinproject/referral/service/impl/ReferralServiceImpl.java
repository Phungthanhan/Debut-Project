// backend/src/main/java/org/example/goalinproject/referral/service/impl/ReferralServiceImpl.java
package org.example.goalinproject.referral.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.util.Value;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.commission.service.CommissionEngineService;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.referral.dto.request.ReferralConfigDto;
import org.example.goalinproject.referral.dto.response.*;
import org.example.goalinproject.referral.enums.BeneficiaryType;
import org.example.goalinproject.referral.enums.ReferralEventType;
import org.example.goalinproject.referral.enums.RewardType;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReferralServiceImpl implements ReferralService {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ReferralCodeRepository referralCodeRepo;
    private final ReferralEventRepository eventRepo;
    private final PaymentTransactionRepository transactionRepo;
    private final ReferralRewardRepository rewardRepo;
    private final ReferralRewardRuleRepository rewardRuleRepo;
    private final UserRepository userRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final ReferralCampaignRepository campaignRepo;
    private final InstructorProfileRepository instructorProfileRepo;
    private final SystemRuleRepository systemRuleRepo;
    private final CommissionEngineService commissionEngineService;
    // 🌟 1. XÓA EmailService VÀ THÊM NotificationFacadeService
    private final NotificationFacadeService notificationFacadeService;

    // 🌟 Lấy url để gắn vào nút bấm
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    // Config Keys
    private static final String KEY_ENABLE_STUDENT = "REFERRAL_ENABLE_STUDENT";
    private static final String KEY_ENABLE_INSTRUCTOR = "REFERRAL_ENABLE_INSTRUCTOR";
    private static final String KEY_INSTRUCTOR_POINT = "INSTRUCTOR_REWARD_POINT";

    // ========================================================================
    // 1. GET DASHBOARD
    // ========================================================================
    @Override
    public ReferralDashboardResponse getDashboard(User currentUser) {
        String role = currentUser.getRoles().stream().findFirst().map(Role::getName).orElse("STUDENT");

        checkReferralToggle(role);

        ReferralCode code = referralCodeRepo.findByOwnerId(currentUser.getId())
                .orElseGet(() -> generateAndSaveCode(currentUser, role));

        BigDecimal totalEarned;
        BigDecimal pendingAmount;

        if ("INSTRUCTOR".equals(role)) {
            totalEarned = rewardRepo.sumTotalReputationReward(currentUser.getId(), RewardType.REPUTATION_SCORE);
            pendingAmount = BigDecimal.ZERO;
        } else {
            totalEarned = rewardRepo.sumTotalMonetaryReward(currentUser.getId(), List.of(RewardType.CASH, RewardType.VOUCHER));
            pendingAmount = rewardRepo.sumPendingAmount(currentUser.getId());
        }
        Long totalInvited = (long) code.getUsageCount();

        boolean isSalesView = currentUser.getRoles().stream()
                .anyMatch(r -> "ADMIN".equals(r.getName()) || "OFFICE_STAFF".equals(r.getName()));

        List<ReferralLeadResponse> allMyLeads = getMyLeads(currentUser);
        List<ReferralLeadResponse> leads;

        if (isSalesView) {
            leads = allMyLeads;
        } else {
            leads = allMyLeads.stream().limit(5).collect(Collectors.toList());
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfMonth = now.plusMonths(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).minusSeconds(1);
        Long monthlyUsage = eventRepo.countByReferrerAndDateRange(currentUser.getId(), startOfMonth, endOfMonth);

        return ReferralDashboardResponse.builder()
                .myCode(code.getCode())
                .totalEarned(totalEarned)
                .pendingAmount(pendingAmount)
                .totalInvited(totalInvited)
                .monthlyUsage(monthlyUsage)
                .recentLeads(leads)
                .build();
    }

    // ========================================================================
    // 2. GET MY CODE
    // ========================================================================
    @Override
    @Transactional
    public ReferralCodeResponse getMyCode(User currentUser) {
        String role = currentUser.getRoles().stream().findFirst().map(Role::getName).orElse("STUDENT");
        checkReferralToggle(role);

        ReferralCode code = referralCodeRepo.findByOwnerId(currentUser.getId())
                .orElseGet(() -> generateAndSaveCode(currentUser, role));

        return ReferralCodeResponse.builder()
                .code(code.getCode())
                .isActive(code.getIsActive())
                .ownerRole(role)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // ========================================================================
    // 3. VALIDATE CODE
    // ========================================================================
    @Override
    public ReferralValidateResponse validateCode(String code, Long classId, User currentUser) {
        // Chốt chặn bảo vệ: Tránh check mã rỗng gây Exception
        if (code == null || code.trim().isEmpty()) {
            return ReferralValidateResponse.builder().isValid(false).message("Mã không hợp lệ").build();
        }

        ReferralCode referral = referralCodeRepo.findByCode(code)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (!Boolean.TRUE.equals(referral.getIsActive())) {
            return ReferralValidateResponse.builder().isValid(false).message("Mã giới thiệu đã bị khóa").build();
        }

        if (currentUser != null && referral.getOwnerId().equals(currentUser.getId())) {
            return ReferralValidateResponse.builder().isValid(false).message("Không thể tự nhập mã của chính mình").build();
        }

        if (currentUser != null) {
            boolean hasPaidOrder = transactionRepo.existsByUserIdAndStatus(currentUser.getId(), TransactionStatus.PAID);
            if (hasPaidOrder) {
                return ReferralValidateResponse.builder().isValid(false).message("Mã chỉ áp dụng cho khách hàng mới.").build();
            }
        }

        ReferralCampaign campaign = campaignRepo.findActiveCampaign(LocalDateTime.now()).orElse(null);
        User owner = userRepo.findById(referral.getOwnerId()).orElseThrow(() -> new RuntimeException("Owner not found"));

        return ReferralValidateResponse.builder()
                .isValid(true)
                .message("Mã hợp lệ")
                .referrerName(owner.getFullName())
                .referrerRole(referral.getOwnerRole())
                .campaignId(campaign != null ? campaign.getId() : null)
                .campaignName(campaign != null ? campaign.getName() : "Chương trình mặc định")
                .discountAmount(BigDecimal.ZERO) // Mã giới thiệu không làm giảm giá trị hóa đơn (chỉ voucher mới giảm)
                .build();
    }

    // ========================================================================
    // 4. PROCESS REWARD (XỬ LÝ TRẢ THƯỞNG: CAMPAIGN VÀ DEFAULT)
    // ========================================================================
    @Override
    @Transactional
    public void processReferralSuccess(Long transactionId) {
        // ÁO GIÁP TRY-CATCH: Bảo vệ tuyệt đối luồng thanh toán VNPay
        try {
            PaymentTransaction txn = transactionRepo.findById(transactionId).orElse(null);
            if (txn == null || txn.getStatus() != TransactionStatus.PAID) return;
            if (txn.getReferralCodeId() == null) return;

            ReferralCode referral = referralCodeRepo.findById(txn.getReferralCodeId()).orElse(null);
            if (referral == null) return;

            ReferralEvent event = ReferralEvent.builder()
                    .referralCodeId(referral.getId())
                    .referrerId(referral.getOwnerId())
                    .refereeId(txn.getUserId())
                    .paymentTransactionId(txn.getId())
                    .eventType(ReferralEventType.PURCHASE)
                    .createdAt(LocalDateTime.now())
                    .build();
            event = eventRepo.save(event);

            referral.setUsageCount((referral.getUsageCount() == null ? 0 : referral.getUsageCount()) + 1);
            referralCodeRepo.save(referral);

            ReferralCampaign activeCampaign = campaignRepo.findActiveCampaign(LocalDateTime.now()).orElse(null);

            if (activeCampaign != null) {
                List<ReferralRewardRule> rules = rewardRuleRepo.findByCampaignId(activeCampaign.getId());
                if (rules == null || rules.isEmpty()) {
                    applyDefaultReward(referral, event);
                } else {
                    for (ReferralRewardRule rule : rules) {
                        if (Boolean.TRUE.equals(rule.getIsActive())) {
                            applyRewardRule(event, rule, referral, txn);
                        }
                    }
                }
            } else {
                log.info("Không có chiến dịch Referral nào đang chạy, áp dụng cấu hình mặc định (Default System Rule).");
                applyDefaultReward(referral, event);
            }
        } catch (Exception e) {
            log.error("🚨 [CRITICAL] Lỗi hệ thống Referral khi xử lý đơn hàng {}. Đã chặn lỗi để bảo vệ luồng VNPay! Chi tiết: {}", transactionId, e.getMessage());
        }
    }

    private void applyDefaultReward(ReferralCode referral, ReferralEvent event) {
        if ("INSTRUCTOR".equalsIgnoreCase(referral.getOwnerRole())) {
            processInstructorReward(referral.getOwnerId(), event);
        } else {
            createReward(event);
        }
    }

    private void applyRewardRule(ReferralEvent event, ReferralRewardRule rule, ReferralCode referral, PaymentTransaction txn) {
        BigDecimal finalRewardValue = rule.getRewardValue();

        if (rule.getConditionJson() != null && !rule.getConditionJson().isBlank()) {
            try {
                JsonNode condition = objectMapper.readTree(rule.getConditionJson());

                if (condition.has("owner_role")) {
                    String requiredRole = condition.get("owner_role").asText();
                    if (!"ALL".equalsIgnoreCase(requiredRole) && !requiredRole.equalsIgnoreCase(referral.getOwnerRole())) {
                        return;
                    }
                }

                if (condition.has("calc_method") && "PERCENTAGE".equalsIgnoreCase(condition.get("calc_method").asText())) {
                    BigDecimal orderAmount = txn.getAmount();
                    BigDecimal percent = rule.getRewardValue();
                    finalRewardValue = orderAmount.multiply(percent).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                }
            } catch (Exception e) {
                log.error("Lỗi parse conditionJson của Rule ID {}.", rule.getId());
            }
        }

        if (rule.getBeneficiaryType() == BeneficiaryType.REFERRER) {
            ReferralReward reward = ReferralReward.builder()
                    .referralEventId(event.getId())
                    .rewardType(rule.getRewardType())
                    .rewardValue(finalRewardValue)
                    .beneficiaryId(event.getReferrerId())
                    .beneficiaryRole(referral.getOwnerRole())
                    .isSettled(rule.getRewardType() != RewardType.CASH)
                    .grantedAt(LocalDateTime.now())
                    .settledAt(rule.getRewardType() != RewardType.CASH ? LocalDateTime.now() : null)
                    .build();
            rewardRepo.save(reward);

            if (rule.getRewardType() == RewardType.REPUTATION_SCORE) {
                updateInstructorReputation(event.getReferrerId(), finalRewardValue);
            }
        } else if (rule.getBeneficiaryType() == BeneficiaryType.REFEREE) {
            ReferralReward reward = ReferralReward.builder()
                    .referralEventId(event.getId())
                    .rewardType(rule.getRewardType())
                    .rewardValue(finalRewardValue)
                    .beneficiaryId(event.getRefereeId())
                    .beneficiaryRole("STUDENT")
                    .isSettled(true)
                    .grantedAt(LocalDateTime.now())
                    .settledAt(LocalDateTime.now())
                    .build();
            rewardRepo.save(reward);
        }
    }

    private void updateInstructorReputation(Long instructorId, BigDecimal pointsToAdd) {
        // Bỏ orElseThrow để bảo vệ luồng an toàn
        instructorProfileRepo.findByUserId(instructorId).ifPresentOrElse(profile -> {
            BigDecimal currentScore = profile.getInternalRatingScore() != null ? profile.getInternalRatingScore() : BigDecimal.ZERO;
            profile.setInternalRatingScore(currentScore.add(pointsToAdd));
            instructorProfileRepo.save(profile);
        }, () -> {
            log.warn("Không tìm thấy Instructor Profile cho ID {}. Bỏ qua thao tác cộng điểm uy tín trực tiếp.", instructorId);
        });
    }

    // ========================================================================
    // 5. GET MY LEADS
    // ========================================================================
    @Override
    public List<ReferralLeadResponse> getMyLeads(User currentUser) {
        List<ReferralEvent> events = eventRepo.findByReferrerIdOrderByCreatedAtDesc(currentUser.getId());

        return events.stream().map(event -> {
            PaymentTransaction txn = transactionRepo.findById(event.getPaymentTransactionId()).orElse(null);
            if (txn == null) return null;

            User referee = userRepo.findById(event.getRefereeId()).orElse(new User());
            String status = "PENDING";

            if (txn.getStatus() == TransactionStatus.PAID) status = "PAID";
            else if (txn.getStatus() == TransactionStatus.FAILED) status = "CANCELLED";

            return ReferralLeadResponse.builder()
                    .studentId(event.getRefereeId())
                    .studentName(referee.getFullName())
                    .classTitle("Class #" + txn.getClassId())
                    .leadStatus(status)
                    .amount(txn.getAmount())
                    .createdAt(event.getCreatedAt())
                    .build();
        }).filter(item -> item != null).collect(Collectors.toList());
    }

    // ========================================================================
    // 6. XEM CHI TIẾT LEAD
    // ========================================================================
    @Override
    public ReferralLeadResponse getLeadDetail(Long leadId, User currentUser) {
        ReferralEvent event = eventRepo.findById(leadId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (!event.getReferrerId().equals(currentUser.getId())) {
            boolean isAdminOrSale = currentUser.getRoles().stream()
                    .anyMatch(r -> "ADMIN".equals(r.getName()) || "OFFICE_STAFF".equals(r.getName()));
            if (!isAdminOrSale) throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        PaymentTransaction txn = transactionRepo.findById(event.getPaymentTransactionId()).orElse(null);
        User referee = userRepo.findById(event.getRefereeId()).orElse(new User());

        String status = "PENDING";
        BigDecimal amount = BigDecimal.ZERO;
        String classTitle = "Unknown Class";

        if (txn != null) {
            amount = txn.getAmount();
            classTitle = "Class #" + txn.getClassId();
            if (txn.getStatus() == TransactionStatus.PAID) status = "PAID";
            else if (txn.getStatus() == TransactionStatus.FAILED) status = "CANCELLED";
            else if (txn.getStatus() == TransactionStatus.REFUNDED) status = "REFUNDED";
        }

        return ReferralLeadResponse.builder()
                .studentId(event.getRefereeId())
                .studentName(referee.getFullName())
                .classTitle(classTitle)
                .leadStatus(status)
                .amount(amount)
                .createdAt(event.getCreatedAt())
                .build();
    }

    // ========================================================================
    // 7. CONFIG & ADMIN VIEW
    // ========================================================================
    @Override
    public String getReferralBenefits() {
        String CONFIG_KEY = "REFERRAL_BENEFIT_TEXT";
        String defaultText = "Mời bạn bè nhận ngay 50.000đ...";
        return systemRuleRepo.findByRuleKey(CONFIG_KEY)
                .map(SystemRule::getRuleValue)
                .orElse(defaultText);
    }

    @Override
    public List<ReferralManagementResponse> getAllReferralCodes() {
        List<ReferralCode> codes = referralCodeRepo.findAll();
        return codes.stream().map(code -> {
            User owner = userRepo.findById(code.getOwnerId()).orElse(null);
            String ownerName = "Unknown";
            String ownerStatus = "DELETED";

            if (owner != null) {
                ownerName = owner.getFullName() != null ? owner.getFullName() : owner.getEmail();
                ownerStatus = owner.getStatus() != null ? owner.getStatus().toString() : "UNKNOWN";
            }

            return ReferralManagementResponse.builder()
                    .id(code.getId())
                    .code(code.getCode())
                    .ownerName(ownerName)
                    .ownerRole(code.getOwnerRole())
                    .ownerStatus(ownerStatus)
                    .isActive(code.getIsActive())
                    .usageCount(code.getUsageCount())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public void toggleReferralCode(Long id) {
        ReferralCode code = referralCodeRepo.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));
        code.setIsActive(!Boolean.TRUE.equals(code.getIsActive()));
        referralCodeRepo.save(code);
    }

    // ========================================================================
    // TỰ ĐỘNG SINH MÃ KHI HỌC VIÊN ĐẠT "SUCCESS / WON" TỪ KANBAN
    // ========================================================================
    @Override
    @Transactional
    public void triggerReferralForSuccessfulLead(Long studentId) {
        if (studentId == null) {
            log.warn("triggerReferralForSuccessfulLead: Bỏ qua vì studentId bị null");
            return;
        }

        User student = userRepo.findById(studentId).orElse(null);
        if (student == null) return;

        boolean hasCode = referralCodeRepo.findByOwnerId(studentId).isPresent();

        if (!hasCode) {
            ReferralCode newCode = generateAndSaveCode(student, "STUDENT");
            log.info("🎉 Đã tự động tạo mã Referral [{}] cho Student ID: {}", newCode.getCode(), studentId);

            try {
                // Lấy tên từ email nếu không có fullName (Fail-safe)
                String studentName = (student.getFullName() != null && !student.getFullName().isEmpty())
                        ? student.getFullName()
                        : student.getEmail().split("@")[0];

                String targetUrl = frontendUrl + "/referral";
                String promoDesc = "Nhận phần thưởng lên tới 1.000.000 VNĐ khi bạn bè nhập mã giới thiệu độc quyền này của bạn!";

                // 🌟 CHUẨN PAYLOAD: Sử dụng ReferralPayload thay cho Map
                NotificationPayloads.ReferralPayload payload = new NotificationPayloads.ReferralPayload(
                        studentName,
                        newCode.getCode(),
                        promoDesc,
                        targetUrl
                );

                notificationFacadeService.sendNotification(
                        student.getId(),
                        "🎉 Tuyệt vời! Đây là mã Giới thiệu của riêng bạn",
                        "Mã giới thiệu của bạn là " + newCode.getCode() + ". Hãy chia sẻ để nhận hoa hồng nhé!",
                        targetUrl,
                        NotificationType.REFERRAL_CODE_ISSUED,
                        NotificationChannel.WEB_AND_EMAIL,
                        payload // 🔥 ĐÃ SỬA: Truyền object payload vào đây
                );

                log.info("📧 Đã đẩy thông báo mã Referral vào Queue cho: {}", student.getEmail());
            } catch (Exception e) {
                log.error("❌ Lỗi khi đẩy thông báo mã Referral vào Queue cho user {}: {}", student.getEmail(), e.getMessage());
            }
        }
    }

    // ========================================================================
    // 8. SUPER ADMIN: CONFIG DEFAULT & FIX LEGACY DATA
    // ========================================================================
    @Override
    public ReferralConfigDto getDefaultConfig() {
        ReferralConfigDto dto = new ReferralConfigDto();
        dto.setEnableStudent(Boolean.parseBoolean(getSystemConfigString(KEY_ENABLE_STUDENT, "true")));
        dto.setEnableInstructor(Boolean.parseBoolean(getSystemConfigString(KEY_ENABLE_INSTRUCTOR, "true")));
        dto.setStudentRewardCash(getSystemConfigDecimal("STUDENT_DEFAULT_REWARD_CASH", new BigDecimal("50000")));
        dto.setInstructorRewardPoint(getSystemConfigDecimal("INSTRUCTOR_DEFAULT_REWARD_POINT", new BigDecimal("0.5")));
        return dto;
    }

    @Override
    @Transactional
    public void updateDefaultConfig(ReferralConfigDto dto, Long adminId) {
        if (dto.getEnableStudent() != null) {
            saveSystemConfig(KEY_ENABLE_STUDENT, dto.getEnableStudent().toString(), adminId);
        }
        if (dto.getEnableInstructor() != null) {
            saveSystemConfig(KEY_ENABLE_INSTRUCTOR, dto.getEnableInstructor().toString(), adminId);
        }
        if (dto.getStudentRewardCash() != null) {
            saveSystemConfig("STUDENT_DEFAULT_REWARD_CASH", dto.getStudentRewardCash().toString(), adminId);
        }
        if (dto.getInstructorRewardPoint() != null) {
            saveSystemConfig("INSTRUCTOR_DEFAULT_REWARD_POINT", dto.getInstructorRewardPoint().toString(), adminId);
        }
    }

    @Override
    @Transactional
    public int fixLegacyReferralCodes() {
        List<ReferralCode> codes = referralCodeRepo.findAll();
        int fixedCount = 0;
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

        for (ReferralCode code : codes) {
            String oldCode = code.getCode();
            if (oldCode == null) continue;

            String normalized = Normalizer.normalize(oldCode, Normalizer.Form.NFD);
            String newCode = pattern.matcher(normalized).replaceAll("")
                    .replaceAll("Đ", "D").replaceAll("đ", "d")
                    .replaceAll("[^a-zA-Z0-9]", "")
                    .toUpperCase();

            if (!oldCode.equals(newCode)) {
                while (referralCodeRepo.existsByCode(newCode)) {
                    newCode = newCode + new Random().nextInt(10);
                }
                code.setCode(newCode);
                referralCodeRepo.save(code);
                fixedCount++;
                log.info("Fix Legacy Code: [{}] -> [{}]", oldCode, newCode);
            }
        }
        return fixedCount;
    }

    // --- Private Helpers ---
    private void checkReferralToggle(String role) {
        String key = "INSTRUCTOR".equals(role) ? KEY_ENABLE_INSTRUCTOR : KEY_ENABLE_STUDENT;
        SystemRule rule = systemRuleRepo.findByRuleKey(key).orElse(null);
        boolean isEnabled = rule != null && "true".equalsIgnoreCase(rule.getRuleValue());
        if (!isEnabled) {
            // log.warn("Referral đang bị tắt cho role: {}", role);
        }
    }

    private BigDecimal getSystemConfigDecimal(String key, BigDecimal defaultVal) {
        return systemRuleRepo.findByRuleKey(key).map(r -> {
            try {
                return new BigDecimal(r.getRuleValue());
            } catch (Exception e) {
                log.warn("Cấu hình {} bị sai định dạng số (Value: {}). Tự động dùng giá trị mặc định {}.", key, r.getRuleValue(), defaultVal);
                return defaultVal;
            }
        }).orElse(defaultVal);
    }

    private String getSystemConfigString(String key, String defaultVal) {
        return systemRuleRepo.findByRuleKey(key).map(SystemRule::getRuleValue).orElse(defaultVal);
    }

    private void saveSystemConfig(String key, String value, Long adminId) {
        SystemRule rule = systemRuleRepo.findByRuleKey(key).orElse(new SystemRule());
        rule.setRuleKey(key);
        rule.setRuleValue(value);
        rule.setDescription("Cấu hình mặc định cho hệ thống Referral");
        rule.setIsActive(true);
        rule.setUpdatedBy(adminId);
        systemRuleRepo.save(rule);
    }

    @Override
    public ReferralCode generateAndSaveCode(User user, String role) {
        String baseName = role;
        if (user.getFullName() != null && !user.getFullName().trim().isEmpty()) {
            // Tách dấu tiếng việt hoàn chỉnh
            String normalized = Normalizer.normalize(user.getFullName(), Normalizer.Form.NFD);
            Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

            baseName = pattern.matcher(normalized).replaceAll("")
                    .replaceAll("Đ", "D").replaceAll("đ", "d")
                    .replaceAll("[^a-zA-Z0-9]", "")
                    .toUpperCase();
        }

        if (baseName.length() > 4) baseName = baseName.substring(0, 4);
        if (baseName.isEmpty()) baseName = "USER";

        String candidateCode;
        do {
            int randomNum = 1000 + new Random().nextInt(9000);
            candidateCode = baseName + randomNum;
        } while (referralCodeRepo.existsByCode(candidateCode));

        ReferralCode newCode = ReferralCode.builder()
                .code(candidateCode)
                .ownerId(user.getId())
                .ownerRole(role)
                .isActive(true)
                .usageCount(0)
                .build();
        return referralCodeRepo.save(newCode);
    }

    private void processInstructorReward(Long instructorId, ReferralEvent event) {
        BigDecimal points = getSystemConfigDecimal(KEY_INSTRUCTOR_POINT, new BigDecimal("0.5"));

        // Dùng check null an toàn thay vì orElseThrow
        InstructorProfile profile = instructorProfileRepo.findByUserId(instructorId).orElse(null);
        if (profile != null) {
            profile.setInternalRatingScore(
                    profile.getInternalRatingScore() == null
                            ? points
                            : profile.getInternalRatingScore().add(points)
            );
            instructorProfileRepo.save(profile);
        } else {
            log.warn("Không tìm thấy Instructor Profile cho user ID {}. Vẫn ghi nhận Reward nhưng không cộng điểm trực tiếp.", instructorId);
        }

        ReferralReward reward = ReferralReward.builder()
                .referralEventId(event.getId())
                .rewardType(RewardType.REPUTATION_SCORE)
                .rewardValue(points)
                .beneficiaryId(instructorId)
                .beneficiaryRole("INSTRUCTOR")
                .isSettled(true)
                .grantedAt(LocalDateTime.now())
                .settledAt(LocalDateTime.now())
                .build();
        rewardRepo.save(reward);
    }

    private void createReward(ReferralEvent event) {
        BigDecimal defaultCash = getSystemConfigDecimal("STUDENT_DEFAULT_REWARD_CASH", new BigDecimal("50000"));

        ReferralReward reward = ReferralReward.builder()
                .referralEventId(event.getId())
                .rewardType(RewardType.CASH)
                .beneficiaryId(event.getReferrerId())
                .beneficiaryRole("STUDENT")
                .rewardValue(defaultCash)
                .isSettled(false)
                .grantedAt(LocalDateTime.now())
                .build();
        rewardRepo.save(reward);
    }
}