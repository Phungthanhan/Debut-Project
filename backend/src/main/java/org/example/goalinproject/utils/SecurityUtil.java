package org.example.goalinproject.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Map;

public class SecurityUtil {

    private SecurityUtil() {
        // Private constructor
    }
    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            System.out.println("❌ SecurityUtil: Chưa đăng nhập!");
            return null;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Jwt) {
            Jwt jwt = (Jwt) principal;
            Map<String, Object> claims = jwt.getClaims();

            // 🛡️ DEBUG LOG: In ra để xem Token có gì
             System.out.println("🔍 CHECK TOKEN CLAIMS: " + claims);

            // 1. Thử lấy 'id' (Long)
            if (claims.containsKey("id")) {
                Object idObj = claims.get("id");
                if (idObj instanceof Number) return ((Number) idObj).longValue();
            }

            // 2. Thử lấy 'userId' (Long)
            if (claims.containsKey("userId")) {
                Object idObj = claims.get("userId");
                if (idObj instanceof Number) return ((Number) idObj).longValue();
            }

            // 3. Thử lấy 'sub' nếu nó là số (Trường hợp Google Login trả về số)
            try {
                return Long.valueOf(jwt.getSubject());
            } catch (NumberFormatException e) {
                // Nếu sub là email thì không phải ID -> Bỏ qua
            }
        }

        System.err.println("❌ LỖI NGHIÊM TRỌNG: Token không chứa claim 'id' hoặc 'userId'!");
        return null;
    }
    public static String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return null;
        }

        Object principal = authentication.getPrincipal();

        // 1. Trường hợp dùng JWT (Ưu tiên số 1 cho dự án của bạn)
        if (principal instanceof Jwt jwt) {
            // Lấy claim "email" hoặc "sub"
            String email = jwt.getClaimAsString("email");
            if (email == null) {
                email = jwt.getSubject();
            }
            return email;
        }

        // 2. Trường hợp dùng UserDetails (Nếu có login form thường)
        else if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }

        // 3. Trường hợp OAuth2 Login (Google/Facebook login trực tiếp)
        else if (principal instanceof OAuth2User oAuth2User) {
            return (String) oAuth2User.getAttributes().get("email");
        }

        // 4. Trường hợp String (Hiếm gặp, fallback)
        else if (principal instanceof String) {
            return (String) principal;
        }

        return null;
    }
}