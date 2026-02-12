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

    // 1. Tìm reward pending
    @Query("SELECT r FROM ReferralReward r WHERE r.isSettled = false AND r.grantedAt <= :threshold")
    List<ReferralReward> findPendingRewards(@Param("threshold") LocalDateTime threshold);

    // 2. Tổng đã kiếm (Settled)
    // 🔥 Fix: beneficiaryId -> beneficiaryUserId
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r WHERE r.beneficiaryId = :userId AND r.isSettled = true")
    BigDecimal sumTotalEarned(@Param("userId") Long userId);

    // 3. Tổng chờ duyệt (Pending)
    // 🔥 Fix: beneficiaryUserId
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r WHERE r.beneficiaryId = :userId AND r.isSettled = false")
    BigDecimal sumPendingAmount(@Param("userId") Long userId);

    // 4. Tổng tiền mặt/voucher
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r WHERE r.beneficiaryId = :userId AND r.isSettled = true AND r.rewardType IN ('CASH', 'VOUCHER')")
    BigDecimal sumTotalMonetaryReward(@Param("userId") Long userId);

    // 5. Tổng điểm uy tín
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r WHERE r.beneficiaryId = :userId AND r.rewardType = 'REPUTATION_SCORE'")
    BigDecimal sumTotalReputationReward(@Param("userId") Long userId);
}