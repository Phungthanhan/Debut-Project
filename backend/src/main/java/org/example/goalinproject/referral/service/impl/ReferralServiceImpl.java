package org.example.goalinproject.referral.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.referral.dto.response.*;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReferralServiceImpl implements ReferralService {

    private final ReferralCodeRepository referralCodeRepo;
    private final ReferralEventRepository eventRepo;
    private final PaymentTransactionRepository transactionRepo;
    private final ReferralRewardRepository rewardRepo;
    private final UserRepository userRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final ReferralCampaignRepository campaignRepo;
    private final InstructorProfileRepository instructorProfileRepo;
    private final SystemRuleRepository systemRuleRepo;

    // Config Keys
    private static final String KEY_ENABLE_STUDENT = "REFERRAL_ENABLE_STUDENT";
    private static final String KEY_ENABLE_INSTRUCTOR = "REFERRAL_ENABLE_INSTRUCTOR";
    private static final String KEY_INSTRUCTOR_POINT = "INSTRUCTOR_REWARD_POINT";

    // ========================================================================
    // 1. GET DASHBOARD (Logic Phân Quyền + Config)
    // ========================================================================
    @Override
    public ReferralDashboardResponse getDashboard(User currentUser) {
        String role = currentUser.getRoles().stream().findFirst().map(Role::getName).orElse("STUDENT");

        // A. Check Toggle (Nếu tắt thì ném lỗi)
        checkReferralToggle(role);

        // B. Lấy/Tạo Mã
        ReferralCode code = referralCodeRepo.findByOwnerId(currentUser.getId())
                .orElseGet(() -> generateAndSaveCode(currentUser, role));

        // C. Tính Thống kê (Tiền vs Điểm)
        BigDecimal totalEarned;
        if ("INSTRUCTOR".equals(role)) {
            totalEarned = rewardRepo.sumTotalReputationReward(currentUser.getId());
        } else {
            totalEarned = rewardRepo.sumTotalMonetaryReward(currentUser.getId());
        }

        BigDecimal pendingAmount = "INSTRUCTOR".equals(role) ? BigDecimal.ZERO : rewardRepo.sumPendingAmount(currentUser.getId());
        Long totalInvited = (long) code.getUsageCount();

        // D. Logic Phân Quyền View (Sale vs User thường)
        // Check quyền VIEW_SALES_LEADS (hoặc Role SALE/ADMIN)
        boolean isSalesView = currentUser.getRoles() != null && currentUser.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .anyMatch(p -> "VIEW_SALES_LEADS".equals(p.getCode()));

        // Fallback check cứng role nếu chưa config permission
        if (!isSalesView) {
            isSalesView = currentUser.getRoles().stream()
                    .anyMatch(r -> "ADMIN".equals(r.getName()) || "OFFICE_STAFF".equals(r.getName()));
        }

        List<ReferralLeadResponse> leads;
        List<ReferralLeadResponse> allMyLeads = getMyLeads(currentUser);

        if (isSalesView) {
            leads = allMyLeads; // Full list cho Sale follow-up
        } else {
            leads = allMyLeads.stream().limit(5).collect(Collectors.toList()); // Top 5 cho user thường
        }

        // Logic Monthly Usage (KPI)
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
    // 2. GET MY CODE (Method bắt buộc của Interface)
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
    // 3. VALIDATE CODE (Booking)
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

        // Check Khách Cũ
        if (currentUser != null) {
            boolean hasPaidOrder = transactionRepo.existsByUserIdAndStatus(currentUser.getId(), TransactionStatus.PAID);
            if (hasPaidOrder) {
                return ReferralValidateResponse.builder().isValid(false).message("Mã chỉ áp dụng cho khách hàng mới.").build();
            }
        }

        ReferralCampaign campaign = campaignRepo.findActiveCampaign(LocalDateTime.now()).orElse(null);
        if (campaign == null) {
            return ReferralValidateResponse.builder().isValid(false).message("Chương trình đã kết thúc.").build();
        }

        User owner = userRepo.findById(referral.getOwnerId()).orElseThrow(() -> new RuntimeException("Owner not found"));
        // Lấy config giảm giá từ Campaign hoặc Rule (Tạm hardcode 50k)
        BigDecimal discount = new BigDecimal("50000");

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
    // 4. PROCESS REWARD (Sau khi thanh toán thành công)
    // ========================================================================
    @Override
    @Transactional
    public void processReferralSuccess(Long transactionId) {
        PaymentTransaction txn = transactionRepo.findById(transactionId).orElse(null);
        if (txn == null || txn.getStatus() != TransactionStatus.PAID) return;
        if (txn.getReferralCodeId() == null) return;

        ReferralCode referral = referralCodeRepo.findById(txn.getReferralCodeId()).orElse(null);
        if (referral == null) return;

        // 1. Tạo Event
        ReferralEvent event = ReferralEvent.builder()
                .referralCodeId(referral.getId())
                .referrerId(referral.getOwnerId())
                .refereeId(txn.getUserId())
                .paymentTransactionId(txn.getId())
                .eventType("PURCHASE")
                .createdAt(LocalDateTime.now())
                .build();
        eventRepo.save(event);

        // 2. Update Usage
        referral.setUsageCount(referral.getUsageCount() == null ? 1 : referral.getUsageCount() + 1);
        referralCodeRepo.save(referral);

        // 3. Phân loại thưởng (Instructor vs Others)
        if ("INSTRUCTOR".equals(referral.getOwnerRole())) {
            processInstructorReward(referral.getOwnerId(), event);
        } else {
            createReward(event); // Logic thưởng tiền/voucher cũ
        }
    }

    // ========================================================================
    // 5. GET MY LEADS (Danh sách người đã mời)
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

    // --- HELPER METHODS ---

    private void checkReferralToggle(String role) {
        String key = "INSTRUCTOR".equals(role) ? KEY_ENABLE_INSTRUCTOR : KEY_ENABLE_STUDENT;
        SystemRule rule = systemRuleRepo.findByRuleKey(key).orElse(null);
        // Nếu config = "false" -> Chặn. Mặc định là true hoặc false tùy business (ở đây mặc định false cho an toàn)
        boolean isEnabled = rule != null && "true".equalsIgnoreCase(rule.getRuleValue());

        if (!isEnabled) {
            throw new AppException(ErrorCode.REFERRAL_PROGRAM_DISABLED);
        }
    }

    private BigDecimal getSystemConfigDecimal(String key, BigDecimal defaultVal) {
        return systemRuleRepo.findByRuleKey(key)
                .map(r -> new BigDecimal(r.getRuleValue()))
                .orElse(defaultVal);
    }

    private ReferralCode generateAndSaveCode(User user, String role) {
        String baseName = user.getFullName() != null
                ? user.getFullName().replaceAll("\\s+", "").toUpperCase()
                : role;
        if (baseName.length() > 4) baseName = baseName.substring(0, 4);

        String candidateCode;
        do {
            int randomNum = 1000 + new Random().nextInt(9000);
            candidateCode = baseName + randomNum;
        } while (referralCodeRepo.existsByCode(candidateCode));

        ReferralCode newCode = ReferralCode.builder()
                .code(candidateCode)
                .ownerId(user.getId())
                .ownerRole(role) // 🔥 Lưu Role để sau này biết đường trả thưởng
                .isActive(true)
                .usageCount(0)
                .build();
        return referralCodeRepo.save(newCode);
    }

    private void processInstructorReward(Long instructorId, ReferralEvent event) {
        BigDecimal points = getSystemConfigDecimal(KEY_INSTRUCTOR_POINT, new BigDecimal("0.5"));

        InstructorProfile profile = instructorProfileRepo.findByUserId(instructorId)
                .orElseThrow(() -> new RuntimeException("Instructor Profile not found"));

        profile.setInternalRatingScore(profile.getInternalRatingScore().add(points));
        instructorProfileRepo.save(profile);

        ReferralReward reward = ReferralReward.builder()
                .referralEventId(event.getId())
                .rewardType("REPUTATION_SCORE")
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
        ReferralReward reward = ReferralReward.builder()
                .referralEventId(event.getId())
                .rewardType("CASH") // Mặc định là tiền/voucher cho user thường
                .beneficiaryId(event.getReferrerId())
                .beneficiaryRole("STUDENT") // Hoặc STAFF
                .rewardValue(new BigDecimal("50000"))
                .isSettled(false) // Pending chờ scheduler
                .grantedAt(LocalDateTime.now())
                .build();
        rewardRepo.save(reward);
    }

    // ========================================================================
    // 6. XEM CHI TIẾT LEAD (API-263)
    // ========================================================================
    @Override
    public ReferralLeadResponse getLeadDetail(Long leadId, User currentUser) {
        // 1. Tìm sự kiện giới thiệu
        ReferralEvent event = eventRepo.findById(leadId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // 2. Bảo mật: Chỉ người giới thiệu (hoặc Admin/Sale có quyền) mới được xem
        // Nếu currentUser không phải là người giới thiệu -> Chặn
        if (!event.getReferrerId().equals(currentUser.getId())) {
            // Check thêm: Nếu là ADMIN/SALE thì cho qua (Optional)
            boolean isAdminOrSale = currentUser.getRoles().stream()
                    .anyMatch(r -> "ADMIN".equals(r.getName()) || "OFFICE_STAFF".equals(r.getName()));

            if (!isAdminOrSale) {
                throw new AppException(ErrorCode.UNAUTHORIZED);
            }
        }

        // 3. Lấy thông tin chi tiết
        PaymentTransaction txn = transactionRepo.findById(event.getPaymentTransactionId()).orElse(null);
        User referee = userRepo.findById(event.getRefereeId()).orElse(new User());

        // (Optional) Lấy thêm Email/Phone từ StudentProfile nếu cần hiển thị cho Sale
        // StudentProfiles profile = studentProfileRepo.findByUserId(event.getRefereeId()).orElse(null);

        // 4. Xác định trạng thái
        String status = "PENDING";
        BigDecimal amount = BigDecimal.ZERO;
        String classTitle = "Unknown Class";

        if (txn != null) {
            amount = txn.getAmount();
            classTitle = "Class #" + txn.getClassId(); // Thực tế nên query ClassRepository lấy tên lớp

            if (txn.getStatus() == TransactionStatus.PAID) status = "PAID";
            else if (txn.getStatus() == TransactionStatus.FAILED) status = "CANCELLED";
            else if (txn.getStatus() == TransactionStatus.REFUNDED) status = "REFUNDED";
        }

        return ReferralLeadResponse.builder()
                .studentId(event.getRefereeId())
                .studentName(referee.getFullName()) // Hoặc profile.getFullName()
                .classTitle(classTitle)
                .leadStatus(status)
                .amount(amount)
                .createdAt(event.getCreatedAt())
                // .email(referee.getEmail()) // Nếu DTO có field này
                // .phone(profile != null ? profile.getPhone() : "") // Nếu DTO có field này
                .build();
    }

    // ========================================================================
    // 7. LẤY NỘI DUNG QUYỀN LỢI (API-116)
    // ========================================================================
    @Override
    public String getReferralBenefits() {
        // Key này phải trùng với Key bạn lưu trong bảng system_rules
        String CONFIG_KEY = "REFERRAL_BENEFIT_TEXT";

        String defaultText = "Mời bạn bè nhận ngay 50.000đ tiền mặt hoặc Voucher giảm giá khóa học. " +
                "Người được giới thiệu cũng nhận ngay ưu đãi 50.000đ khi đăng ký thành công.";

        return systemRuleRepo.findByRuleKey(CONFIG_KEY)
                .map(SystemRule::getRuleValue)
                .orElse(defaultText);
    }
    // ... imports

    // Thêm hàm này vào Interface và Class Impl
    @Override
    public List<ReferralManagementResponse> getAllReferralCodes() {
        // Lấy tất cả mã
        List<ReferralCode> codes = referralCodeRepo.findAll();

        return codes.stream().map(code -> {
            // Join với bảng User để lấy tên và trạng thái
            User owner = userRepo.findById(code.getOwnerId()).orElse(null);

            String ownerName = "Unknown";
            String ownerStatus = "DELETED";

            if (owner != null) {
                // Ưu tiên lấy tên thật từ Profile nếu có (tuỳ logic project bạn)
                ownerName = owner.getFullName() != null ? owner.getFullName() : owner.getEmail();
                ownerStatus = owner.getStatus().toString(); // ACTIVE, SUSPENDED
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

    // Thêm hàm Toggle (Bật/Tắt mã)
    @Override
    public void toggleReferralCode(Long id) {
        ReferralCode code = referralCodeRepo.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));
        code.setIsActive(!code.getIsActive());
        referralCodeRepo.save(code);
    }
}