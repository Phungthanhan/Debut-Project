package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.service.CrmAffiliateLeadService;
import org.example.goalinproject.entity.User;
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
    public ApiResponse<Long> verifyAndAddLead(@RequestBody AffiliateVerifyAddRequest request, @CurrentUser User user) {
        Long currentAffiliateId = user.getId();

        Long newLeadId = affiliateLeadService.verifyOtpAndCreateLead(request, currentAffiliateId);
        return ApiResponse.success(newLeadId);
    }
}