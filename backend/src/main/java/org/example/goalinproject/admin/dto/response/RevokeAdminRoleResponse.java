package org.example.goalinproject.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class RevokeAdminRoleResponse {
    private Long userId;
    private String previousRole;
    private String currentRole;
    private LocalDateTime revokedAt;
}
