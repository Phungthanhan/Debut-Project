package org.example.goalinproject.user.service.impl;

import com.google.api.client.util.Value;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
// --- ĐÃ BỎ EMAIL SERVICE VÀ THÊM FACADE ---
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
// ------------------------------------------
import org.example.goalinproject.user.dto.request.UserUpdateRequest;
import org.example.goalinproject.user_management.dto.request.AssignRoleRequest;
import org.example.goalinproject.user_management.dto.request.CreateOfficeAdminRequest;
import org.example.goalinproject.user_management.dto.request.UpdateUserStatusRequest;
import org.example.goalinproject.user_management.dto.response.*;
import org.example.goalinproject.user_management.service.AuditService;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.springframework.cache.annotation.CacheEvict;
import org.example.goalinproject.entity.*;

import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.user.enums.UserStatus;
import org.example.goalinproject.user.service.UserService;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorApplicationRepository instructorApplicationRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final StaffProfileRepository staffProfileRepository;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;
    private final NotificationFacadeService notificationFacadeService;

    // ========================================================================
    // 1. SELF SERVICE (USER TỰ THAO TÁC)
    // ========================================================================
    @Override
    public List<String> getMyPermissions() {
        var context = SecurityContextHolder.getContext();
        String email = context.getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return user.getRoles().stream()
                .map(role -> role.getName())
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getMyInfo(User user) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDetailResponse> getAllUsers() {
        List<User> users = userRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        return users.stream().map(user -> UserDetailResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .status(user.getStatus() != null ? user.getStatus().name() : "UNKNOWN")
                .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toList()))
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build()
        ).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Override
    public UserResponse getMyInfo() {
        var context = SecurityContextHolder.getContext();
        String email = context.getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        var response = UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(null)
                .status(user.getStatus().name())
                .roles(user.getRoles().stream()
                        .map(Role::getName)
                        .collect(Collectors.toSet()))
                .authProvider((user.getPassword() == null || user.getPassword().isEmpty()) ? "GOOGLE" : "LOCAL")

                // 👇 BỔ SUNG 4 DÒNG NÀY VÀO BUILDER 👇
                .lastLoginAt(user.getLastLoginAt())
                .passwordSetAt(user.getPasswordSetAt())
                .createdAt(user.getCreatedAt())
                .mustChangePassword(user.getMustChangePassword())
                // 👆 ------------------------------ 👆

                .build();

        Set<String> roles = response.getRoles();

        if (roles.contains("STUDENT")) {
            handleStudentProfile(user, response);
        } else if (roles.contains("INSTRUCTOR")) {
            handleInstructorProfile(user, response);
        }
        else {
            handleStaffProfile(user, response);
        }

        if (response.getFullName() == null) {
            String defaultName = email.split("@")[0];
            response.setFullName(defaultName);
        }

        return response;
    }

    // ========================================================================
    // 2. ADMIN MANAGEMENT (QUẢN TRỊ VIÊN THAO TÁC)
    // ========================================================================

    @Transactional(readOnly = true)
    @Override
    public UserDetailResponse getUserDetail(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return UserDetailResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(null)
                .status(user.getStatus() != null ? user.getStatus().name() : "UNKNOWN")
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .roles(user.getRoles().stream()
                        .map(Role::getName)
                        .toList())
                .build();
    }

    @Transactional
    @Override
    public CreateOfficeAdminResponse createOfficeAdmin(CreateOfficeAdminRequest request) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentAdmin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));

        List<User> oldAdmins = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("OFFICE_ADMIN")))
                .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                .toList();

        for (User oldAdmin : oldAdmins) {
            if (!oldAdmin.getEmail().equalsIgnoreCase(request.getEmail())) {
                oldAdmin.setStatus(UserStatus.SUSPENDED); // Khóa tài khoản
                userRepository.save(oldAdmin);

                auditService.logAction(
                        currentAdmin.getId(),
                        "Hệ thống tự động khóa Admin cũ: " + oldAdmin.getEmail(),
                        "USER",
                        oldAdmin.getId(),
                        UserStatus.ACTIVE.name(),
                        UserStatus.SUSPENDED.name(),
                        getClientIpAddress()
                );
            }
        }

        Optional<User> existingUserOpt = userRepository.findByEmail(request.getEmail());
        User user = existingUserOpt.orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(request.getEmail());
            newUser.setRoles(new HashSet<>());
            return newUser;
        });

        user.setStatus(UserStatus.ACTIVE);
        Role officeAdminRole = roleRepository.findByName("OFFICE_ADMIN")
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        user.getRoles().add(officeAdminRole);

        String randomPassword = java.util.UUID.randomUUID().toString().substring(0, 8);
        user.setPassword(passwordEncoder.encode(randomPassword));
        user.setMustChangePassword(true);
        userRepository.save(user);

        auditService.logAction(
                currentAdmin.getId(),
                "Thiết lập Office Admin mới: " + user.getEmail(),
                "USER",
                user.getId(),
                null,
                user,
                getClientIpAddress()
        );

        // --- ĐÃ SỬA: GỌI QUA FACADE THAY VÌ EMAIL TRỰC TIẾP ---
        try {
            String targetUrl = frontendUrl + "/auth/login";

            // 🔥 ĐÃ SỬA: Xóa Map, thay bằng CredentialPayload
            NotificationPayloads.CredentialPayload payload = new NotificationPayloads.CredentialPayload(
                    "Quản trị viên", // recipientName
                    user.getEmail(), // email
                    randomPassword,  // password
                    targetUrl        // loginUrl
            );

            notificationFacadeService.sendNotification(
                    user.getId(),
                    "🛡️ Chào mừng Admin mới!",
                    "Tài khoản Office Admin của bạn đã được khởi tạo thành công.",
                    targetUrl, // Link đưa họ về trang đăng nhập
                    NotificationType.NEW_ADMIN_PASSWORD,
                    NotificationChannel.WEB_AND_EMAIL,
                    payload // 🔥 ĐÃ SỬA: Truyền object payload vào đây
            );
        } catch (Exception e) {
            log.error("Lỗi khi gửi thông báo cấp mật khẩu Admin", e);
        }
        // ------------------------------------------------------

        return CreateOfficeAdminResponse.builder().userId(user.getId()).email(user.getEmail()).role("OFFICE_ADMIN").status("active").build();
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    @Transactional
    @Override
    public UpdateUserStatusResponse updateUserStatus(Long userId, UpdateUserStatusRequest request) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentAdmin = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));

        UserStatus newStatus;
        try {
            newStatus = UserStatus.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new AppException(ErrorCode.STATUS_INVALID);
        }

        UserStatus oldStatus = targetUser.getStatus();

        if (targetUser.getId().equals(currentAdmin.getId()) && newStatus != UserStatus.ACTIVE) {
            throw new AppException(ErrorCode.ACTION_NOT_ALLOWED);
        }

        boolean isTargetSuperAdmin = targetUser.getRoles().stream()
                .anyMatch(role -> role.getName().equals("SUPER_ADMIN"));
        if (isTargetSuperAdmin && newStatus != UserStatus.ACTIVE) {
            long activeSuperAdmins = userRepository.countByRoleNameAndStatus("SUPER_ADMIN", UserStatus.ACTIVE);
            if (activeSuperAdmins <= 1) {
                throw new AppException(ErrorCode.ACTION_NOT_ALLOWED);
            }
        }

        targetUser.setStatus(newStatus);
        targetUser.setUpdatedAt(LocalDateTime.now());
        userRepository.save(targetUser);

        auditService.logAction(
                currentAdmin.getId(),
                "Đã cập nhật trạng thái thành " + newStatus,
                "USER",
                targetUser.getId(),
                oldStatus.name(),
                newStatus.name(),
                getClientIpAddress()
        );
        return UpdateUserStatusResponse.builder()
                .userId(targetUser.getId())
                .oldStatus(oldStatus.name())
                .newStatus(newStatus.name())
                .updatedAt(LocalDateTime.now())
                .updatedBy(currentAdmin.getId())
                .build();
    }

    @Transactional
    @Override
    @CacheEvict(value = "user_permissions", key = "#targetUserId")
    public AssignRoleResponse assignUserRole(Long targetUserId, AssignRoleRequest request) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentAdmin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (targetUser.getId().equals(currentAdmin.getId())) {
            throw new AppException(ErrorCode.SELF_ACTION_NOT_ALLOWED);
        }
        boolean isTargetSuperAdmin = targetUser.getRoles().stream()
                .anyMatch(r -> r.getName().equals("SUPER_ADMIN"));
        if (isTargetSuperAdmin) {
            throw new AppException(ErrorCode.SUPER_ADMIN_IMMUTABLE);
        }

        Set<Role> newRoles = new HashSet<>();
        for (String roleCode : request.getRoleCodes()) {
            Role role = roleRepository.findByName(roleCode)
                    .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));

            if (role.getName().equals("SUPER_ADMIN") || role.getName().equals("OFFICE_ADMIN")) {
                boolean isAdminSuper = currentAdmin.getRoles().stream()
                        .anyMatch(r -> r.getName().equals("SUPER_ADMIN"));
                if (!isAdminSuper) {
                    throw new AppException(ErrorCode.PERMISSION_DENIED);
                }
            }
            newRoles.add(role);
        }

        String previousRoleStr = targetUser.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.joining(","));

        targetUser.setRoles(newRoles);
        targetUser.setUpdatedAt(LocalDateTime.now());
        userRepository.save(targetUser);

        String newRoleStr = newRoles.stream()
                .map(Role::getName)
                .collect(Collectors.joining(","));

        auditService.logAction(
                currentAdmin.getId(),
                "Đã gán Role mới: " + newRoleStr,
                "USER",
                targetUser.getId(),
                previousRoleStr,
                newRoleStr,
                getClientIpAddress()
        );
        return AssignRoleResponse.builder()
                .userId(targetUser.getId())
                .previousRole(previousRoleStr)
                .newRole(newRoleStr)
                .updatedBy(currentAdmin.getId())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // ========================================================================
    // 3. ROLE MANAGEMENT
    // ========================================================================

    @Transactional(readOnly = true)
    @Override
    public List<RoleResponse> getAllRoles(Boolean includePermissions, String status) {
        List<Role> roles = roleRepository.findAll();
        return roles.stream().map(role -> {
            List<PermissionResponse> permissionResponses = null;
            if (Boolean.TRUE.equals(includePermissions)) {
                permissionResponses = role.getPermissions().stream()
                        .map(perm -> PermissionResponse.builder()
                                .code(perm.getName())
                                .description(perm.getDescription())
                                .build())
                        .collect(Collectors.toList());
            }
            return RoleResponse.builder()
                    .roleCode(role.getName())
                    .roleName(role.getDescription())
                    .permissions(permissionResponses)
                    .build();
        }).collect(Collectors.toList());
    }

    // ========================================================================
    // 4. PRIVATE HELPERS
    // ========================================================================

    private void handleStudentProfile(User user, UserResponse response) {
        studentProfileRepository.findByUserId(user.getId())
                .ifPresent(profile -> {
                    response.setFullName(profile.getFullName());
                    response.setAvatar(profile.getAvatar());
                    response.setProfile(new Object() {
                        public final String phone = profile.getPhone();
                    });

                });
    }

    private void handleInstructorProfile(User user, UserResponse response) {
        instructorProfileRepository.findByUserId(user.getId())
                .ifPresent(profile -> {
                    response.setFullName(profile.getFullName());
                    response.setPhone(profile.getPhone());
                    response.setAvatar(profile.getAvatar());
                    response.setDiscType(profile.getDiscType());
                });
        instructorApplicationRepository.findByUserId(user.getId())
                .ifPresent(application ->
                        response.setApplicationStatus(String.valueOf(application.getStatus()))
                );
    }

    @Override
    public List<User> findAllById(List<Long> userIds) {
        return userRepository.findAllById(userIds);
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public Boolean existsById(Long id) {
        return userRepository.existsById(id);
    }

    @Override
    public List<Long> findUserIdsByEmailContaining(String keyword) {
        return userRepository.findUserIdsByEmailContaining(keyword);
    }

    private String getClientIpAddress() {
        return Optional.ofNullable(org.springframework.web.context.request.RequestContextHolder.getRequestAttributes())
                .filter(org.springframework.web.context.request.ServletRequestAttributes.class::isInstance)
                .map(org.springframework.web.context.request.ServletRequestAttributes.class::cast)
                .map(org.springframework.web.context.request.ServletRequestAttributes::getRequest)
                .map(request -> {
                    String xForwardFor = request.getHeader("X-Forwarded-For");
                    if (xForwardFor != null && !xForwardFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardFor)) {
                        return xForwardFor.split(",")[0].trim();
                    }
                    return request.getRemoteAddr();
                })
                .orElse("Unknown");
    }
    private void handleStaffProfile(User user, UserResponse response) {
        staffProfileRepository.findByUserId(user.getId())
                .ifPresent(profile -> {
                    response.setFullName(profile.getFullName());
                    response.setAvatar(profile.getAvatar());
                    response.setProfile(new Object() {
                        public final String phone = profile.getPhone();
                    });
                });
    }
    @Transactional
    @Override
    public UserResponse updateMyInfo(UserUpdateRequest request) {
        var context = SecurityContextHolder.getContext();
        String email = context.getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        // 1. Chặn: Nếu là Học viên hoặc Giảng viên thì không được dùng API này
        if (roles.contains("STUDENT") || roles.contains("INSTRUCTOR")) {
            throw new AppException(ErrorCode.ACTION_NOT_ALLOWED);
        }

        // 2. Lưu thông tin vào bảng staff_profiles
        staffProfileRepository.findByUserId(user.getId()).ifPresentOrElse(
                profile -> {
                    // Đã có profile -> Cập nhật
                    if (request.getFullName() != null) profile.setFullName(request.getFullName());
                    if (request.getAvatar() != null) profile.setAvatar(request.getAvatar());
                    if (request.getPhone() != null) profile.setPhone(request.getPhone());
                    staffProfileRepository.save(profile);
                },
                () -> {
                    // Chưa có profile -> Tạo mới lần đầu
                    StaffProfile newProfile = new StaffProfile();
                    newProfile.setUser(user); // Liên kết khóa ngoại với User
                    newProfile.setFullName(request.getFullName());
                    newProfile.setAvatar(request.getAvatar());
                    newProfile.setPhone(request.getPhone());
                    staffProfileRepository.save(newProfile);
                }
        );

        // 3. Trả về dữ liệu mới nhất
        return getMyInfo();
    }
}