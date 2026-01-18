package org.example.goalinproject.auth.security;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.repository.InvalidatedTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.spec.SecretKeySpec;

@Configuration
@RequiredArgsConstructor
public class JwtSecurityConfig {

    private final InvalidatedTokenRepository invalidatedTokenRepository;

    @Value("${jwt.signerKey}")
    private String signerKey;

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKeySpec secretKeySpec = new SecretKeySpec(signerKey.getBytes(), "HS512");

        NimbusJwtDecoder nimbusJwtDecoder = NimbusJwtDecoder
                .withSecretKey(secretKeySpec)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();

        return token -> {
            Jwt jwt = nimbusJwtDecoder.decode(token);
            if (invalidatedTokenRepository.existsById(jwt.getId())) {
                throw new BadJwtException("Token đã bị vô hiệu hóa (Logout)");
            }
            return jwt;
        };
    }

    // ĐÃ XÓA BEAN jwtAuthenticationConverter Ở ĐÂY
    // Vì ta đã dùng CustomJwtAuthenticationConverter (Component) riêng
}