package org.example.goalinproject.auth.security;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.repository.InvalidatedTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.spec.SecretKeySpec;

@Configuration
@RequiredArgsConstructor
public class JwtSecurityConfig {

    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final StringRedisTemplate redisTemplate;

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
            Long userId = jwt.getClaim("userId");
            if (userId != null) {
                String redisKey = "user:active_token:" + userId;
                String activeToken = redisTemplate.opsForValue().get(redisKey);

                // Nếu có token trong Redis mà KHÁC với token đang gửi lên -> Bị đá
                if (activeToken != null && !activeToken.equals(token)) {
                    throw new BadJwtException("Tài khoản đã đăng nhập ở thiết bị khác.");
                }
            }
            return jwt;
        };
    }

    // ĐÃ XÓA BEAN jwtAuthenticationConverter Ở ĐÂY
    // Vì ta đã dùng CustomJwtAuthenticationConverter (Component) riêng
}