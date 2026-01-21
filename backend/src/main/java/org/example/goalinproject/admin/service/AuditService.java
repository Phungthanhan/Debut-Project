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

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper; // Spring tự động cung cấp cái này để xử lý JSON

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getUserRoleAuditLogs(Long userId, String entity) {
        // 1. Kiểm tra User tồn tại
        if (!userRepository.existsById(userId)) {
            throw new AppException(ErrorCode.USER_NOT_EXISTED);
        }

        // 2. Validate loại entity
        if (!"user_role".equals(entity)) {
            // Tạm thời ném lỗi runtime hoặc tạo ErrorCode riêng
            throw new RuntimeException("Entity type must be 'user_role'");
        }

        // 3. Lấy logs từ DB
        List<AuditLog> logs = auditLogRepository.findByEntityIdAndEntityTypeOrderByCreatedAtDesc(userId, entity);

        // 4. Map sang Response
        return logs.stream().map(log -> {
            // Lấy email an toàn (tránh NullPointerException nếu user admin bị xóa)
            String actorEmail = (log.getActor() != null) ? log.getActor().getEmail() : "Unknown";
            Long actorId = (log.getActor() != null) ? log.getActor().getId() : null;

            return AuditLogResponse.builder()
                    .logId(log.getId())
                    .action(log.getAction())

                    // Parse JSON String thành List
                    .oldValue(parseJsonToList(log.getBeforeData()))
                    .newValue(parseJsonToList(log.getAfterData()))

                    .performedBy(actorId)
                    .performedByEmail(actorEmail) // Đã lấy được email từ bảng Users
                    .performedAt(log.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    // Hàm phụ trợ: Biến chuỗi JSON "[A, B]" thành List Java
    private List<String> parseJsonToList(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            // Dùng Jackson để parse
            // Lưu ý: Nếu JSON trong DB lưu dạng { "roles": ["ADMIN"] } thì cần parse kiểu khác.
            // Ở đây giả định JSON lưu dạng mảng trực tiếp: ["STUDENT", "ADMIN"]
            return objectMapper.readValue(jsonString, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            // Nếu lỗi format (ví dụ lưu text thường), trả về list chứa text đó hoặc rỗng
            return Collections.singletonList(jsonString); // Hoặc return Collections.emptyList();
        }
    }
}
