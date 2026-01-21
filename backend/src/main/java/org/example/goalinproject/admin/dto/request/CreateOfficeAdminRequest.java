package org.example.goalinproject.admin.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateOfficeAdminRequest {
    // Đã bỏ fullName và phone vì trong Entity User không có 2 cột này

    @NotBlank(message = "EMAIL_REQUIRED")
    @Email(message = "EMAIL_INVALID")
    private String email;

    private String status; // Mặc định ACTIVE nếu null

    private Boolean sendInviteEmail; // true/false
}
