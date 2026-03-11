// frontend/src/main/java/org/example/goalinproject/finance/service/impl/StudentFinanceServiceImpl.java
package org.example.goalinproject.finance.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.finance.dto.StudentTransactionDto;
import org.example.goalinproject.finance.repository.StudentPaymentRepository;
import org.example.goalinproject.finance.service.StudentFinanceService;
import org.example.goalinproject.promotion.enums.TransactionStatus; // 🔥 IMPORT ENUM
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentFinanceServiceImpl implements StudentFinanceService {

    private final StudentPaymentRepository paymentRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<StudentTransactionDto> getMySuccessfulTransactions(Long userId, Pageable pageable) {
        // 🔥 Truyền thẳng Enum thay vì chuỗi String
        Page<PaymentTransaction> transactions = paymentRepository
                .findByUserIdAndStatusOrderByPaymentTimeDesc(userId, TransactionStatus.PAID, pageable);
        return transactions.map(this::mapToDto);
    }

    private StudentTransactionDto mapToDto(PaymentTransaction txn) {
        return StudentTransactionDto.builder()
                .transactionNo(txn.getTransactionNo() != null ? txn.getTransactionNo() : txn.getTxnRef())
                .amount(txn.getAmount())
                .originalAmount(txn.getOriginalAmount() != null ? txn.getOriginalAmount() : txn.getAmount())
                .currency(txn.getCurrency() != null ? txn.getCurrency() : "VND")
                .paymentTime(txn.getPaymentTime() != null ? txn.getPaymentTime() : txn.getCreatedAt())
                .transactionType(txn.getTransactionType() != null ? txn.getTransactionType().name() : "UNKNOWN")
                .serviceName(generateFriendlyServiceName(txn))
                .build();
    }

    private String generateFriendlyServiceName(PaymentTransaction txn) {
        if (txn.getTransactionType() == null) return "Dịch vụ Goalin";
        return switch (txn.getTransactionType().name()) {
            case "DISC" -> "Báo cáo Giải mã bản thân (DISC)";
            case "CLASS" -> "Học phí Khóa học Công khai";
            case "COACHING_1_1" -> "Lịch Trình Coaching 1:1";
            case "WORKSHOP" -> "Vé tham dự Workshop";
            default -> "Dịch vụ Goalin";
        };
    }
}