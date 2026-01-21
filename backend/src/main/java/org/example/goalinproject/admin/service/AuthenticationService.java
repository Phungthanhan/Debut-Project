package org.example.goalinproject.admin.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import org.example.goalinproject.auth.dto.request.*;
import org.example.goalinproject.auth.dto.response.LoginResponse;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.common.notification.email.EmailServiceImpl;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.dto.request.RegisterInstructorRequest;
import org.example.goalinproject.user.dto.request.RegisterStudentRequest;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.user.enums.InstructorApplicationStatus;
import org.example.goalinproject.user.enums.StudentStatus;
import org.example.goalinproject.user.enums.TeachingStatus;
import org.example.goalinproject.user.enums.UserStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final InstructorApplicationRepository instructorApplicationRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;

    // 1. Lấy các tham số từ file config
    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.access-token-valid-duration}")
    protected long ACCESS_TOKEN_VALIDITY; // ví dụ: 3600 giây

    @NonFinal
    @Value("${jwt.refresh-token-valid-duration}")
    protected long REFRESH_TOKEN_VALIDITY; // ví dụ: 604800 giây

    // URL để verify token của Google
    private static final String GOOGLE_USER_INFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo?access_token=";

    @Transactional
    public LoginResponse loginWithSocial(SocialLoginRequest request) {

        // 1. Gọi sang Google để lấy thông tin user
        Map<String, Object> googleUserInfo = getGoogleUserInfo(request.getToken());

        String email = (String) googleUserInfo.get("email");
        String providerId = (String) googleUserInfo.get("sub");
        String name = (String) googleUserInfo.get("name");
        // String picture = (String) googleUserInfo.get("picture"); // Dùng nếu muốn lưu avatar

        if (email == null) {
            throw new RuntimeException("Token không hợp lệ hoặc không có quyền truy cập email");
        }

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
                // Email đã tồn tại (do đăng ký thủ công từ trước) -> Chỉ cần Link tài khoản
                user = userOpt.get();
            } else {
                // CASE 3: User mới hoàn toàn -> Tạo User + Role + Profile

                // A. Xác định Role (Mặc định là STUDENT nếu không gửi lên)
                String roleName = request.getRole() != null ? request.getRole().toUpperCase() : "STUDENT";

                Role userRole = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new RuntimeException("Role " + roleName + " không tồn tại"));

                // B. Tạo User
                user = User.builder()
                        .email(email)
                        .status(UserStatus.active)
                        .password("") // Password rỗng vì login google
                        .mustChangePassword(false)
                        .roles(new HashSet<>(Collections.singletonList(userRole))) // <--- GÁN ROLE TẠI ĐÂY
                        .build();
                user = userRepository.save(user);

                // C. Tạo Profile dựa trên Role
                if ("STUDENT".equals(roleName)) {
                    StudentProfiles profile = StudentProfiles.builder()
                            .user(user)
                            .fullName(name) // Lấy tên từ Google
                            .status(StudentStatus.active)
                            // .avatar(picture) // Nếu bảng profile có cột avatar
                            .build();
                    studentProfileRepository.save(profile);

                } else if ("INSTRUCTOR".equals(roleName)) {
                    // Logic tạo InstructorApplication (nếu cần)
                    // InstructorApplication app = InstructorApplication.builder().user(user).status("PENDING").build();
                    // instructorApplicationRepository.save(app);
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
        if (UserStatus.suspended.equals(user.getStatus()) || UserStatus.deleted.equals(user.getStatus())) {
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

    // Hàm phụ trợ: Gọi Google API
    // Sửa lại method getGoogleUserInfo
    private Map<String, Object> getGoogleUserInfo(String accessToken) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();

        // Gửi token qua Header thay vì nối chuỗi URL
        headers.setBearerAuth(accessToken);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            // URL gốc không cần ?access_token= nữa
            String url = "https://www.googleapis.com/oauth2/v3/userinfo";

            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );
            return response.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xác thực với Google: " + e.getMessage());
        }
    }

    // ==========================================
    // LOGIC ĐĂNG NHẬP (LOGIN)
    // ==========================================
    // Thêm annotation @Slf4j lên đầu class nếu chưa có, hoặc dùng System.out.println cũng được
    public LoginResponse authenticate(LoginRequest request){
        System.out.println("---------- BẮT ĐẦU DEBUG LOGIN ----------");
        System.out.println("1. Email nhận được: " + request.getEmail());
        System.out.println("2. Password người dùng nhập: " + request.getPassword());

        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    System.out.println(">>> LỖI: Không tìm thấy Email trong DB!");
                    return new RuntimeException("Email không tồn tại");
                });

        System.out.println("3. Tìm thấy User ID: " + user.getId());
        System.out.println("4. Password Hash trong DB: [" + user.getPassword() + "]"); // Log có ngoặc [] để xem có dấu cách thừa không
        System.out.println("5. Status trong DB: " + user.getStatus());

        // SỬA QUAN TRỌNG: Dùng this.passwordEncoder thay vì new BCryptPasswordEncoder()
        // Để đảm bảo thuật toán khớp với lúc đăng ký
        // ... code phía trên
        boolean authenticated = this.passwordEncoder.matches(request.getPassword(), user.getPassword());

        System.out.println("6. Kết quả so sánh mật khẩu: " + authenticated);

        if (!authenticated) {
            // 👇 THÊM 2 DÒNG NÀY ĐỂ LẤY HASH CHUẨN TỪ MÁY BẠN
            String hashChuan = this.passwordEncoder.encode("123456");
            System.out.println(">>> COPY HASH NAY VAO DB: " + hashChuan);

            System.out.println(">>> LỖI: Mật khẩu không khớp!");
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        // ... code phía dưới
        System.out.println(">>> ĐĂNG NHẬP THÀNH CÔNG!");
        System.out.println("-----------------------------------------");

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

    // ==========================================
    // LOGIC CẤP LẠI TOKEN (REFRESH)
    // ==========================================
    public LoginResponse refreshToken(String refreshToken) {
        // 1. Verify token xem có hợp lệ/hết hạn không
        // (Nếu sai verifyToken sẽ ném Exception -> Controller bắt lỗi trả về 401)
        var signedJWT = verifyToken(refreshToken);

        // 2. Lấy thông tin user từ token cũ
        var email = signedJWT.getSubject();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // 3. Tạo Access Token mới (Refresh Token vẫn giữ nguyên hoặc tạo mới tùy logic, ở đây mình tạo mới cả access token thôi)
        var newAccessToken = generateToken(user, ACCESS_TOKEN_VALIDITY);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken) // Trả lại refresh token cũ (hoặc tạo mới nếu muốn xoay vòng)
                .authenticated(true)
                .build();
    }

    // ==========================================
    // HÀM PRIVATE HỖ TRỢ
    // ==========================================

    // Hàm tạo Token chung (dùng cho cả Access và Refresh)
    private String generateToken(User user, long durationSeconds) {
        var secretKeyBytes = SIGNER_KEY.getBytes();
        var secretKey = Keys.hmacShaKeyFor(secretKeyBytes);

        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(user.getEmail())
                .setIssuer("GoalinProject")
                .setIssuedAt(new Date())
                // Quan trọng: Tính thời gian hết hạn dựa trên tham số truyền vào
                .setExpiration(new Date(
                        Instant.now().plusSeconds(durationSeconds).toEpochMilli()
                ))
                .claim("userId", user.getId())
                .claim("scope", user.getStatus())
                .signWith(secretKey, SignatureAlgorithm.HS512)
                .compact();
    }

    // Hàm kiểm tra và giải mã Token
    private Claims verifyToken(String token) {
        var secretKeyBytes = SIGNER_KEY.getBytes();
        var secretKey = Keys.hmacShaKeyFor(secretKeyBytes);

        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    @Transactional
    public UserResponse registerStudent(RegisterStudentRequest request) {
        // 1. Kiểm tra Email đã tồn tại chưa (Error Case: 409)
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại"); // Bạn nên dùng Custom Exception để map ra lỗi 409
        }

        // 2. Tìm Role STUDENT

        Role studentRole = roleRepository.findByName("STUDENT")
                .orElseThrow(() -> new RuntimeException("Role STUDENT chưa được định nghĩa trong DB"));

        // 3. Tạo User Entity
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.active)
                .roles(new HashSet<>(Set.of(studentRole))) // Gán role
                .build();

        // Lưu User trước để có ID
        user = userRepository.save(user);

        // 4. Tạo Student Profile Entity

        StudentProfiles profile = StudentProfiles.builder()
                .user(user) // Link với user vừa tạo
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .status(StudentStatus.active) // Theo schema DB của bạn
                .build();

        studentProfileRepository.save(profile);

        // 5. Trả về Response
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .status(user.getStatus().name())
                .roles(Set.of("STUDENT")) // Hardcode hoặc map từ entity
                .authProvider("LOCAL") // Set authProvider to LOCAL
                .build();
    }

    @Transactional
    public UserResponse registerInstructor(RegisterInstructorRequest request) {
        // 1. Kiểm tra Email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại");
        }

        // 2. Tìm Role INSTRUCTOR
        Role instructorRole = roleRepository.findByName("INSTRUCTOR")
                .orElseThrow(() -> new RuntimeException("Role INSTRUCTOR chưa được định nghĩa"));

        // 3. Tạo User
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.active) // User active để login được, nhưng chưa làm được gì vì profile pending
                .roles(new HashSet<>(Set.of(instructorRole)))
                .build();
        user = userRepository.save(user);

        // 4. Tạo Instructor Profile (Lưu thông tin cá nhân + CV)
        InstructorProfile profile = InstructorProfile.builder()
                .user(user)
                .cvUrl(request.getCvUrl())
                .fullName(request.getFullName()) // <--- Nhớ thêm cột này vào DB Instructor_Profile
                .phone(request.getPhone())       // <--- Nhớ thêm cột này vào DB Instructor_Profile
                .teachingStatus(TeachingStatus.pending)       // Trạng thái giảng dạy chờ duyệt
                .internalRatingScore(BigDecimal.valueOf(0.0))
                .canBeAssignedClass(false)
                .build();
        instructorProfileRepository.save(profile);

        // 5. Tạo Instructor Application (Hồ sơ ứng tuyển để Admin duyệt)
        InstructorApplication application = InstructorApplication.builder()
                .user(user)
                .status(InstructorApplicationStatus.pending)
                .build();
        instructorApplicationRepository.save(application);

        // 6. Trả về kết quả
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .status(user.getStatus().name())
                .roles(Set.of("INSTRUCTOR"))
                .applicationStatus("pending") // Trả về status hồ sơ
                .authProvider("LOCAL") // Set authProvider to LOCAL
                .build();
    }

    public LoginResponse refreshToken(RefreshRequest request) {

        // 1. Verify token (Check chữ ký & Hết hạn)
        // Nếu token sai hoặc hết hạn, thư viện JJWT sẽ ném ra JwtException
        // Ta cần bắt nó để trả về lỗi 401
        try {
            var signedJWT = verifyToken(request.getRefreshToken());

            // 2. Lấy thông tin user từ token (Subject là email)
            String email = signedJWT.getSubject();

            // 3. Kiểm tra User còn tồn tại không (Error: 404)
            var user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

            // 4. Kiểm tra User có bị khóa không (Optional nhưng nên có)
            if (user.getStatus() != UserStatus.active) {
                throw new AppException(ErrorCode.USER_LOCKED);
            }

            // 5. Tạo cặp Token mới (Rotation)
            var accessToken = generateToken(user, ACCESS_TOKEN_VALIDITY);
            var refreshToken = generateToken(user, REFRESH_TOKEN_VALIDITY);

            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .authenticated(true)
                    .build();

        } catch (JwtException | IllegalArgumentException e) {
            System.err.println("=== LỖI VERIFY TOKEN ===");
            e.printStackTrace(); // In toàn bộ lỗi ra console
            // ================================

            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }

    // 2. THÊM hàm Logout
    public void logout(LogoutRequest request) {
        try {
            // Verify để lấy thông tin token (đặc biệt là ID và thời gian hết hạn)
            var signToken = verifyToken(request.getToken());

            String jit = signToken.getId(); // Lấy ID của token
            Date expiryTime = signToken.getExpiration();

            // Lưu vào bảng InvalidatedToken
            InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                    .id(jit)
                    .expiryTime(expiryTime)
                    .build();

            invalidatedTokenRepository.save(invalidatedToken);

        } catch (JwtException | IllegalArgumentException e) {
            // Nếu token đã hết hạn hoặc sai thì coi như logout thành công luôn
            // Không cần ném lỗi, vì mục đích cuối cùng là vô hiệu hóa nó
            // log.info("Token already expired or invalid");
        }
    }

    @Transactional
    public void forgotPassword(String email) {
        // 1. Tìm User (Nếu không thấy thì Return luôn, KHÔNG báo lỗi)
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            // Log nhẹ để admin biết, nhưng user thì không biết
            // log.info("Forgot password request for non-existent email: {}", email);
            return;
        }

        // 2. Xóa các token cũ của user này (nếu có) để tránh spam
        passwordResetTokenRepository.deleteByUser(user);

        // 3. Tạo Token ngẫu nhiên (UUID là đủ tốt)
        String token = UUID.randomUUID().toString();

        // 4. Lưu Token vào DB (Hết hạn sau 15 phút)
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryTime(new Date(System.currentTimeMillis() + 15 * 60 * 1000)) // 15 phút
                .build();

        passwordResetTokenRepository.save(resetToken);

        // 5. Gửi Email (Frontend URL)
        // Giả sử link Frontend là: http://localhost:3000/reset-password?token=...
        String link = "http://localhost:5173/auth/reset-password?token=" + token;
        System.out.println(">>> CLICK VÀO ĐÂY ĐỂ RESET PASSWORD: " + link);

        String emailContent = "<p>Xin chào,</p>"
                + "<p>Bạn đã yêu cầu đặt lại mật khẩu. Vui lòng click vào link dưới đây:</p>"
                + "<p><a href=\"" + link + "\">Đặt lại mật khẩu</a></p>"
                + "<p>Link này sẽ hết hạn sau 15 phút.</p>";

        emailService.sendEmail(user.getEmail(), "Yêu cầu đặt lại mật khẩu", emailContent);
    }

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

        // 4. Cập nhật mật khẩu mới
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        // 5. Cập nhật các thông tin phụ (theo DB schema của bạn)
        user.setMustChangePassword(false); // Đã đổi pass rồi thì tắt cờ này đi
        user.setPasswordSetAt(LocalDateTime.now()); // Ghi nhận thời điểm đổi pass

        userRepository.save(user);

        // 6. Xóa Token sau khi dùng xong (One-time use)
        // Để user không thể dùng lại link cũ
        passwordResetTokenRepository.delete(resetToken);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        // 1. Lấy thông tin User đang đăng nhập từ SecurityContext
        var context = SecurityContextHolder.getContext();
        String email = context.getAuthentication().getName();


        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // 2. Kiểm tra mật khẩu cũ (Error: 400 Bad Request)
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.PASSWORD_INCORRECT);
        }

        // 3. Kiểm tra mật khẩu mới có trùng mật khẩu cũ không (Error: 400)
        // Lưu ý: Phải dùng matches để so sánh raw password với hash password
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.PASSWORD_EXISTED);
        }

        // 4. Cập nhật mật khẩu mới
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordSetAt(LocalDateTime.now()); // Cập nhật thời gian đổi pass
        user.setMustChangePassword(false); // Tắt cờ bắt buộc đổi pass (nếu có)

        userRepository.save(user);
    }


}
