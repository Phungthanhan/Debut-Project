package org.example.goalinproject.auth.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {
    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("Người dùng chưa đăng nhập (Unauthenticated)");
        }
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new RuntimeException("Không tìm thấy ID người dùng hợp lệ trong Token");
        }
    }
    public static String getCurrentUserLogin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("Người dùng chưa đăng nhập");
        }
        // Trả về Email/Username (ví dụ: thanhhan123ap@gmail.com)
        return authentication.getName();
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
