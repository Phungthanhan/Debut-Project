package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {


    @Query("SELECT a FROM AuditLog a " +
            "LEFT JOIN a.actor u " +
            "WHERE " +
            "(:action IS NULL OR :action = '' OR a.action = :action) " +
            "AND (a.createdAt >= COALESCE(:fromDate, a.createdAt)) " +
            "AND (a.createdAt <= COALESCE(:toDate, a.createdAt)) " +
            "AND (:search IS NULL OR :search = '' OR " +
            "   lower(a.action) LIKE lower(concat('%', :search, '%')) OR " +
            "   lower(CAST(a.entityType AS string)) LIKE lower(concat('%', CAST(:search AS string), '%')) OR " +
            "   lower(u.email) LIKE lower(concat('%', :search, '%'))" +
            ")")
    Page<AuditLog> searchLogs(@Param("search") String search,
                              @Param("action") String action,
                              @Param("fromDate") LocalDateTime fromDate,
                              @Param("toDate") LocalDateTime toDate,
                              Pageable pageable);

    @Query("SELECT DISTINCT a.action FROM AuditLog a WHERE a.action IS NOT NULL ORDER BY a.action")
    List<String> findDistinctActions();
}