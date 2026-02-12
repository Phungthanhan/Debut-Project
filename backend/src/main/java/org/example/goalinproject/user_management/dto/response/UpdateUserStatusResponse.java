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
public class UpdateUserStatusResponse {
    private Long userId;
    private String oldStatus;
    private String newStatus;
    private LocalDateTime updatedAt;
    private Long updatedBy;
}
