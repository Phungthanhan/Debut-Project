package org.example.goalinproject.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.affiliate.dto.request.KycUpdateRequest;
import org.example.goalinproject.affiliate.dto.request.UpdateKycRequest;
import org.example.goalinproject.affiliate.dto.response.AffiliateProfileResponse;
import org.example.goalinproject.affiliate.dto.response.UpdateKycResponse;
import org.example.goalinproject.affiliate.service.AffiliateProfileService;
import org.example.goalinproject.entity.AffiliateProfile;
import org.example.goalinproject.entity.AffiliateRank;
import org.example.goalinproject.entity.ReferralCode;
import org.example.goalinproject.repository.AffiliateProfileRepository;
import org.example.goalinproject.repository.AffiliateRankRepository;
import org.example.goalinproject.repository.ReferralCodeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AffiliateProfileServiceImpl implements AffiliateProfileService {

    private final AffiliateProfileRepository profileRepository;
    private final ReferralCodeRepository referralCodeRepository;
    private final AffiliateRankRepository rankRepository;

    // Lấy domain Frontend từ file application.properties (hoặc hardcode tạm nếu chưa config)
    @Value("${app.frontend.url:https://goalin.vn}")
    private String frontendUrl;

    @Override
    public AffiliateProfileResponse getMyProfile(Long userId) {
        // 1. Lấy hồ sơ CTV
        AffiliateProfile profile = profileRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ Cộng tác viên của bạn"));

        // 2. Lấy tên Cấp bậc (Rank)
        String rankName = "CẤP MỚI"; // Mặc định nếu chưa có rank
        if (profile.getRankId() != null) {
            rankName = rankRepository.findById(profile.getRankId())
                    .map(AffiliateRank::getName)
                    .orElse("CẤP MỚI");
        }

        // 3. Lấy mã giới thiệu (Referral Code) để build Link
        String refLink = "Chưa tạo mã giới thiệu";
        ReferralCode refCode = referralCodeRepository.findByOwnerId(userId).orElse(null);
        if (refCode != null) {
            // Build link giới thiệu chuẩn: https://goalin.vn/register?ref=MÃ_CODE
            refLink = frontendUrl + "/register?ref=" + refCode.getCode();
        }

        return AffiliateProfileResponse.builder()
                .userId(userId)
                .rank(rankName)
                .kycStatus(profile.getKycStatus())
                .referralLink(refLink)
                .build();
    }

    @Override
    @Transactional
    public UpdateKycResponse updateKyc(Long userId, UpdateKycRequest request) {
        AffiliateProfile profile = profileRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ Cộng tác viên của bạn"));

        // Cập nhật thông tin giấy tờ
        profile.setIdCardNumber(request.getIdCardNumber());
        if (request.getTaxCode() != null) {
            profile.setTaxCode(request.getTaxCode());
        }

        // Ghi nhận thời gian ký hợp đồng/điều khoản (Chỉ ghi lần đầu tiên)
        if (Boolean.TRUE.equals(request.getTosAccepted()) && profile.getTosAcceptedAt() == null) {
            profile.setTosAcceptedAt(LocalDateTime.now());
        }

        // Đẩy trạng thái về PENDING để chờ Admin Kế toán duyệt (Trừ khi nó đã VERIFIED và bạn cho phép sửa không cần duyệt lại)
        profile.setKycStatus("PENDING");

        profileRepository.save(profile);

        return UpdateKycResponse.builder()
                .kycStatus(profile.getKycStatus())
                .build();
    }

    @Override
    @Transactional
    public void updateKycProfile(Long userId, KycUpdateRequest request) {
        AffiliateProfile profile = profileRepository.findByUserId(userId);

        // Chặn không cho sửa nếu đã được Kế toán duyệt
        if ("VERIFIED".equals(profile.getKycStatus())) {
            throw new RuntimeException("Hồ sơ đã được duyệt, không thể chỉnh sửa. Vui lòng liên hệ Admin.");
        }

        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        profile.setIdCardNumber(request.getIdCardNumber());
        profile.setTaxCode(request.getTaxCode());
        profile.setBankName(request.getBankName());
        profile.setBankAccountNumber(request.getBankAccountNumber());
        profile.setBankAccountName(request.getBankAccountName());
        profile.setBankBranch(request.getBankBranch());
        profile.setIdCardFrontUrl(request.getIdCardFrontUrl());
        profile.setIdCardBackUrl(request.getIdCardBackUrl());

        // Cập nhật trạng thái thành Chờ duyệt
        profile.setKycStatus("SUBMITTED");

        profileRepository.save(profile);
    }
}
