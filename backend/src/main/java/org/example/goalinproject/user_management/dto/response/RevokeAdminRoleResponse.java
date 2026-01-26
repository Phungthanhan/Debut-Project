package org.example.goalinproject.user_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevokeAdminRoleResponse {
    private Long userId;
    private String previousRole;
    private String currentRole;
    private LocalDateTime revokedAt;
}
