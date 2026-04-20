package org.example.goalinproject.auth.security;

import org.example.goalinproject.auth.security.CustomJwtAuthenticationConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy; // Import cái này
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final String[] PUBLIC_ENDPOINTS = {
            "/api/v1/auth/**",
            "/auth/**",
            "/uploads/**",
            "/auth/**",
            "/invitations/**",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/api-docs/**",
            "/public/**",
            "/google/callback",
            "/api/v1/ws-crm/**",
            "/ws-crm/**",
            "/jobs/**",
            "/api/v1/public/track/**",
            "/public/track/**",
            "/api/v1/public/webhooks/**",
            "/public/webhooks/**",
            // 🔥 1. THÊM DÒNG NÀY ĐỂ MỞ KHÓA API LẤY DANH SÁCH BÀI TEST CHO KHÁCH
            "/disc/templates/available",
            "/disc/templates/**" // Mở thêm dấu ** để phòng hờ có path variable
    };

    /**
     * ✅ Converter JWT custom (lấy role/authority theo logic riêng)
     */
    @Autowired
    private CustomJwtAuthenticationConverter customJwtAuthenticationConverter;

    /**
     * ✅ Cấu hình Security chính
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // CSRF (disable cho REST API)
                .csrf(AbstractHttpConfigurer::disable)

                // 🔥 THAY THẾ PHẦN HEADERS BẰNG ĐOẠN NÀY
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions.disable())
                        // 2. Bật CSP hiện đại: Chỉ cho phép VueJS (localhost:5173) hoặc tên miền thật nhúng Iframe sau này mua tên miền thỉ đổi lại
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("frame-ancestors 'self' http://localhost:5173")
                        )
                )

                // Authorization
                .authorizeHttpRequests(request -> request
                        // Public endpoints
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()

                        // Preflight CORS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Các API khác bắt buộc JWT
                        .anyRequest().authenticated()
                )

                // OAuth2 Resource Server + JWT
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(customJwtAuthenticationConverter)
                        )
                );



        return http.build();
    }

    /**
     * ✅ CORS Configuration
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Cho phép Frontend (VueJS) gọi vào
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://localhost:3000"));

        // Cho phép các method
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        // Cho phép các headers
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "x-no-retry", "X-Cron-Secret","Skip-Auth-Redirect")); // THÊM X-Cron-Secret ĐỂ KHÔNG BỊ CORS CHẶN HEADER NÀY

        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * ✅ Password Encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}