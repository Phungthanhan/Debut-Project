package org.example.goalinproject.repository;

import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    // Lấy giao dịch DISC mới nhất của User này cho bài test này
    Optional<PaymentTransaction> findTopByUserIdAndDiscTestAttemptIdOrderByCreatedAtDesc(Long userId, Long attemptId);

    // ✅ ĐÚNG: Tìm theo User ID
    boolean existsByUserIdAndStatus(Long userId, TransactionStatus status);

    // Tìm lịch sử giao dịch của user
    Page<PaymentTransaction> findByUserId(Long userId, Pageable pageable);

    // Tìm theo mã đơn hàng (để xử lý IPN VNPAY)
    Optional<PaymentTransaction> findByTxnRef(String txnRef);
}
