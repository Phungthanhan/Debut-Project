package org.example.goalinproject.crm.controller;

import org.example.goalinproject.common.constant.CrmPermissions;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.AdaptiveEmailDTO;
import org.example.goalinproject.crm.dto.response.DiscSuggestionResponse;
import org.example.goalinproject.crm.service.CrmAdaptiveService;
import org.example.goalinproject.entity.CrmActivity;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crm/leads/{id}")
@RequiredArgsConstructor
public class CrmAdaptiveController {
    private final CrmAdaptiveService adaptiveService;

    // API-CRM-005: Lấy kịch bản tư vấn (Sale xem gợi ý -> Dùng quyền VIEW)
    @GetMapping("/disc-suggestion")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    public ApiResponse<DiscSuggestionResponse> getDiscSuggestion(@PathVariable Long id) {
        return ApiResponse.<DiscSuggestionResponse>builder()
                .code(1000)
                .result(adaptiveService.getDiscSuggestion(id))
                .build();
    }

    // API-CRM-006: Preview Email (Sale soạn email -> Dùng quyền UPDATE)
    @PostMapping("/emails/preview-adaptive")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<AdaptiveEmailDTO.PreviewResponse> previewAdaptiveEmail(
            @PathVariable Long id,
            @RequestBody AdaptiveEmailDTO.PreviewRequest request) {
        return ApiResponse.<AdaptiveEmailDTO.PreviewResponse>builder()
                .code(1000)
                .result(adaptiveService.previewEmail(id, request))
                .build();
    }

    // API-CRM-007: Gửi Email (Sale tương tác thực tế -> Dùng quyền UPDATE)
    @PostMapping("/emails/send")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<String> sendAdaptiveEmail(
            @PathVariable Long id,
            @RequestBody AdaptiveEmailDTO.SendRequest request) {
        adaptiveService.sendEmail(id, request);
        return ApiResponse.<String>builder()
                .code(1000)
                .message("Email sent successfully")
                .build();
    }
    @GetMapping("/activities")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')") // Thêm quyền xem cho an toàn
    public ApiResponse<List<CrmActivity>> getActivities(@PathVariable Long id) {
        return ApiResponse.<List<CrmActivity>>builder()
                .code(1000)
                .result(adaptiveService.getActivities(id)) // Dùng biến 'id' để khớp với chữ {id} ở trên cùng
                .build();
    }
}
