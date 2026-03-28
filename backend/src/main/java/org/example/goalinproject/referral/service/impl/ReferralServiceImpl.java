package org.example.goalinproject.referral.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.commission.service.CommissionEngineService;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.referral.dto.response.*;
import org.example.goalinproject.referral.enums.BeneficiaryType;
import org.example.goalinproject.referral.enums.ReferralEventType;
import org.example.goalinproject.referral.enums.RewardType;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Slf4j
public class ReferralServiceImpl implements ReferralService {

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
    private final EmailService emailService;

    // Config Keys
    private static final String KEY_ENABLE_STUDENT = "REFERRAL_ENABLE_STUDENT";
    private static final String KEY_ENABLE_INSTRUCTOR = "REFERRAL_ENABLE_INSTRUCTOR";
    private static final String KEY_INSTRUCTOR_POINT = "INSTRUCTOR_REWARD_POINT";

    // ========================================================================
    // 1. GET DASHBOARD
    // ========================================================================
    @Override
    public ReferralDashboardResponse getDashboard(User currentUser) {
        // Lấy role đầu tiên (hoặc logic lấy role chính của bạn)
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

        // Check quyền xem Leads (Sale/Admin/Office Staff)
        boolean isSalesView = currentUser.getRoles().stream()
                .anyMatch(r -> "ADMIN".equals(r.getName()) || "OFFICE_STAFF".equals(r.getName()));

        // Nếu dùng permission:
        // boolean isSalesView = currentUser.getRoles().stream()
        //      .flatMap(r -> r.getPermissions().stream())
        //      .anyMatch(p -> "VIEW_SALES_LEADS".equals(p.getCode()));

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
        // Nếu không có campaign active thì có thể chặn hoặc cho qua tùy business (ở đây chặn)
        if (campaign == null) {
            return ReferralValidateResponse.builder().isValid(false).message("Chương trình đã kết thúc.").build();
        }

        User owner = userRepo.findById(referral.getOwnerId()).orElseThrow(() -> new RuntimeException("Owner not found"));
        BigDecimal discount = new BigDecimal("50000"); // Hardcode hoặc lấy từ campaign

        return ReferralValidateResponse.builder()
                .isValid(true)
                .message("Mã hợp lệ")
                .referrerName(owner.getFullName())
                .referrerRole(referral.getOwnerRole())
                .campaignId(campaign.getId())
                .campaignName(campaign.getName())
                .discountAmount(discount)
                .build();
    }

