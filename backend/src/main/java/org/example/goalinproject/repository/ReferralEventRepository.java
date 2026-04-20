package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ReferralEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReferralEventRepository extends JpaRepository<ReferralEvent, Long> {

    // 🔥 FIX: Đổi tên hàm cho khớp với Entity (referrerId)
    List<ReferralEvent> findByReferrerIdOrderByCreatedAtDesc(Long referrerId);

    // 🔥 FIX: Đổi tên hàm cho khớp (referrerId, refereeId)
    boolean existsByReferrerIdAndRefereeId(Long referrerId, Long refereeId);

    // Query JPQL này đã đúng field name, giữ nguyên
    @Query("SELECT COUNT(e) FROM ReferralEvent e WHERE e.referrerId = :referrerId AND e.createdAt >= :startDate AND e.createdAt <= :endDate")
    Long countByReferrerAndDateRange(@Param("referrerId") Long referrerId,
                                     @Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate);

    List<ReferralEvent> findByPaymentTransactionId(Long paymentTransactionId);
}