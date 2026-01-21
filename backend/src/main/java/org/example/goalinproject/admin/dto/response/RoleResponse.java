package org.example.goalinproject.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponse {
    private Long roleId;

    // Phải là 'roleCode' để khớp với .roleCode(...) trong Service
    private String roleCode;

    // Phải là 'roleName' để khớp với .roleName(...) trong Service
    private String roleName;

    private List<PermissionResponse> permissions;
}