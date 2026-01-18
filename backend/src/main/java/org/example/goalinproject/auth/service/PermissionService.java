package org.example.goalinproject.auth.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.Permission;
import org.example.goalinproject.entity.Role;
import org.example.goalinproject.repository.RoleRepository;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;
import java.util.Collections;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final RoleRepository roleRepository;

    // Cache permission theo tên Role để đỡ query DB nhiều lần
    // Yêu cầu: Cần cấu hình Redis hoặc Caffeine Cache (Nếu chưa có thì tạm thời bỏ @Cacheable đi cũng được)
    // @Cacheable(value = "role_permissions", key = "#roleName")
    public List<String> getPermissionsByRole(String roleName) {
        // Tìm Role trong DB dựa vào tên (lưu ý: roleName lúc này là "ADMIN", không có "ROLE_")
        Role role = roleRepository.findByName(roleName).orElse(null);

        if (role != null && role.getPermissions() != null) {
            return role.getPermissions().stream()
                    .map(Permission::getCode) // Lấy code: DISC_CREATE
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
