package org.example.goalinproject.referral.service;

import org.example.goalinproject.entity.ReferralCode;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.referral.dto.request.ReferralConfigDto;
import org.example.goalinproject.referral.dto.response.*;

import java.util.List;

public interface ReferralService {
    // Lấy mã (nếu chưa có thì tạo)
    ReferralCodeResponse getMyCode(User currentUser);

    // Validate trước khi thanh toán
    ReferralValidateResponse validateCode(String code, Long classId, User currentUser);

    // Xử lý sau khi thanh toán thành công (Gọi từ EnrollmentService/PaymentService)
    void processReferralSuccess(Long transactionId);

    // Xem danh sách Lead (Cho Sale/Staff/Teacher)
    List<ReferralLeadResponse> getMyLeads(User currentUser);
    ReferralDashboardResponse getDashboard(User currentUser);
    ReferralLeadResponse getLeadDetail(Long leadId, User currentUser);
    String getReferralBenefits();
    List<ReferralManagementResponse> getAllReferralCodes();
    void toggleReferralCode(Long id);
    ReferralCode generateAndSaveCode(User user, String role);
    void triggerReferralForSuccessfulLead(Long studentId);
    ReferralConfigDto getDefaultConfig();
    void updateDefaultConfig(ReferralConfigDto dto, Long adminId); // 🔥 Thêm tham số adminId
    int fixLegacyReferralCodes();
    void cancelReferralReward(Long transactionId);
    void settleReferralReward(Long transactionId);
//    void voidReferralReward(Long userId, Long pathwayId);
//    void settleReferralRewardOnCompletion(Long userId, Long pathwayId);
}