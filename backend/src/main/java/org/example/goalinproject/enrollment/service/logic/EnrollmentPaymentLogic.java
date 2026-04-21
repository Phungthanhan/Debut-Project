// backend/src/main/java/org/example/goalinproject/enrollment/service/logic/EnrollmentPaymentLogic.java
package org.example.goalinproject.enrollment.service.logic;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_service_management.enums.WaitlistStatus;
import org.example.goalinproject.commission.service.CommissionEngineService;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.payment.vnpay.service.VnPayService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.dto.request.BookingRequest;
import org.example.goalinproject.enrollment.dto.response.BookingResponse;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;
import org.example.goalinproject.enrollment.enums.*;
import org.example.goalinproject.promotion.dto.response.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.response.VoucherValidateResult;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class EnrollmentPaymentLogic {

    private final ClassRepository classRepository;
    private final ServiceRepository serviceRepository;
    private final StudentProfileRepository studentRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final SlotLockRepository slotLockRepository;
    private final VoucherRepository voucherRepository;
    private final VoucherIssuanceRepository issuanceRepository;
    private final ReferralCodeRepository referralCodeRepository;
    private final CoachingSessionRepository coachingRepository;
    private final RefundRequestRepository refundRepository;
    private final ClassWaitlistRepository waitlistRepository;

    private final VnPayService vnPayService;
    private final PromotionService promotionService;
    private final ReferralService referralService;
    private final CommissionEngineService commissionEngineService;

    private final Map<Long, Long> bookingRateLimit = new ConcurrentHashMap<>();
    private final VoucherHistoryLogRepository voucherHistoryLogRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final UserWalletRepository userWalletRepository;

    @Transactional
    public void registerWaitlist(Long classId, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);

        // 1. Lấy Student Profile
        StudentProfiles student = studentRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // 2. Kiểm tra lớp có tồn tại không
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // 3. Kiểm tra xem đã có trong danh sách chờ (WAITING hoặc INVITED) chưa
        Optional<ClassWaitlist> existing = waitlistRepository.findByClassIdAndStudentIdAndStatusIn(
                classId, student.getId(), List.of(WaitlistStatus.WAITING, WaitlistStatus.INVITED)
        );

        if (existing.isPresent()) {
            throw new AppException(ErrorCode.ALREADY_IN_WAITLIST); // Cần định nghĩa lỗi này trong ErrorCode
        }

        // 4. Lưu vào Database
        ClassWaitlist waitlist = ClassWaitlist.builder()
                .classId(classId)
                .studentId(student.getId())
                .status(WaitlistStatus.WAITING)
                .build();

        waitlistRepository.save(waitlist);
        log.info("Student {} added to waitlist for class {}", currentUser.getId(), classId);
    }
    @Transactional
    public BookingResponse createBooking(BookingRequest request, User currentUser, String clientIp) {
        if (request.getClassId() == null || currentUser == null) throw new AppException(ErrorCode.INVALID_REQUEST);
        Long userId = currentUser.getId();

        long currentTime = System.currentTimeMillis();
        if (bookingRateLimit.containsKey(userId)) {
            if (currentTime - bookingRateLimit.get(userId) < 3000) throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
        }
        bookingRateLimit.put(userId, currentTime);

        StudentProfiles student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        ClassEntity clazz = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // VALIDATE 1: CHỐNG TRÙNG LẶP
        if (classParticipationRepository.existsByStudentIdAndClassId(student.getId(), clazz.getId())) {
            throw new AppException(ErrorCode.ALREADY_ENROLLED);
        }

        // VALIDATE 2: KIỂM TRA SĨ SỐ
        long confirmed = classParticipationRepository.countByClassIdAndStatus(clazz.getId(), ParticipationStatus.REGISTERED);
        long locked = slotLockRepository.countByTeachingClassIdAndExpiredAtAfter(clazz.getId(), LocalDateTime.now());
        int targetCount = clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 50;

        if (confirmed + locked >= targetCount) throw new AppException(ErrorCode.CLASS_IS_FULL);

        BigDecimal originalPrice = clazz.getPrice();
        ServiceEntity parentPackage = null;

        if (clazz.getServiceId() != null) {
            parentPackage = serviceRepository.findById(clazz.getServiceId()).orElse(null);
            if (originalPrice == null && parentPackage != null) {
                originalPrice = parentPackage.getDefaultPrice();
            }
        }
        if (originalPrice == null) originalPrice = BigDecimal.ZERO;

        BigDecimal finalAmount = originalPrice;
        Long voucherIssuanceId = null;
        Long referralCodeId = null;

        // VOUCHER LOGIC
        if (request.getVoucherCode() != null && !request.getVoucherCode().isEmpty()) {
            Long serviceId = parentPackage != null ? parentPackage.getId() : null;
            VoucherValidateResult vRes = promotionService.validateVoucher(
                    request.getVoucherCode(), originalPrice, serviceId, currentUser
            );

            finalAmount = finalAmount.subtract(vRes.getDiscountAmount());
            Voucher voucherEntity = voucherRepository.findByCode(request.getVoucherCode())
                    .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_FOUND));

            // Khóa Voucher: Trừ số lượt sử dụng ngay lập tức
            voucherEntity.setUsedCount((voucherEntity.getUsedCount() == null ? 0 : voucherEntity.getUsedCount()) + 1);
            if (voucherEntity.getUsageLimit() != null && voucherEntity.getUsedCount() >= voucherEntity.getUsageLimit()) {
                voucherEntity.setStatus(VoucherStatus.DISABLED);
            }
            voucherRepository.save(voucherEntity);

            // Tạo Issuance (Vé sử dụng) nhưng để trạng thái TẠM KHÓA (used_at = null)
            VoucherIssuance issuance = new VoucherIssuance();
            issuance.setVoucherId(voucherEntity.getId());
            issuance.setStudentId(student.getId());
            issuance.setIssuedReason("Booking Class: " + clazz.getTitle());
            issuance.setUsedAt(null);
            issuance = issuanceRepository.save(issuance);
            voucherIssuanceId = issuance.getId();

            // 🔥 GHI LOG: Đã khóa Voucher cho đơn hàng đang chờ thanh toán
            VoucherHistoryLog logEntry = new VoucherHistoryLog();
            logEntry.setVoucherId(voucherEntity.getId());
            logEntry.setVoucherIssuanceId(issuance.getId());
            logEntry.setStudentId(student.getId());
            logEntry.setAction("LOCKED");
            logEntry.setNote("Tạm khóa Voucher cho giao dịch chờ thanh toán.");
            voucherHistoryLogRepository.save(logEntry);
        }

        // REFERRAL LOGIC
        if (request.getReferralCode() != null && !request.getReferralCode().isEmpty()) {
            ReferralValidateResult rRes = promotionService.validateReferral(request.getReferralCode(), userId);
            finalAmount = finalAmount.subtract(rRes.getDiscountAmount());
            if ("REFERRAL".equals(rRes.getType())) {
                ReferralCode ref = referralCodeRepository.findByCode(request.getReferralCode()).orElse(null);
                if (ref != null) referralCodeId = ref.getId();
            }
        }

        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) finalAmount = BigDecimal.ZERO;

        // ĐƠN 0 ĐỒNG (MIỄN PHÍ)
        if (finalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            ClassParticipation participation = new ClassParticipation();
            participation.setStudentId(student.getId());
            participation.setClassId(clazz.getId());
            participation.setStatus(ParticipationStatus.REGISTERED);
            participation.setCreatedAt(LocalDateTime.now());
            participation.setRescheduleCount(2);
            classParticipationRepository.save(participation);

            if (voucherIssuanceId != null) {
                issuanceRepository.findById(voucherIssuanceId).ifPresent(issuance -> {
                    issuance.setUsedAt(LocalDateTime.now());
                    issuanceRepository.save(issuance);

                    // 🔥 GHI LOG: Áp dụng thành công (Đơn 0đ)
                    VoucherHistoryLog logEntry = new VoucherHistoryLog();
                    logEntry.setVoucherId(issuance.getVoucherId());
                    logEntry.setVoucherIssuanceId(issuance.getId());
                    logEntry.setStudentId(issuance.getStudentId());
                    logEntry.setAction("APPLIED");
                    logEntry.setNote("Đã sử dụng Voucher (Đơn 0đ).");
                    voucherHistoryLogRepository.save(logEntry);
                });
            }

            String txnRef0 = "ORD-" + System.currentTimeMillis() + "-" + userId;
            PaymentTransaction txn0 = PaymentTransaction.builder()
                    .userId(userId).studentId(student.getId()).classId(clazz.getId())
                    .txnRef(txnRef0).amount(BigDecimal.ZERO).originalAmount(originalPrice)
                    .transactionType(TransactionType.CLASS).status(TransactionStatus.PAID)
                    .provider("SYSTEM_FREE").currency("VND")
                    .voucherIssuanceId(voucherIssuanceId).referralCodeId(referralCodeId)
                    .paymentTime(LocalDateTime.now()).build();
            txn0 = transactionRepository.save(txn0);

            try { referralService.processReferralSuccess(txn0.getId()); }
            catch (Exception e) { log.error("Lỗi chia thưởng Referral: {}", e.getMessage()); }

            return BookingResponse.builder().transactionId(txn0.getId()).finalAmount(BigDecimal.ZERO).paymentUrl(null).build();
        }

        // 🔥 LOGIC MỚI: THANH TOÁN 100% BẰNG VÍ TÍN DỤNG (WALLET)
        if ("WALLET".equalsIgnoreCase(request.getPaymentMethod())) {
            UserWallet wallet = userWalletRepository.findByUserId(userId).orElse(null);

            // Kiểm tra ví có tồn tại và đủ tiền không
            if (wallet == null || wallet.getAvailableCredit().compareTo(finalAmount) < 0) {
                throw new AppException(ErrorCode.INVALID_REQUEST); // Hoặc tạo mã lỗi INSUFFICIENT_BALANCE
            }

            // 1. Trừ tiền ví
            wallet.setAvailableCredit(wallet.getAvailableCredit().subtract(finalAmount));
            userWalletRepository.save(wallet);

            // 2. Ghi nhận lịch sử giao dịch ví
            WalletTransaction wTxn = new WalletTransaction();
            wTxn.setWalletId(wallet.getId());
            wTxn.setAmount(finalAmount.negate());
            wTxn.setTransactionType(org.example.goalinproject.coaching_group.enums.WalletTransactionType.PAYMENT);
            wTxn.setNote("Thanh toán 100% học phí lớp: " + clazz.getTitle());
            wTxn.setCreatedAt(LocalDateTime.now());
            walletTransactionRepository.save(wTxn);

            // 3. Ghi danh học viên vào lớp ngay lập tức
            ClassParticipation participation = new ClassParticipation();
            participation.setStudentId(student.getId());
            participation.setClassId(clazz.getId());
            participation.setStatus(ParticipationStatus.REGISTERED);
            participation.setCreatedAt(LocalDateTime.now());
            participation.setRescheduleCount(2);
            classParticipationRepository.save(participation);

            // 4. Chốt Voucher (Nếu có)
            if (voucherIssuanceId != null) {
                issuanceRepository.findById(voucherIssuanceId).ifPresent(issuance -> {
                    issuance.setUsedAt(LocalDateTime.now());
                    issuanceRepository.save(issuance);

                    VoucherHistoryLog logEntry = new VoucherHistoryLog();
                    logEntry.setVoucherId(issuance.getVoucherId());
                    logEntry.setVoucherIssuanceId(issuance.getId());
                    logEntry.setStudentId(issuance.getStudentId());
                    logEntry.setAction("APPLIED");
                    logEntry.setNote("Đã sử dụng Voucher (Thanh toán qua Ví).");
                    voucherHistoryLogRepository.save(logEntry);
                });
            }

            // 5. Tạo giao dịch PaymentTransaction (Status = PAID)
            String txnRef = "ORD-WL-" + System.currentTimeMillis() + "-" + userId;
            PaymentTransaction txn = PaymentTransaction.builder()
                    .userId(userId).studentId(student.getId()).classId(clazz.getId())
                    .txnRef(txnRef).amount(finalAmount).originalAmount(originalPrice)
                    .transactionType(TransactionType.CLASS).status(TransactionStatus.PAID)
                    .provider("WALLET").currency("VND")
                    .voucherIssuanceId(voucherIssuanceId).referralCodeId(referralCodeId)
                    .paymentTime(LocalDateTime.now()).build();
            txn = transactionRepository.save(txn);

            // 6. Tính hoa hồng giới thiệu
            try { referralService.processReferralSuccess(txn.getId()); }
            catch (Exception e) { log.error("Lỗi chia thưởng Referral: {}", e.getMessage()); }

            // Trả về thành công, không cần URL thanh toán
            return BookingResponse.builder().transactionId(txn.getId()).finalAmount(finalAmount).paymentUrl(null).build();
        }

        // ĐƠN CÓ PHÍ (VNPAY)
        SlotLock lock = SlotLock.builder()
                .teachingClass(clazz).student(student).lockType(LockType.REGISTER)
                .expiredAt(LocalDateTime.now().plusMinutes(15)).build();
        slotLockRepository.save(lock);

        String txnRef = "ORD-VN-" + System.currentTimeMillis() + "-" + userId;
        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId).studentId(student.getId()).classId(clazz.getId())
                .txnRef(txnRef).amount(finalAmount).originalAmount(originalPrice)
                .transactionType(TransactionType.CLASS).status(TransactionStatus.PENDING)
                .provider("VNPAY").currency("VND")
                .voucherIssuanceId(voucherIssuanceId).referralCodeId(referralCodeId).build();
        transactionRepository.save(txn);

        String paymentUrl = vnPayService.createPaymentUrl(finalAmount.longValue(), txnRef, clientIp, null);

        return BookingResponse.builder().transactionId(txn.getId()).finalAmount(finalAmount).paymentUrl(paymentUrl).build();
    }

    @Transactional
    public BookingResponse createCoachingPayment(Long sessionId, User currentUser, String clientIp) {
        CoachingSession session = coachingRepository.findById(sessionId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (!session.getStudentId().equals(currentUser.getId())) throw new AppException(ErrorCode.UNAUTHORIZED);
        if (session.getIsPaid()) throw new AppException(ErrorCode.PAYMENT_ALREADY_PROCESSED);

        PaymentTransaction txn = transactionRepository.findFirstByCoachingSessionIdAndUserIdAndTransactionTypeAndStatus(
                session.getId(), currentUser.getId(), TransactionType.COACHING_1_1, TransactionStatus.PENDING
        ).orElseThrow(() -> new AppException(ErrorCode.TRANSACTION_NOT_FOUND));

        String paymentUrl = vnPayService.createPaymentUrl(txn.getAmount().longValue(), txn.getTxnRef(), clientIp, null);
        return BookingResponse.builder().transactionId(txn.getId()).finalAmount(txn.getAmount()).paymentUrl(paymentUrl).build();
    }

    @Transactional
    public Map<String, Object> registerFreeClass(Long classId, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);
        Long userId = currentUser.getId();

        StudentProfiles student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (clazz.getStatus() != ClassStatus.OPEN) throw new AppException(ErrorCode.INVALID_REQUEST);

        BigDecimal originalPrice = clazz.getPrice();
        if (originalPrice == null && clazz.getServiceId() != null) {
            ServiceEntity parentPackage = serviceRepository.findById(clazz.getServiceId()).orElse(null);
            if (parentPackage != null) originalPrice = parentPackage.getDefaultPrice();
        }
        if (originalPrice == null) originalPrice = BigDecimal.ZERO;

        if (originalPrice.compareTo(BigDecimal.ZERO) > 0) throw new AppException(ErrorCode.INVALID_REQUEST);

        long confirmed = classParticipationRepository.countByClassIdAndStatus(clazz.getId(), ParticipationStatus.REGISTERED);
        long locked = slotLockRepository.countByTeachingClassIdAndExpiredAtAfter(clazz.getId(), LocalDateTime.now());
        int targetCount = clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 50;

        if (confirmed + locked >= targetCount) throw new AppException(ErrorCode.CLASS_IS_FULL);
        if (classParticipationRepository.existsByStudentIdAndClassId(student.getId(), clazz.getId())) {
            throw new AppException(ErrorCode.ALREADY_ENROLLED);
        }

        ClassParticipation participation = new ClassParticipation();
        participation.setStudentId(student.getId());
        participation.setClassId(clazz.getId());
        participation.setStatus(ParticipationStatus.REGISTERED);
        participation.setCreatedAt(LocalDateTime.now());
        participation.setRescheduleCount(2);
        classParticipationRepository.save(participation);

        String txnRef = "FREE-" + System.currentTimeMillis() + "-" + userId;
        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId).studentId(student.getId()).classId(clazz.getId())
                .txnRef(txnRef).amount(BigDecimal.ZERO).originalAmount(BigDecimal.ZERO)
                .transactionType(TransactionType.CLASS).status(TransactionStatus.PAID)
                .provider("SYSTEM_FREE").currency("VND").paymentTime(LocalDateTime.now()).build();
        transactionRepository.save(txn);

        return Map.of("status", "SUCCESS", "message", "Đăng ký lớp học miễn phí thành công", "classId", clazz.getId());
    }

    @Transactional
    public void cancelBooking(Long bookingId, String reason, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);
        PaymentTransaction txn = transactionRepository.findById(bookingId).orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (!txn.getUserId().equals(currentUser.getId())) throw new AppException(ErrorCode.UNAUTHORIZED);

        Long classId = txn.getClassId();
        StudentProfiles student = null;
        if (txn.getStudentId() != null) student = studentRepository.findById(txn.getStudentId()).orElse(null);

        if (txn.getStatus() == TransactionStatus.PENDING) {
            // Hủy khi CHƯA thanh toán (hoặc thanh toán lỗi)
            txn.setStatus(TransactionStatus.FAILED);
            if (txn.getVoucherIssuanceId() != null) {
                // Thu hồi voucher
                promotionService.restoreVoucher(txn.getVoucherIssuanceId(), txn.getId());
                txn.setVoucherIssuanceId(null);
            }
            if (student != null && classId != null) {
                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), classId);
            }
            transactionRepository.save(txn);

        } else if (txn.getStatus() == TransactionStatus.PAID) {
            // 🔥 LOGIC MỚI: HỦY KHI ĐÃ THANH TOÁN (HOÀN TIỀN VÀO VÍ)

            // 1. Thu hồi hoa hồng (nếu có)
            commissionEngineService.revokeCommissionOnRefund(txn.getId());

            // 2. Hoàn tiền lại vào ví tín dụng
            UserWallet wallet = userWalletRepository.findByUserId(txn.getUserId())
                    .orElseGet(() -> {
                        UserWallet newWallet = new UserWallet();
                        newWallet.setUserId(txn.getUserId());
                        newWallet.setAvailableCredit(BigDecimal.ZERO);
                        newWallet.setCreatedAt(LocalDateTime.now());
                        newWallet.setUpdatedAt(LocalDateTime.now());
                        return userWalletRepository.save(newWallet);
                    });

            wallet.setAvailableCredit(wallet.getAvailableCredit().add(txn.getAmount()));
            wallet.setUpdatedAt(LocalDateTime.now());
            userWalletRepository.save(wallet);

            // 3. Ghi log hoàn tiền vào ví
            WalletTransaction wTxn = new WalletTransaction();
            wTxn.setWalletId(wallet.getId());
            wTxn.setAmount(txn.getAmount());
            wTxn.setTransactionType(org.example.goalinproject.coaching_group.enums.WalletTransactionType.REFUND);
            wTxn.setReferenceId(txn.getId());
            wTxn.setNote("Hoàn tiền hủy lớp học (Class ID: " + classId + "). Lý do: " + reason);
            wTxn.setCreatedAt(LocalDateTime.now());
            walletTransactionRepository.save(wTxn);

            // 4. Hủy ghi danh trong lớp học
            if (student != null && classId != null) {
                classParticipationRepository.findByClassIdAndStudentId(classId, student.getId())
                        .ifPresent(p -> {
                            p.setStatus(ParticipationStatus.CANCELLED);
                            classParticipationRepository.save(p);
                        });
            }

            // 5. Lưu yêu cầu Refund (Để đối soát)
            RefundRequest req = RefundRequest.builder()
                    .paymentTransactionId(txn.getId())
                    .amount(txn.getAmount())
                    .reason(reason)
                    .build();
            refundRepository.save(req);

            // 6. Đổi trạng thái giao dịch sang Refunded
            txn.setStatus(TransactionStatus.REFUNDED);
            transactionRepository.save(txn);

        } else {
            throw new AppException(ErrorCode.CANNOT_CANCEL);
        }
    }

    @Transactional
    public void handlePaymentCallback(HttpServletRequest request) {
        if (!vnPayService.validateSignature(request)) throw new AppException(ErrorCode.INVALID_REQUEST);

        String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
        String vnp_TxnRef = request.getParameter("vnp_TxnRef");

        PaymentTransaction txn = transactionRepository.findByTxnRef(vnp_TxnRef)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (txn.getStatus() == TransactionStatus.PAID || txn.getStatus() == TransactionStatus.FAILED) return;

        StudentProfiles student = null;
        if (txn.getStudentId() != null) {
            student = studentRepository.findById(txn.getStudentId()).orElse(null);
        } else if (txn.getUserId() != null) {
            student = studentRepository.findByUserId(txn.getUserId()).orElse(null);
        }

        if ("00".equals(vnp_ResponseCode)) {
            txn.setStatus(TransactionStatus.PAID);
            txn.setPaymentTime(LocalDateTime.now());
            transactionRepository.save(txn);

            if (txn.getTransactionType() == TransactionType.CLASS || txn.getTransactionType() == TransactionType.WORKSHOP) {
                if (txn.getClassId() != null && student != null && !classParticipationRepository.existsByStudentIdAndClassId(student.getId(), txn.getClassId())) {
                    ClassParticipation p = new ClassParticipation();
                    p.setStudentId(student.getId());
                    p.setClassId(txn.getClassId());
                    p.setStatus(ParticipationStatus.REGISTERED);
                    p.setRescheduleCount(2);
                    classParticipationRepository.save(p);
                }
                if (student != null && txn.getClassId() != null) {
                    slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), txn.getClassId());
                }
            } else if (txn.getTransactionType() == TransactionType.COACHING_1_1) {
                if (txn.getCoachingSessionId() != null) {
                    CoachingSession session = coachingRepository.findById(txn.getCoachingSessionId()).orElse(null);
                    if (session != null) {
                        session.setIsPaid(true);
                        coachingRepository.save(session);
                    }
                }
            }

            // VNPay THÀNH CÔNG -> Chốt dùng Voucher
            if (txn.getVoucherIssuanceId() != null) {
                VoucherIssuance issuance = issuanceRepository.findById(txn.getVoucherIssuanceId()).orElse(null);
                if (issuance != null && issuance.getUsedAt() == null) {
                    issuance.setUsedAt(LocalDateTime.now());
                    issuanceRepository.save(issuance);
                    VoucherHistoryLog logEntry = new VoucherHistoryLog();
                    logEntry.setVoucherId(issuance.getVoucherId());
                    logEntry.setVoucherIssuanceId(issuance.getId());
                    logEntry.setStudentId(issuance.getStudentId());
                    logEntry.setAction("APPLIED");
                    logEntry.setReferenceTxnId(txn.getId());
                    logEntry.setNote("Áp dụng Voucher thành công sau khi VNPay trả về mã 00.");
                    voucherHistoryLogRepository.save(logEntry);
                }
            }

            referralService.processReferralSuccess(txn.getId());

        } else {
            txn.setStatus(TransactionStatus.FAILED);
            if (txn.getVoucherIssuanceId() != null) {
                promotionService.restoreVoucher(txn.getVoucherIssuanceId(), txn.getId());
                txn.setVoucherIssuanceId(null);
            }
            transactionRepository.save(txn);

            if (txn.getTransactionType() == TransactionType.CLASS && student != null && txn.getClassId() != null) {
                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), txn.getClassId());
            }
        }
    }

    @Transactional
    public VnPayIpnResponse processVnPayIPN(HttpServletRequest request) {
        try {
            if (!vnPayService.validateSignature(request)) return new VnPayIpnResponse("97", "Invalid Checksum");

            String vnp_TxnRef = request.getParameter("vnp_TxnRef");
            String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
            String vnp_Amount = request.getParameter("vnp_Amount");

            PaymentTransaction txn = transactionRepository.findByTxnRef(vnp_TxnRef).orElse(null);
            if (txn == null) return new VnPayIpnResponse("01", "Order not found");

            long vnpAmount = Long.parseLong(vnp_Amount) / 100;
            if (vnpAmount != txn.getAmount().longValue()) return new VnPayIpnResponse("04", "Invalid Amount");
            if (txn.getStatus() == TransactionStatus.PAID) return new VnPayIpnResponse("02", "Order already confirmed");

            ClassEntity clazz = classRepository.findById(txn.getClassId()).orElse(null);
            StudentProfiles student = null;
            if (txn.getStudentId() != null) student = studentRepository.findById(txn.getStudentId()).orElse(null);
            else student = studentRepository.findByUserId(txn.getUserId()).orElse(null);

            if (clazz == null || student == null) return new VnPayIpnResponse("99", "Data Integrity Error");

            if ("00".equals(vnp_ResponseCode)) {
                long currentConfirmed = classParticipationRepository.countConfirmedParticipants(clazz.getId());
                if (currentConfirmed >= clazz.getTargetStudentCount()) {
                    txn.setStatus(TransactionStatus.REFUNDED);
                    transactionRepository.save(txn);
                    return new VnPayIpnResponse("00", "Confirm Success (Refund Needed)");
                }

                txn.setStatus(TransactionStatus.PAID);
                txn.setPaymentTime(LocalDateTime.now());
                transactionRepository.save(txn);

                ClassParticipation p = new ClassParticipation();
                p.setStudentId(student.getId());
                p.setClassId(clazz.getId());
                p.setStatus(ParticipationStatus.REGISTERED);
                p.setRescheduleCount(2);
                classParticipationRepository.save(p);
                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());

                if (txn.getVoucherIssuanceId() != null) {
                    VoucherIssuance issuance = issuanceRepository.findById(txn.getVoucherIssuanceId()).orElse(null);
                    if (issuance != null && issuance.getUsedAt() == null) {
                        issuance.setUsedAt(LocalDateTime.now());
                        issuanceRepository.save(issuance);

                        // 🔥 GHI LOG: Áp dụng thành công
                        VoucherHistoryLog logEntry = new VoucherHistoryLog();
                        logEntry.setVoucherId(issuance.getVoucherId());
                        logEntry.setVoucherIssuanceId(issuance.getId());
                        logEntry.setStudentId(issuance.getStudentId());
                        logEntry.setAction("APPLIED");
                        logEntry.setReferenceTxnId(txn.getId());
                        logEntry.setNote("Áp dụng Voucher thành công sau khi VNPay trả về mã 00.");
                        voucherHistoryLogRepository.save(logEntry);
                    }
                }

                referralService.processReferralSuccess(txn.getId());
            } else {
                txn.setStatus(TransactionStatus.FAILED);
                if (txn.getVoucherIssuanceId() != null) {
                    promotionService.restoreVoucher(txn.getVoucherIssuanceId(), txn.getId());
                    txn.setVoucherIssuanceId(null);
                }
                transactionRepository.save(txn);
                transactionRepository.save(txn);
                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());
            }
            return new VnPayIpnResponse("00", "Confirm Success");
        } catch (Exception e) {
            e.printStackTrace();
            return new VnPayIpnResponse("99", "Unknown Error");
        }
    }
}