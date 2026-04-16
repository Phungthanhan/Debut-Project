package org.example.goalinproject.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.affiliate.dto.request.SuspendAffiliateRequest;
import org.example.goalinproject.affiliate.dto.request.UpdateKycStatusRequest;
import org.example.goalinproject.affiliate.dto.response.AdminAffiliateDetailResponse;
import org.example.goalinproject.affiliate.dto.response.AdminAffiliateResponse;
import org.example.goalinproject.affiliate.dto.response.DownlineResponse;
import org.example.goalinproject.affiliate.service.AffiliateNetworkService;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.common.response.PagedResponse;
import org.example.goalinproject.entity.AffiliateProfile;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.AffiliateProfileRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.user.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AffiliateNetworkServiceImpl implements AffiliateNetworkService {

    private final AffiliateProfileRepository profileRepository;
    private final CrmLeadRepository crmLeadRepository;
    private final AuditlogService auditlogService;
    private final UserRepository userRepository;

    @Override
    public List<DownlineResponse> getMyDownline(Long userId) {
        // 1. Lấy thông tin bản thân để biết cái "gốc" (Lineage Path)
        AffiliateProfile myProfile = profileRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ"));

        String myPath = myProfile.getLineagePath(); // VD: "/1/10/"
        int myDepth = countDepth(myPath); // Đếm số dấu gạch chéo để biết mình đang ở tầng mấy

        // 2. Truy vấn 1 phát ra toàn bộ con, cháu, chắt... (tốc độ ánh sáng nhờ Index)
        List<AffiliateProfile> allDownlines = profileRepository.findByLineagePathStartingWith(myPath);

        List<DownlineResponse> result = new ArrayList<>();

        for (AffiliateProfile downline : allDownlines) {
            // Bỏ qua chính bản thân mình
            if (downline.getUserId().equals(userId)) continue;

            // 3. Tính Level F mấy (F1, F2...) = Độ sâu của con - Độ sâu của mình
            int level = countDepth(downline.getLineagePath()) - myDepth;

            // 4. Đếm tổng số Lead người này tạo ra
            long totalLeads = crmLeadRepository.countByCreatedBy(downline.getUserId());

            result.add(DownlineResponse.builder()
                    .userId(downline.getUserId())
                    .fullName(downline.getFullName())
                    .level(level)
                    .totalLeads(totalLeads)
                    .build());
        }

        return result;
    }

    @Override
    public PagedResponse<AdminAffiliateResponse> getAffiliatesForAdmin(int page, int size, String status) {
        PageRequest pageable = PageRequest.of(page, size);

        // Lấy dữ liệu phân trang
        Page<AffiliateProfile> profilePage = profileRepository.findAllWithFilter(status, pageable);

        // Map sang DTO
        List<AdminAffiliateResponse> content = profilePage.getContent().stream()
                .map(p -> AdminAffiliateResponse.builder()
                        .userId(p.getUserId())
                        .fullName(p.getFullName())
                        .kycStatus(p.getKycStatus())
                        .build())
                .toList();

        return PagedResponse.<AdminAffiliateResponse>builder()
                .content(content)
                .totalElements(profilePage.getTotalElements())
                .build();
    }

    // --- Hàm phụ trợ: Đếm số tầng thông qua số dấu gạch chéo "/" ---
    private int countDepth(String path) {
        if (path == null || path.isEmpty()) return 0;
        // Số tầng = Số ký tự gốc - Số ký tự sau khi xóa hết dấu "/"
        return path.length() - path.replace("/", "").length();
    }

    // =========================================================
    // API 1.6: Xem chi tiết hồ sơ 1 CTV (Dành cho Admin)
    // =========================================================
    @Override
    public AdminAffiliateDetailResponse getAffiliateDetailForAdmin(Long id) {
        AffiliateProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ Cộng tác viên với ID: " + id));

        return AdminAffiliateDetailResponse.builder()
                .userId(profile.getUserId())
                .parentId(profile.getParentId())
                .fullName(profile.getFullName())
                .phone(profile.getPhone())
                .idCardNumber(profile.getIdCardNumber())
                .taxCode(profile.getTaxCode())
                .kycStatus(profile.getKycStatus())
                .tosAcceptedAt(profile.getTosAcceptedAt())
                .joinedAt(profile.getJoinedAt())
                .build();
    }

    // =========================================================
    // API 1.7: Phê duyệt/Từ chối KYC (Dành cho Admin)
    // =========================================================
    @Override
    @Transactional // Đảm bảo tính toàn vẹn dữ liệu khi Update
    public void updateKycStatus(Long id, UpdateKycStatusRequest request, Long adminId) {
        AffiliateProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ Cộng tác viên với ID: " + id));

        String oldStatus = profile.getKycStatus();
        String newStatus = request.getStatus().toUpperCase();

        // Kiểm tra logic trạng thái hợp lệ
        if (!newStatus.equals("VERIFIED") && !newStatus.equals("REJECTED")) {
            throw new RuntimeException("Trạng thái KYC chỉ được phép là VERIFIED hoặc REJECTED");
        }

        if (oldStatus.equals(newStatus)) {
            throw new RuntimeException("Hồ sơ này hiện đã ở trạng thái " + newStatus);
        }

        // Cập nhật trạng thái
        profile.setKycStatus(newStatus);
        profileRepository.save(profile);


         auditlogService.logAction(adminId, "UPDATE_KYC", "AffiliateProfile", id, oldStatus, newStatus);
    }

    // =========================================================
    // API 1.8: Khóa / Mở khóa tài khoản CTV
    // =========================================================
    @Override
    @Transactional
    public void suspendAffiliate(Long id, SuspendAffiliateRequest request, Long adminId) {
        // 1. Kiểm tra xem người dùng có tồn tại không
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với ID: " + id));

        // 2. Kiểm tra an toàn: Đảm bảo đây đúng là tài khoản của CTV
        boolean isAffiliate = profileRepository.existsById(id);
        if (!isAffiliate) {
            throw new RuntimeException("Tài khoản này không thuộc mạng lưới Cộng tác viên!");
        }

        // 3. Xác định trạng thái mới
        UserStatus newStatus = request.getIsSuspended() ? UserStatus.SUSPENDED : UserStatus.ACTIVE;

        if (user.getStatus() == newStatus) {
            String statusName = request.getIsSuspended() ? "đã bị khóa" : "đang hoạt động";
            throw new RuntimeException("Tài khoản này hiện " + statusName + " rồi, không cần thao tác lại.");
        }

        // 4. Cập nhật trạng thái
        user.setStatus(newStatus);
        userRepository.save(user);


         auditlogService.logAction(adminId, "SUSPEND_AFFILIATE", "User", id, null, request.getReason());
    }
}
