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

    // 1. Lấy danh sách Action (Distinct) để đổ vào Dropdown
    @Query("SELECT DISTINCT a.action FROM AuditLog a")
    List<String> findDistinctActions();

    // 2. Tìm kiếm Audit Log (Dùng Native Query để tránh lỗi ép kiểu)
    // Lưu ý: CAST(:search AS text) để tránh lỗi "could not determine data type"
    @Query(value = "SELECT a.* FROM audit_logs a " +
            "LEFT JOIN users u ON a.actor_user_id = u.id " +
            "WHERE (CAST(:search AS text) IS NULL OR " +
            "       a.entity_type ILIKE CONCAT('%', CAST(:search AS text), '%') OR " +
            "       a.action ILIKE CONCAT('%', CAST(:search AS text), '%') OR " +
            "       u.email ILIKE CONCAT('%', CAST(:search AS text), '%')) " +
            "AND (CAST(:actionType AS text) IS NULL OR a.action = CAST(:actionType AS text)) " +
            "AND (CAST(:fromDate AS timestamp) IS NULL OR a.created_at >= CAST(:fromDate AS timestamp)) " +
            "AND (CAST(:toDate AS timestamp) IS NULL OR a.created_at <= CAST(:toDate AS timestamp)) " +
            "ORDER BY a.created_at DESC",
            countQuery = "SELECT COUNT(a.id) FROM audit_logs a " +
                    "LEFT JOIN users u ON a.actor_user_id = u.id " +
                    "WHERE (CAST(:search AS text) IS NULL OR " +
                    "       a.entity_type ILIKE CONCAT('%', CAST(:search AS text), '%') OR " +
                    "       a.action ILIKE CONCAT('%', CAST(:search AS text), '%') OR " +
                    "       u.email ILIKE CONCAT('%', CAST(:search AS text), '%')) " +
                    "AND (CAST(:actionType AS text) IS NULL OR a.action = CAST(:actionType AS text)) " +
                    "AND (CAST(:fromDate AS timestamp) IS NULL OR a.created_at >= CAST(:fromDate AS timestamp)) " +
                    "AND (CAST(:toDate AS timestamp) IS NULL OR a.created_at <= CAST(:toDate AS timestamp))",
            nativeQuery = true)
    Page<AuditLog> searchLogs(
            @Param("search") String search,
            @Param("actionType") String actionType,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );

    // Tìm lịch sử của một đối tượng cụ thể (ví dụ user_id = 1, type = user_role)
    // Sắp xếp giảm dần theo ngày tạo (mới nhất lên đầu)
    List<AuditLog> findAllByOrderByCreatedAtDesc();
    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, Long entityId);
}
