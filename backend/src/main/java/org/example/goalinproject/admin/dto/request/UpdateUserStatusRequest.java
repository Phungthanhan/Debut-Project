package org.example.goalinproject.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateUserStatusRequest {
    @NotBlank(message = "STATUS_INVALID")
    private String status; // ACTIVE, SUSPENDED, DELETED

    private String reason; // Lý do (để ghi log)
}
