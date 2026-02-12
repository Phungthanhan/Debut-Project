package org.example.goalinproject.user_management.dto.response;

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
    private Long roleId;        // Optional: Có thể null nếu không cần
    private String roleCode;    // VD: SUPER_ADMIN (Mapping từ entity.name)
    private String roleName;    // VD: Quản trị viên cấp cao (Mapping từ entity.description)
    private List<PermissionResponse> permissions;
}