package org.example.goalinproject.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.entity.AuditLog;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.AuditLogRepository;
import org.example.goalinproject.user.service.UserService;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.userdetails.UserDetails;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditlogServiceImpl implements AuditlogService {

    @Lazy // Dùng Lazy để tránh vòng lặp dependencies
    private final UserService userService;
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    // 🔥 SỬA 1: Thêm tham số manualActorId vào đầu
    @Override
    public void logAction(Long manualActorId, String action, String targetEntity, Long entityId, Object oldVal, Object newVal) {
        try {
            Long finalActorId = manualActorId; // Ưu tiên dùng ID truyền vào (nếu có)

            // 🔥 SỬA 2: Chỉ đi tìm trong SecurityContext nếu chưa có ID
            if (finalActorId == null) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();

                if (auth != null && auth.isAuthenticated()) {
                    Object principal = auth.getPrincipal();

                    if (principal instanceof Jwt) {
                        Jwt jwt = (Jwt) principal;
                        // Cách 1: Lấy từ claim userId
                        if (jwt.hasClaim("userId")) {
                            Object claimId = jwt.getClaims().get("userId");
                            if (claimId instanceof Number) {
                                finalActorId = ((Number) claimId).longValue();
                            }
                        }

                        // Cách 2: Dùng UserService tìm theo email (subject) như bạn muốn
                        if (finalActorId == null) {
                            String email = jwt.getSubject();
                            if (email != null) {
                                // UserService của bạn đã fix ok
                                User user = userService.findByEmail(email);
                                if (user != null) finalActorId = user.getId();
                            }
                        }
                    }
                    else if (principal instanceof UserDetails) {
                        String email = ((UserDetails) principal).getUsername();
                        User user = userService.findByEmail(email);
                        if (user != null) {
                            finalActorId = user.getId();
                        }
                    }
                }
            }

            // Convert data sang JSON
            String beforeData = oldVal != null ? objectMapper.writeValueAsString(oldVal) : null;
            String afterData = newVal != null ? objectMapper.writeValueAsString(newVal) : null;

            AuditLog log = AuditLog.builder()
                    .actorUserId(finalActorId) // Dùng ID đã chốt
                    .action(action)
                    .entityType(targetEntity)
                    .entityId(entityId)
                    .beforeData(beforeData)
                    .afterData(afterData)
                    .build();

            auditLogRepository.save(log);
        } catch (Exception e) {
            log.error("Lỗi ghi log: {}", e.getMessage());
            e.printStackTrace();
        }
    }
}