    // ========================================================================
    // 4. PROCESS REWARD
    // ========================================================================
    @Override
    @Transactional
    public void processReferralSuccess(Long transactionId) {
        PaymentTransaction txn = transactionRepo.findById(transactionId).orElse(null);
        if (txn == null || txn.getStatus() != TransactionStatus.PAID) return;
        if (txn.getReferralCodeId() == null) return;

        ReferralCode referral = referralCodeRepo.findById(txn.getReferralCodeId()).orElse(null);
        if (referral == null) return;

        // 1. Tạo Event gốc
        ReferralEvent event = ReferralEvent.builder()
                .referralCodeId(referral.getId())
                .referrerId(referral.getOwnerId())
                .refereeId(txn.getUserId())
                .paymentTransactionId(txn.getId())
                .eventType(ReferralEventType.PURCHASE)
                .createdAt(LocalDateTime.now())
                .build();
        event = eventRepo.save(event); // Cần gán lại để lấy ID

        // 2. Update Usage Count
        referral.setUsageCount((referral.getUsageCount() == null ? 0 : referral.getUsageCount()) + 1);
        referralCodeRepo.save(referral);

        // =========================================================
        // 3. 🔥 ĐÃ FIX: TRẢ THƯỞNG LINH HOẠT THEO RULE CỦA CAMPAIGN
        // =========================================================

        // Tìm Campaign đang Active
        ReferralCampaign activeCampaign = campaignRepo.findActiveCampaign(LocalDateTime.now()).orElse(null);

        if (activeCampaign != null) {
            // Lấy tất cả các Rule của Campaign này
            List<ReferralRewardRule> rules = rewardRuleRepo.findByCampaignId(activeCampaign.getId());

            for (ReferralRewardRule rule : rules) {
                // Chỉ duyệt các Rule đang Active
                if (Boolean.TRUE.equals(rule.getIsActive())) {
                    applyRewardRule(event, rule, referral);
                }
            }
        } else {
            // DỰ PHÒNG: Nếu không có Campaign nào chạy, nhưng code vẫn được xài
            // Có thể bỏ qua không thưởng, hoặc gọi hàm trả thưởng Instructor như code cũ
            if ("INSTRUCTOR".equals(referral.getOwnerRole())) {
                processInstructorReward(referral.getOwnerId(), event);
            }
        }
    }
    // Hàm áp dụng từng Rule một
    private void applyRewardRule(ReferralEvent event, ReferralRewardRule rule, ReferralCode referral) {
        // A. Nếu Rule bảo thưởng cho Người Giới Thiệu (Referrer)
        if (rule.getBeneficiaryType() == BeneficiaryType.REFERRER) {
            ReferralReward reward = ReferralReward.builder()
                    .referralEventId(event.getId())
                    .rewardType(rule.getRewardType()) // Động theo Rule (CASH, POINT...)
                    .rewardValue(rule.getRewardValue()) // Động theo Rule (VD: 1.000.000)
                    .beneficiaryId(event.getReferrerId())
                    .beneficiaryRole(referral.getOwnerRole())
                    // Tiền mặt thì is_settled = false để Kế toán duyệt. Còn lại thì true luôn.
                    .isSettled(rule.getRewardType() != RewardType.CASH)
                    .grantedAt(LocalDateTime.now())
                    .settledAt(rule.getRewardType() != RewardType.CASH ? LocalDateTime.now() : null)
                    .build();
            rewardRepo.save(reward);
        }

        // B. Nếu Rule bảo thưởng cho Người Mới (Referee)
        // Lưu ý: Người mới thường đã được giảm giá trực tiếp vào lúc Booking (Voucher).
        // Nếu bạn muốn lưu vết một record vào bảng ReferralReward để làm Báo cáo Kế toán thì xử lý ở đây.
        else if (rule.getBeneficiaryType() == BeneficiaryType.REFEREE) {
            ReferralReward reward = ReferralReward.builder()
                    .referralEventId(event.getId())
                    .rewardType(rule.getRewardType())
                    .rewardValue(rule.getRewardValue())
                    .beneficiaryId(event.getRefereeId())
                    .beneficiaryRole("STUDENT")
                    .isSettled(true) // Vì người mới hưởng luôn lúc mua hàng
                    .grantedAt(LocalDateTime.now())
                    .settledAt(LocalDateTime.now())
                    .build();
            rewardRepo.save(reward);
        }
    }

