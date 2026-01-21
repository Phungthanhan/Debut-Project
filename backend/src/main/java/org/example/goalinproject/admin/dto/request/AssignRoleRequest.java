package org.example.goalinproject.admin.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AssignRoleRequest {
    @NotBlank(message = "ROLE_REQUIRED")
    @JsonProperty("role_code") // Map JSON "role_code" -> biến roleCode
    private String roleCode;
}
