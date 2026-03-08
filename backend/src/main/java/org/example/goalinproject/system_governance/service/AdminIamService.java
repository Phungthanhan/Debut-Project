package org.example.goalinproject.system_governance.service;

import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.system_governance.dto.request.InviteAdminRequest;
import org.example.goalinproject.system_governance.dto.request.UpdateRolePermissionRequest;

public interface AdminIamService {
    ResponseObject<?> getAllRoles();
    ResponseObject<?> getPermissionsByRole(Long roleId);
    ResponseObject<?> updateRolePermissions(Long roleId, UpdateRolePermissionRequest request);
    ResponseObject<?> getUserEffectivePermissions(Long userId);

    ResponseObject<?> getAdmins(String search, int page, int limit);
    ResponseObject<?> inviteAdmin(InviteAdminRequest request);
    ResponseObject<?> revokeAdmin(Long userId);
    void initiateAdminTransfer(Long newAdminId, User currentSuperAdmin);
}