package org.example.goalinproject.auth.security;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.service.PermissionService;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final PermissionService permissionService;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        // 1. Lấy chuỗi scope từ JWT (VD: "ROLE_SUPER_ADMIN ROLE_INSTRUCTOR")
        String scope = jwt.getClaimAsString("scope");

        // Dùng HashSet để TỰ ĐỘNG LOẠI BỎ CÁC QUYỀN TRÙNG LẶP (nếu 2 role có chung 1 permission)
        Set<GrantedAuthority> authorities = new HashSet<>();

        if (scope != null && !scope.isBlank()) {
            String[] roles = scope.split(" ");

            for (String roleName : roles) {
                // A. Nạp Role vào túi (Ví dụ: ROLE_SUPER_ADMIN)
                authorities.add(new SimpleGrantedAuthority(roleName));

                // B. Cắt bỏ chữ "ROLE_" để lấy tên gốc (SUPER_ADMIN) mang đi truy vấn DB
                String rawRoleName = roleName.replace("ROLE_", "");

                // C. Lấy danh sách Permission từ DB và nạp tiếp vào túi
                List<String> permissions = permissionService.getPermissionsByRole(rawRoleName);
                if (permissions != null && !permissions.isEmpty()) {
                    for (String permissionCode : permissions) {
                        // Nạp Permission (Ví dụ: CRM_LEAD_UPDATE)
                        authorities.add(new SimpleGrantedAuthority(permissionCode));
                    }
                }
            }
        }

        // 2. Trả về Token chứa 1 User nhưng ôm trọn N Role và vô số Permission
        return new JwtAuthenticationToken(jwt, authorities);
    }
}