package org.example.goalinproject.auth.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.auth.dto.request.*;
import org.example.goalinproject.auth.dto.response.LoginResponse;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.InvalidatedTokenRepository;
import org.example.goalinproject.repository.PasswordResetTokenRepository;
import org.example.goalinproject.repository.SocialAccountRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.auth.service.AuthenticationService;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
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
import org.springframework.data.redis.core.StringRedisTemplate;
import java.util.concurrent.TimeUnit;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j // Khuyến nghị thêm @Slf4j để ghi log hệ thống
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RoleRepository roleRepository;
    private final InstructorApplicationRepository instructorApplicationRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;

    // 1. Inject Service ghi log
    private final AuditlogService auditlogService;
    private final SystemConfigRepository systemConfigRepository;
    private final AffiliateProfileRepository affiliateProfileRepository;
    private final ReferralCodeRepository referralCodeRepository;
    private final ReferralService referralService;
    // 🌟 1. THAY THẾ EmailService BẰNG NotificationFacadeService
    private final NotificationFacadeService notificationFacadeService;

    // 🌟 2. Lấy domain từ cấu hình
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    private final StringRedisTemplate redisTemplate;
    private final String REDIS_ACTIVE_TOKEN_PREFIX = "user:active_token:";

    // --- Hàm phụ trợ: Tạo bản sao User an toàn (Không chứa password) ---
    private Map<String, Object> sanitizeUserForLog(User user) {
        Map<String, Object> safeData = new HashMap<>();
        safeData.put("id", user.getId());
        safeData.put("email", user.getEmail());
        safeData.put("status", user.getStatus());
        safeData.put("mustChangePassword", user.getMustChangePassword());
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

        // 🔥 THAY BẰNG HÀM HELPER ĐỂ CHỐNG SẬP REDIS
        saveActiveTokenToRedis(user.getId(), accessToken);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .authenticated(true)
                .build();
    }

    @Override
    @Transactional
    public LoginResponse loginWithSocial(SocialLoginRequest request) {

        Map<String, Object> googleUserInfo = getGoogleUserInfo(request.getToken());
        String email = (String) googleUserInfo.get("email");
        String providerId = (String) googleUserInfo.get("sub");
        String name = (String) googleUserInfo.get("name");

        if (email == null) {
            throw new RuntimeException("Token không hợp lệ hoặc không có quyền truy cập email");
        }

        if (request.getInvitationToken() != null && !request.getInvitationToken().isEmpty()) {
            try {
                Claims claims = verifyToken(request.getInvitationToken());
                String invitedEmail = claims.getSubject();
                if (!email.equalsIgnoreCase(invitedEmail)) {
                    throw new RuntimeException("Email Google không khớp với email trong lời mời");
                }
            } catch (Exception e) {
                throw new RuntimeException("Token lời mời không hợp lệ: " + e.getMessage());
            }
        }

        Optional<SocialAccount> socialAccountOpt = socialAccountRepository.findByProviderAndProviderId("google", providerId);

        User user;
        if (socialAccountOpt.isPresent()) {
            user = socialAccountOpt.get().getUser();
        } else {
            Optional<User> userOpt = userRepository.findByEmail(email);

            if (userOpt.isPresent()) {
                user = userOpt.get();
                if (user.getStatus() != UserStatus.ACTIVE) {
                    user.setStatus(UserStatus.ACTIVE);
                    userRepository.save(user);
                }
            } else {
                // =================================================================
                // 🚀 CASE 3: USER MỚI HOÀN TOÀN -> RẼ NHÁNH TẠO THEO ROLE YÊU CẦU
                // =================================================================
                String roleName = request.getRole() != null ? request.getRole().toUpperCase() : "STUDENT";

                if ("AFFILIATE".equals(roleName)) {
                    // 1. Kiểm tra Strict Mode cho CTV
                    if (request.getReferralCode() == null || request.getReferralCode().isBlank()) {
                        throw new RuntimeException("Đăng ký CTV qua Google thất bại: Yêu cầu phải có mã giới thiệu hợp lệ.");
                    }
                    ReferralCode refCode = referralCodeRepository.findByCode(request.getReferralCode())
                            .orElseThrow(() -> new RuntimeException("Mã giới thiệu không tồn tại."));

                    AffiliateProfile sponsorProfile = affiliateProfileRepository.findById(refCode.getOwnerId())
                            .orElseThrow(() -> new RuntimeException("Tuyến trên không hợp lệ."));

                    // 2. Lấy Role linh hoạt từ cấu hình
                    SystemConfig config = systemConfigRepository.findByKey("DEFAULT_AFFILIATE_ROLE_ID")
                            .orElseThrow(() -> new RuntimeException("Hệ thống chưa cấu hình Role cho CTV"));
                    Role userRole = roleRepository.findById(Long.valueOf(config.getValue()))
                            .orElseThrow(() -> new RuntimeException("Role cấu hình không tồn tại"));

                    // 3. Tạo User
                    user = User.builder()
                            .email(email)
                            .status(UserStatus.ACTIVE)
                            .password("")
                            .mustChangePassword(false)
                            .roles(new HashSet<>(Collections.singletonList(userRole)))
                            .build();
                    user = userRepository.save(user);

                    // 4. Móc nối Phả hệ & Lưu Profile
                    String parentPath = sponsorProfile.getLineagePath() != null ? sponsorProfile.getLineagePath() : "/";
                    String newPath = parentPath + user.getId() + "/";

                    AffiliateProfile profile = AffiliateProfile.builder()
                            .userId(user.getId())
                            .parentId(refCode.getOwnerId())
                            .lineagePath(newPath)
                            .fullName(name)
                            .kycStatus("PENDING")
                            .build();
                    affiliateProfileRepository.save(profile);

                    // 5. Sinh mã Referral ngay lập tức cho CTV mới này
                    referralService.generateAndSaveCode(user, "AFFILIATE");

                } else {
                    // XỬ LÝ CHO STUDENT (Mặc định)
                    Role userRole = roleRepository.findByName(roleName)
                            .orElseThrow(() -> new RuntimeException("Role " + roleName + " không tồn tại"));

                    user = User.builder()
                            .email(email)
                            .status(UserStatus.ACTIVE)
                            .password("")
                            .mustChangePassword(false)
                            .roles(new HashSet<>(Collections.singletonList(userRole)))
                            .build();
                    user = userRepository.save(user);

                    if ("STUDENT".equals(roleName)) {
                        StudentProfiles profile = StudentProfiles.builder()
                                .user(user)
                                .fullName(name)
                                .status(StudentStatus.ACTIVE)
                                .build();
                        studentProfileRepository.save(profile);
                    }
                }
            }

            SocialAccount newSocialAccount = SocialAccount.builder()
                    .provider("google")
                    .providerId(providerId)
                    .email(email)
                    .user(user)
                    .build();
            socialAccountRepository.save(newSocialAccount);
        }

        if (UserStatus.SUSPENDED.equals(user.getStatus()) || UserStatus.DELETED.equals(user.getStatus())) {
            throw new RuntimeException("Tài khoản đã bị khóa");
        }

        var accessToken = generateToken(user, ACCESS_TOKEN_VALIDITY);
        var refreshToken = generateToken(user, REFRESH_TOKEN_VALIDITY);

        // 🔥 THAY BẰNG HÀM HELPER ĐỂ CHỐNG SẬP REDIS
        saveActiveTokenToRedis(user.getId(), accessToken);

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

            // 🔥 THAY BẰNG HÀM HELPER ĐỂ CHỐNG SẬP REDIS
            saveActiveTokenToRedis(user.getId(), accessToken);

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

            Long userId = signToken.get("userId", Long.class);
            if (userId != null) {
                // 🔥 THAY BẰNG HÀM HELPER ĐỂ CHỐNG SẬP REDIS
                deleteActiveTokenFromRedis(userId);
            }
        } catch (JwtException | IllegalArgumentException e) {
            log.error("Lỗi khi xử lý logout token", e);
        }
    }

    // ================= REGISTER =================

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

        // 🌟 3. Tạo đường link Reset chuẩn
        String link = frontendUrl + "/auth/reset-password?token=" + token;
        log.info(">>> CLICK VÀO ĐÂY ĐỂ RESET PASSWORD: {}", link); // Giữ lại cho anh em dev test

        // 🌟 4. Đóng gói dữ liệu gửi Facade (Đã chuẩn hóa Payload)
        try {
            String userName = (user.getFullName() != null && !user.getFullName().trim().isEmpty())
                    ? user.getFullName()
                    : user.getEmail().split("@")[0];

            // Nội dung thông báo
            String messageContent = "Hệ thống nhận được yêu cầu đặt lại mật khẩu cho tài khoản của bạn. Vui lòng bấm vào nút bên dưới để thiết lập mật khẩu mới. Link này có hiệu lực trong 15 phút.";

            // 🌟 CHUẨN PAYLOAD: Sử dụng SystemAlertPayload
            NotificationPayloads.SystemAlertPayload payload = new NotificationPayloads.SystemAlertPayload(
                    userName,       // recipientName
                    messageContent, // mainMessage
                    link            // targetUrl (Link reset)
            );

            // Dùng EMAIL_ONLY vì user đang ở ngoài trang đăng nhập, không đọc được chuông web
            notificationFacadeService.sendNotification(
                    user.getId(),
                    "🔒 Yêu cầu khôi phục mật khẩu",
                    messageContent,
                    link, // Link điều hướng cho tầng Facade
                    NotificationType.AUTH_RESET_PASSWORD,
                    NotificationChannel.EMAIL_ONLY,
                    payload // 🔥 ĐÃ SỬA: Truyền object payload vào đây
            );
            log.info("Đã đẩy email Reset Password vào Queue cho: {}", email);
        } catch (Exception e) {
            log.error("Lỗi khi đẩy email Reset Password vào Queue cho {}: {}", email, e.getMessage());
        }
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

    // ==============================================================
    // 🔥 REDIS DEFENSIVE PROGRAMMING HELPERS
    // ==============================================================

    private void saveActiveTokenToRedis(Long userId, String accessToken) {
        try {
            String redisKey = REDIS_ACTIVE_TOKEN_PREFIX + userId;
            redisTemplate.opsForValue().set(redisKey, accessToken, ACCESS_TOKEN_VALIDITY, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("⚠️ Mất kết nối Redis. Không thể lưu Active Token cho User {}: {}", userId, e.getMessage());
        }
    }

    private void deleteActiveTokenFromRedis(Long userId) {
        try {
            redisTemplate.delete(REDIS_ACTIVE_TOKEN_PREFIX + userId);
        } catch (Exception e) {
            log.warn("⚠️ Mất kết nối Redis. Không thể xóa Active Token cho User {}: {}", userId, e.getMessage());
        }
    }
}