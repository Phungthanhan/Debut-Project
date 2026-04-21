package org.example.goalinproject.user_management.service.impl;

import com.google.api.client.util.Value;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.user_management.dto.request.AcceptInvitationRequest;
import org.example.goalinproject.user_management.dto.request.InvitationCreateRequest;
import org.example.goalinproject.user_management.dto.request.AcceptInvitationGoogleRequest;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.enums.TeachingStatus;
import org.example.goalinproject.user.enums.UserStatus;
import org.example.goalinproject.user_management.service.InvitationService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvitationServiceImpl implements InvitationService {
    private final UserInvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final SocialAccountRepository socialAccountRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    // 🌟 1. THAY THẾ EmailService BẰNG NotificationFacadeService
    private final NotificationFacadeService notificationFacadeService;

    // 🌟 Lấy đường dẫn Frontend từ cấu hình để nhúng vào nút bấm
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    public UserInvitation createInvitation(InvitationCreateRequest request, Long adminId) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email này đã là thành viên hệ thống!");
        }

        if (invitationRepository.existsByEmailAndStatus(request.getEmail(), "pending")) {
            throw new RuntimeException("Email này đang có lời mời chờ xử lý.");
        }

        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role không tồn tại"));

        UserInvitation invitation = UserInvitation.builder()
                .email(request.getEmail())
                .invitedRole(role)
                .invitedBy(adminId)
                .inviteToken(UUID.randomUUID().toString())
                .status("pending")
                .expiresAt(LocalDateTime.now().plusDays(7))
                .build();

        UserInvitation savedInvite = invitationRepository.save(invitation);

        // 🌟 2. Gọi hàm gửi email qua Facade
        sendInviteNotification(savedInvite);

        return savedInvite;
    }

    @Override
    public void resendInvitation(Long id) {
        UserInvitation invitation = invitationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lời mời"));

        if (!"pending".equals(invitation.getStatus()) && !"expired".equals(invitation.getStatus())) {
            throw new RuntimeException("Chỉ có thể gửi lại lời mời đang chờ hoặc đã hết hạn.");
        }

        invitation.setExpiresAt(LocalDateTime.now().plusDays(7));
        invitation.setStatus("pending");
        UserInvitation savedInvite = invitationRepository.save(invitation);

        // 🌟 2. Gọi hàm gửi email qua Facade
        sendInviteNotification(savedInvite);
    }

    /**
     * 🌟 HÀM HELPER: Xử lý logic gửi email cho Khách (Guest) qua Facade Queue
     */
    private void sendInviteNotification(UserInvitation invite) {
        try {
            // Xây dựng Link chấp nhận lời mời để gửi sang Brevo
            String actionUrl = frontendUrl + "/invite/accept?token=" + invite.getInviteToken();

            // 🌟 CHUẨN ENTERPRISE: Thay Map bằng Payload
            NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                    "bạn",                                    // recipientName
                    invite.getInvitedRole().getName(),        // roleName
                    "Hệ thống Goalin",                        // classTitle (Dùng tên hệ thống)
                    "Bạn đã được mời tham gia vào hệ thống.", // description
                    actionUrl                                 // targetUrl
            );

            // Dùng sendCrmEmailToGuest vì người này chưa có tài khoản trong bảng User
            notificationFacadeService.sendCrmEmailToGuest(
                    invite.getEmail(),
                    NotificationType.SYSTEM_USER_INVITATION.getFallbackTemplateId(),
                    payload // 🔥 ĐÃ SỬA: Truyền Object payload vào đây
            );
            log.info("Đã đẩy email mời tham gia hệ thống vào Queue cho: {}", invite.getEmail());

        } catch (Exception e) {
            log.error("Lỗi khi đưa email mời tham gia vào hàng đợi Queue cho: {}", invite.getEmail(), e);
        }
    }

    // --- 3. XÓA LỜI MỜI ---
    // --- 3. XÓA LỜI MỜI (ĐÃ CẬP NHẬT) ---
    @Override
    @Transactional // 👈 Rất quan trọng: Đảm bảo nếu xóa User lỗi thì Lời mời cũng không bị xóa
    public void deleteInvitation(Long id) {
        // 1. Tìm lời mời
        UserInvitation invitation = invitationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lời mời"));

        String email = invitation.getEmail();
        invitationRepository.delete(invitation);
        userRepository.findByEmail(email).ifPresent(user -> {
            // Kiểm tra: Nếu là Giảng viên thì xóa cả Profile trước khi xóa User
            instructorProfileRepository.deleteByUserId(user.getId());

            // Xóa các tài khoản mạng xã hội liên quan (nếu có)
            socialAccountRepository.deleteByUserId(user.getId());

            // Cuối cùng là xóa User
            userRepository.delete(user);

            System.out.println("🔥 Đã xóa tài khoản chờ của email: " + email);
        });
    }
    // --- 4. VALIDATE TOKEN ---
    @Override
    public UserInvitation validateToken(String token) {
        UserInvitation invitation = invitationRepository.findByInviteToken(token)
                .orElseThrow(() -> new RuntimeException("Token không tồn tại"));

        if (!"pending".equals(invitation.getStatus())) {
            throw new RuntimeException("Lời mời này không còn hiệu lực.");
        }
        if (invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            invitation.setStatus("expired");
            invitationRepository.save(invitation);
            throw new RuntimeException("Lời mời đã hết hạn.");
        }
        return invitation;
    }

    // --- 5. CHẤP NHẬN BẰNG PASSWORD ---
    @Transactional
    public void acceptInvitation(AcceptInvitationRequest request) {
        UserInvitation invitation = validateToken(request.getToken());

        User newUser = createUserCore(invitation, request.getPassword());
        String defaultName = invitation.getEmail().split("@")[0];
        finalizeInvitation(invitation, newUser, defaultName, null);
    }

    // --- 6. CHẤP NHẬN BẰNG GOOGLE ---
    @Override
    @Transactional
    public void acceptInvitationWithGoogle(AcceptInvitationGoogleRequest request) {
        UserInvitation invitation = validateToken(request.getToken());

        if (!invitation.getEmail().equalsIgnoreCase(request.getGoogleEmail())) {
            throw new RuntimeException("Email Google không trùng khớp với lời mời.");
        }

        User newUser = createUserCore(invitation, null);

        SocialAccount socialAccount = SocialAccount.builder()
                .user(newUser)
                .provider("google")
                .providerId(request.getGoogleId())
                .email(request.getGoogleEmail())
                .build();
        socialAccountRepository.save(socialAccount);

        finalizeInvitation(invitation, newUser, request.getFullName(), request.getAvatarUrl());
    }

    // --- PRIVATE HELPER METHODS ---
    @Override
    public User createUserCore(UserInvitation invitation, String password) {
        User newUser = new User();
        newUser.setEmail(invitation.getEmail());
        newUser.setStatus(UserStatus.ACTIVE);

        if (password != null) {
            newUser.setPassword(passwordEncoder.encode(password));
            newUser.setMustChangePassword(false);
        } else {
            newUser.setPassword("");
            newUser.setMustChangePassword(false);
        }

        try {
            newUser.setRoles(Collections.singleton(invitation.getInvitedRole()));
        } catch (Exception e) {
        }

        return userRepository.save(newUser);
    }

    @Override
    public void finalizeInvitation(UserInvitation invitation, User user, String fullName, String avatarUrl) {
        String roleName = invitation.getInvitedRole().getName();

        if ("INSTRUCTOR".equalsIgnoreCase(roleName)) {
            InstructorProfile profile = new InstructorProfile();
            profile.setUser(user);
            profile.setFullName(fullName != null ? fullName : user.getEmail());
            profile.setAvatar(avatarUrl);
            profile.setTeachingStatus(TeachingStatus.PENDING);

            instructorProfileRepository.save(profile);
        }

        invitation.setStatus("accepted");
        invitation.setAcceptedAt(LocalDateTime.now());
        invitationRepository.save(invitation);
    }
}
