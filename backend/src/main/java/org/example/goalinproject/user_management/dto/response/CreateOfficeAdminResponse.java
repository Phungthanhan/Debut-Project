package org.example.goalinproject.user_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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