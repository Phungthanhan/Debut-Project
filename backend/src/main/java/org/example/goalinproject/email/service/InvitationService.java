package org.example.goalinproject.email.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.admin.dto.request.AcceptInvitationRequest;
import org.example.goalinproject.admin.dto.request.InvitationCreateRequest;
import org.example.goalinproject.email.dto.request.AcceptInvitationGoogleRequest;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.enums.TeachingStatus;
import org.example.goalinproject.user.enums.UserStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvitationService {
    @Autowired
    private final UserInvitationRepository invitationRepository;
    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private final RoleRepository roleRepository;
    @Autowired
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private final EmailService emailService;
    // [QUAN TRỌNG] Inject thêm các Repository để lưu thông tin Social và Profile
    @Autowired
    private final SocialAccountRepository socialAccountRepository;
    @Autowired
    private final InstructorProfileRepository instructorProfileRepository;
    // private final StudentProfileRepository studentProfileRepository; // Mở ra nếu cần lưu Profile học viên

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

        emailService.sendInvitationEmail(
                savedInvite.getEmail(),
                savedInvite.getInviteToken(),
                savedInvite.getInvitedRole().getName()
        );

        return savedInvite;
    }

    // --- 2. GỬI LẠI LỜI MỜI ---
    public void resendInvitation(Long id) {
        UserInvitation invitation = invitationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lời mời"));

        if (!"pending".equals(invitation.getStatus()) && !"expired".equals(invitation.getStatus())) {
            throw new RuntimeException("Chỉ có thể gửi lại lời mời đang chờ hoặc đã hết hạn.");
        }

        invitation.setExpiresAt(LocalDateTime.now().plusDays(7));
        invitation.setStatus("pending");
        UserInvitation savedInvite = invitationRepository.save(invitation);

        emailService.sendInvitationEmail(
                savedInvite.getEmail(),
                savedInvite.getInviteToken(),
                savedInvite.getInvitedRole().getName()
        );
    }

    // --- 3. XÓA LỜI MỜI ---
    public void deleteInvitation(Long id) {
        UserInvitation invitation = invitationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lời mời"));
        invitationRepository.delete(invitation);
    }

    // --- 4. VALIDATE TOKEN ---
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

        // Tạo User Core (Không set fullName/avatar ở đây vì User không có cột đó)
        User newUser = createUserCore(invitation, request.getPassword());

        // Lưu thông tin bổ sung vào Profile
        // Mặc định lấy tên từ email nếu không có input
        String defaultName = invitation.getEmail().split("@")[0];
        finalizeInvitation(invitation, newUser, defaultName, null);
    }

    // --- 6. CHẤP NHẬN BẰNG GOOGLE ---
    @Transactional
    public void acceptInvitationWithGoogle(AcceptInvitationGoogleRequest request) {
        UserInvitation invitation = validateToken(request.getToken());

        if (!invitation.getEmail().equalsIgnoreCase(request.getGoogleEmail())) {
            throw new RuntimeException("Email Google không trùng khớp với lời mời.");
        }

        // Tạo User Core
        User newUser = createUserCore(invitation, null);

        // Lưu Social Account
        SocialAccount socialAccount = SocialAccount.builder()
                .user(newUser) // Lưu ý: Entity SocialAccount dùng userId hay user object?
                .provider("google")
                .providerId(request.getGoogleId())
                .email(request.getGoogleEmail())
                .build();
        socialAccountRepository.save(socialAccount);

        // Lưu Profile (FullName + Avatar từ Google)
        finalizeInvitation(invitation, newUser, request.getFullName(), request.getAvatarUrl());
    }

    // --- PRIVATE HELPER METHODS ---

    private User createUserCore(UserInvitation invitation, String password) {
        User newUser = new User();
        newUser.setEmail(invitation.getEmail());

        // [SỬA LỖI 1] Dùng Enum UserStatus.ACTIVE thay vì chuỗi "active"
        newUser.setStatus(UserStatus.active);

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
            // Log warning nếu cần
        }

        return userRepository.save(newUser);
    }

    // [SỬA LỖI 2] Thêm tham số fullName và avatarUrl để lưu vào Profile
    private void finalizeInvitation(UserInvitation invitation, User user, String fullName, String avatarUrl) {
        String roleName = invitation.getInvitedRole().getName();

        if ("INSTRUCTOR".equalsIgnoreCase(roleName)) {
            InstructorProfile profile = new InstructorProfile();
            profile.setUser(user);

            // Set thông tin vào Profile thay vì User
            profile.setFullName(fullName != null ? fullName : user.getEmail());
            // profile.setAvatar(avatarUrl); // Nếu InstructorProfile có cột avatar thì mở dòng này ra

            // [SỬA LỖI 3] Dùng Enum TeachingStatus.PENDING thay vì chuỗi "pending"
            profile.setTeachingStatus(TeachingStatus.pending);

            instructorProfileRepository.save(profile);
        }
        // else if ("STUDENT".equalsIgnoreCase(roleName)) { ... }

        invitation.setStatus("accepted");
        invitation.setAcceptedAt(LocalDateTime.now());
        invitationRepository.save(invitation);
    }
}
