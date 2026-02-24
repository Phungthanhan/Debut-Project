package org.example.goalinproject.disc.test.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.payment.vnpay.service.VnPayService;
import org.example.goalinproject.disc.enums.DiscResultLevel;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.disc.test.service.ClientDiscTestService;
import org.example.goalinproject.disc.test.service.DiscAiGenerationService; // Import Service AI
import org.example.goalinproject.disc.test.service.PaymentService;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.entity.DiscTest;
import org.example.goalinproject.entity.DiscTestAttempt;
import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.repository.DiscTestAttemptRepository;
import org.example.goalinproject.repository.PaymentTransactionRepository;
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

    // 🔥 Inject Service AI để trigger sau khi thanh toán
    private final DiscAiGenerationService discAiGenerationService;
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    // =================================================================
    // 1. TẠO URL THANH TOÁN CHO DISC
    // =================================================================
    @Override
    @Transactional
    public PaymentTransactionResponse createDiscPaymentUrl(Long userId, Long resultId, String clientIp) {
        // [A] Validate Data
        DiscTestAttempt attempt = attemptRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Test attempt not found"));

        if (!attempt.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized Access");
        }

        if (attempt.getResultLevel() == DiscResultLevel.FULL) {
            throw new RuntimeException("Bài test này đã được mở khóa toàn bộ.");
        }

        // [B] Lấy giá tiền
        DiscTest discTest = attempt.getDiscTest();
        BigDecimal amount = (discTest.getPrice() != null) ? discTest.getPrice() : BigDecimal.ZERO;

        // Nếu Free -> Mở luôn
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            attempt.setResultLevel(DiscResultLevel.FULL);
            attemptRepository.save(attempt);

            // Trigger AI luôn vì free cũng cần báo cáo
            discAiGenerationService.generateReportAsync(resultId);

            return PaymentTransactionResponse.builder().status("FREE_UNLOCKED").build();
        }

        // [C] Tạo Transaction
        String txnRef = "DISC_" + resultId + "_" + System.currentTimeMillis();

        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId)
                .discTestAttemptId(resultId)
                .transactionType(TransactionType.DISC)
                .amount(amount)
                .originalAmount(amount)
                .status(TransactionStatus.PENDING)
                .provider("VNPAY")
                .currency("VND")
                .txnRef(txnRef)
                .build();

        paymentRepository.save(txn);

        String discReturnUrl = frontendUrl + "/disc/payment-result";

        // [D] Tạo URL VNPAY
        String paymentUrl = vnPayService.createPaymentUrl(amount.longValue(), txnRef, clientIp, discReturnUrl);

        return PaymentTransactionResponse.builder()
                .transactionId(txn.getId())
                .status(txn.getStatus().toString())
                .paymentUrl(paymentUrl)
                .build();
    }

    // =================================================================
    // 2. XỬ LÝ CALLBACK TỪ VNPAY (QUAN TRỌNG NHẤT)
    // =================================================================
    @Override
    @Transactional
    public PaymentTransactionResponse handleDiscPaymentCallback(HttpServletRequest request) {
        // [A] Validate Checksum
        if (!vnPayService.validateSignature(request)) {
            log.error("VNPAY Checksum Failed for IP: {}", request.getRemoteAddr());
            throw new RuntimeException("Invalid Signature");
        }

        String vnp_TxnRef = request.getParameter("vnp_TxnRef");
        String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
        String vnp_TransactionNo = request.getParameter("vnp_TransactionNo");
        String vnp_BankCode = request.getParameter("vnp_BankCode");

        // [B] Tìm Transaction
        PaymentTransaction txn = paymentRepository.findByTxnRef(vnp_TxnRef)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // Validate đúng loại transaction
        if (txn.getTransactionType() != TransactionType.DISC) {
            throw new RuntimeException("Wrong Transaction Type");
        }

        // Nếu đã PAID rồi thì return luôn (tránh xử lý trùng)
        if (txn.getStatus() == TransactionStatus.PAID) {
            return PaymentTransactionResponse.builder()
                    .transactionId(txn.getId())
                    .status("PAID")
                    .mockMessage("Giao dịch đã hoàn tất trước đó")
                    .build();
        }

        // [C] Xử lý kết quả trả về
        if ("00".equals(vnp_ResponseCode)) {
            // === THÀNH CÔNG (PAID) ===
            log.info("Thanh toán thành công: {}", vnp_TxnRef);

            // 1. Update Transaction
            txn.setStatus(TransactionStatus.PAID);
            txn.setPaymentTime(LocalDateTime.now());
            txn.setTransactionNo(vnp_TransactionNo);
            txn.setBankCode(vnp_BankCode);
            paymentRepository.save(txn);

            // 2. Update Attempt -> UNLOCK (Giao hàng)
            DiscTestAttempt attempt = attemptRepository.findById(txn.getDiscTestAttemptId())
                    .orElseThrow(() -> new RuntimeException("Data Integrity Error: Attempt not found"));

            attempt.setResultLevel(DiscResultLevel.FULL); // 🔥 Mở khóa
            attemptRepository.save(attempt);

            // 3. Trigger AI (Async)
            // Vì đã thanh toán xong, ta gọi AI generate báo cáo chi tiết
            try {
                discAiGenerationService.generateReportAsync(attempt.getId()); // 🔥 Trigger AI
                log.info("Triggered AI generation for attempt {}", attempt.getId());
            } catch (Exception e) {
                // Lưu ý: Nếu AI lỗi, transaction vẫn phải coi là thành công (PAID)
                // User có thể retry generate sau, không được rollback tiền.
                log.error("Error triggering AI service: {}", e.getMessage());
            }

            return PaymentTransactionResponse.builder()
                    .transactionId(txn.getId())
                    .status("PAID")
                    .mockMessage("Thanh toán thành công. Đang tạo báo cáo chi tiết...")
                    .build();

        } else {
            // === THẤT BẠI (FAILED) ===
            log.warn("Thanh toán thất bại: {}", vnp_TxnRef);

            txn.setStatus(TransactionStatus.FAILED);
            txn.setTransactionNo(vnp_TransactionNo);
            paymentRepository.save(txn);

            throw new RuntimeException("Payment Failed/Cancelled by User");
        }
    }

    // Trong PaymentServiceImpl.java

    // =================================================================
    // 3. XỬ LÝ IPN (Server-to-Server) - BẮT BUỘC PHẢI CÓ
    // =================================================================
    @Override
    @Transactional
    public VnPayIpnResponse processDiscIpn(HttpServletRequest request) {
        try {
            // 1. Validate Checksum (Quan trọng nhất)
            if (!vnPayService.validateSignature(request)) {
                return new VnPayIpnResponse("97", "Invalid Checksum");
            }

            // 2. Lấy tham số
            String vnp_TxnRef = request.getParameter("vnp_TxnRef");
            String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
            String vnp_Amount = request.getParameter("vnp_Amount"); // Đơn vị: VND * 100
            String vnp_TransactionNo = request.getParameter("vnp_TransactionNo");
            String vnp_BankCode = request.getParameter("vnp_BankCode");

            // 3. Tìm giao dịch trong DB
            PaymentTransaction txn = paymentRepository.findByTxnRef(vnp_TxnRef).orElse(null);

            // Kiểm tra tồn tại
            if (txn == null) {
                return new VnPayIpnResponse("01", "Order not found");
            }

            // Kiểm tra số tiền (Chống hack sửa amount trên URL)
            long vnpAmount = Long.parseLong(vnp_Amount) / 100;
            if (vnpAmount != txn.getAmount().longValue()) {
                return new VnPayIpnResponse("04", "Invalid Amount");
            }

            // Kiểm tra trạng thái (Nếu đã xử lý rồi thì báo OK luôn)
            if (txn.getStatus() == TransactionStatus.PAID) {
                return new VnPayIpnResponse("02", "Order already confirmed");
            }

            // 4. Xử lý kết quả
            if ("00".equals(vnp_ResponseCode)) {
                // === SUCCESS ===
                log.info("IPN DISC Success: {}", vnp_TxnRef);

                // A. Update Transaction
                txn.setStatus(TransactionStatus.PAID);
                txn.setPaymentTime(LocalDateTime.now());
                txn.setTransactionNo(vnp_TransactionNo);
                txn.setBankCode(vnp_BankCode);
                paymentRepository.save(txn);

                // B. Update Attempt -> UNLOCK
                if (txn.getDiscTestAttemptId() != null) {
                    DiscTestAttempt attempt = attemptRepository.findById(txn.getDiscTestAttemptId())
                            .orElse(null);
                    if (attempt != null) {
                        attempt.setResultLevel(DiscResultLevel.FULL);
                        attemptRepository.save(attempt);

                        // C. Trigger AI (Async)
                        try {
                            discAiGenerationService.generateReportAsync(attempt.getId());
                        } catch (Exception e) {
                            log.error("IPN Trigger AI Failed: {}", e.getMessage());
                        }
                    }
                }
            } else {
                // === FAILED ===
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
}