package org.example.goalinproject.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOfficeAdminResponse {
    private Long userId;
    private String email;
    private String role;
    private String status;
}