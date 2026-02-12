package org.example.goalinproject.auth.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import org.example.goalinproject.auth.dto.request.*;
import org.example.goalinproject.auth.dto.response.LoginResponse;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.repository.InvalidatedTokenRepository;
import org.example.goalinproject.repository.PasswordResetTokenRepository;
import org.example.goalinproject.repository.SocialAccountRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.auth.service.AuthenticationService;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.user.dto.request.RegisterInstructorRequest;
import org.example.goalinproject.user.dto.request.RegisterStudentRequest;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.enums.InstructorApplicationStatus;
import org.example.goalinproject.user.enums.StudentStatus;
import org.example.goalinproject.user.enums.TeachingStatus;
import org.example.goalinproject.user.enums.UserStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RoleRepository roleRepository;
    private final InstructorApplicationRepository instructorApplicationRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    // 1. Inject Service ghi log
    private final AuditlogService auditlogService;

    // --- Hàm phụ trợ: Tạo bản sao User an toàn (Không chứa password) ---
    private Map<String, Object> sanitizeUserForLog(User user) {
        Map<String, Object> safeData = new HashMap<>();
        safeData.put("id", user.getId());
        safeData.put("email", user.getEmail());
        safeData.put("status", user.getStatus());
        safeData.put("mustChangePassword", user.isMustChangePassword());
        safeData.put("passwordSetAt", user.getPasswordSetAt());
        // KHÔNG put "password" vào đây
        return safeData;
    }

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.access-token-valid-duration}")
    protected long ACCESS_TOKEN_VALIDITY;

    @NonFinal
    @Value("${jwt.refresh-token-valid-duration}")
    protected long REFRESH_TOKEN_VALIDITY;

    // ================= LOGIN =================

    private static final String GOOGLE_USER_INFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo?access_token=";

    @Override
    public LoginResponse authenticate(LoginRequest request) {
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email không tồn tại"));

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!authenticated)
            throw new AppException(ErrorCode.UNAUTHENTICATED);

        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new AppException(ErrorCode.USER_LOCKED); // Báo lỗi: Tài khoản bị khóa
        }

        if (user.getStatus() == UserStatus.DELETED) {
            throw new RuntimeException("Tài khoản không tồn tại");
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        var accessToken = generateToken(user, ACCESS_TOKEN_VALIDITY);
        var refreshToken = generateToken(user, REFRESH_TOKEN_VALIDITY);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .authenticated(true)
                .build();
    }

    @Override
    @Transactional
    public LoginResponse loginWithSocial(SocialLoginRequest request) {

        // 1. Gọi sang Google để lấy thông tin user
        Map<String, Object> googleUserInfo = getGoogleUserInfo(request.getToken());

        String email = (String) googleUserInfo.get("email");
        String providerId = (String) googleUserInfo.get("sub");
        String name = (String) googleUserInfo.get("name");

        if (email == null) {
            throw new RuntimeException("Token không hợp lệ hoặc không có quyền truy cập email");
        }

        // --- 🔵 XỬ LÝ LOGIC LỜI MỜI (NẾU CÓ) ---
        // Nếu request có kèm invitationToken, ta cần verify xem email Google có khớp với lời mời không
        if (request.getInvitationToken() != null && !request.getInvitationToken().isEmpty()) {
            try {
                // Giải mã token lời mời (Giả sử token mời cũng là JWT dùng chung key)
                // Nếu bạn dùng cơ chế khác (VD UUID lưu DB), hãy thay đổi logic verify này
                Claims claims = verifyToken(request.getInvitationToken());
                String invitedEmail = claims.getSubject();

                if (!email.equalsIgnoreCase(invitedEmail)) {
                    throw new RuntimeException("Email Google (" + email + ") không khớp với email trong lời mời (" + invitedEmail + ")");
                }
            } catch (Exception e) {
                // Nếu token sai hoặc email không khớp -> Báo lỗi chặn đăng nhập
                throw new RuntimeException("Token lời mời không hợp lệ hoặc không khớp: " + e.getMessage());
            }
        }
        // ---------------------------------------

        // 2. Kiểm tra xem đã liên kết Social Account chưa
        Optional<SocialAccount> socialAccountOpt = socialAccountRepository.findByProviderAndProviderId("google", providerId);

        User user;
        if (socialAccountOpt.isPresent()) {
            // CASE 1: Đã từng đăng nhập Google -> Lấy user ra
            user = socialAccountOpt.get().getUser();
        } else {
            // CASE 2: Chưa có Social Account -> Kiểm tra xem email có trong bảng User chưa
            Optional<User> userOpt = userRepository.findByEmail(email);

            if (userOpt.isPresent()) {
                // Email đã tồn tại (Ví dụ: Admin đã tạo User Office Admin trước đó, hoặc user tự đăng ký)
                // -> Link tài khoản này với Google
                user = userOpt.get();

                // Nếu user đang PENDING hoặc chưa ACTIVE (do được mời), ta kích hoạt luôn
<<<<<<< HEAD
                // (Mặc dù logic createOfficeAdmin thường đã set Active, nhưng thêm cho chắc)
=======
                // (Mặc dù logic createOfficeAdmin thường đã set ACTIVE, nhưng thêm cho chắc)
>>>>>>> 9cc0fe5b4fa8522d9758081d4536d866a9249782
                if (user.getStatus() != UserStatus.ACTIVE) {
                    user.setStatus(UserStatus.ACTIVE);
                    userRepository.save(user);
                }

            } else {
                // CASE 3: User mới hoàn toàn -> Tạo User + Role + Profile

                // A. Xác định Role (Mặc định là STUDENT nếu không gửi lên)
                String roleName = request.getRole() != null ? request.getRole().toUpperCase() : "STUDENT";

                Role userRole = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new RuntimeException("Role " + roleName + " không tồn tại"));

                // B. Tạo User
                user = User.builder()
                        .email(email)
                        .status(UserStatus.ACTIVE)
                        .password("") // Password rỗng vì login google
                        .mustChangePassword(false)
                        .roles(new HashSet<>(Collections.singletonList(userRole)))
                        .build();
                user = userRepository.save(user);

                // C. Tạo Profile dựa trên Role
                if ("STUDENT".equals(roleName)) {
                    StudentProfiles profile = StudentProfiles.builder()
                            .user(user)
                            .fullName(name)
                            .status(StudentStatus.ACTIVE)
                            .build();
                    studentProfileRepository.save(profile);
                }
            }

            // Lưu thông tin vào bảng SocialAccount
            SocialAccount newSocialAccount = SocialAccount.builder()
                    .provider("google")
                    .providerId(providerId)
                    .email(email)
                    .user(user)
                    .build();
            socialAccountRepository.save(newSocialAccount);
        }

        // 3. Kiểm tra user có bị khóa không
        if (UserStatus.SUSPENDED.equals(user.getStatus()) || UserStatus.DELETED.equals(user.getStatus())) {
            throw new RuntimeException("Tài khoản đã bị khóa");
        }

        // 4. Tạo JWT
        var accessToken = generateToken(user, ACCESS_TOKEN_VALIDITY);
        var refreshToken = generateToken(user, REFRESH_TOKEN_VALIDITY);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .authenticated(true)
                .build();
    }

    @Override
    public LoginResponse refreshToken(RefreshRequest request) {
        try {
            var signedJWT = verifyToken(request.getRefreshToken());
            String email = signedJWT.getSubject();

            var user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

            if (user.getStatus() != UserStatus.ACTIVE) {
                throw new AppException(ErrorCode.USER_LOCKED);
            }

            var accessToken = generateToken(user, ACCESS_TOKEN_VALIDITY);
            var refreshToken = generateToken(user, REFRESH_TOKEN_VALIDITY);

            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .authenticated(true)
                    .build();

        } catch (JwtException | IllegalArgumentException e) {
            System.err.println("=== LỖI VERIFY TOKEN ===");
            e.printStackTrace();
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }

    @Override
    public void logout(LogoutRequest request) {
        try {
            var signToken = verifyToken(request.getToken());
            String jit = signToken.getId();
            Date expiryTime = signToken.getExpiration();

            InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                    .id(jit)
                    .expiryTime(expiryTime)
                    .build();
            invalidatedTokenRepository.save(invalidatedToken);
        } catch (JwtException | IllegalArgumentException e) {
        }
    }

    // ================= REGISTER =================
    // (Các hàm Register, Password giữ nguyên như cũ của bạn)

    @Override
    @Transactional
    public UserResponse registerStudent(RegisterStudentRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại");
        }
        Role studentRole = roleRepository.findByName("STUDENT")
                .orElseThrow(() -> new RuntimeException("Role STUDENT chưa được định nghĩa trong DB"));

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .roles(new HashSet<>(Set.of(studentRole)))
                .build();
        user = userRepository.save(user);

        StudentProfiles profile = StudentProfiles.builder()
                .user(user)
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .status(StudentStatus.ACTIVE)
                .build();
        studentProfileRepository.save(profile);

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .status(user.getStatus().name())
                .roles(Set.of("STUDENT"))
                .authProvider("LOCAL")
                .build();
    }

    @Override
    @Transactional
    public UserResponse registerInstructor(RegisterInstructorRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại");
        }
        Role instructorRole = roleRepository.findByName("INSTRUCTOR")
                .orElseThrow(() -> new RuntimeException("Role INSTRUCTOR chưa được định nghĩa"));

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .roles(new HashSet<>(Set.of(instructorRole)))
                .build();
        user = userRepository.save(user);

        InstructorProfile profile = InstructorProfile.builder()
                .user(user)
                .cvUrl(request.getCvUrl())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .teachingStatus(TeachingStatus.PENDING)
                .internalRatingScore(BigDecimal.valueOf(0.0))
                .canBeAssignedClass(false)
                .build();
        instructorProfileRepository.save(profile);

        InstructorApplication application = InstructorApplication.builder()
                .user(user)
                .status(InstructorApplicationStatus.PENDING)
                .build();
        instructorApplicationRepository.save(application);

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .status(user.getStatus().name())
                .roles(Set.of("INSTRUCTOR"))
                .applicationStatus("pending")
                .authProvider("LOCAL")
                .build();
    }

    @Override
    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return;

        passwordResetTokenRepository.deleteByUser(user);
        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryTime(new Date(System.currentTimeMillis() + 15 * 60 * 1000))
                .build();
        passwordResetTokenRepository.save(resetToken);

        String link = "http://localhost:5173/auth/reset-password?token=" + token;
        System.out.println(">>> CLICK VÀO ĐÂY ĐỂ RESET PASSWORD: " + link);

        String emailContent = "<p>Xin chào,</p><p>Bạn đã yêu cầu đặt lại mật khẩu. <a href=\"" + link + "\">Đặt lại mật khẩu</a></p>";
        emailService.sendEmail(user.getEmail(), "Yêu cầu đặt lại mật khẩu", emailContent);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        // 1. Tìm Token trong DB
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN));

        // 2. Kiểm tra hạn sử dụng (Expiry Time)
        // Nếu thời gian hết hạn nằm TRƯỚC thời gian hiện tại -> Đã hết hạn
        if (resetToken.getExpiryTime().before(new Date())) {
            // Có thể xóa luôn token hết hạn cho sạch DB
            passwordResetTokenRepository.delete(resetToken);
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // 3. Lấy User từ Token
        User user = resetToken.getUser();

        Map<String, Object> beforeData = sanitizeUserForLog(user);

        // 4. Cập nhật mật khẩu mới
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        // 5. Cập nhật các thông tin phụ (theo DB schema của bạn)
        user.setMustChangePassword(false); // Đã đổi pass rồi thì tắt cờ này đi
        user.setPasswordSetAt(LocalDateTime.now()); // Ghi nhận thời điểm đổi pass

        User savedUser = userRepository.save(user);

        // 6. Xóa Token sau khi dùng xong (One-time use)
        // Để user không thể dùng lại link cũ
        passwordResetTokenRepository.delete(resetToken);

        auditlogService.logAction(
                user.getId(),
                "RESET_PASSWORD",
                "User",
                user.getId(),
                beforeData,
                sanitizeUserForLog(savedUser)
        );
    }


    @Override
    public void changePassword(User user, ChangePasswordRequest request) {
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.PASSWORD_INCORRECT);
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.PASSWORD_EXISTED);
        }

        Map<String, Object> beforeData = sanitizeUserForLog(user);

        // 4. Cập nhật mật khẩu mới
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordSetAt(LocalDateTime.now()); // Cập nhật thời gian đổi pass
        user.setMustChangePassword(false); // Tắt cờ bắt buộc đổi pass (nếu có)

        User savedUser = userRepository.save(user);

        auditlogService.logAction(
                null,
                "CHANGE_PASSWORD",
                "User",
                user.getId(),
                beforeData,
                sanitizeUserForLog(savedUser)
        );
    }

    // ===== PRIVATE SUPPORT METHODS =====
    private String generateToken(User user, long durationSeconds) {
        var secretKeyBytes = SIGNER_KEY.getBytes();
        var secretKey = Keys.hmacShaKeyFor(secretKeyBytes);
        StringJoiner roleScopeJoiner = new StringJoiner(" ");

        if (user.getRoles() != null) {
            for (Role role : user.getRoles()) {
                roleScopeJoiner.add("ROLE_" + role.getName());
            }
        }

        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(user.getEmail())
                .setIssuer("GoalinProject")
                .setIssuedAt(new Date())
                .setExpiration(new Date(Instant.now().plusSeconds(durationSeconds).toEpochMilli()))
                .claim("userId", user.getId())
                .claim("scope", roleScopeJoiner.toString())
                .claim("status", user.getStatus())
                .signWith(secretKey, SignatureAlgorithm.HS512)
                .compact();
    }

    private Claims verifyToken(String token) {
        var secretKeyBytes = SIGNER_KEY.getBytes();
        var secretKey = Keys.hmacShaKeyFor(secretKeyBytes);
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Map<String, Object> getGoogleUserInfo(String accessToken) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            String url = "https://www.googleapis.com/oauth2/v3/userinfo";
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            return response.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xác thực với Google: " + e.getMessage());
        }
    }
}

