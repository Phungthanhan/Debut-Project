package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;

@Repository
public interface CrmActivityRepository extends JpaRepository<CrmActivity, Long> {
    List<CrmActivity> findByLeadIdOrderByCreatedAtDesc(Long leadId);

    boolean existsByLeadIdAndActivityTypeAndContentContaining(Long leadId, String activityType, String contentSearch);

    @Query("SELECT COUNT(a) FROM CrmActivity a WHERE a.createdBy = :userId AND a.createdAt >= :startOfDay AND a.createdAt < :endOfDay")
    long countActivitiesToday(Long userId, LocalDateTime startOfDay, LocalDateTime endOfDay);

    @Query("SELECT a FROM CrmActivity a WHERE a.createdBy = :userId AND a.createdAt >= :startOfDay AND a.createdAt < :endOfDay ORDER BY a.createdAt DESC")
    List<CrmActivity> findActivitiesToday(Long userId, LocalDateTime startOfDay, LocalDateTime endOfDay);
}