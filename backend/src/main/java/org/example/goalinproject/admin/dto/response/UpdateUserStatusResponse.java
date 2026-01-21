package org.example.goalinproject.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class UpdateUserStatusResponse {
    private Long userId;
    private String oldStatus;
    private String newStatus;
    private LocalDateTime updatedAt;
    private Long updatedBy; // ID của Admin thực hiện
}
