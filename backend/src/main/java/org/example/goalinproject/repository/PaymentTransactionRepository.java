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
    // Lấy giao dịch DISC mới nhất của User này cho bài test này
    Optional<PaymentTransaction> findTopByUserIdAndDiscTestAttemptIdOrderByCreatedAtDesc(Long userId, Long attemptId);

    // ✅ ĐÚNG: Tìm theo User ID
    boolean existsByUserIdAndStatus(Long userId, TransactionStatus status);

    // Tìm lịch sử giao dịch của user
    Page<PaymentTransaction> findByUserId(Long userId, Pageable pageable);

    // Tìm theo mã đơn hàng (để xử lý IPN VNPAY)
    Optional<PaymentTransaction> findByTxnRef(String txnRef);

    long countByClassIdAndStudentId(@Param("classId") Long classId,
                                    @Param("studentId") Long studentId);

    Optional<PaymentTransaction> findByClassIdAndStudentId(@Param("classId") Long classId,
                                                           @Param("studentId") Long studentId);
    @Query("SELECT p FROM PaymentTransaction p WHERE p.classId = :classId AND p.studentId = :studentProfileId AND p.status = :status ORDER BY p.createdAt DESC LIMIT 1")
    Optional<PaymentTransaction> findFirstByClassIdAndStudentIdAndStatusOrderByCreatedAtDesc(
            @Param("classId") Long classId,
            @Param("studentProfileId") Long studentProfileId,
            @Param("status") String status
    );
    @Query("SELECT p FROM PaymentTransaction p WHERE p.studentId = :userId ORDER BY p.createdAt DESC")
    List<PaymentTransaction> findByStudentUserIdOrderByCreatedAtDesc(Long userId);

    long countByClassIdAndStudentIdAndStatus(Long classId, Long studentId, TransactionStatus status);

    long countByCoachingSessionIdAndStudentIdAndStatus(Long CoachingSessionId, Long studentId, TransactionStatus status);

    boolean existsByUserIdAndVoucherIdAndStatus(Long userId, Long voucherId, TransactionStatus status);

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
}


