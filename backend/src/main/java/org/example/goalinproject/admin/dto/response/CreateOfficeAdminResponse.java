package org.example.goalinproject.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CreateOfficeAdminResponse {
    private Long userId;
    private String email;
    private String role;        // OFFICE_ADMIN
    private String status;
    private LocalDateTime createdAt;
}