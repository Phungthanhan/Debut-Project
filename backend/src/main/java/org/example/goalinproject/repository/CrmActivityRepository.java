package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;

@Repository
public interface CrmActivityRepository extends JpaRepository<CrmActivity, Long> {
    List<CrmActivity> findByLeadIdOrderByCreatedAtDesc(Long leadId);

    boolean existsByLeadIdAndActivityTypeAndContentContaining(Long leadId, String activityType, String contentSearch);

    @Query(value = "SELECT COUNT(*) FROM crm_activities WHERE created_by = :userId AND DATE(created_at) = :targetDate", nativeQuery = true)
    long countActivitiesToday(@Param("userId") Long userId, @Param("targetDate") java.time.LocalDate targetDate);

    @Query("SELECT a FROM CrmActivity a WHERE a.createdBy = :userId AND a.createdAt >= :startOfDay AND a.createdAt < :endOfDay ORDER BY a.createdAt DESC")
    List<CrmActivity> findActivitiesToday(Long userId, LocalDateTime startOfDay, LocalDateTime endOfDay);

}