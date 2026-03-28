package org.example.goalinproject.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.affiliate.dto.request.CreateRootAffiliateRequest;
import org.example.goalinproject.affiliate.dto.request.RegisterAffiliateRequest;
import org.example.goalinproject.affiliate.dto.response.CreateRootAffiliateResponse;
import org.example.goalinproject.affiliate.dto.response.ResolveReferralResponse;
import org.example.goalinproject.affiliate.service.AffiliateOnboardingService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.user.enums.UserStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AffiliateOnboardingServiceImpl implements AffiliateOnboardingService {

    private final UserRepository userRepository;
    private final AffiliateProfileRepository affiliateProfileRepository;
    private final ReferralCodeRepository referralCodeRepository;
    private final RoleRepository roleRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final PasswordEncoder passwordEncoder;
    private final ReferralService referralService;

    @Override
    public ResolveReferralResponse resolveReferralCode(String code) {
        ReferralCode refCode = referralCodeRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Mã giới thiệu không tồn tại"));

        AffiliateProfile sponsorProfile = affiliateProfileRepository.findById(refCode.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Chủ sở hữu mã giới thiệu không hợp lệ"));

        return ResolveReferralResponse.builder()
                .sponsorUserId(sponsorProfile.getUserId())
                .sponsorName(sponsorProfile.getFullName())
                .sponsorRank("Đang cập nhật") // Query thêm vào bảng AffiliateRank nếu cần
                .build();
    }

    @Override
    @Transactional
    public UserResponse registerAffiliateDownline(RegisterAffiliateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã được sử dụng");
        }

        // 1. Kiểm tra mã giới thiệu (Strict Mode)
        ReferralCode refCode = referralCodeRepository.findByCode(request.getReferralCode())
                .orElseThrow(() -> new RuntimeException("Đăng ký thất bại. Bạn cần có Mã giới thiệu hợp lệ để tham gia!"));

        Long sponsorId = refCode.getOwnerId();
        AffiliateProfile sponsorProfile = affiliateProfileRepository.findById(sponsorId)
                .orElseThrow(() -> new RuntimeException("Tuyến trên không hợp lệ!"));

        // 2. Lấy Role mặc định từ DB
        SystemConfig config = systemConfigRepository.findByKey("DEFAULT_AFFILIATE_ROLE_ID")
                .orElseThrow(() -> new RuntimeException("Hệ thống chưa cấu hình Role cho Affiliate"));
        Role defaultRole = roleRepository.findById(Long.valueOf(config.getValue()))
                .orElseThrow(() -> new RuntimeException("Role cấu hình không tồn tại"));

        // 3. Tạo User
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .roles(new HashSet<>(Collections.singletonList(defaultRole)))
                .build();
        user = userRepository.save(user);

        // 4. Tính toán đường dẫn cây (Lineage Path)
        // VD sponsor có path là "/1/5/". Id mới là 10 -> new path: "/1/5/10/"
        String parentPath = sponsorProfile.getLineagePath() != null ? sponsorProfile.getLineagePath() : "/";
        String newPath = parentPath + user.getId() + "/";

        // 5. Tạo Profile
        AffiliateProfile profile = AffiliateProfile.builder()
                .userId(user.getId())
                .parentId(sponsorId)
                .lineagePath(newPath)
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .kycStatus("PENDING")
                .build();
        affiliateProfileRepository.save(profile);

        // 6. Cấp mã giới thiệu cho user mới bằng cách tái sử dụng logic sinh mã cực xịn của bạn
        // Hàm này tự build, tự save vào DB luôn rồi nên không cần save lại nữa
        referralService.generateAndSaveCode(user, "AFFILIATE");

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .status(user.getStatus().name())
                .build();
    }

    @Override
    @Transactional
    public CreateRootAffiliateResponse createRootAffiliate(CreateRootAffiliateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã được sử dụng");
        }

        // Lấy Role mặc định
        SystemConfig config = systemConfigRepository.findByKey("DEFAULT_AFFILIATE_ROLE_ID")
                .orElseThrow(() -> new RuntimeException("Hệ thống chưa cấu hình Role cho Affiliate"));
        Role defaultRole = roleRepository.findById(Long.valueOf(config.getValue()))
                .orElseThrow(() -> new RuntimeException("Role cấu hình không tồn tại"));

        // Tạo User, mật khẩu tạm thời là số điện thoại
        String tempPassword = request.getPhone() != null ? request.getPhone() : "Goalin@123";
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(tempPassword))
                .status(UserStatus.ACTIVE)
                .mustChangePassword(true) // Bắt đổi pass lần đầu đăng nhập
                .roles(new HashSet<>(Collections.singletonList(defaultRole)))
                .build();
        user = userRepository.save(user);

        // Tạo Profile F0 (Không có parent_id)
        String newPath = "/" + user.getId() + "/"; // F0 tự làm gốc
        AffiliateProfile profile = AffiliateProfile.builder()
                .userId(user.getId())
                .parentId(null) // F0
                .lineagePath(newPath)
                .rankId(request.getRankId())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .taxCode(request.getTaxCode())
                .kycStatus("VERIFIED") // F0 do Admin tạo coi như đã pass KYC
                .build();
        affiliateProfileRepository.save(profile);

        // Tạo mã giới thiệu riêng cho F0, có gắn prefix "F0-" để dễ nhận biết
        String newCode = "F0-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        ReferralCode newRefCode = ReferralCode.builder()
                .code(newCode)
                .ownerId(user.getId())
                .ownerRole("AFFILIATE") // BẮT BUỘC PHẢI CÓ để luồng trả thưởng nhận diện
                .isActive(true)
                .usageCount(0)
                .build();
        referralCodeRepository.save(newRefCode);

        return CreateRootAffiliateResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .generatedReferralCode(newCode)
                .build();
    }
}