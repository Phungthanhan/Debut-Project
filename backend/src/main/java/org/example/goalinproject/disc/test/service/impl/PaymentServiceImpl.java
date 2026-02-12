package org.example.goalinproject.disc.test.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.disc.enums.DiscResultLevel;
import org.example.goalinproject.disc.test.dto.response.PaymentStatusResponse;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.disc.test.service.DiscAiGenerationService;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.promotion.enums.TransactionStatus; // Enum status
import org.example.goalinproject.entity.DiscTestAttempt;
import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.repository.DiscTestAttemptRepository;
import org.example.goalinproject.repository.PaymentTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl { // Bạn có thể implements Interface nếu muốn

    private final PaymentTransactionRepository paymentRepository;
    private final DiscTestAttemptRepository attemptRepository;
    private final DiscAiGenerationService discAiGenerationService; // Để trigger AI

    // API 19: Tạo đơn hàng giả lập
    @Transactional
    public PaymentTransactionResponse createMockPurchase(Long userId, Long resultId) {
        // 1. Validate bài test
        DiscTestAttempt attempt = attemptRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Test attempt not found"));

        if (!attempt.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized Access");
        }

        // 2. Tạo giao dịch PENDING
        PaymentTransaction trans = PaymentTransaction.builder()
                .userId(userId)
                .discTestAttemptId(resultId)
                .amount(new BigDecimal("99000")) // Giá giả định
                .transactionType(TransactionType.DISC)
                .provider("MOCK_GATEWAY")
                .status(TransactionStatus.PENDING)
                .build();

        paymentRepository.save(trans);

        return PaymentTransactionResponse.builder()
                .transactionId(trans.getId())
                .status(trans.getStatus().toString())
                .mockMessage("Hệ thống đang xử lý thanh toán (Giả lập đợi 10s)...")
                .build();
    }

    // API 20: Check trạng thái (Kèm logic Auto-Success)
    @Transactional
    public PaymentStatusResponse checkPaymentStatus(Long userId, Long resultId) {
        // 1. Tìm giao dịch mới nhất của bài test này
        PaymentTransaction trans = paymentRepository.findTopByUserIdAndDiscTestAttemptIdOrderByCreatedAtDesc(userId, resultId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch nào"));

        boolean isPaid = false;

        // 2. LOGIC GIẢ LẬP: Nếu Pending + Đã qua 10 giây -> Tự động thành công
        if (trans.getStatus() == TransactionStatus.PENDING) {
            // Tính khoảng thời gian từ lúc tạo đến giờ
            // Lưu ý: createdAt trong DB là timestamp, JPA map về LocalDateTime
            // Nếu createdAt bị null do @Insertable=false, bạn cần reload entity hoặc set thủ công lúc create.
            // Để chắc ăn, ta so sánh thời gian hiện tại trừ đi 10s

            // Fix nhanh: Lấy time từ DB (Nếu Entity config đúng thì getCreatedAt sẽ có giá trị)
            LocalDateTime createTime = trans.getCreatedAt();
            if (createTime == null) createTime = LocalDateTime.now().minusSeconds(1); // Fallback

            long secondsDiff = Duration.between(createTime, LocalDateTime.now()).getSeconds();

            if (secondsDiff > 10) {
                log.info(">>> Giao dịch {} đã treo quá 10s -> Auto Success!", trans.getId());

                // A. Update Transaction -> PAID
                trans.setStatus(TransactionStatus.PAID);
                paymentRepository.save(trans);

                // B. Update Bài test -> FULL (Unlock)
                DiscTestAttempt attempt = attemptRepository.findById(resultId).orElseThrow();
                attempt.setResultLevel(DiscResultLevel.FULL);
                attemptRepository.save(attempt);

                // C. TRIGGER AI (Quan trọng)
                discAiGenerationService.generateReportAsync(resultId);

                isPaid = true;
            }
        } else if (trans.getStatus() == TransactionStatus.PAID) {
            isPaid = true;
        }

        return PaymentStatusResponse.builder()
                .status(trans.getStatus().toString())
                .isPaid(isPaid)
                .build();
    }
}