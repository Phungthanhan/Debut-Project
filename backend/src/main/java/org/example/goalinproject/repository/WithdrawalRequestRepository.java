package org.example.goalinproject.repository;

import org.example.goalinproject.coaching_group.enums.WithdrawalStatus;
import org.example.goalinproject.entity.WithdrawalRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WithdrawalRequestRepository extends JpaRepository<WithdrawalRequest, Long> {
    List<WithdrawalRequest> findAllByOrderByCreatedAtDesc();

    List<WithdrawalRequest> findByStatus(WithdrawalStatus status);

    // Lấy theo trạng thái (Ví dụ: Chỉ lấy PENDING), mới nhất lên đầu
    List<WithdrawalRequest> findByStatusOrderByCreatedAtDesc(WithdrawalStatus status);
    @Query("SELECT w FROM WithdrawalRequest w WHERE w.createdAt >= :start AND w.createdAt <= :end ORDER BY w.createdAt DESC")
    List<WithdrawalRequest> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // Đếm xem STK này có nằm ở bao nhiêu Ví khác nhau (Check trùng STK/Clone tài khoản)
    @Query("SELECT COUNT(DISTINCT w.walletId) FROM WithdrawalRequest w WHERE w.accountNumber = :accountNumber")
    int countDistinctWalletsByAccountNumber(@Param("accountNumber") String accountNumber);
}
