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
        Set<GrantedAuthority> authorities = new HashSet<>();

        // 1. Lấy chuỗi scope từ Token (Giữ nguyên "ROLE_ADMIN")
        String scope = jwt.getClaimAsString("scope");
        if (scope != null && !scope.isEmpty()) {
            for (String roleName : scope.split(" ")) {
                authorities.add(new SimpleGrantedAuthority(roleName));
            }
        }

        // 2. TỐI ƯU HÓA: Lấy toàn bộ quyền 1 lần duy nhất bằng userId (Có Cache)
        Long userId = jwt.getClaim("userId");
        if (userId != null) {
            List<String> permissions = permissionService.getUserPermissions(userId);
            if (permissions != null) {
                for (String permissionCode : permissions) {
                    authorities.add(new SimpleGrantedAuthority(permissionCode));
                }
            }
        }

        return new JwtAuthenticationToken(jwt, authorities);
    }
}