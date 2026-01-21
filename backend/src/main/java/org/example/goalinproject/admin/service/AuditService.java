package org.example.goalinproject.admin.service;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.admin.dto.response.AuditLogResponse;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.entity.AuditLog;


import org.example.goalinproject.repository.AuditLogRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getLogsByEntityAndId(String entityType, String entityId) {
        Long idLong;
        try {
            idLong = Long.parseLong(entityId);
        } catch (NumberFormatException e) {
            return new ArrayList<>();
        }
        List<AuditLog> logs = auditLogRepository.findByEntityIdAndEntityTypeOrderByCreatedAtDesc(idLong, entityType);

        return logs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // --- HÀM 2: Lấy Log cho User Role (Logic của bạn) ---
    @Transactional(readOnly = true)
    public List<AuditLogResponse> getUserRoleAuditLogs(Long userId, String entity) {
        if (!userRepository.existsById(userId)) {
            throw new AppException(ErrorCode.USER_NOT_EXISTED);
        }

        if (!"user_role".equals(entity)) {
            throw new RuntimeException("Entity type must be 'user_role'");
        }

        String entityIdStr = String.valueOf(userId);

        List<AuditLog> logs = auditLogRepository.findByEntityIdAndEntityTypeOrderByCreatedAtDesc(userId, entity);

        return logs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // --- Hàm phụ trợ: Map Entity -> DTO (Tách ra để dùng chung cho cả 2 hàm trên) ---
    private AuditLogResponse mapToResponse(AuditLog log) {

        return AuditLogResponse.builder()
                .logId(log.getId())
                .action(log.getAction())
                .details(log.getDetails())
                .performedBy(log.getPerformedBy())
                .performedByEmail(log.getPerformedByEmail())
                .createdAt(log.getCreatedAt())
                .oldValue(parseJsonToList(log.getBeforeData()))
                .newValue(parseJsonToList(log.getAfterData()))
                .build();
    }

    // --- Hàm phụ trợ: Parse JSON ---
    private List<String> parseJsonToList(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(jsonString, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.singletonList(jsonString);
        }
    }

}
