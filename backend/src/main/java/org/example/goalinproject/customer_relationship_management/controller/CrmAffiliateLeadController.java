package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.service.CrmAffiliateLeadService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/affiliate/leads")
@RequiredArgsConstructor
public class CrmAffiliateLeadController {

    private final CrmAffiliateLeadService affiliateLeadService;

    // 7. CTV yêu cầu gửi mã OTP cho học sinh
    @PostMapping("/request-otp")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AFFILIATE_ACCESS + "')")
    public ApiResponse<Void> requestOtp(@RequestBody AffiliateOtpRequest request) {
        affiliateLeadService.requestOtpForStudent(request.getStudentIdentifier());
        return ApiResponse.success("OTP đã được gửi đến học sinh. Vui lòng kiểm tra.");
    }

    // 8. CTV nhập OTP để xác thực và đưa học sinh vào Pipeline của mình
    @PostMapping("/verify-and-add")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AFFILIATE_ACCESS + "')")
    public ApiResponse<Long> verifyAndAddLead(@RequestBody AffiliateVerifyAddRequest request) {
        // Giả lập lấy ID của CTV đang đăng nhập từ Security Context (Token)
        Long currentAffiliateId = 999L; // Cần thay bằng: SecurityUtils.getCurrentUserId()

        Long newLeadId = affiliateLeadService.verifyOtpAndCreateLead(request, currentAffiliateId);
        return ApiResponse.success(newLeadId);
    }
}