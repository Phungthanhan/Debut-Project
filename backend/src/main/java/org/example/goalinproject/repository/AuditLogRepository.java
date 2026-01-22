package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Tìm lịch sử của một đối tượng cụ thể (ví dụ user_id = 1, type = user_role)
    // Sắp xếp giảm dần theo ngày tạo (mới nhất lên đầu)
    List<AuditLog> findAllByOrderByCreatedAtDesc();
    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, Long entityId);
}
