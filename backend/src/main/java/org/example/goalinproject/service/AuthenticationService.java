package org.example.goalinproject.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import org.example.goalinproject.dto.request.LoginRequest;
import org.example.goalinproject.dto.response.LoginResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;

    // Lấy chuỗi signerKey từ file application.properties
    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    public LoginResponse authenticate(LoginRequest request){
        // 1. Tìm user theo email
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email không tồn tại"));

        // 2. Khớp mật khẩu (Password Encoders sẽ so sánh password thô và password hash)
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!authenticated)
            throw new RuntimeException("Sai mật khẩu");

        // 3. Nếu đúng hết thì tạo Token
        var token = generateToken(user);

        return LoginResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
    }

    private String generateToken(User user) {
        // Jwts.builder() sẽ tự động tạo Header nên không cần dòng cũ nữa

        // Thuật toán mã hóa HS512 (Mạnh hơn SHA256)
        var secretKeyBytes = SIGNER_KEY.getBytes();
        var secretKey = Keys.hmacShaKeyFor(secretKeyBytes);

        return Jwts.builder()
                .setSubject(user.getEmail()) // Token này dành cho ai?
                .setIssuer("GoalinProject") // Ai cấp token?
                .setIssuedAt(new Date()) // Thời gian cấp
                .setExpiration(new Date(
                        Instant.now().plus(1, ChronoUnit.DAYS).toEpochMilli() // Hết hạn sau 1 ngày
                ))
                .claim("userId", user.getId()) // Lưu thêm userId
                .claim("scope", user.getStatus()) // Lưu thêm status
                .signWith(secretKey, SignatureAlgorithm.HS512) // Ký tên đóng dấu
                .compact();
    }
}
