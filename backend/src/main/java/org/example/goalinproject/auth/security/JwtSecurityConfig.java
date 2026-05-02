package org.example.goalinproject.auth.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.repository.InvalidatedTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.crypto.spec.SecretKeySpec;

@Slf4j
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

            // 1. Kiểm tra blacklist (Logout)
            if (invalidatedTokenRepository.existsById(jwt.getId())) {
                throw new BadJwtException("Token đã bị vô hiệu hóa (Logout)");
            }

            // 🔥 BƯỚC CHẶN: Nếu đang gọi các API Auth (như /refresh, /login) thì bỏ qua việc check Redis
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                String path = attributes.getRequest().getRequestURI();
                if (path.contains("/auth/refresh") || path.contains("/auth/login") || path.contains("/auth/logout")) {
                    log.info("jwtDecoder");
                    return jwt; // Cho đi thẳng vào Controller để xử lý cấp token mới
                }
            }

            // 2. Nếu là API bình thường thì mới check Redis (Single-device)
            Long userId = jwt.getClaim("userId");
            if (userId != null) {
                try {
                    String redisKey = "user:active_token:" + userId;
                    String activeToken = redisTemplate.opsForValue().get(redisKey);

                    if (activeToken != null && !activeToken.equals(token)) {
                        throw new BadJwtException("Tài khoản đã đăng nhập ở thiết bị khác.");
                    }
                } catch (org.springframework.data.redis.RedisConnectionFailureException e) {
                    log.warn("⚠️ Redis đang sập, bỏ qua tính năng check Multi-device cho User {}", userId);
                } catch (BadJwtException e) {
                    throw e; // Ném thẳng ra ngoài để xử lý
                } catch (Exception e) {
                    log.warn("⚠️ Lỗi kiểm tra Redis: {}", e.getMessage());
                }
            }
            return jwt;
        };
    }

    // ĐÃ XÓA BEAN jwtAuthenticationConverter Ở ĐÂY
    // Vì ta đã dùng CustomJwtAuthenticationConverter (Component) riêng
}