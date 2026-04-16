package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface CrmAuditLogRepository extends JpaRepository<CrmAuditLog, Long> {
    Page<CrmAuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
    @Query("SELECT a FROM CrmAuditLog a WHERE " +
            "LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%')) AND " +
            "a.actionType LIKE CONCAT('%', :actionType, '%') AND " +
            "(cast(:startDate as timestamp) IS NULL OR a.createdAt >= :startDate) AND " +
            "(cast(:endDate as timestamp) IS NULL OR a.createdAt <= :endDate) " +
            "ORDER BY a.createdAt DESC")
    Page<CrmAuditLog> searchAuditLogs(
            @Param("keyword") String keyword,
            @Param("actionType") String actionType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}
