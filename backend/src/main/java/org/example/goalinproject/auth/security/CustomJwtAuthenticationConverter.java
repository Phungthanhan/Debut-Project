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
        String scope = jwt.getClaimAsString("scope");
        Set<GrantedAuthority> authorities = new HashSet<>();

        if (scope != null && !scope.trim().isEmpty()) {
            String[] roles = scope.trim().split("\\s+");

            for (String roleName : roles) {
                if (roleName == null || roleName.trim().isEmpty()) {
                    continue;
                }
                authorities.add(new SimpleGrantedAuthority(roleName));

                String rawRoleName = roleName.replace("ROLE_", "");
                List<String> permissions = permissionService.getPermissionsByRole(rawRoleName);

                if (permissions != null) {
                    for (String permissionCode : permissions) {
                        if (permissionCode != null && !permissionCode.trim().isEmpty()) {
                            authorities.add(new SimpleGrantedAuthority(permissionCode.trim()));
                        }
                    }
                }
            }
        }

        return new JwtAuthenticationToken(jwt, authorities);
    }
}