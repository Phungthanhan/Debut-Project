package org.example.goalinproject.admin.service.impl;


import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.admin.dto.response.AuditLogResponse;
import org.example.goalinproject.admin.service.AuditService;
import org.example.goalinproject.entity.AuditLog;


import org.example.goalinproject.repository.AuditLogRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditServiceIMPL implements AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Async // Quan trọng: Chạy bất đồng bộ để không làm chậm chức năng chính
    public void saveAuditLog(Long actorUserId, String entityType, Long entityId, String action, Object beforeData, Object afterData) {
        try {
            String beforeJson = (beforeData != null) ? objectMapper.writeValueAsString(beforeData) : null;
            String afterJson = (afterData != null) ? objectMapper.writeValueAsString(afterData) : null;

            AuditLog log = new AuditLog();
            log.setActorUserId(actorUserId);
            log.setEntityType(entityType);
            log.setEntityId(entityId);
            log.setAction(action);

            // Chuyển Object thành JSON String/Node để lưu vào cột jsonb
            if (beforeData != null) {
                log.setBeforeData(objectMapper.writeValueAsString(beforeData));
            }
            if (afterData != null) {
                log.setAfterData(objectMapper.writeValueAsString(afterData));
            }

            // Thời gian created_at thường được tự động set bởi JPA (@CreatedDate) hoặc Database

            auditLogRepository.save(log);

        } catch (Exception e) {
            // Nên log lỗi ra console/file chứ không ném exception làm chết luồng chính
            System.err.println("Lỗi khi lưu Audit Log: " + e.getMessage());
        }
    }

    @Override
    public List<AuditLogResponse> getAuditLogsByUser(Long userId) {
        // Lấy danh sách log từ DB
        List<AuditLog> logs = auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc("USER", userId);

        // Map sang DTO và chỉ giữ lại cột action (kèm ID và thời gian để sắp xếp)
        return logs.stream().map(log -> AuditLogResponse.builder()
                        .logId(log.getId())
                        .action(log.getAction()) // Đây là cột duy nhất bạn muốn hiển thị
                        .createdAt(log.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
    @Override
    public List<AuditLogResponse> getAllAuditLogs() {
        // Lấy tất cả log sắp xếp theo thời gian mới nhất
        return auditLogRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(log -> AuditLogResponse.builder()
                        .logId(log.getId())
                        .action(log.getAction())
                        .createdAt(log.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
}
