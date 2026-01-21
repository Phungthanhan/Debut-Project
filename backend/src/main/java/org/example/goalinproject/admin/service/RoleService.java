package org.example.goalinproject.admin.service;

import lombok.RequiredArgsConstructor;

import org.example.goalinproject.admin.dto.response.PermissionResponse;
import org.example.goalinproject.admin.dto.response.RoleResponse;
import org.example.goalinproject.entity.Role;

import org.example.goalinproject.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;

    @Transactional(readOnly = true) // Quan trọng để fetch Lazy permissions không bị lỗi
    public List<RoleResponse> getAllRoles(Boolean includePermissions, String status) {
        // 1. Lấy danh sách Role từ DB
        List<Role> roles;

        // Nếu bạn đã thêm cột status vào Role thì dùng dòng này:
        // roles = (status != null && !status.isEmpty()) ? roleRepository.findByStatus(status) : roleRepository.findAll();

        // Tạm thời lấy tất cả (nếu chưa có cột status)
        roles = roleRepository.findAll();

        // 2. Map Entity -> DTO
        return roles.stream().map(role -> {
            // Xây dựng Permission List nếu client yêu cầu
            List<PermissionResponse> permissionResponses = null;

            if (Boolean.TRUE.equals(includePermissions)) {
                permissionResponses = role.getPermissions().stream()
                        .map(perm -> PermissionResponse.builder()
                                .code(perm.getCode())         // Giả sử entity Permission có getCode()
                                .description(perm.getDescription())
                                .build())
                        .collect(Collectors.toList());
            }

            return RoleResponse.builder()
                    .roleId(role.getId())
                    .roleCode(role.getName())         // SUPER_ADMIN
                    .roleName(role.getDescription())  // Tên hiển thị
                    .permissions(permissionResponses) // null hoặc list
                    .build();
        }).collect(Collectors.toList());
    }
}