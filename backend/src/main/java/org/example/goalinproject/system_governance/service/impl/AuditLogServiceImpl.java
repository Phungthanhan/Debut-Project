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

            if (auth != null && auth.isAuthenticated()) {
                Object principal = auth.getPrincipal();

                if (principal instanceof Jwt) {
                    Jwt jwt = (Jwt) principal;
                    Object userIdClaim = jwt.getClaims().get("userId");
                    if (userIdClaim instanceof Long) {
                        actorId = (Long) userIdClaim;
                    } else if (userIdClaim instanceof Integer) {
                        actorId = ((Integer) userIdClaim).longValue();
                    }

                    if (actorId == null) {
                        String email = jwt.getSubject();
                        if (email != null) {
                            var user = userRepository.findByEmail(email).orElse(null);
                            if (user != null) actorId = user.getId();
                        }
                    }
                }
                else if (principal instanceof UserDetails) {
                    String email = ((UserDetails) principal).getUsername();
                    User user = userRepository.findByEmail(email).orElse(null);
                    if (user != null) {
                        actorId = user.getId();
                    }
                }
            }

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

        // 1. Xử lý chuỗi rỗng
        if (search != null && search.trim().isEmpty()) search = null;
        if (action != null && action.trim().isEmpty()) action = null;

        // 🔥 FIX LỖI 42703: Bỏ Sort.by(...) đi.
        // Vì trong Repository (SQL) ta đã hardcode "ORDER BY a.created_at DESC" rồi.
        // Nếu để Sort ở đây, nó sẽ chèn thêm "ORDER BY ... createdAt" -> Gây lỗi sai tên cột.
        Pageable pageable = PageRequest.of(page - 1, limit);

        LocalDateTime fromDateTime = (fromDate != null) ? fromDate.atStartOfDay() : null;
        LocalDateTime toDateTime = (toDate != null) ? toDate.atTime(23, 59, 59) : null;

        Page<AuditLog> logs = auditLogRepository.searchLogs(search, action, fromDateTime, toDateTime, pageable);

        Page<Map<String, Object>> response = logs.map(log -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", log.getId());
            map.put("createdAt", log.getCreatedAt());
            map.put("action", log.getAction());

            String target = log.getEntityType();
            if (log.getEntityId() != null) {
                // target += " #" + log.getEntityId();
            }
            map.put("targetEntity", target);
            map.put("beforeData", log.getBeforeData());
            map.put("afterData", log.getAfterData());

            String email = "Hệ thống";
            String roleName = "System";

            User user = log.getActor();
            if (user == null && log.getActorUserId() != null) {
                user = userRepository.findById(log.getActorUserId()).orElse(null);
            }

            if (user != null) {
                email = user.getEmail();
                if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                    roleName = user.getRoles().iterator().next().getName();
                } else {
                    roleName = "Unknown";
                }
            }

            map.put("actorEmail", email);
            map.put("actorRole", roleName);

            return map;
        });

        return new ResponseObject<>(response, HttpStatus.OK, "Success");
    }
}