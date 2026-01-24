package org.example.goalinproject.system_governance.model.request;

import lombok.Data;

import java.util.List;

@Data
public class UpdateRolePermissionRequest {
    private List<Long> permissionIds;
}