    // ========================================================================
    // 5. GET MY LEADS
    // ========================================================================
    @Override
    public List<ReferralLeadResponse> getMyLeads(User currentUser) {
        // 🔥 FIX: Gọi đúng tên hàm Repo và bỏ dấu ngoặc thừa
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
            if (!isAdminOrSale) {
                throw new AppException(ErrorCode.UNAUTHORIZED);
            }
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
    // 7. CONFIG & ADMIN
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
                // 🔥 FIX: Giả sử User entity có getStatus() trả về Enum hoặc String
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

    // --- PRIVATE HELPERS ---

    private void checkReferralToggle(String role) {
        String key = "INSTRUCTOR".equals(role) ? KEY_ENABLE_INSTRUCTOR : KEY_ENABLE_STUDENT;
        SystemRule rule = systemRuleRepo.findByRuleKey(key).orElse(null);
        boolean isEnabled = rule != null && "true".equalsIgnoreCase(rule.getRuleValue());
        if (!isEnabled) {
            // throw new AppException(ErrorCode.REFERRAL_PROGRAM_DISABLED);
            // Tạm thời log hoặc return null thay vì ném lỗi để tránh crash dashboard nếu tắt
        }
    }

    private BigDecimal getSystemConfigDecimal(String key, BigDecimal defaultVal) {
        return systemRuleRepo.findByRuleKey(key)
                .map(r -> new BigDecimal(r.getRuleValue()))
                .orElse(defaultVal);
    }

    @Override
    public ReferralCode generateAndSaveCode(User user, String role) {
        String baseName = user.getFullName() != null
                ? user.getFullName().replaceAll("\\s+", "").toUpperCase()
                : role;
        // Loại bỏ dấu tiếng Việt nếu cần (ở đây làm đơn giản)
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

        InstructorProfile profile = instructorProfileRepo.findByUserId(instructorId)
                .orElseThrow(() -> new RuntimeException("Instructor Profile not found"));

        profile.setInternalRatingScore(
                profile.getInternalRatingScore() == null
                        ? points
                        : profile.getInternalRatingScore().add(points)
        );
        instructorProfileRepo.save(profile);

        ReferralReward reward = ReferralReward.builder()
                .referralEventId(event.getId())
                .rewardType(RewardType.REPUTATION_SCORE) // 🔥 ĐỔI SANG ENUM
                .rewardValue(points)
                .beneficiaryId(instructorId)
                .beneficiaryRole("INSTRUCTOR") // Cái này giữ nguyên String cũng được
                .isSettled(true)
                .grantedAt(LocalDateTime.now())
                .settledAt(LocalDateTime.now())
                .build();
        rewardRepo.save(reward);
    }

    private void createReward(ReferralEvent event) {
        ReferralReward reward = ReferralReward.builder()
                .referralEventId(event.getId())
                .rewardType(RewardType.CASH) // 🔥 ĐỔI SANG ENUM
                .beneficiaryId(event.getReferrerId())
                .beneficiaryRole("STUDENT")
                .rewardValue(new BigDecimal("50000"))
                .isSettled(false)
                .grantedAt(LocalDateTime.now())
                .build();
        rewardRepo.save(reward);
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

        // 1. Tìm user dựa vào studentId (Referee)
        User student = userRepo.findById(studentId).orElse(null);
        if (student == null) {
            log.warn("triggerReferralForSuccessfulLead: Không tìm thấy User với ID: {}", studentId);
            return;
        }

        // 2. Kiểm tra xem bạn này đã có mã giới thiệu chưa (tránh tạo trùng)
        boolean hasCode = referralCodeRepo.findByOwnerId(studentId).isPresent();

        // 3. Nếu chưa có, kích hoạt tạo mã mới
        if (!hasCode) {
            ReferralCode newCode = generateAndSaveCode(student, "STUDENT");

            log.info("🎉 Đã tự động tạo mã Referral [{}] cho Student ID: {}", newCode.getCode(), studentId);

            // =================================================================
            // 4. BẮN EMAIL CHÚC MỪNG VÀ TẶNG MÃ CHO HỌC VIÊN
            // =================================================================
            try {
                // Tách tên hiển thị tạm thời từ Email (VD: nguyenvan_a@gmail.com -> nguyenvan_a)
                // (Nếu entity User của bạn có getFullName() thì bạn thay vào đây cho đẹp nhé)
                String studentName = student.getEmail().split("@")[0];

                // Gọi EmailService (Hàm này đã có @Async nên sẽ chạy ngầm, không làm chậm thao tác kéo thẻ)
                emailService.sendReferralCodeEmail(student.getEmail(), studentName, newCode.getCode());

                log.info("📧 Đã gửi email chứa mã giới thiệu thành công tới: {}", student.getEmail());
            } catch (Exception e) {
                // Bắt Exception ở đây là CỰC KỲ QUAN TRỌNG.
                // Nếu lỗi mạng gửi mail thất bại, nó chỉ in ra lỗi chứ không rollback mất cái mã vừa tạo.
                log.error("❌ Lỗi mạng khi gửi email mã Referral cho user {}: {}", student.getEmail(), e.getMessage());
            }
        } else {
            log.info("Student ID: {} đã có mã Referral từ trước. Bỏ qua việc tạo mã và gửi mail.", studentId);
        }
    }
}