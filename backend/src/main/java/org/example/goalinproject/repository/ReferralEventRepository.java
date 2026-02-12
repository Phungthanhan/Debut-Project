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
    // Lấy danh sách leads của 1 người giới thiệu
    List<ReferralEvent> findByReferrerIdOrderByCreatedAtDesc(Long referrerId);

    // Check xem user A đã từng được user B giới thiệu chưa (tránh spam reward)
    boolean existsByReferrerIdAndRefereeId(Long referrerId, Long refereeId);
    @Query("SELECT COUNT(e) FROM ReferralEvent e WHERE e.referrerId = :referrerId AND e.createdAt >= :startDate AND e.createdAt <= :endDate")
    Long countByReferrerAndDateRange(@Param("referrerId") Long referrerId,
                                     @Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate);
}