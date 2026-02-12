package org.example.goalinproject.common.resolver;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
@RequiredArgsConstructor
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    private final UserRepository userRepository;

    // 1. Khi nào resolver này được gọi?
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class)
                && parameter.getParameterType().equals(User.class);
    }

    // 2. Logic inject User
    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory
    ) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();

        // 1. Nếu là JWT (Token) -> Lấy userId từ claim
        if (principal instanceof Jwt) {
            Jwt jwt = (Jwt) principal;
            Long userId = null;

            // Lấy userId an toàn (tránh lỗi ClassCastException)
            if (jwt.hasClaim("userId")) {
                Object idObj = jwt.getClaims().get("userId");
                if (idObj instanceof Number) {
                    userId = ((Number) idObj).longValue();
                }
            }

            // A. Tìm bằng ID (Nhanh nhất)
            if (userId != null) {
                return userRepository.findById(userId).orElse(null);
            }

            // B. Fallback: Nếu không có userId trong token thì mới tìm bằng Email (sub)
            String email = jwt.getSubject();
            return userRepository.findByEmail(email).orElse(null);
        }

        // 2. Các trường hợp login khác (nếu có)
        String email = authentication.getName();
        return userRepository.findByEmail(email).orElse(null);

    }
}

