package org.example.goalinproject.system_governance.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.disc.enums.VerificationChannel;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.ReferralCampaignRepository;
import org.example.goalinproject.repository.ReferralCodeRepository;
import org.example.goalinproject.repository.ReferralRewardRuleRepository;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.system_governance.dto.request.*;
import org.example.goalinproject.system_governance.dto.response.AdminUserResponse;
import org.example.goalinproject.system_governance.dto.response.PermissionGroupResponse;
import org.example.goalinproject.system_governance.dto.response.RoleResponse;
import org.example.goalinproject.system_governance.repository.*;
import org.example.goalinproject.system_governance.service.AuditLogService;
import org.example.goalinproject.system_governance.service.SuperAdminService;
import org.example.goalinproject.utils.Helper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SuperAdminServiceImpl implements SuperAdminService {

    private final SARoleRepository roleRepository;
    private final SAPermissionRepository permissionRepository;
    private final SASystemConfigRepository systemConfigRepository;
    private final SAFeatureFlagRepository featureFlagRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final SAUserInvitationRepository invitationRepository;
    private final ReferralCampaignRepository campaignRepository;
    private final ReferralRewardRuleRepository ruleRepository;
    private final ReferralCodeRepository referralCodeRepository;
    private final SAUserRepository SAdminRepository;

    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailService emailService;

    // --- 1. ROLE & PERMISSION ---
    @Override
    public ResponseObject<?> getAllRoles() {
        List<Role> roles = roleRepository.findAll();

        List<RoleResponse> response = roles.stream()
                .filter(role -> !role.getName().equalsIgnoreCase("SUPER_ADMIN")
                        && !role.getName().equalsIgnoreCase("STUDENT")
                        && !role.getName().equalsIgnoreCase("INSTRUCTOR"))
                .map(role -> RoleResponse.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .description(role.getDescription())
                        .isSystemRole(role.getIsSystemRole())
                        .build())
                .collect(Collectors.toList());

        return new ResponseObject<>(response, HttpStatus.OK, "Success");
    }

    @Override
    public ResponseObject<?> getPermissionsByRole(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
        List<Permission> allPermissions = permissionRepository.findAll();
        Set<Long> assignedIds = role.getPermissions().stream().map(Permission::getId).collect(Collectors.toSet());

        Map<String, List<PermissionGroupResponse.PermissionDetail>> grouped = new HashMap<>();
        for (Permission p : allPermissions) {
            String groupName = p.getGroupName() != null ? p.getGroupName() : "Other";
            grouped.computeIfAbsent(groupName, k -> new ArrayList<>()).add(
                    PermissionGroupResponse.PermissionDetail.builder()
                            .id(p.getId()).code(p.getCode()).name(p.getName())
                            .isAssigned(assignedIds.contains(p.getId())).build()
            );
        }
        List<PermissionGroupResponse> response = new ArrayList<>();
        grouped.forEach((k, v) -> response.add(PermissionGroupResponse.builder().group(k).permissions(v).build()));
        return new ResponseObject<>(response, HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> updateRolePermissions(Long roleId, UpdateRolePermissionRequest request) {
        Role role = roleRepository.findById(roleId).orElseThrow(() -> new IllegalArgumentException("Role not found"));

        Set<Long> oldPermIds = role.getPermissions().stream().map(Permission::getId).collect(Collectors.toSet());

        List<Permission> newPermissions = permissionRepository.findAllById(request.getPermissionIds());
        role.setPermissions(new HashSet<>(newPermissions));
        roleRepository.save(role);

        auditLogService.logAction("UPDATE_ROLE_PERM", "Role", roleId, oldPermIds, request.getPermissionIds());

        return new ResponseObject<>(role.getId(), HttpStatus.OK, "Permissions updated");
    }

    @Override
    public ResponseObject<?> getUserEffectivePermissions(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Set<String> effectivePermissions = new HashSet<>();
        if (user.getRoles() != null) {
            for (Role role : user.getRoles()) {
                if (role.getPermissions() != null) {
                    for (Permission p : role.getPermissions()) effectivePermissions.add(p.getCode());
                }
            }
        }
        return new ResponseObject<>(effectivePermissions, HttpStatus.OK, "Success");
    }

    // --- 2. ADMIN MANAGEMENT ---
    @Override
    public ResponseObject<?> getAdmins(String search, int page, int limit) {
        Pageable pageable = Helper.createPageable(page, limit, "id", "desc");
        Page<User> admins = SAdminRepository.findAdmins(search, pageable);
        List<AdminUserResponse> dtos = admins.getContent().stream().map(u -> AdminUserResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .status(u.getStatus() != null ? u.getStatus().name() : "INACTIVE")
                .lastLogin(u.getLastLoginAt())
                .roles(u.getRoles().stream().map(Role::getName).collect(Collectors.toList()))
                .build()).collect(Collectors.toList());

        return new ResponseObject<>(new PageImpl<>(dtos, pageable, admins.getTotalElements()), HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> inviteAdmin(InviteAdminRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email này đã tồn tại trong hệ thống");
        }

        UserInvitation invitation = new UserInvitation();
        invitation.setEmail(request.getEmail());
        invitation.setInviteToken(UUID.randomUUID().toString());
        // Fix: Lưu roleIds (cần entity hỗ trợ hoặc lưu json) - Ở đây demo giả định entity UserInvitation có field roleIds
        // invitation.setRoleIds(request.getRoleIds());
        invitation.setExpiresAt(LocalDateTime.now().plusDays(2));
        invitation.setStatus("PENDING");
        invitationRepository.save(invitation);

        auditLogService.logAction("INVITE_ADMIN", "UserInvitation", invitation.getId(), null, request.getEmail());

        return new ResponseObject<>("Đã tạo lời mời. Token: " + invitation.getInviteToken(), HttpStatus.CREATED, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> revokeAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        boolean isSuperAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getName().equalsIgnoreCase("SUPER_ADMIN"));

        if (isSuperAdmin) {
            long count = SAdminRepository.countByRoleName("SUPER_ADMIN");
            if (count <= 1) {
                throw new IllegalStateException("CẢNH BÁO: Không thể thu hồi quyền của Super Admin cuối cùng!");
            }
        }

        user.getRoles().clear();
        userRepository.save(user);

        auditLogService.logAction("REVOKE_ADMIN", "User", userId, user.getEmail(), "REMOVED_ALL_ROLES");

        return new ResponseObject<>(null, HttpStatus.OK, "Admin rights revoked");
    }

    // --- 3. SYSTEM & FLAGS ---
    @Override
    public ResponseObject<?> getFeatureFlags(String environment) {
        return new ResponseObject<>(featureFlagRepository.findAll(), HttpStatus.OK, "Success");
    }

    @Override
    public ResponseObject<?> getSystemRules(String group) {
        return new ResponseObject<>(systemConfigRepository.findAll(), HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> updateSystemRule(String ruleKey, UpdateSystemRuleRequest request) {
        SystemConfig rule = systemConfigRepository.findByKey(ruleKey)
                .orElseThrow(() -> new IllegalArgumentException("Rule not found"));

        String oldVal = rule.getValue();
        rule.setValue(request.getRuleValue().toString());
        systemConfigRepository.save(rule);

        auditLogService.logAction("UPDATE_CONFIG", "SystemConfig", rule.getId(), oldVal, request.getRuleValue());

        return new ResponseObject<>(rule, HttpStatus.OK, "Updated");
    }

    // --- 4. AUDIT LOGS ---
    @Override
    public ResponseObject<?> getAuditLogs(String search, String action, String from, String to, int page, int limit) {
        LocalDate fromDate = (from != null && !from.isEmpty()) ? LocalDate.parse(from) : null;
        LocalDate toDate = (to != null && !to.isEmpty()) ? LocalDate.parse(to) : null;
        return auditLogService.getAuditLogs(search, action, fromDate, toDate, page, limit);
    }

    @Override
    public List<String> getAuditActions() {
        return auditLogService.getAllActionTypes();
    }

    // --- 5. REFERRAL MANAGEMENT ---
    @Override
    public ResponseObject<?> getReferralCodes(String search, Boolean isActive, int page, int limit) {
        Pageable pageable = Helper.createPageable(page, limit, "id", "desc");
        return new ResponseObject<>(referralCodeRepository.search(search, isActive, pageable), HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> toggleReferralCode(Long id) {
        ReferralCode code = referralCodeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Code not found"));
        code.setIsActive(!Boolean.TRUE.equals(code.getIsActive()));
        referralCodeRepository.save(code);

        auditLogService.logAction("TOGGLE_REFERRAL_CODE", "ReferralCode", id, !code.getIsActive(), code.getIsActive());

        return new ResponseObject<>(code, HttpStatus.OK, "Toggled");
    }

    @Override
    public ResponseObject<?> getCampaigns(Boolean isActive, int page, int limit) {
        Pageable pageable = Helper.createPageable(page, limit, "startAt", "desc");
        return new ResponseObject<>(campaignRepository.findAllByFilters(isActive, pageable), HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> createCampaign(CampaignRequest request) {
        LocalDateTime start = LocalDateTime.parse(request.getStartAt());
        LocalDateTime end = LocalDateTime.parse(request.getEndAt());

        ReferralCampaign c = ReferralCampaign.builder()
                .name(request.getName())
                .description(request.getDescription())
                .startAt(start)
                .endAt(end)
                .isActive(request.getIsActive())
                .build();
        campaignRepository.save(c);

        auditLogService.logAction("CREATE_CAMPAIGN", "ReferralCampaign", c.getId(), null, c.getName());

        return new ResponseObject<>(c, HttpStatus.CREATED, "Created");
    }

    @Override
    @Transactional
    public ResponseObject<?> updateCampaign(Long id, CampaignRequest request) {
        ReferralCampaign c = campaignRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found"));

        String oldName = c.getName();
        LocalDateTime start = LocalDateTime.parse(request.getStartAt());
        LocalDateTime end = LocalDateTime.parse(request.getEndAt());

        c.setName(request.getName());
        c.setDescription(request.getDescription());
        c.setStartAt(start);
        c.setEndAt(end);
        c.setIsActive(request.getIsActive());

        campaignRepository.save(c);

        auditLogService.logAction("UPDATE_CAMPAIGN", "ReferralCampaign", id, oldName, c.getName());

        return new ResponseObject<>(c, HttpStatus.OK, "Updated");
    }

    @Override
    @Transactional
    public ResponseObject<?> deleteCampaign(Long id) {
        ReferralCampaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chiến dịch với ID: " + id));

        try {
            campaignRepository.delete(campaign);
        } catch (Exception e) {
            throw new RuntimeException("Không thể xóa chiến dịch này vì đã có dữ liệu liên quan.");
        }

        auditLogService.logAction("DELETE_CAMPAIGN", "ReferralCampaign", id, campaign.getName(), "DELETED");

        return new ResponseObject<>(null, HttpStatus.OK, "Đã xóa chiến dịch thành công");
    }

    @Override
    public ResponseObject<?> getRewardRules(Long campaignId) {
        return new ResponseObject<>(ruleRepository.findByCampaignId(campaignId), HttpStatus.OK, "Success");
    }

    @Override
    public ResponseObject<?> updateRewardRule(Long id, RewardRuleRequest request) {
        return new ResponseObject<>(null, HttpStatus.OK, "Feature coming soon");
    }

    // --- 6. REPORTS ---

    @Override
    public ResponseObject<?> getReferralRevenueSummary(String from, String to, String groupBy) {
        BigDecimal totalRevenue = referralCodeRepository.calculateTotalRevenue();
        BigDecimal totalCommission = referralCodeRepository.calculateTotalCommission();

        Map<String, Object> data = new HashMap<>();
        data.put("total_revenue", totalRevenue);
        data.put("total_commission", totalCommission);
        data.put("breakdown", new ArrayList<>());

        return new ResponseObject<>(data, HttpStatus.OK, "Success");
    }

    @Override
    public ResponseObject<?> getTopReferrers(int limit, String period) {
        Pageable pageable = PageRequest.of(0, limit);

        // Bước 1: Lấy danh sách ID của top code
        List<Long> topCodeIds = referralCodeRepository.findTopReferrerIds(pageable);

        // Bước 2: Query lấy thông tin chi tiết (N+1 query nhẹ, chấp nhận được với limit nhỏ)
        // Hoặc dùng findAllByIds nếu muốn tối ưu hơn.
        List<Map<String, Object>> response = topCodeIds.stream().map(codeId -> {
            ReferralCode code = referralCodeRepository.findById(codeId).orElse(null);
            if (code == null) return null;

            Map<String, Object> map = new HashMap<>();

            // Lấy email owner (từ ID)
            String fullName = "Unknown";
            if (code.getOwnerId() != null) {
                User owner = userRepository.findById(code.getOwnerId()).orElse(null);
                if (owner != null) fullName = owner.getEmail();
            }
            map.put("fullName", fullName);

            Long totalReferred = referralCodeRepository.countTransactionsByCode(codeId);
            map.put("totalReferred", totalReferred);

            BigDecimal totalCommission = referralCodeRepository.sumCommissionByCode(codeId);
            map.put("totalCommission", totalCommission);

            return map;
        }).filter(Objects::nonNull).collect(Collectors.toList());

        return new ResponseObject<>(response, HttpStatus.OK, "Success");
    }

    @Override
    public ResponseObject<?> getConversionRate(String from, String to) {
        Long totalClicks = referralCodeRepository.countTotalEvents();
        Long totalOrders = referralCodeRepository.countSuccessfulReferrals();

        double rate = 0.0;
        if (totalClicks > 0) {
            rate = (double) totalOrders / totalClicks * 100;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("clicks", totalClicks);
        data.put("registrations", totalOrders);
        data.put("conversion_rate", Math.round(rate * 100.0) / 100.0);

        return new ResponseObject<>(data, HttpStatus.OK, "Success");
    }

    // ========================================================
    // 🔥 CÁC HÀM MỚI CHO OTP & TOGGLE FEATURE (ĐÃ IMPLEMENT)
    // ========================================================

    @Override
    @Transactional
    public void sendOtpToEmail(String email) {
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);

        VerificationCode vc = VerificationCode.builder()
                .identifier(email)
                .channel(VerificationChannel.EMAIL)
                .code(otp)
                .isUsed(false)
                .attemptCount(0)
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .build();

        verificationCodeRepository.save(vc);

        String subject = "[Goalin System] Xác nhận thay đổi hệ thống";
        String htmlBody = "<h3>Mã xác nhận (OTP) của bạn là: <span style='color:red'>" + otp + "</span></h3>"
                + "<p>Mã này có hiệu lực trong 5 phút.</p>";

        emailService.sendEmail(email, subject, htmlBody);
    }

    @Override
    @Transactional
    public void toggleFeatureFlag(String key, boolean isEnabled, String otp, String email) {
        VerificationCode validCode = verificationCodeRepository.findValidCode(
                email, otp, VerificationChannel.EMAIL, LocalDateTime.now()
        ).orElseThrow(() -> new AppException(ErrorCode.INVALID_OTP));

        validCode.setIsUsed(true);
        verificationCodeRepository.save(validCode);

        FeatureFlag feature = featureFlagRepository.findByFeatureKey(key)
                .orElseThrow(() -> new RuntimeException("Feature Flag not found: " + key));

        boolean oldVal = feature.getIsEnabled();
        feature.setIsEnabled(isEnabled);
        featureFlagRepository.save(feature);

        auditLogService.logAction("TOGGLE_FEATURE", "FeatureFlag", feature.getId(), oldVal, isEnabled);
    }
}