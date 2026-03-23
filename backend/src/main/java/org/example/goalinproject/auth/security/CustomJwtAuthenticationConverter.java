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
        // 1. Lấy chuỗi scope từ Token (Ví dụ: "ROLE_ADMIN ROLE_INSTRUCTOR")
        String scope = jwt.getClaimAsString("scope");

        Set<GrantedAuthority> authorities = new HashSet<>();

        if (scope != null && !scope.isEmpty()) {
            String[] roles = scope.split(" ");

            for (String roleName : roles) {
                // A. Thêm Role vào Authority (Giữ nguyên "ROLE_ADMIN")
                authorities.add(new SimpleGrantedAuthority(roleName));

                // B. Fetch Permission từ DB dựa trên Role
                // Cắt bỏ "ROLE_" để lấy tên gốc: "ROLE_ADMIN" -> "ADMIN"
                String rawRoleName = roleName.replace("ROLE_", "");

                // Gọi Service lấy quyền
                List<String> permissions = permissionService.getPermissionsByRole(rawRoleName);

                if (permissions != null) {
                    for (String permissionCode : permissions) {
                        // Thêm quyền vào list (VD: DISC_TEMPLATE_CREATE)
                        authorities.add(new SimpleGrantedAuthority(permissionCode));
                    }
                }
            }
        }

        // Trả về Token chứa cả ROLE lẫn Permission
        return new JwtAuthenticationToken(jwt, authorities);
    }
}