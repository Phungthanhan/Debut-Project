package org.example.goalinproject.user_management.service.impl;


import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.service.UserService;
import org.example.goalinproject.user_management.dto.response.AuditLogResponse;
import org.example.goalinproject.user_management.service.AuditService;
import org.example.goalinproject.entity.AuditLog;


import org.example.goalinproject.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditServiceImpl implements AuditService {
    @Autowired
    @Lazy
    private UserService userService;
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    public List<AuditLogResponse> getAuditLogsByUser(Long userId) {
        List<AuditLog> logs = auditLogRepository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc("USER", userId);
        return logs.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<AuditLogResponse> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    // Helper map response để code gọn hơn
    private AuditLogResponse mapToResponse(AuditLog log) {
        return AuditLogResponse.builder()
                .logId(log.getId())
                .action(log.getAction())
                .createdAt(log.getCreatedAt())
                .ipAddress(log.getIpAddress())
                .build();
    }

    @Override
    @Async
    public void logAction(Long manualActorId, String action, String targetEntity, Long entityId, Object oldVal, Object newVal, String ipAddress) {
        String clientIp = getClientIpAddress();
        try {
            Long finalActorId = manualActorId; // Ưu tiên dùng ID truyền vào (nếu có)
            if (finalActorId == null) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();

                if (auth != null && auth.isAuthenticated()) {
                    Object principal = auth.getPrincipal();

                    if (principal instanceof Jwt) {
                        Jwt jwt = (Jwt) principal;
                        if (jwt.hasClaim("userId")) {
                            Object claimId = jwt.getClaims().get("userId");
                            if (claimId instanceof Number) {
                                finalActorId = ((Number) claimId).longValue();
                            }
                        }

                        if (finalActorId == null) {
                            String email = jwt.getSubject();
                            if (email != null) {
                                User user = userService.findByEmail(email);
                                if (user != null) finalActorId = user.getId();
                            }
                        }
                    } else if (principal instanceof UserDetails) {
                        String email = ((UserDetails) principal).getUsername();
                        User user = userService.findByEmail(email);
                        if (user != null) {
                            finalActorId = user.getId();
                        }
                    }
                }
            }

            String beforeData = oldVal != null ? objectMapper.writeValueAsString(oldVal) : null;
            String afterData = newVal != null ? objectMapper.writeValueAsString(newVal) : null;

            AuditLog log = AuditLog.builder()
                    .actorUserId(finalActorId)
                    .action(action)
                    .entityType(targetEntity)
                    .entityId(entityId)
                    .beforeData(beforeData)
                    .afterData(afterData)
                    .ipAddress(ipAddress)
                    .build();

            auditLogRepository.save(log);
        } catch (Exception e) {
            log.error("Lỗi ghi log: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    private String getClientIpAddress() {
        return Optional.ofNullable(RequestContextHolder.getRequestAttributes())
                .filter(ServletRequestAttributes.class::isInstance)
                .map(ServletRequestAttributes.class::cast)
                .map(ServletRequestAttributes::getRequest)
                .map(request -> {
                    String xForwardedFor = request.getHeader("X-Forwarded-For");
                    if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
                        return xForwardedFor.split(",")[0].trim();
                    }
                    return request.getRemoteAddr();
                })
                .orElse("Unknown");
    }
}
