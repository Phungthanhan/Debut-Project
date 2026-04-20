package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ReferralReward;
import org.example.goalinproject.referral.enums.RewardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReferralRewardRepository extends JpaRepository<ReferralReward, Long> {

    // 1. Tìm reward pending theo thời gian
    // ⚠️ ĐÁNH DẤU CHƯA DÙNG: Scheduler hiện tại của bạn đang quét qua danh sách PaymentTransaction,
    // chứ không quét qua Reward theo thời gian (threshold) nữa. Bạn có thể xóa nếu muốn code sạch.
    @Query("SELECT r FROM ReferralReward r WHERE r.isSettled = false AND r.grantedAt <= :threshold")
    List<ReferralReward> findPendingRewards(@Param("threshold") LocalDateTime threshold);

    // 2. Tổng đã kiếm (Settled) - 🔥 ĐÃ THÊM JOIN ĐỂ LOẠI TRỪ ĐƠN HỦY
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r " +
            "JOIN ReferralEvent e ON r.referralEventId = e.id " +
            "JOIN PaymentTransaction pt ON e.paymentTransactionId = pt.id " +
            "WHERE r.beneficiaryId = :userId AND r.isSettled = true " +
            "AND pt.status NOT IN ('REFUNDED', 'FAILED', 'CANCELLED')")
    BigDecimal sumTotalEarned(@Param("userId") Long userId);

    // 3. Tổng chờ duyệt (Pending) - 🔥 ĐÃ THÊM JOIN ĐỂ LOẠI TRỪ ĐƠN HỦY
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r " +
            "JOIN ReferralEvent e ON r.referralEventId = e.id " +
            "JOIN PaymentTransaction pt ON e.paymentTransactionId = pt.id " +
            "WHERE r.beneficiaryId = :userId AND r.isSettled = false " +
            "AND pt.status NOT IN ('REFUNDED', 'FAILED', 'CANCELLED')")
    BigDecimal sumPendingAmount(@Param("userId") Long userId);

    // 4. Tổng tiền mặt/voucher - 🔥 ĐÃ THÊM JOIN ĐỂ LOẠI TRỪ ĐƠN HỦY
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r " +
            "JOIN ReferralEvent e ON r.referralEventId = e.id " +
            "JOIN PaymentTransaction pt ON e.paymentTransactionId = pt.id " +
            "WHERE r.beneficiaryId = :userId AND r.isSettled = true AND r.rewardType IN :rewardTypes " +
            "AND pt.status NOT IN ('REFUNDED', 'FAILED', 'CANCELLED')")
    BigDecimal sumTotalMonetaryReward(@Param("userId") Long userId, @Param("rewardTypes") List<RewardType> rewardTypes);

    // 5. Tổng điểm uy tín - 🔥 ĐÃ THÊM JOIN ĐỂ LOẠI TRỪ ĐƠN HỦY
    @Query("SELECT COALESCE(SUM(r.rewardValue), 0) FROM ReferralReward r " +
            "JOIN ReferralEvent e ON r.referralEventId = e.id " +
            "JOIN PaymentTransaction pt ON e.paymentTransactionId = pt.id " +
            "WHERE r.beneficiaryId = :userId AND r.rewardType = :rewardType " +
            "AND pt.status NOT IN ('REFUNDED', 'FAILED', 'CANCELLED')")
    BigDecimal sumTotalReputationReward(@Param("userId") Long userId, @Param("rewardType") RewardType rewardType);

    // 6. Lấy tất cả phần thưởng chưa chốt theo loại (Dành cho kế toán duyệt tay)
    // ⚠️ ĐÁNH DẤU CHƯA DÙNG: Bạn đang dùng cơ chế tự động chốt (Auto Settlement) trong Scheduler.
    // Hàm duyệt tay này hiện tại chưa có API Frontend gọi tới.
    List<ReferralReward> findAllByRewardTypeAndIsSettledFalse(RewardType rewardType);

    // 7. Các hàm tìm kiếm cơ bản để lấy List chi tiết hiển thị UI (Đang dùng tốt)
    List<ReferralReward> findByReferralEventIdAndIsSettledFalse(Long referralEventId);

    List<ReferralReward> findByReferralEventId(Long referralEventId);
}