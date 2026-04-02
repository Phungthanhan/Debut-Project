package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateExpLog;
import org.example.goalinproject.lms.dto.response.LeaderboardResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AffiliateExpLogRepository extends JpaRepository<AffiliateExpLog, Long> {
    // 🔥 SỬA CHỮ 'request' THÀNH 'response' Ở ĐOẠN 'new org.example.goalinproject.lms.dto.response...'
    @Query("SELECT new org.example.goalinproject.lms.dto.response.LeaderboardResponse(p.userId, p.fullName, SUM(e.expAmount)) " +
            "FROM AffiliateExpLog e JOIN AffiliateProfile p ON e.userId = p.userId " +
            "WHERE e.createdAt >= :startDate " +
            "GROUP BY p.userId, p.fullName " +
            "ORDER BY SUM(e.expAmount) DESC")
    List<LeaderboardResponse> getTopUsersByDateRange(@Param("startDate") LocalDateTime startDate, Pageable pageable);
}