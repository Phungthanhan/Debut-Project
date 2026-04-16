package org.example.goalinproject.auth.service;

import java.util.List;

public interface PermissionService {
    List<String> getPermissionsByRole(String roleName);
    List<String> getUserPermissions(Long userId);
}
