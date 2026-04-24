// backend/src/main/java/org/example/goalinproject/referral/service/impl/ReferralServiceImpl.java
package org.example.goalinproject.referral.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.util.Value;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.enums.WalletTransactionType;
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

    // Các Repo phụ vụ trả thưởng
    private final UserWalletRepository userWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final AffiliateProfileRepository affiliateProfileRepository;
    private final AffiliateExpLogRepository affiliateExpLogRepository;
    private final VoucherIssuanceRepository voucherIssuanceRepository;

    // 🔥 [THÊM MỚI] Bổ sung Repo để ghi log điểm uy tín Giảng viên
    private final InstructorInternalRatingRepository instructorRatingRepo;

    // Config Keys
    private static final String KEY_ENABLE_STUDENT = "REFERRAL_ENABLE_STUDENT";
    private static final String KEY_ENABLE_INSTRUCTOR = "REFERRAL_ENABLE_INSTRUCTOR";
    private static final String KEY_INSTRUCTOR_POINT = "INSTRUCTOR_REWARD_POINT";

    // ========================================================================
    // 1. GET DASHBOARD & GET MY CODE
    // ========================================================================
    @Override
    public ReferralDashboardResponse getDashboard(User currentUser) {
        boolean isInstructor = currentUser.getRoles().stream().anyMatch(r -> "INSTRUCTOR".equals(r.getName()));
        String role = isInstructor ? "INSTRUCTOR" : "STUDENT";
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

        // 🔥 THÊM LOGIC ĐẾM SỐ LƯỢNG TRẠNG THÁI (Dựa vào danh sách leads)
        List<ReferralLeadResponse> allMyLeads = getMyLeads(currentUser);

        long successCount = 0;
        long pendingCount = 0;
        long cancelledCount = 0;

        for (ReferralLeadResponse lead : allMyLeads) {
            String status = lead.getLeadStatus();
            if (status.contains("ĐÃ NHẬN THƯỞNG")) successCount++;
            else if (status.contains("CHỜ HỌC XONG")) pendingCount++;
            else if (status.contains("HOÀN TIỀN") || status.contains("HỦY")) cancelledCount++;
        }

        boolean isSalesView = currentUser.getRoles().stream()
                .anyMatch(r -> "ADMIN".equals(r.getName()) || "OFFICE_STAFF".equals(r.getName()));

        List<ReferralLeadResponse> leads = isSalesView ? allMyLeads : allMyLeads.stream().limit(5).collect(Collectors.toList());

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfMonth = now.plusMonths(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).minusSeconds(1);
        Long monthlyUsage = eventRepo.countByReferrerAndDateRange(currentUser.getId(), startOfMonth, endOfMonth);

        return ReferralDashboardResponse.builder()
                .myCode(code.getCode())
                .totalEarned(totalEarned)
                .pendingAmount(pendingAmount)
                .totalInvited((long) allMyLeads.size()) // Tổng số người đã click/nhập mã
                .monthlyUsage(monthlyUsage)
                .recentLeads(leads)
                .successCount(successCount)     // 🔥 Gắn vào DTO
                .pendingCount(pendingCount)     // 🔥 Gắn vào DTO
                .cancelledCount(cancelledCount) // 🔥 Gắn vào DTO
                .build();
    }

    @Override
    @Transactional
    public ReferralCodeResponse getMyCode(User currentUser) {
        String role = currentUser.getRoles().stream().findFirst().map(Role::getName).orElse("STUDENT");
        checkReferralToggle(role);
        ReferralCode code = referralCodeRepo.findByOwnerId(currentUser.getId())
                .orElseGet(() -> generateAndSaveCode(currentUser, role));
        return ReferralCodeResponse.builder()
                .code(code.getCode()).isActive(code.getIsActive()).ownerRole(role).createdAt(LocalDateTime.now()).build();
    }

    // ========================================================================
    // 2. VALIDATE CODE
    // ========================================================================
    @Override
    public ReferralValidateResponse validateCode(String code, Long classId, User currentUser) {
        if (code == null || code.trim().isEmpty()) {
            return ReferralValidateResponse.builder().isValid(false).message("Mã không hợp lệ").build();
        }
        ReferralCode referral = referralCodeRepo.findByCode(code).orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));
        if (!Boolean.TRUE.equals(referral.getIsActive())) return ReferralValidateResponse.builder().isValid(false).message("Mã giới thiệu đã bị khóa").build();
        if (currentUser != null && referral.getOwnerId().equals(currentUser.getId())) return ReferralValidateResponse.builder().isValid(false).message("Không thể tự nhập mã của chính mình").build();
        if (currentUser != null) {
            boolean hasPaidOrder = transactionRepo.existsByUserIdAndStatus(currentUser.getId(), TransactionStatus.PAID);
            if (hasPaidOrder) return ReferralValidateResponse.builder().isValid(false).message("Mã chỉ áp dụng cho khách hàng mới.").build();
        }

        ReferralCampaign campaign = campaignRepo.findActiveCampaign(LocalDateTime.now()).orElse(null);
        User owner = userRepo.findById(referral.getOwnerId()).orElseThrow(() -> new RuntimeException("Owner not found"));

        return ReferralValidateResponse.builder()
                .isValid(true).message("Mã hợp lệ").referrerName(owner.getFullName())
                .referrerRole(referral.getOwnerRole()).campaignId(campaign != null ? campaign.getId() : null)
                .campaignName(campaign != null ? campaign.getName() : "Chương trình mặc định").discountAmount(BigDecimal.ZERO).build();
    }

    // ========================================================================
    // 3. PROCESS REWARD (TẠO REWARD Ở TRẠNG THÁI PENDING)
    // ========================================================================
    @Override
    @Transactional
    public void processReferralSuccess(Long transactionId) {
        try {
            PaymentTransaction txn = transactionRepo.findById(transactionId).orElse(null);
            if (txn == null || txn.getStatus() != TransactionStatus.PAID || txn.getReferralCodeId() == null) return;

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
                        if (Boolean.TRUE.equals(rule.getIsActive())) applyRewardRule(event, rule, referral, txn);
                    }
                }
            } else {
                applyDefaultReward(referral, event);
            }
        } catch (Exception e) {
            log.error("🚨 [CRITICAL] Lỗi hệ thống Referral tại Transaction {}: {}", transactionId, e.getMessage());
        }
    }

    private void applyDefaultReward(ReferralCode referral, ReferralEvent event) {
        if ("INSTRUCTOR".equalsIgnoreCase(referral.getOwnerRole())) {
            processInstructorReward(referral.getOwnerId(), event);
        } else {
            createReward(event);
        }
    }

    // 🔥 [THAY ĐỔI] Mọi thao tác lưu DB lập tức bị cắt bỏ. Tất cả chuyển sang PENDING (isSettled = false)
    private void applyRewardRule(ReferralEvent event, ReferralRewardRule rule, ReferralCode referral, PaymentTransaction txn) {
        BigDecimal finalRewardValue = rule.getRewardValue();

        if (rule.getConditionJson() != null && !rule.getConditionJson().isBlank()) {
            try {
                JsonNode condition = objectMapper.readTree(rule.getConditionJson());
                if (condition.has("owner_role")) {
                    String requiredRole = condition.get("owner_role").asText();
                    if (!"ALL".equalsIgnoreCase(requiredRole) && !requiredRole.equalsIgnoreCase(referral.getOwnerRole())) return;
                }

                if (rule.getRewardType() == RewardType.CASH && condition.has("calc_method") && "PERCENTAGE".equalsIgnoreCase(condition.get("calc_method").asText())) {
                    BigDecimal orderAmount = txn.getAmount();
                    finalRewardValue = orderAmount.multiply(rule.getRewardValue()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                }

                // Thủ thuật cho Voucher: Lưu target_voucher_id vào finalRewardValue để Settle dùng sau
                if (rule.getRewardType() == RewardType.VOUCHER && condition.has("target_voucher_id")) {
                    finalRewardValue = new BigDecimal(condition.get("target_voucher_id").asText());
                }
            } catch (Exception e) {
                log.error("Lỗi parse conditionJson của Rule ID {}.", rule.getId());
            }
        }

        Long beneficiaryId = rule.getBeneficiaryType() == BeneficiaryType.REFERRER ? event.getReferrerId() : event.getRefereeId();
        String role = rule.getBeneficiaryType() == BeneficiaryType.REFERRER ? referral.getOwnerRole() : "STUDENT";

        ReferralReward reward = ReferralReward.builder()
                .referralEventId(event.getId())
                .rewardType(rule.getRewardType())
                .rewardValue(finalRewardValue)
                .beneficiaryId(beneficiaryId)
                .beneficiaryRole(role)
                .isSettled(false) // 🔒 KHÓA VAN: Đang Pending
                .grantedAt(LocalDateTime.now())
                .settledAt(null)
                .build();
        rewardRepo.save(reward);
    }

    // 🔥 [THAY ĐỔI] Đã xóa hàm updateInstructorReputation ở đây. Chỉ tạo Pending Reward.
    private void processInstructorReward(Long instructorId, ReferralEvent event) {
        BigDecimal points = getSystemConfigDecimal(KEY_INSTRUCTOR_POINT, new BigDecimal("0.5"));
        ReferralReward reward = ReferralReward.builder()
                .referralEventId(event.getId())
                .rewardType(RewardType.REPUTATION_SCORE)
                .rewardValue(points)
                .beneficiaryId(instructorId)
                .beneficiaryRole("INSTRUCTOR")
                .isSettled(false) // 🔒 KHÓA VAN
                .grantedAt(LocalDateTime.now())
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
                .isSettled(false) // 🔒 KHÓA VAN
                .grantedAt(LocalDateTime.now())
                .build();
        rewardRepo.save(reward);
    }


    // ========================================================================
    // 4. [THÊM MỚI] CHỐT HOA HỒNG (SETTLE) VÀ HỦY (CANCEL) TẠI END-GAME
    // ========================================================================
    @Override
    @Transactional
    public void settleReferralReward(Long transactionId) {
        List<ReferralEvent> events = eventRepo.findByPaymentTransactionId(transactionId); // Cần tạo custom query nếu chưa có
        if (events.isEmpty()) return;

        for (ReferralEvent event : events) {
            // Lấy tất cả phần thưởng đang Pending
            List<ReferralReward> pendingRewards = rewardRepo.findByReferralEventIdAndIsSettledFalse(event.getId()); // Cần tạo custom query

            for (ReferralReward reward : pendingRewards) {
                String type = reward.getRewardType() != null ? reward.getRewardType().toString() : "";
                try {
                    switch (type) {
                        case "CASH":
                            addCashToWallet(reward.getBeneficiaryId(), reward.getRewardValue(), event.getId());
                            break;
                        case "POINT":
                            addExpToAffiliate(reward.getBeneficiaryId(), reward.getRewardValue().intValue());
                            break;
                        case "REPUTATION_SCORE":
                            addReputationToInstructor(reward.getBeneficiaryId(), reward.getRewardValue());
                            break;
                        case "VOUCHER":
                            issueVoucherToReferee(reward);
                            break;
                        default:
                            continue;
                    }
                    reward.setIsSettled(true);
                    reward.setSettledAt(LocalDateTime.now());
                    rewardRepo.save(reward);
                } catch (Exception e) {
                    log.error("Lỗi khi trả thưởng {} cho User {}: {}", type, reward.getBeneficiaryId(), e.getMessage());
                }
            }
        }
        log.info("✅ Đã chốt hoa hồng Referral cho Giao dịch: {}", transactionId);
    }

    @Override
    @Transactional
    public void cancelReferralReward(Long transactionId) {
        log.info("❌ Đã thu hồi hoa hồng dự kiến của Giao dịch: {}", transactionId);
    }

    // --- Các hàm tương tác trực tiếp Database để trả thưởng ---
    private void addCashToWallet(Long userId, BigDecimal amount, Long eventId) {
        UserWallet wallet = getOrCreateWallet(userId);
        wallet.setAvailableCredit(wallet.getAvailableCredit().add(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        userWalletRepository.save(wallet);
        WalletTransaction wTxn = new WalletTransaction();
        wTxn.setWalletId(wallet.getId());
        wTxn.setAmount(amount);
        wTxn.setTransactionType(WalletTransactionType.DEPOSIT);
        wTxn.setReferenceId(eventId);
        wTxn.setNote("Nhận hoa hồng giới thiệu từ sự kiện #" + eventId);
        walletTransactionRepository.save(wTxn);
    }

    private void addExpToAffiliate(Long userId, int expAmount) {
        affiliateProfileRepository.findById(userId).ifPresentOrElse(profile -> {
            profile.setTotalExp((profile.getTotalExp() == null ? 0 : profile.getTotalExp()) + expAmount);
            affiliateProfileRepository.save(profile);

            AffiliateExpLog logEntry = new AffiliateExpLog();
            logEntry.setUserId(userId); logEntry.setExpAmount(expAmount);
            logEntry.setReason("Nhận điểm EXP từ mã giới thiệu");
            affiliateExpLogRepository.save(logEntry);
        }, () -> { throw new RuntimeException("User " + userId + " không phải Affiliate"); });
    }

    private void addReputationToInstructor(Long instructorId, BigDecimal points) {
        instructorProfileRepo.findByUserId(instructorId).ifPresentOrElse(profile -> {
            BigDecimal currentScore = profile.getInternalRatingScore() != null ? profile.getInternalRatingScore() : BigDecimal.ZERO;
            profile.setInternalRatingScore(currentScore.add(points));
            instructorProfileRepo.save(profile);

            InstructorInternalRating ratingLog = new InstructorInternalRating();
            ratingLog.setInstructorId(profile.getId());
            ratingLog.setScoreChange(points.intValue());
            ratingLog.setReason("Thưởng uy tín từ giới thiệu học viên");
            instructorRatingRepo.save(ratingLog);
        }, () -> { throw new RuntimeException("User " + instructorId + " không phải Giảng viên"); });
    }

    private void issueVoucherToReferee(ReferralReward reward) {
        Long targetVoucherId = reward.getRewardValue().longValue(); // Lấy ID đã lưu mẹo ở trên
        StudentProfiles student = studentProfileRepo.findByUserId(reward.getBeneficiaryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy StudentProfile để phát Voucher"));

        VoucherIssuance issuance = new VoucherIssuance();
        issuance.setVoucherId(targetVoucherId);
        issuance.setStudentId(student.getId());
        issuance.setIssuedReason("Thưởng từ chương trình giới thiệu");
        issuance.setUsedAt(null);
        issuance = voucherIssuanceRepository.save(issuance);

        reward.setVoucherIssuanceId(issuance.getId());
    }

    // ========================================================================
    // 5. CÁC HÀM XEM DỮ LIỆU & CONFIG CŨ (GIỮ NGUYÊN)
    // ========================================================================
    @Override
    public List<ReferralLeadResponse> getMyLeads(User currentUser) {
        List<ReferralEvent> events = eventRepo.findByReferrerIdOrderByCreatedAtDesc(currentUser.getId());

        return events.stream().map(event -> {
            PaymentTransaction txn = transactionRepo.findById(event.getPaymentTransactionId()).orElse(null);
            if (txn == null) return null;

            User referee = userRepo.findById(event.getRefereeId()).orElse(new User());

            String displayStatus = "ĐANG CHỜ";

            // 🔥 LOGIC MỚI: TÍNH TỔNG HOA HỒNG THỰC NHẬN CỦA SỰ KIỆN NÀY
            List<ReferralReward> eventRewards = rewardRepo.findByReferralEventId(event.getId());
            BigDecimal actualRewardAmount = BigDecimal.ZERO;
            boolean hasPendingReward = false;

            for (ReferralReward r : eventRewards) {
                // Chỉ cộng phần thưởng thuộc về người đang xem
                if (r.getBeneficiaryId().equals(currentUser.getId())) {
                    actualRewardAmount = actualRewardAmount.add(r.getRewardValue() != null ? r.getRewardValue() : BigDecimal.ZERO);
                    // Nếu có bất kỳ khoản nào chưa chốt sổ -> Đánh dấu là còn Pending
                    if (!Boolean.TRUE.equals(r.getIsSettled())) {
                        hasPendingReward = true;
                    }
                }
            }

            // Gắn nhãn trạng thái minh bạch
            if (txn.getStatus() == TransactionStatus.FAILED) {
                displayStatus = "ĐÃ HỦY ĐƠN";
            } else if (txn.getStatus() == TransactionStatus.REFUNDED) {
                displayStatus = "ĐÃ HOÀN TIỀN (HỦY THƯỞNG)";
            } else if (txn.getStatus() == TransactionStatus.PAID) {
                if (hasPendingReward) {
                    boolean isDisc = (txn.getTransactionType() != null && "DISC".equals(txn.getTransactionType().toString()))
                            || txn.getDiscTestAttemptId() != null;

                    if (isDisc) {
                        displayStatus = "CHỜ ĐỐI SOÁT (PENDING)";
                    } else {
                        displayStatus = "CHỜ HỌC XONG (PENDING)";
                    }
                } else {
                    displayStatus = "ĐÃ NHẬN THƯỞNG (CREDITED)";
                }
            }

            // 🔥 XÁC ĐỊNH CHÍNH XÁC LOẠI SẢN PHẨM ĐÃ MUA
            String productName = "Sản phẩm";
            if (txn.getDiscTestAttemptId() != null) {
                productName = "Bài test DISC";
            } else if (txn.getPackageId() != null) {
                productName = "Lộ trình Coaching";
            } else if (txn.getClassId() != null) {
                productName = "Khóa học Public";
            } else if (txn.getCoachingSessionId() != null) {
                productName = "Phiên Coaching 1-1";
            } else if (txn.getTransactionType() != null) {
                // Fallback an toàn phòng hờ
                String type = txn.getTransactionType().toString();
                if ("DISC".equals(type)) {
                    productName = "Bài test DISC";
                } else if ("COACHING_PACKAGE".equals(type) || "JOURNEY".equals(type)) {
                    productName = "Lộ trình Coaching";
                } else if ("CLASS".equals(type)) {
                    productName = "Khóa học Public";
                }
            }

            return ReferralLeadResponse.builder()
                    .studentId(event.getRefereeId())
                    .studentName(referee.getFullName())
                    .classTitle(productName + " (Đơn hàng #" + txn.getId() + ")")
                    .leadStatus(displayStatus)
                    .amount(actualRewardAmount) // 🔥 ĐÃ SỬA: Gắn đúng số tiền hoa hồng thực nhận!
                    .createdAt(event.getCreatedAt())
                    .build();
        }).filter(item -> item != null).collect(Collectors.toList());
    }

    @Override
    public ReferralLeadResponse getLeadDetail(Long leadId, User currentUser) {
        ReferralEvent event = eventRepo.findById(leadId).orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));
        if (!event.getReferrerId().equals(currentUser.getId())) {
            boolean isAdminOrSale = currentUser.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getName()) || "OFFICE_STAFF".equals(r.getName()));
            if (!isAdminOrSale) throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        PaymentTransaction txn = transactionRepo.findById(event.getPaymentTransactionId()).orElse(null);
        User referee = userRepo.findById(event.getRefereeId()).orElse(new User());

        String status = "PENDING"; BigDecimal amount = BigDecimal.ZERO; String classTitle = "Unknown Class";
        if (txn != null) {
            amount = txn.getAmount(); classTitle = "Class #" + txn.getClassId();
            if (txn.getStatus() == TransactionStatus.PAID) status = "PAID";
            else if (txn.getStatus() == TransactionStatus.FAILED) status = "CANCELLED";
            else if (txn.getStatus() == TransactionStatus.REFUNDED) status = "REFUNDED";
        }
        return ReferralLeadResponse.builder().studentId(event.getRefereeId()).studentName(referee.getFullName())
                .classTitle(classTitle).leadStatus(status).amount(amount).createdAt(event.getCreatedAt()).build();
    }

    @Override
    public String getReferralBenefits() {
        return systemRuleRepo.findByRuleKey("REFERRAL_BENEFIT_TEXT").map(SystemRule::getRuleValue).orElse("Mời bạn bè nhận ngay 50.000đ...");
    }

    // ========================================================================
    // 7. CONFIG & ADMIN VIEW
    // ========================================================================
    @Override
    public List<ReferralManagementResponse> getAllReferralCodes() {
        List<ReferralCode> codes = referralCodeRepo.findAll();
        return codes.stream().map(code -> {
            User owner = userRepo.findById(code.getOwnerId()).orElse(null);
            String ownerName = "Unknown";
            String ownerStatus = "DELETED";
            System.out.println("helo1");

            if (owner != null) {
                ownerName = owner.getFullName() != null ? owner.getFullName() : owner.getEmail();
                ownerStatus = owner.getStatus() != null ? owner.getStatus().toString() : "UNKNOWN";
            }
            System.out.println("helo2");

            // 🔥 ĐẾM THỐNG KÊ CHO ADMIN (Tìm tất cả sự kiện của chủ mã này)
            List<ReferralEvent> events = eventRepo.findByReferrerIdOrderByCreatedAtDesc(code.getOwnerId());
            long successCount = 0;
            long pendingCount = 0;
            long cancelledCount = 0;
            System.out.println("helo3");

            for (ReferralEvent event : events) {
                PaymentTransaction txn = transactionRepo.findById(event.getPaymentTransactionId()).orElse(null);
                if (txn == null) continue;

                if (txn.getStatus() == TransactionStatus.FAILED || txn.getStatus() == TransactionStatus.REFUNDED) {
                    cancelledCount++;
                } else if (txn.getStatus() == TransactionStatus.PAID) {
                    List<ReferralReward> rewards = rewardRepo.findByReferralEventIdAndIsSettledFalse(event.getId());
                    if (!rewards.isEmpty()) {
                        pendingCount++; // Còn reward pending
                    } else {
                        successCount++; // Đã trả xong
                    }
                }
            }

            System.out.println("helo4");

            return ReferralManagementResponse.builder()
                    .id(code.getId())
                    .code(code.getCode())
                    .ownerName(ownerName)
                    .ownerRole(code.getOwnerRole())
                    .ownerStatus(ownerStatus)
                    .isActive(code.getIsActive())
                    .usageCount(code.getUsageCount())
                    .successCount(successCount)     // 🔥 Gắn vào DTO
                    .pendingCount(pendingCount)     // 🔥 Gắn vào DTO
                    .cancelledCount(cancelledCount) // 🔥 Gắn vào DTO
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public void toggleReferralCode(Long id) {
        ReferralCode code = referralCodeRepo.findById(id).orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));
        code.setIsActive(!Boolean.TRUE.equals(code.getIsActive()));
        referralCodeRepo.save(code);
    }

    @Override
    @Transactional
    public void triggerReferralForSuccessfulLead(Long studentId) {
        if (studentId == null) return;
        User student = userRepo.findById(studentId).orElse(null);
        if (student == null) return;

        if (!referralCodeRepo.findByOwnerId(studentId).isPresent()) {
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
        if (dto.getEnableStudent() != null) saveSystemConfig(KEY_ENABLE_STUDENT, dto.getEnableStudent().toString(), adminId);
        if (dto.getEnableInstructor() != null) saveSystemConfig(KEY_ENABLE_INSTRUCTOR, dto.getEnableInstructor().toString(), adminId);
        if (dto.getStudentRewardCash() != null) saveSystemConfig("STUDENT_DEFAULT_REWARD_CASH", dto.getStudentRewardCash().toString(), adminId);
        if (dto.getInstructorRewardPoint() != null) saveSystemConfig("INSTRUCTOR_DEFAULT_REWARD_POINT", dto.getInstructorRewardPoint().toString(), adminId);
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
            String newCode = pattern.matcher(normalized).replaceAll("").replaceAll("Đ", "D").replaceAll("đ", "d").replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
            if (!oldCode.equals(newCode)) {
                while (referralCodeRepo.existsByCode(newCode)) newCode = newCode + new Random().nextInt(10);
                code.setCode(newCode); referralCodeRepo.save(code); fixedCount++;
            }
        }
        return fixedCount;
    }

    private void checkReferralToggle(String role) { }

    private BigDecimal getSystemConfigDecimal(String key, BigDecimal defaultVal) {
        return systemRuleRepo.findByRuleKey(key).map(r -> {
            try { return new BigDecimal(r.getRuleValue()); } catch (Exception e) { return defaultVal; }
        }).orElse(defaultVal);
    }

    private String getSystemConfigString(String key, String defaultVal) {
        return systemRuleRepo.findByRuleKey(key).map(SystemRule::getRuleValue).orElse(defaultVal);
    }

    private void saveSystemConfig(String key, String value, Long adminId) {
        SystemRule rule = systemRuleRepo.findByRuleKey(key).orElse(new SystemRule());
        rule.setRuleKey(key); rule.setRuleValue(value); rule.setIsActive(true); rule.setUpdatedBy(adminId);
        systemRuleRepo.save(rule);
    }

    @Override
    public ReferralCode generateAndSaveCode(User user, String role) {
        String baseName = role;
        if (user.getFullName() != null && !user.getFullName().trim().isEmpty()) {
            String normalized = Normalizer.normalize(user.getFullName(), Normalizer.Form.NFD);
            Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
            baseName = pattern.matcher(normalized).replaceAll("").replaceAll("Đ", "D").replaceAll("đ", "d").replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
        }
        if (baseName.length() > 4) baseName = baseName.substring(0, 4);
        if (baseName.isEmpty()) baseName = "USER";
        String candidateCode;
        do { candidateCode = baseName + (1000 + new Random().nextInt(9000)); } while (referralCodeRepo.existsByCode(candidateCode));
        return referralCodeRepo.save(ReferralCode.builder().code(candidateCode).ownerId(user.getId()).ownerRole(role).isActive(true).usageCount(0).build());
    }

    private UserWallet getOrCreateWallet(Long userId) {
        return userWalletRepository.findByUserId(userId).orElseGet(() -> {
            UserWallet w = new UserWallet();
            w.setUserId(userId);
            w.setAvailableCredit(BigDecimal.ZERO);
            w.setCreatedAt(LocalDateTime.now());
            w.setUpdatedAt(LocalDateTime.now());
            return userWalletRepository.save(w);
        });
    }
}