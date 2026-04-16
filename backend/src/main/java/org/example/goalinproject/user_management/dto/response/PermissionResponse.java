package org.example.goalinproject.user_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionResponse {
    // Phải là 'code' để khớp với .code(...) trong Service
    private String code;
    private String description;
}