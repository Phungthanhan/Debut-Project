package org.example.goalinproject.repository;

import org.example.goalinproject.enrollment.enums.PaymentStatus;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    // ✅ ĐÚNG: Tìm theo User ID
    boolean existsByUserIdAndStatus(Long userId, TransactionStatus status);

    // Tìm lịch sử giao dịch của user
    Page<PaymentTransaction> findByUserId(Long userId, Pageable pageable);

    // Tìm theo mã đơn hàng (để xử lý IPN VNPAY)
    Optional<PaymentTransaction> findByTxnRef(String txnRef);

    long countByCoachingSessionIdAndStudentIdAndStatus(Long CoachingSessionId, Long studentId, TransactionStatus status);

    // 🔥 HÀM MỚI: Tìm theo coachingSessionId thay vì classId
    Optional<PaymentTransaction> findFirstByCoachingSessionIdAndUserIdAndTransactionTypeAndStatus(
            Long coachingSessionId,
            Long userId,
            TransactionType transactionType,
            TransactionStatus status
    );
    Optional<PaymentTransaction> findFirstByCoachingSessionIdAndStudentIdAndTransactionTypeAndStatus(
            Long coachingSessionId,
            Long userId,
            TransactionType transactionType,
            TransactionStatus status
    );

    @Query("SELECT p FROM PaymentTransaction p WHERE p.txnRef = :code OR p.transactionNo = :code")
    Optional<PaymentTransaction> findByTxnRefOrTransactionNo(@Param("code") String code);
    // 🔥 HÀM MỚI: Dành cho việc Hủy / Hoàn tiền Coaching 1-1 (Tìm giao dịch PAID mới nhất)
    Optional<PaymentTransaction> findFirstByCoachingSessionIdAndStudentIdAndStatusOrderByCreatedAtDesc(
            Long coachingSessionId,
            Long studentId,
            TransactionStatus status
    );
    // Tìm giao dịch thanh toán thành công gần nhất của user cho 1 lớp cụ thể
    Optional<PaymentTransaction> findFirstByUserIdAndClassIdAndStatusOrderByCreatedAtDesc(
            Long userId,
            Long classId,
            TransactionStatus status
    );

    @Query("SELECT DISTINCT pt FROM PaymentTransaction pt " +
            "JOIN ReferralEvent re ON pt.id = re.paymentTransactionId " +
            "JOIN ReferralReward rw ON re.id = rw.referralEventId " +
            "WHERE rw.isSettled = false")
    List<PaymentTransaction> findTransactionsWithPendingRewards();

    List<PaymentTransaction> findByUserIdAndStatus(Long userId, TransactionStatus status);
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.voucherId = :voucherId AND pt.status = org.example.goalinproject.promotion.enums.TransactionStatus.PAID")
    Page<PaymentTransaction> findUsagesByVoucherId(@Param("voucherId") Long voucherId, Pageable pageable);
}


