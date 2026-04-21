// backend/src/main/java/org/example/goalinproject/coaching_group/service/impl/CoachingClassServiceImpl.java
package org.example.goalinproject.coaching_group.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.BookClassRequest;
import org.example.goalinproject.coaching_group.dto.request.BookingSlotDto;
import org.example.goalinproject.coaching_group.dto.request.PayFinalRequest;
import org.example.goalinproject.coaching_group.dto.response.*;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.DayOfWeekEnum;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
import org.example.goalinproject.coaching_group.enums.WalletTransactionType;
import org.example.goalinproject.coaching_group.service.CoachingClassService;
import org.example.goalinproject.coaching_group.dto.request.CancelClassRequest;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.payment.vnpay.service.VnPayService;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.dto.response.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.response.VoucherValidateResult;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoachingClassServiceImpl implements CoachingClassService {

    private final SessionBlueprintRepository sessionBlueprintRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final TagRepository tagRepository;
    private final ClassBookingRepository classBookingRepository;
    private final BookingTimeSlotRepository bookingTimeSlotRepository;
    private final UserWalletRepository userWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final ClassRepository classRepository;
    private final CoachingRefundRuleRepository coachingRefundRuleRepository;
    private final ClassScheduleRepository classScheduleRepository;

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final VnPayService vnPayService;
    private final UserRepository userRepository;

    // === CÁC REPO MỚI THEO KIẾN TRÚC ADAPTIVE LEARNING ===
    private final CoachingPathwayRepository coachingPathwayRepository;
    private final PathwaySessionRepository pathwaySessionRepository;
    private final StudentJourneyRepository studentJourneyRepository;

    // 🔥 Tiêm ObjectMapper để tạo Snapshot Hành trình
    private final ObjectMapper objectMapper;
    private final VoucherIssuanceRepository voucherIssuanceRepository;
    private final PromotionService promotionService;
    private final VoucherRepository voucherRepository;
    private final ReferralCodeRepository referralCodeRepository;
    private final ReferralService referralService;
    private final VoucherHistoryLogRepository voucherHistoryLogRepository;
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    // =================================================================
    // 1. GỢI Ý GÓI LỘ TRÌNH
    // =================================================================
    @Override
    public List<RecommendedClassResponse> getRecommendedClasses(Long userId) {
        StudentProfiles profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy profile học viên"));

        String targetType = profile.getTargetType();
        log.info("Đang tìm Gói Lộ Trình (Pathway) cho User {} với Target: {}", userId, targetType);

        List<CoachingPathway> activePathways = coachingPathwayRepository.findByIsActiveTrue();
        List<RecommendedClassResponse> recommendedClasses = new ArrayList<>();

        for (CoachingPathway pathway : activePathways) {
            if (targetType != null && targetType.equals(pathway.getTargetAgeGroup())) {
                recommendedClasses.add(RecommendedClassResponse.builder()
                        .id(pathway.getId())
                        .blueprintId(pathway.getId())
                        .name(pathway.getName())
                        .defaultPrice(pathway.getPrice())
                        .matchScore(100)
                        .matchedTags(List.of(targetType))
                        .description("Gói lộ trình " + pathway.getTotalSessions() + " buổi. Sĩ số: " + pathway.getMinStudents() + "-" + pathway.getMaxStudents() + " học viên.")
                        .build());
            }
        }
        return recommendedClasses;
    }

    // =================================================================
    // 2. MUA GÓI VÀ ĐẶT CỌC 30% (ĐÃ TÍCH HỢP KHUYẾN MÃI)
    // =================================================================
    @Override
    @Transactional
    public PaymentRedirectResponse bookAndDeposit(Long userId, Long pathwayId, BookClassRequest request, String clientIp) {
        log.info("User {} đặt cọc mua Gói lộ trình (Pathway) {}", userId, pathwayId);

        boolean isCurrentlyStudying = studentJourneyRepository.findByStudentIdAndStatus(userId, JourneyStatus.IN_PROGRESS).isPresent();
        if (isCurrentlyStudying) {
            throw new AppException(ErrorCode.ALREADY_ENROLLED); // "Bạn đang có một Lộ trình học dở dang..."
        }

        List<BookingStatus> blockingStatuses = Arrays.asList(
                BookingStatus.WAITING, BookingStatus.PROPOSED_MATCH,
                BookingStatus.MATCHED, BookingStatus.CONFIRMED
        );
        boolean isStuckInPool = classBookingRepository.findFirstByStudentIdAndStatusInOrderByUpdatedAtDesc(userId, blockingStatuses).isPresent();
        if (isStuckInPool) {
            throw new AppException(ErrorCode.ALREADY_IN_WAITLIST); // "Bạn đang chờ xếp lớp..."
        }

        CoachingPathway pathway = coachingPathwayRepository.findById(pathwayId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        PathwaySession firstSession = pathwaySessionRepository.findByPathwayIdAndSessionIndex(pathwayId, 1)
                .orElseThrow(() -> new AppException(ErrorCode.SYSTEM_ERROR));

        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        StudentProfiles student = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // 1. TÍNH TOÁN TIỀN CỌC GỐC & KHỞI TẠO BIẾN
        BigDecimal originalPrice = pathway.getPrice();
        BigDecimal originalDeposit = originalPrice.multiply(new BigDecimal("0.30"));
        BigDecimal totalDiscount = BigDecimal.ZERO;
        Long voucherIssuanceId = null;
        Long referralCodeId = null;

        // 2. LOGIC VOUCHER (Tính giảm giá trên số tiền cọc)
        if (request.getVoucherCode() != null && !request.getVoucherCode().isEmpty()) {
            VoucherValidateResult vRes = promotionService.validateVoucher(
                    request.getVoucherCode(), originalPrice, pathwayId, currentUser
            );
            totalDiscount = totalDiscount.add(vRes.getDiscountAmount());
            Voucher voucherEntity = voucherRepository.findByCode(request.getVoucherCode())
                    .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_FOUND));

            // Khóa Voucher tạm thời
            voucherEntity.setUsedCount((voucherEntity.getUsedCount() == null ? 0 : voucherEntity.getUsedCount()) + 1);
            if (voucherEntity.getUsageLimit() != null && voucherEntity.getUsedCount() >= voucherEntity.getUsageLimit()) {
                voucherEntity.setStatus(VoucherStatus.DISABLED);
            }
            voucherRepository.save(voucherEntity);

            VoucherIssuance issuance = new VoucherIssuance();
            issuance.setVoucherId(voucherEntity.getId());
            issuance.setStudentId(student.getId());
            issuance.setIssuedReason("Đặt cọc 30% Gói: " + pathway.getName());
            issuance.setUsedAt(null); // Tạm khóa
            issuance = voucherIssuanceRepository.save(issuance);
            voucherIssuanceId = issuance.getId();

            // 🔥 GHI LOG LỊCH SỬ: ĐÃ KHÓA
            VoucherHistoryLog logEntry = new VoucherHistoryLog();
            logEntry.setVoucherId(voucherEntity.getId());
            logEntry.setVoucherIssuanceId(issuance.getId());
            logEntry.setStudentId(student.getId());
            logEntry.setAction("LOCKED");
            logEntry.setNote("Tạm khóa Voucher cho giao dịch chờ cọc VNPay.");
            voucherHistoryLogRepository.save(logEntry);
        }

        // 3. LOGIC REFERRAL
        if (request.getReferralCode() != null && !request.getReferralCode().isEmpty()) {
            ReferralValidateResult rRes = promotionService.validateReferral(request.getReferralCode(), userId);
            totalDiscount = totalDiscount.add(rRes.getDiscountAmount());
            if ("REFERRAL".equals(rRes.getType())) {
                ReferralCode ref = referralCodeRepository.findByCode(request.getReferralCode()).orElse(null);
                if (ref != null) referralCodeId = ref.getId();
            }
        }
        BigDecimal finalTotalPrice = originalPrice.subtract(totalDiscount);
        if (finalTotalPrice.compareTo(BigDecimal.ZERO) < 0) finalTotalPrice = BigDecimal.ZERO;
        BigDecimal finalDepositAmount = originalDeposit;
        if (finalTotalPrice.compareTo(originalDeposit) < 0) {
            finalDepositAmount = finalTotalPrice;
        }
        // 4. LƯU BOOKING
        ClassBooking booking = new ClassBooking();
        booking.setStudentId(userId);
        booking.setBlueprintId(firstSession.getBlueprintId());
        booking.setPathwayId(pathway.getId());
        booking.setTargetSessionIndex(1);
        booking.setStatus(BookingStatus.PENDING_DEPOSIT);
        booking.setDepositAmount(finalDepositAmount);
        booking.setDiscountAmount(totalDiscount);
        booking = classBookingRepository.save(booking);

        if (request.getAvailableSlots() != null && !request.getAvailableSlots().isEmpty()) {
            for (BookingSlotDto slotDto : request.getAvailableSlots()) {
                BookingTimeSlot timeSlot = new BookingTimeSlot();
                timeSlot.setBookingId(booking.getId());
                timeSlot.setDayOfWeek(DayOfWeekEnum.valueOf(slotDto.getDayOfWeek().toUpperCase()));
                timeSlot.setTimeSlot(slotDto.getTimeSlot());
                bookingTimeSlotRepository.save(timeSlot);
            }
        }

        String txnRef = "DEP_" + booking.getId() + "_" + System.currentTimeMillis();

        // 5. TRƯỜNG HỢP: ĐƠN 0 ĐỒNG (Voucher giảm 100%)
        if (finalDepositAmount.compareTo(BigDecimal.ZERO) <= 0) {
            booking.setStatus(BookingStatus.WAITING);
            classBookingRepository.save(booking);

            markVoucherAsUsed(voucherIssuanceId, null); // 🔥 Gọi hàm cập nhật log

            PaymentTransaction txn = PaymentTransaction.builder()
                    .userId(userId).studentId(student.getId())
                    .amount(BigDecimal.ZERO).originalAmount(originalDeposit)
                    .transactionType(TransactionType.COACHING_PACKAGE).status(TransactionStatus.PAID)
                    .provider("SYSTEM_FREE").currency("VND").txnRef(txnRef)
                    .voucherIssuanceId(voucherIssuanceId).referralCodeId(referralCodeId)
                    .paymentTime(LocalDateTime.now()).build();
            txn = paymentTransactionRepository.save(txn);

            // 🔥 TẠO REFERRAL PENDING NGAY SAU KHI CỌC THÀNH CÔNG
            if (referralCodeId != null) {
                referralService.processReferralSuccess(txn.getId());
            }

            return PaymentRedirectResponse.builder()
                    .status(BookingStatus.WAITING.name())
                    .bookingId(booking.getId()).paymentUrl(null).build();
        }

        // 6. TRƯỜNG HỢP: THANH TOÁN BẰNG VÍ TÍN DỤNG
        if (Boolean.TRUE.equals(request.getUseCredit()) || "WALLET".equalsIgnoreCase(request.getPaymentMethod())) {
            UserWallet wallet = userWalletRepository.findByUserId(userId).orElse(null);

            if (wallet != null && wallet.getAvailableCredit().compareTo(finalDepositAmount) >= 0) {
                wallet.setAvailableCredit(wallet.getAvailableCredit().subtract(finalDepositAmount));
                userWalletRepository.save(wallet);

                WalletTransaction wTxn = new WalletTransaction();
                wTxn.setWalletId(wallet.getId());
                wTxn.setAmount(finalDepositAmount.negate());
                wTxn.setTransactionType(WalletTransactionType.PAYMENT);
                wTxn.setReferenceId(booking.getId());
                wTxn.setNote("Trừ ví thanh toán tiền cọc 30% Gói lộ trình " + pathwayId);
                walletTransactionRepository.save(wTxn);

                booking.setStatus(BookingStatus.WAITING);
                classBookingRepository.save(booking);

                PaymentTransaction txn = PaymentTransaction.builder()
                        .userId(userId).studentId(student.getId())
                        .amount(finalDepositAmount).originalAmount(originalDeposit)
                        .transactionType(TransactionType.COACHING_PACKAGE).status(TransactionStatus.PAID)
                        .provider("WALLET").currency("VND").txnRef(txnRef)
                        .voucherIssuanceId(voucherIssuanceId).referralCodeId(referralCodeId)
                        .paymentTime(LocalDateTime.now()).build();
                txn = paymentTransactionRepository.save(txn);

                markVoucherAsUsed(voucherIssuanceId, txn.getId());

                // 🔥 TẠO REFERRAL PENDING
                if (referralCodeId != null) {
                    referralService.processReferralSuccess(txn.getId());
                }

                return PaymentRedirectResponse.builder()
                        .status(BookingStatus.WAITING.name())
                        .bookingId(booking.getId()).paymentUrl(null).build();
            } else {
                throw new AppException(ErrorCode.INVALID_REQUEST);
            }
        }

        // 7. TRƯỜNG HỢP: THANH TOÁN VNPAY
        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId).studentId(student.getId())
                .amount(finalDepositAmount).originalAmount(originalDeposit)
                .transactionType(TransactionType.COACHING_PACKAGE).status(TransactionStatus.PENDING)
                .provider("VNPAY").currency("VND").txnRef(txnRef)
                .voucherIssuanceId(voucherIssuanceId).referralCodeId(referralCodeId).build();
        paymentTransactionRepository.save(txn);

        String paymentUrl = vnPayService.createPaymentUrl(finalDepositAmount.longValue(), txnRef, clientIp, frontendUrl + "/enrollment/coaching-group/payment-result");

        return PaymentRedirectResponse.builder()
                .status(BookingStatus.PENDING_DEPOSIT.name())
                .bookingId(booking.getId()).paymentUrl(paymentUrl).build();
    }

    private void markVoucherAsUsed(Long issuanceId, Long transactionId) {
        if (issuanceId != null) {
            voucherIssuanceRepository.findById(issuanceId).ifPresent(issuance -> {
                issuance.setUsedAt(LocalDateTime.now());
                voucherIssuanceRepository.save(issuance);

                voucherRepository.findById(issuance.getVoucherId()).ifPresent(voucher -> {
                    voucherRepository.save(voucher);
                });
                VoucherHistoryLog logEntry = new VoucherHistoryLog();
                logEntry.setVoucherId(issuance.getVoucherId());
                logEntry.setVoucherIssuanceId(issuance.getId());
                logEntry.setStudentId(issuance.getStudentId());
                logEntry.setAction("APPLIED");
                logEntry.setReferenceTxnId(transactionId);
                logEntry.setNote("Sử dụng Voucher để đặt cọc Lộ trình.");
                voucherHistoryLogRepository.save(logEntry);
            });
        }
    }

    // =================================================================
    // 3. THANH TOÁN 70% CÒN LẠI
    // =================================================================
    @Override
    @Transactional
    public PaymentRedirectResponse payFinal(Long userId, Long matchedClassId, PayFinalRequest request, String clientIp) {
        log.info("User {} paying final amount for class {}", userId, matchedClassId);

        ClassBooking booking = classBookingRepository.findByStudentIdAndMatchedClassIdAndStatus(
                        userId, matchedClassId, BookingStatus.MATCHED)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu MATCHED cho lớp này"));

        CoachingPathway pathway = coachingPathwayRepository.findById(booking.getPathwayId())
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Gói Lộ Trình gốc."));

        // 🔥 LOGIC MỚI: TÍNH CHUẨN XÁC SỐ TIỀN ĐỢT 2
        BigDecimal originalPrice = pathway.getPrice();
        BigDecimal totalDiscount = booking.getDiscountAmount() != null ? booking.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal depositPaid = booking.getDepositAmount() != null ? booking.getDepositAmount() : BigDecimal.ZERO;

        // Số tiền còn lại = Giá gốc - Giảm giá - Đã cọc
        BigDecimal finalAmount = originalPrice.subtract(totalDiscount).subtract(depositPaid);

        // Nếu Voucher quá khủng (VD giảm 100%), khách đã đóng đủ từ đợt cọc -> Tự động confirm
        if (finalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            confirmClassAndAddStudent(booking, userId, matchedClassId);
            return PaymentRedirectResponse.builder()
                    .status("CONFIRMED")
                    .bookingId(booking.getId())
                    .paymentUrl(null)
                    .build();
        }

        BigDecimal amountToPayCash = finalAmount;

        if (Boolean.TRUE.equals(request.getUseCredit())) {
            UserWallet wallet = userWalletRepository.findByUserId(userId).orElse(null);
            if (wallet != null && wallet.getAvailableCredit().compareTo(BigDecimal.ZERO) > 0) {
                if (wallet.getAvailableCredit().compareTo(finalAmount) >= 0) {
                    wallet.setAvailableCredit(wallet.getAvailableCredit().subtract(finalAmount));
                    userWalletRepository.save(wallet);

                    WalletTransaction wTxn = new WalletTransaction();
                    wTxn.setWalletId(wallet.getId());
                    wTxn.setAmount(finalAmount.negate());
                    wTxn.setTransactionType(WalletTransactionType.PAYMENT);
                    wTxn.setReferenceId(booking.getId());
                    wTxn.setNote("Trừ ví hoàn tất thanh toán lớp " + matchedClassId);
                    walletTransactionRepository.save(wTxn);

                    // GỌI HÀM CONFIRM TRỰC TIẾP
                    confirmClassAndAddStudent(booking, userId, matchedClassId);

                    return PaymentRedirectResponse.builder()
                            .status("CONFIRMED")
                            .bookingId(booking.getId())
                            .paymentUrl(null)
                            .build();
                } else {
                    amountToPayCash = finalAmount.subtract(wallet.getAvailableCredit());
                    WalletTransaction wTxn = new WalletTransaction();
                    wTxn.setWalletId(wallet.getId());
                    wTxn.setAmount(wallet.getAvailableCredit().negate());
                    wTxn.setTransactionType(WalletTransactionType.PAYMENT);
                    wTxn.setReferenceId(booking.getId());
                    wTxn.setNote("Trừ sạch ví thanh toán 1 phần lớp " + matchedClassId);
                    walletTransactionRepository.save(wTxn);

                    wallet.setAvailableCredit(BigDecimal.ZERO);
                    userWalletRepository.save(wallet);
                }
            }
        }

        String txnRef = "FIN_" + booking.getId() + "_" + System.currentTimeMillis();
        PaymentTransaction txn = new PaymentTransaction();
        txn.setUserId(userId);
        txn.setStudentId(studentProfileRepository.findByUserId(userId).get().getId());
        txn.setAmount(amountToPayCash);
        txn.setOriginalAmount(pathway.getPrice());
        txn.setTransactionType(TransactionType.COACHING_PACKAGE);
        txn.setStatus(TransactionStatus.PENDING);
        txn.setTxnRef(txnRef);
        paymentTransactionRepository.save(txn);

        String paymentUrl = vnPayService.createPaymentUrl(amountToPayCash.longValue(), txnRef, clientIp, frontendUrl + "/enrollment/coaching-group/payment-result");

        return PaymentRedirectResponse.builder()
                .status("PENDING_FINAL_PAYMENT")
                .bookingId(booking.getId())
                .paymentUrl(paymentUrl)
                .build();
    }

    private void confirmClassAndAddStudent(ClassBooking booking, Long userId, Long classId) {
        booking.setStatus(BookingStatus.CONFIRMED);
        classBookingRepository.save(booking);

        ClassParticipation participation = new ClassParticipation();
        participation.setClassId(classId);
        participation.setStudentId(studentProfileRepository.findByUserId(userId).get().getId());
        participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
        classParticipationRepository.save(participation);

        // 🔥 FIX 2: TỰ ĐỘNG SINH VÉ TÀU NẾU ĐÓNG ĐỦ 100% TIỀN BẰNG VÍ (Bỏ túi Vé Tàu)
        if (booking.getPathwayId() != null) {
            if (studentJourneyRepository.findByStudentIdAndStatus(userId, JourneyStatus.IN_PROGRESS).isEmpty()) {
                createStudentJourneySnapshot(userId, booking.getPathwayId());
            }
        }
    }

    private void createStudentJourneySnapshot(Long userId, Long pathwayId) {
        CoachingPathway pathway = coachingPathwayRepository.findById(pathwayId).orElseThrow();
        List<PathwaySession> sessions = pathwaySessionRepository.findByPathwayIdOrderBySessionIndexAsc(pathwayId);

        com.fasterxml.jackson.databind.node.ArrayNode snapshotArray = objectMapper.createArrayNode();
        for (PathwaySession session : sessions) {
            com.fasterxml.jackson.databind.node.ObjectNode sessionNode = objectMapper.createObjectNode();
            sessionNode.put("session_index", session.getSessionIndex());
            sessionNode.put("blueprint_id", session.getBlueprintId());
            snapshotArray.add(sessionNode);
        }

        StudentProfiles studentProfiles = studentProfileRepository.findByUserId(userId).get();
        StudentJourney journey = StudentJourney.builder()
                .studentId(studentProfiles.getId())
                .pathwayId(pathway.getId())
                .totalPurchasedSessions(pathway.getTotalSessions())
                .currentSessionIndex(1)
                .pathwaySnapshot(snapshotArray.toString())
                .status(JourneyStatus.IN_PROGRESS)
                .build();
        studentJourneyRepository.save(journey);
    }

    // =================================================================
    // 4. XEM TRƯỚC HỦY VÀ HOÀN TIỀN
    // =================================================================
    // =================================================================
    // 4. XEM TRƯỚC HỦY VÀ HOÀN TIỀN
    // =================================================================
    @Override
    public CancelPreviewResponse previewCancelRefund(Long userId, Long pathwayId) {
        log.info("Preview refund for User {} and Pathway ID {}", userId, pathwayId);

        List<BookingStatus> activeStatuses = Arrays.asList(
                BookingStatus.WAITING, BookingStatus.PROPOSED_MATCH,
                BookingStatus.MATCHED, BookingStatus.CONFIRMED
        );

        ClassBooking booking = classBookingRepository.findFirstByStudentIdAndPathwayIdAndStatusInOrderByUpdatedAtDesc(
                userId, pathwayId, activeStatuses
        ).orElseThrow(() -> new RuntimeException("Không tìm thấy dữ liệu đặt cọc hợp lệ hoặc bạn đã hoàn thành lộ trình (Không thể tự hủy)."));

        CoachingPathway pathway = coachingPathwayRepository.findById(booking.getPathwayId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Gói Lộ Trình tương ứng."));

        // Tính tiền gốc đã nộp
        BigDecimal totalPaid = BigDecimal.ZERO;
        if (booking.getStatus() == BookingStatus.WAITING || booking.getStatus() == BookingStatus.MATCHED || booking.getStatus() == BookingStatus.PROPOSED_MATCH) {
            totalPaid = booking.getDepositAmount() != null ? booking.getDepositAmount() : BigDecimal.ZERO;
        } else if (booking.getStatus() == BookingStatus.CONFIRMED) {
            totalPaid = pathway.getPrice();
        }

        String ruleCode = "WAITING_POOL";
        BigDecimal refundAmount = BigDecimal.ZERO;
        BigDecimal feeAmount = BigDecimal.ZERO;
        String ruleDescription = "";

        StudentJourney journey = studentJourneyRepository.findByStudentIdAndStatus(userId, JourneyStatus.IN_PROGRESS).orElse(null);

        // 🔥 CẬP NHẬT 1: HỦY KHI ĐANG HỌC DỞ (AFTER_START) -> BÁO TÍNH THỦ CÔNG
        if (booking.getStatus() == BookingStatus.CONFIRMED && journey != null && journey.getCurrentSessionIndex() > 1) {
            return CancelPreviewResponse.builder()
                    .totalPaid(totalPaid)
                    .feeAmount(BigDecimal.ZERO)
                    .refundAmount(BigDecimal.ZERO)
                    .appliedRule("Lớp đã bắt đầu học. Số tiền hoàn lại sẽ được kế toán tính toán thủ công dựa trên số buổi thực tế bạn đã học. Vui lòng xác nhận hủy để gửi yêu cầu.")
                    .build();
        }
        // TRƯỜNG HỢP CHƯA BẮT ĐẦU HỌC
        else {
            if (booking.getMatchedClassId() != null) {
                ClassSchedule firstSchedule = classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(booking.getMatchedClassId()).orElse(null);
                if (firstSchedule != null) {
                    long hoursUntilStart = java.time.temporal.ChronoUnit.HOURS.between(LocalDateTime.now(), firstSchedule.getStartTime());

                    // 🔥 CẬP NHẬT 2: ÁP DỤNG BỘ RULE MỚI CÓ MỐC 24H VÀ 48H
                    if (hoursUntilStart >= 48) {
                        ruleCode = "BEFORE_48H";
                    } else if (hoursUntilStart >= 24 && hoursUntilStart < 48) {
                        ruleCode = "BETWEEN_24H_48H";
                    } else {
                        ruleCode = "LESS_THAN_24H";
                    }
                }
            }

            String errorMessage = "Hệ thống chưa cấu hình luật hoàn tiền: " + ruleCode;
            CoachingRefundRule rule = coachingRefundRuleRepository.findByRuleCodeAndIsActiveTrue(ruleCode)
                    .orElseThrow(() -> new RuntimeException(errorMessage));
            ruleDescription = rule.getDescription();

            // Phạt theo % của TỔNG GIÁ GÓI
            feeAmount = pathway.getPrice().multiply(rule.getFeePercentage()).divide(new BigDecimal("100"), 0, java.math.RoundingMode.HALF_UP);
            refundAmount = totalPaid.subtract(feeAmount);
        }

        if (refundAmount.compareTo(BigDecimal.ZERO) < 0) refundAmount = BigDecimal.ZERO;

        return CancelPreviewResponse.builder()
                .totalPaid(totalPaid)
                .feeAmount(feeAmount)
                .refundAmount(refundAmount)
                .appliedRule(ruleDescription)
                .build();
    }

    // =================================================================
    // 5. CHỐT HỦY LỚP VÀ HOÀN TIỀN
    // =================================================================
    @Override
    @Transactional
    public CancelClassResponse cancelClassAndRefund(Long userId, Long pathwayId, CancelClassRequest request) {
        log.info("User {} confirms canceling pathway ID {}", userId, pathwayId);

        if (!Boolean.TRUE.equals(request.getConfirm())) {
            throw new RuntimeException("Bạn chưa xác nhận thao tác hủy lớp.");
        }

        CancelPreviewResponse preview = this.previewCancelRefund(userId, pathwayId);

        List<BookingStatus> activeStatuses = Arrays.asList(
                BookingStatus.WAITING, BookingStatus.PROPOSED_MATCH,
                BookingStatus.MATCHED, BookingStatus.CONFIRMED
        );

        ClassBooking booking = classBookingRepository.findFirstByStudentIdAndPathwayIdAndStatusInOrderByUpdatedAtDesc(
                userId, pathwayId, activeStatuses
        ).orElseThrow(() -> new RuntimeException("Không tìm thấy dữ liệu lớp học có thể hủy của bạn."));

        StudentJourney journey = studentJourneyRepository.findByStudentIdAndStatus(userId, JourneyStatus.IN_PROGRESS).orElse(null);
        boolean isLearning = (booking.getStatus() == BookingStatus.CONFIRMED && journey != null && journey.getCurrentSessionIndex() > 1);

        // Hủy Booking (Nếu đang học dở, bạn có thể chuyển thành trạng thái CANCELLED hoặc PENDING_REFUND tùy enum hiện tại của bạn)
        booking.setStatus(BookingStatus.CANCELLED);
        classBookingRepository.save(booking);

        // Hủy Student Journey nếu có
        if (journey != null) {
            journey.setStatus(JourneyStatus.CANCELLED);
            studentJourneyRepository.save(journey);
        }

        // Xóa khỏi class participation
        if (booking.getMatchedClassId() != null) {
            classParticipationRepository.findByClassIdAndStudentId(booking.getMatchedClassId(), userId)
                    .ifPresent(participation -> {
                        participation.setStatus(ParticipationStatus.CANCELLED);
                        participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CLOSED);
                        classParticipationRepository.save(participation);
                    });
        }
        //TÌM GIAO DỊCH THANH TOÁN CỦA BOOKING NÀY ĐỂ THU HỒI REFERRAL & VOUCHER
        // Giả sử ta tìm các PaymentTransaction thành công của user này cho pathway này
        List<PaymentTransaction> txns = paymentTransactionRepository.findByUserIdAndStatus(userId, TransactionStatus.PAID);
        for (PaymentTransaction txn : txns) {
            // Cần check txn này có thuộc về Booking hiện tại không (Dựa vào txnRef chứa booking.getId())
            if (txn.getTxnRef() != null && txn.getTxnRef().contains("_" + booking.getId() + "_")) {

                // 1. Thu hồi hoa hồng giới thiệu
                referralService.cancelReferralReward(txn.getId());

                // 2. Nhả lại Voucher
                if (txn.getVoucherIssuanceId() != null) {
                    promotionService.restoreVoucher(txn.getVoucherIssuanceId(), txn.getId());
                }

                // 3. Đổi status giao dịch thành REFUNDED
                txn.setStatus(TransactionStatus.REFUNDED);
                paymentTransactionRepository.save(txn);
            }
        }
        BigDecimal refundAmount = preview.getRefundAmount();

        // 🔥 CẬP NHẬT 3: NẾU LÀ CA ĐANG HỌC DỞ (isLearning) -> KHÔNG CỘNG TIỀN TỰ ĐỘNG
        if (isLearning) {
            // Chỉ ghi log hoặc trả về thông báo, kế toán sẽ vào xử lý tay
            return CancelClassResponse.builder()
                    .refundedAmount(BigDecimal.ZERO)
                    .refundTo("MANUAL_PROCESSING_REQUIRED")
                    .build();
        }

        // CỘNG TIỀN TỰ ĐỘNG CHO CÁC CA HỦY TRƯỚC KHI BẮT ĐẦU HỌC
        if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            UserWallet wallet = userWalletRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        UserWallet newWallet = new UserWallet();
                        newWallet.setUserId(userId);
                        newWallet.setAvailableCredit(BigDecimal.ZERO);
                        newWallet.setCreatedAt(LocalDateTime.now());
                        newWallet.setUpdatedAt(LocalDateTime.now());
                        return userWalletRepository.save(newWallet);
                    });

            wallet.setAvailableCredit(wallet.getAvailableCredit().add(refundAmount));
            wallet.setUpdatedAt(LocalDateTime.now());
            userWalletRepository.save(wallet);

            WalletTransaction walletTxn = new WalletTransaction();
            walletTxn.setWalletId(wallet.getId());
            walletTxn.setAmount(refundAmount);
            walletTxn.setTransactionType(WalletTransactionType.REFUND);
            walletTxn.setReferenceId(booking.getId());
            walletTxn.setNote(String.format("Hoàn tiền hủy Lộ trình. (Luật áp dụng: %s). Bị trừ phí: %s",
                    preview.getAppliedRule(), preview.getFeeAmount().toString()));
            walletTxn.setCreatedAt(LocalDateTime.now());
            walletTransactionRepository.save(walletTxn);
        }

        return CancelClassResponse.builder()
                .refundedAmount(refundAmount)
                .refundTo("INTERNAL_CREDIT")
                .build();
    }

}