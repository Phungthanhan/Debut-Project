package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ReferralReward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReferralRewardRepository extends JpaRepository<ReferralReward, Long> {

    // 1. Tìm các reward chưa thanh toán (isSettled = false) và đã đủ ngày "chín" (grantedAt < 7 ngày trước)
    @Query("SELECT r FROM ReferralReward r WHERE r.isSettled = false AND r.grantedAt <= :threshold")
    List<ReferralReward> findPendingRewards(@Param("threshold") LocalDateTime threshold);

    // 2. Tính tổng tiền đã kiếm được (Settled) của 1 user
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r WHERE r.beneficiaryId = :userId AND r.isSettled = true")
    BigDecimal sumTotalEarned(@Param("userId") Long userId);

    // 3. Tính tổng tiền đang chờ duyệt (Pending) của 1 user
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r WHERE r.beneficiaryId = :userId AND r.isSettled = false")
    BigDecimal sumPendingAmount(@Param("userId") Long userId);

    // 🔥 QUERY MỚI: Tính tổng tiền (cho Staff/Student)
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r WHERE r.beneficiaryId = :userId AND r.isSettled = true AND r.rewardType IN ('CASH', 'VOUCHER')")
    BigDecimal sumTotalMonetaryReward(@Param("userId") Long userId);

    // 🔥 QUERY MỚI: Tính tổng điểm uy tín (cho Instructor)
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r WHERE r.beneficiaryId = :userId AND r.rewardType = 'REPUTATION_SCORE'")
    BigDecimal sumTotalReputationReward(@Param("userId") Long userId);
}