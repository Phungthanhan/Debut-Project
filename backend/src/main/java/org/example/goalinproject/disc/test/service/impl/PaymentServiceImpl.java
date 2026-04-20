package org.example.goalinproject.disc.test.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.enums.WalletTransactionType;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.payment.vnpay.service.VnPayService;
import org.example.goalinproject.disc.enums.DiscResultLevel;
import org.example.goalinproject.disc.test.dto.request.CreatePaymentRequest;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.disc.test.dto.response.PriceCalculationResponse;
import org.example.goalinproject.disc.test.service.ClientTestVoucherService;
import org.example.goalinproject.disc.test.service.DiscAiGenerationService;
import org.example.goalinproject.disc.test.service.PaymentService;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentTransactionRepository paymentRepository;
    private final DiscTestAttemptRepository attemptRepository;
    private final VnPayService vnPayService;
    private final DiscAiGenerationService discAiGenerationService;
    private final ClientTestVoucherService clientTestVoucherService;
    private final VoucherRepository voucherRepository;
    private final VoucherIssuanceRepository voucherIssuanceRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final org.example.goalinproject.referral.service.ReferralService referralService;
    private final UserRepository userRepository;
    // Thêm 2 dependency này ở đầu class PaymentServiceImpl
    private final UserWalletRepository userWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    private final ReferralCodeRepository referralCodeRepo;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    // =================================================================
    // 0. API PREVIEW PRICE (CHECK VOUCHER)
    // =================================================================
    @Override
    public PriceCalculationResponse previewPrice(Long userId, Long attemptId, String voucherCode) {
        DiscTestAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new AppException(ErrorCode.ATTEMPT_NOT_FOUND));

        BigDecimal originalPrice = attempt.getDiscTest().getPrice();
        if (originalPrice == null) originalPrice = BigDecimal.ZERO;

        // Use the voucher service to calculate without creating a transaction
        return clientTestVoucherService.calculatePaymentAmount(userId, originalPrice, voucherCode);
    }

    // =================================================================
    // 1. CREATE PAYMENT URL (WITH VOUCHER VALIDATION)
    // =================================================================
    @Override
    @Transactional
    public String createDiscPaymentUrl(Long userId, CreatePaymentRequest request, String clientIp) {
        // 1. Fetch Attempt Info
        DiscTestAttempt attempt = attemptRepository.findById(request.getDiscAttemptId())
                .orElseThrow(() -> new AppException(ErrorCode.ATTEMPT_NOT_FOUND));

        if (!attempt.getUserId().equals(userId)) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        if (attempt.getResultLevel() == DiscResultLevel.FULL) {
            throw new RuntimeException("Bài test này đã được mở khóa toàn bộ.");
        }

        StudentProfiles studentProfile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ học sinh (Student Profile) cho User này"));
        Long studentId = studentProfile.getId();

        DiscTest discTest = attempt.getDiscTest();
        BigDecimal originalPrice = (discTest.getPrice() != null) ? discTest.getPrice() : BigDecimal.ZERO;

        // 2. RE-CALCULATE FINAL PRICE (ANTI-CHEAT)
        // We MUST recalculate here to ensure the price hasn't been tampered with
        PriceCalculationResponse priceInfo = clientTestVoucherService.calculatePaymentAmount(
                userId,
                originalPrice,
                request.getVoucherCode()
        );

        // 👇 THÊM DÒNG LOG NÀY
        log.info("DEBUG VOUCHER: Code={}, ID={}, FinalPrice={}",
                request.getVoucherCode(),
                priceInfo.getVoucherId(),
                priceInfo.getFinalPrice()
        );

        BigDecimal finalAmount = priceInfo.getFinalPrice();

        // 🔥 THÊM ĐOẠN NÀY VÀO: XỬ LÝ TRỪ TIỀN REFERRAL (MÃ GIỚI THIỆU)
        Long referralCodeIdToSave = null;
        if (request.getReferralCode() != null && !request.getReferralCode().isBlank()) {

            // Lấy object User (Vì validateCode yêu cầu truyền User)
            User currentUser = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy User"));

            // Gọi hàm validate từ ReferralService bạn đã viết trước đó
            var refResponse = referralService.validateCode(request.getReferralCode(), null, currentUser);

            if (refResponse.isValid()) {
                // Trừ tiền giới thiệu vào tổng tiền
                finalAmount = finalAmount.subtract(refResponse.getDiscountAmount());

                // Tùy chọn: Nếu bạn có entity ReferralCodeRepository, lấy ID ra để lưu vào Transaction
                 referralCodeIdToSave = referralCodeRepo.findByCode(request.getReferralCode()).get().getId();
            } else {
                throw new AppException(ErrorCode.INVALID_REQUEST); // Hoặc ném lỗi báo mã sai
            }
        }

        // Đảm bảo tiền không bị âm (Nếu giảm lố quá 100%)
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            finalAmount = BigDecimal.ZERO;
        }

        // 3. Handle Free/Zero Cost (100% Discount or Free Test)
        if (finalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            attempt.setResultLevel(DiscResultLevel.FULL);
            attemptRepository.save(attempt);

            if (priceInfo.getVoucherId() != null) {
                int updatedRows = voucherRepository.incrementUsageCount(priceInfo.getVoucherId());
                if (updatedRows == 0) {
                    throw new AppException(ErrorCode.VOUCHER_OUT_OF_STOCK); // Báo lỗi "Voucher đã hết lượt sử dụng"
                }
                createVoucherIssuance(priceInfo.getVoucherId(), studentId);
            }

            // Trigger AI report generation if applicable
            triggerAiIfNotRequiredExtraSteps(attempt, discTest);

            // Redirect directly to result page
            return frontendUrl + "/disc/result/" + attempt.getId();
        }

        // 4. Create Pending Transaction
        String txnRef = "DISC_" + attempt.getId() + "_" + System.currentTimeMillis();

        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId)
                .studentId(studentProfile.getId()) // [QUAN TRỌNG] Lưu Student ID vào Transaction
                .discTestAttemptId(attempt.getId())
                .transactionType(TransactionType.DISC)
                .amount(finalAmount)
                .originalAmount(originalPrice)
                .voucherId(priceInfo.getVoucherId())
                .voucherIssuanceId(null)
                .status(TransactionStatus.PENDING)
                .provider("VNPAY")
                .currency("VND")
                .txnRef(txnRef)
                .bankCode(request.getBankCode())
                .referralCodeId(referralCodeIdToSave)
                .build();

        // NOTE: Your entity has `voucherIssuanceId` but not a direct `voucherId`.
        // If this is a public voucher (no issuance record), you might want to add a `voucherId` column
        // or just rely on logs. The incrementUsageCount handles the inventory.

        paymentRepository.save(txn);

        String discReturnUrl = frontendUrl + "/disc/payment-result";

        // 5. Generate VNPAY URL
        return vnPayService.createPaymentUrl(finalAmount.longValue(), txnRef, clientIp, discReturnUrl);
    }

    private VoucherIssuance createVoucherIssuance(Long voucherId, Long studentId) {
        VoucherIssuance issuance = new VoucherIssuance();
        issuance.setVoucherId(voucherId);

        // [FIX] Dùng Student ID (của bảng student_profiles) thay vì User ID
        issuance.setStudentId(studentId);

        issuance.setIssuedReason("DISC Payment - Auto Generated");
        issuance.setUsedAt(LocalDateTime.now());
        issuance.setCreatedAt(LocalDateTime.now());
        return voucherIssuanceRepository.save(issuance);
    }

    // [HÀM MỚI] Dùng để ghi lại lịch sử dùng voucher (Insert vào voucher_issuances)
    private void recordVoucherUsage(PaymentTransaction txn) {
        log.info("DEBUG RECORD USAGE: TxnID={}, VoucherID={}", txn.getId(), txn.getVoucherId());
        if (txn.getVoucherId() != null) {
            // 1. Tăng số lượng đã sử dụng (QUAN TRỌNG)
            int updated = voucherRepository.incrementUsageCount(txn.getVoucherId());

            // Nếu update trả về 0, nghĩa là voucher đã hết lượt ngay lúc thanh toán xong.
            // Đây là trường hợp hiếm (Race condition), tùy bạn xử lý:
            // - Cách 1 (Đơn giản): Vẫn cho qua (Chấp nhận lố 1-2 voucher).
            // - Cách 2 (Chặt chẽ): Log warning để admin biết.
            if (updated == 0) {
                log.warn("Voucher {} usage limit reached but payment {} succeeded. Over-limit allowed.", txn.getVoucherId(), txn.getId());
            }

            // 2. Tạo bản ghi issuance mới (Code cũ của bạn)
            VoucherIssuance issuance = new VoucherIssuance();
            issuance.setVoucherId(txn.getVoucherId());
            issuance.setStudentId(txn.getStudentId());
            issuance.setIssuedReason("DISC Payment - Auto Generated");
            issuance.setUsedAt(LocalDateTime.now());
            issuance.setCreatedAt(LocalDateTime.now());

            VoucherIssuance savedIssuance = voucherIssuanceRepository.save(issuance);
            txn.setVoucherIssuanceId(savedIssuance.getId());
            log.info("DEBUG: Đã insert issuance và tăng usage count");
        }else {
            log.warn("DEBUG: VoucherID là NULL, bỏ qua ghi nhận usage!");
        }
    }

    // =================================================================
    // 2. HANDLE CALLBACK
    // =================================================================
    @Override
    @Transactional
    public PaymentTransactionResponse handleDiscPaymentCallback(HttpServletRequest request) {
        if (!vnPayService.validateSignature(request)) {
            log.error("VNPAY Checksum Failed for IP: {}", request.getRemoteAddr());
            throw new RuntimeException("Invalid Signature");
        }

        String vnp_TxnRef = request.getParameter("vnp_TxnRef");
        String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
        String vnp_TransactionNo = request.getParameter("vnp_TransactionNo");
        String vnp_BankCode = request.getParameter("vnp_BankCode");

        PaymentTransaction txn = paymentRepository.findByTxnRef(vnp_TxnRef)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (txn.getTransactionType() != TransactionType.DISC) {
            throw new RuntimeException("Wrong Transaction Type");
        }

        if (txn.getStatus() == TransactionStatus.PAID) {
            return PaymentTransactionResponse.builder()
                    .transactionId(txn.getId())
                    .status("PAID")
                    .mockMessage("Giao dịch đã hoàn tất trước đó")
                    .build();
        }

        if ("00".equals(vnp_ResponseCode)) {
            // === SUCCESS ===
            log.info("Thanh toán thành công: {}", vnp_TxnRef);

            txn.setStatus(TransactionStatus.PAID);
            txn.setPaymentTime(LocalDateTime.now());
            txn.setTransactionNo(vnp_TransactionNo);
            txn.setBankCode(vnp_BankCode);
            recordVoucherUsage(txn);
            paymentRepository.save(txn);

            if (txn.getReferralCodeId() != null) {
                referralService.processReferralSuccess(txn.getId());
            }

            // [NEW] Officially decrement voucher usage if not already handled or if using a reservation system
            // Note: Since we don't have voucherId directly in the transaction entity in your schema (only voucherIssuanceId),
            // we rely on the creation step logic. If you need strict inventory management on callback,
            // you should add `voucherId` to PaymentTransaction entity.
            // Assuming we optimistically incremented or don't track strictly on pending for public vouchers.

            DiscTestAttempt attempt = attemptRepository.findById(txn.getDiscTestAttemptId())
                    .orElseThrow(() -> new RuntimeException("Data Integrity Error: Attempt not found"));

            attempt.setResultLevel(DiscResultLevel.FULL);
            attemptRepository.save(attempt);

            DiscTest discTest = attempt.getDiscTest();

            String mockMessage = "Thanh toán thành công. ";
            if (Boolean.TRUE.equals(discTest.getHasHollandTest()) || discTest.getLinkedSurveyId() != null) {
                mockMessage += "Vui lòng hoàn thành các bài test phụ để nhận báo cáo.";
            } else {
                mockMessage += "Đang tạo báo cáo chi tiết...";
            }

            triggerAiIfNotRequiredExtraSteps(attempt, discTest);

            return PaymentTransactionResponse.builder()
                    .transactionId(txn.getId())
                    .status("PAID")
                    .mockMessage(mockMessage)
                    .build();

        } else {
            // === FAILED ===
            log.warn("Thanh toán thất bại: {}", vnp_TxnRef);
            txn.setStatus(TransactionStatus.FAILED);
            txn.setTransactionNo(vnp_TransactionNo);
            paymentRepository.save(txn);
            throw new RuntimeException("Payment Failed/Cancelled by User");
        }
    }

    // =================================================================
    // 3. PROCESS IPN
    // =================================================================
    @Override
    @Transactional
    public VnPayIpnResponse processDiscIpn(HttpServletRequest request) {
        try {
            if (!vnPayService.validateSignature(request)) {
                return new VnPayIpnResponse("97", "Invalid Checksum");
            }

            String vnp_TxnRef = request.getParameter("vnp_TxnRef");
            String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
            String vnp_Amount = request.getParameter("vnp_Amount");
            String vnp_TransactionNo = request.getParameter("vnp_TransactionNo");
            String vnp_BankCode = request.getParameter("vnp_BankCode");

            PaymentTransaction txn = paymentRepository.findByTxnRef(vnp_TxnRef).orElse(null);

            if (txn == null) {
                return new VnPayIpnResponse("01", "Order not found");
            }

            long vnpAmount = Long.parseLong(vnp_Amount) / 100;
            // Compare amounts accurately
            if (txn.getAmount().compareTo(BigDecimal.valueOf(vnpAmount)) != 0) {
                return new VnPayIpnResponse("04", "Invalid Amount");
            }

            if (txn.getStatus() == TransactionStatus.PAID) {
                return new VnPayIpnResponse("02", "Order already confirmed");
            }

            if ("00".equals(vnp_ResponseCode)) {
                log.info("IPN DISC Success: {}", vnp_TxnRef);
                txn.setStatus(TransactionStatus.PAID);
                txn.setPaymentTime(LocalDateTime.now());
                txn.setTransactionNo(vnp_TransactionNo);
                txn.setBankCode(vnp_BankCode);
                recordVoucherUsage(txn);
                paymentRepository.save(txn);

                // 🔥 THÊM ĐOẠN NÀY: PHÁT THƯỞNG HOA HỒNG KHI VNPAY IPN SUCCESS
                if (txn.getReferralCodeId() != null) {
                    referralService.processReferralSuccess(txn.getId());
                }

                if (txn.getDiscTestAttemptId() != null) {
                    DiscTestAttempt attempt = attemptRepository.findById(txn.getDiscTestAttemptId()).orElse(null);
                    if (attempt != null) {
                        attempt.setResultLevel(DiscResultLevel.FULL);
                        attemptRepository.save(attempt);
                        triggerAiIfNotRequiredExtraSteps(attempt, attempt.getDiscTest());
                    }
                }
            } else {
                log.warn("IPN DISC Failed: {}", vnp_TxnRef);
                txn.setStatus(TransactionStatus.FAILED);
                txn.setTransactionNo(vnp_TransactionNo);
                paymentRepository.save(txn);
            }

            return new VnPayIpnResponse("00", "Confirm Success");

        } catch (Exception e) {
            log.error("IPN Exception", e);
            return new VnPayIpnResponse("99", "Unknown Error");
        }
    }

    private void triggerAiIfNotRequiredExtraSteps(DiscTestAttempt attempt, DiscTest discTest) {
        boolean hasHolland = Boolean.TRUE.equals(discTest.getHasHollandTest());
        boolean hasSurvey = discTest.getLinkedSurveyId() != null;

        if (!hasHolland && !hasSurvey) {
            try {
                discAiGenerationService.generateReportAsync(attempt.getId());
                log.info("Triggered AI generation for attempt {} immediately after payment.", attempt.getId());
            } catch (Exception e) {
                log.error("Error triggering AI service: {}", e.getMessage());
            }
        } else {
            log.info("Attempt {} requires extra steps (Holland/Survey). AI generation is skipped for now.", attempt.getId());
        }
    }

    // =================================================================
    // MỚI: THANH TOÁN BẰNG VÍ WALLET
    // =================================================================
    @Override
    @Transactional
    public String processWalletPayment(Long userId, CreatePaymentRequest request) {
        // 1. Lấy thông tin bài Test
        DiscTestAttempt attempt = attemptRepository.findById(request.getDiscAttemptId())
                .orElseThrow(() -> new RuntimeException("Bài test không tồn tại"));

        if (!attempt.getUserId().equals(userId)) throw new RuntimeException("Access Denied");
        if (attempt.getResultLevel() == DiscResultLevel.FULL) throw new RuntimeException("Bài test đã được mở khóa");

        StudentProfiles studentProfile = studentProfileRepository.findByUserId(userId).orElseThrow();
        DiscTest discTest = attempt.getDiscTest();
        BigDecimal originalPrice = (discTest.getPrice() != null) ? discTest.getPrice() : BigDecimal.ZERO;

        // 2. TÍNH TOÁN GIÁ CUỐI CÙNG (Giống hệt luồng VNPAY)
        PriceCalculationResponse priceInfo = clientTestVoucherService.calculatePaymentAmount(userId, originalPrice, request.getVoucherCode());
        BigDecimal finalAmount = priceInfo.getFinalPrice();

        Long referralCodeIdToSave = null;
        if (request.getReferralCode() != null && !request.getReferralCode().isBlank()) {
            User currentUser = userRepository.findById(userId).orElseThrow();
            var refResponse = referralService.validateCode(request.getReferralCode(), null, currentUser);
            if (refResponse.isValid()) {
                finalAmount = finalAmount.subtract(refResponse.getDiscountAmount());
                referralCodeIdToSave = referralCodeRepo.findByCode(request.getReferralCode()).get().getId();
            } else {
                throw new RuntimeException("Mã giới thiệu không hợp lệ");
            }
        }
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) finalAmount = BigDecimal.ZERO;

        // 3. TRỪ TIỀN TRONG VÍ (NẾU SỐ TIỀN > 0)
        if (finalAmount.compareTo(BigDecimal.ZERO) > 0) {
            // Lấy ví (dùng lock để tránh race condition)
            UserWallet wallet = userWalletRepository.findByUserIdWithLock(userId)
                    .orElseThrow(() -> new RuntimeException("Bạn chưa có ví trên hệ thống"));

            if (wallet.getAvailableCredit().compareTo(finalAmount) < 0) {
                throw new RuntimeException("Số dư ví không đủ. Vui lòng nạp thêm hoặc dùng VNPAY.");
            }

            // Trừ tiền và lưu lại
            wallet.setAvailableCredit(wallet.getAvailableCredit().subtract(finalAmount));
            userWalletRepository.save(wallet);

            // Lưu lịch sử giao dịch ví
            WalletTransaction wTx = new WalletTransaction();
            wTx.setWalletId(wallet.getId());
            wTx.setAmount(finalAmount.negate()); // Số âm vì bị trừ
            wTx.setTransactionType(WalletTransactionType.PAYMENT);
            wTx.setReferenceId(attempt.getId());
            wTx.setNote("Thanh toán bài test DISC #" + attempt.getId());
            walletTransactionRepository.save(wTx);
        }

        // 4. MỞ KHÓA BÀI TEST & LƯU LỊCH SỬ THANH TOÁN
        attempt.setResultLevel(DiscResultLevel.FULL);
        attemptRepository.save(attempt);

        String txnRef = "DISC_WALLET_" + attempt.getId() + "_" + System.currentTimeMillis();
        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId)
                .studentId(studentProfile.getId())
                .discTestAttemptId(attempt.getId())
                .transactionType(TransactionType.DISC)
                .amount(finalAmount)
                .originalAmount(originalPrice)
                .voucherId(priceInfo.getVoucherId())
                .status(TransactionStatus.PAID) // PAID LUÔN THAY VÌ PENDING
                .provider("WALLET") // GHI NHẬN LÀ THANH TOÁN VÍ
                .currency("VND")
                .txnRef(txnRef)
                .paymentTime(LocalDateTime.now())
                .referralCodeId(referralCodeIdToSave)
                .build();

        paymentRepository.save(txn);

        if (priceInfo.getVoucherId() != null) {
            recordVoucherUsage(txn); // Trừ lượt dùng voucher
        }
        // 🔥 GỌI HÀM PHÁT THƯỞNG CHO NGƯỜI GIỚI THIỆU NGAY VÀ LUÔN!
        if (referralCodeIdToSave != null) {
            referralService.processReferralSuccess(txn.getId());
        }

        // Phát thưởng referral (nếu có) - Nhớ truyền referralCodeIdToSave vào txn nếu bạn có luồng này
        triggerAiIfNotRequiredExtraSteps(attempt, discTest);

        // Trả về thẳng link kết quả để Frontend redirect
        return frontendUrl + "/disc/result/" + attempt.getId();
    }
}