package org.example.goalinproject.configuration;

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

    // 1. Inject Repository để check blacklist
    private final InvalidatedTokenRepository invalidatedTokenRepository;

    // 2. Lấy lại signerKey từ file properties
    @Value("${jwt.signerKey}")
    private String signerKey;

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKeySpec secretKeySpec = new SecretKeySpec(signerKey.getBytes(), "HS512");

        // Cấu hình bộ giải mã gốc
        NimbusJwtDecoder nimbusJwtDecoder = NimbusJwtDecoder
                .withSecretKey(secretKeySpec)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();

        // Ghi đè logic decode để chèn thêm bước kiểm tra DB
        return token -> {
            // Bước A: Verify chữ ký và hạn sử dụng (như cũ)
            Jwt jwt = nimbusJwtDecoder.decode(token);

            // Bước B: Check Blacklist trong DB (MỚI)
            if (invalidatedTokenRepository.existsById(jwt.getId())) {
                throw new BadJwtException("Token đã bị vô hiệu hóa (Logout)");
            }

            return jwt;
        };
    }
}
