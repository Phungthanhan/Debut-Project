package org.example.goalinproject.configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditorAwareConfig {
    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }

    public static class AuditorAwareImpl implements AuditorAware<String> {
        @Override
        public Optional<String> getCurrentAuditor() {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            // 1. Check nếu Auth null hoặc chưa xác thực
            if (auth == null || !auth.isAuthenticated()) {
                System.out.println(">>> AUDIT LOG: Authentication is NULL or NOT Authenticated -> Return System");
                return Optional.of("System");
            }

            // 2. Check chuẩn: Nếu là Anonymous User (Người dùng ẩn danh)
            if (auth instanceof AnonymousAuthenticationToken) {
                System.out.println(">>> AUDIT LOG: User is ANONYMOUS -> Return System");
                return Optional.of("System");
            }

            // 3. Nếu OK -> Lấy Email
            String email = auth.getName();
            System.out.println(">>> AUDIT LOG: Found User -> " + email);
            return Optional.of(email);
        }
    }
}
