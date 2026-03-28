package org.example.goalinproject.auth.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.service.PermissionService;
import org.example.goalinproject.entity.Permission;
import org.example.goalinproject.entity.Role;
import org.example.goalinproject.repository.RoleRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;
import java.util.Collections;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final RoleRepository roleRepository;

    public List<String> getPermissionsByRole(String roleName) {
        Role role = roleRepository.findByName(roleName).orElse(null);

        if (role != null && role.getPermissions() != null) {
            return role.getPermissions().stream()
                    .map(Permission::getCode)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
    @Override
    @Cacheable(value = "user_permissions", key = "#userId")
    public List<String> getUserPermissions(Long userId) {
        return roleRepository.findPermissionsStringByUserId(userId);
    }

}