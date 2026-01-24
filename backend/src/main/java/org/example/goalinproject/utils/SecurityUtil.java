package org.example.goalinproject.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;

public class SecurityUtil {

    private SecurityUtil() {
        // Private constructor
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