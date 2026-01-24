package org.example.goalinproject.system_governance.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.AuditLog;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.AuditLogRepository;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.system_governance.service.AuditLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void logAction(String action, String targetEntity, Long entityId, Object oldVal, Object newVal) {
        try {
            Long actorId = null;
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            // [DEBUG]
            if (auth != null && auth.isAuthenticated()) {
                Object principal = auth.getPrincipal();
                     if (principal instanceof Jwt) {
                    Jwt jwt = (Jwt) principal;
                    Long userIdFromToken = jwt.getClaim("userId");
                    if (userIdFromToken != null) {
                        actorId = userIdFromToken;
                    } else {
                        String email = jwt.getSubject();
                        if (email != null) {
                            var user = userRepository.findByEmail(email).orElse(null);
                            if (user != null) actorId = user.getId();
                        }
                    }
                }
                else if (principal instanceof UserDetails) {
                    // Trường hợp 3: UserDetails mặc định
                    String email = ((UserDetails) principal).getUsername();
                    User user = userRepository.findByEmail(email).orElse(null);
                    if (user != null) {
                        actorId = user.getId();
                    }
                }
            }

            // Convert data sang JSON
            String beforeData = oldVal != null ? objectMapper.writeValueAsString(oldVal) : null;
            String afterData = newVal != null ? objectMapper.writeValueAsString(newVal) : null;

            AuditLog log = AuditLog.builder()
                    .actorUserId(actorId)
                    .action(action)
                    .entityType(targetEntity)
                    .entityId(entityId)
                    .beforeData(beforeData)
                    .afterData(afterData)
                    .build();

            auditLogRepository.save(log);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<String> getAllActionTypes() {
        return auditLogRepository.findDistinctActions();
    }

    @Override
    public ResponseObject<?> getAuditLogs(String search, String action, LocalDate fromDate, LocalDate toDate, int page, int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        LocalDateTime fromDateTime = (fromDate != null) ? fromDate.atStartOfDay() : null;
        LocalDateTime toDateTime = (toDate != null) ? toDate.atTime(23, 59, 59) : null;

        Page<AuditLog> logs = auditLogRepository.searchLogs(search, action, fromDateTime, toDateTime, pageable);

        Page<Map<String, Object>> response = logs.map(log -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", log.getId());
            map.put("createdAt", log.getCreatedAt());
            map.put("action", log.getAction());

            String target = log.getEntityType();
            if (log.getEntityId() != null);
            map.put("targetEntity", target);

            map.put("beforeData", log.getBeforeData());
            map.put("afterData", log.getAfterData());

            // Xử lý Email và Role
            String email = "Hệ thống";
            String roleName = "System"; // Mặc định là System nếu không có user

            User user = log.getActor(); // Lấy user từ quan hệ @ManyToOne

            // Nếu không join được nhưng có ID, thử tìm thủ công (Fallback)
            if (user == null && log.getActorUserId() != null) {
                user = userRepository.findById(log.getActorUserId()).orElse(null);
            }

            if (user != null) {
                email = user.getEmail();

                // 🔥 LẤY ROLE TỪ DB
                // Giả sử User có quan hệ getRoles() trả về Set<Role>
                if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                    // Lấy tên role đầu tiên tìm thấy
                    roleName = user.getRoles().iterator().next().getName();
                } else {
                    roleName = "Unknown";
                }
            }

            map.put("actorEmail", email);
            map.put("actorRole", roleName); // 🔥 Gửi thêm trường này về FE

            return map;
        });

        return new ResponseObject<>(response, HttpStatus.OK, "Success");
    }
}