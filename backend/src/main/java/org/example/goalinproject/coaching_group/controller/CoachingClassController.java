package org.example.goalinproject.coaching_group.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.BookClassRequest;
import org.example.goalinproject.coaching_group.dto.request.CancelClassRequest;
import org.example.goalinproject.coaching_group.dto.request.PayFinalRequest;
import org.example.goalinproject.coaching_group.dto.response.CancelClassResponse;
import org.example.goalinproject.coaching_group.dto.response.CancelPreviewResponse;
import org.example.goalinproject.coaching_group.dto.response.PaymentRedirectResponse;
import org.example.goalinproject.coaching_group.dto.response.RecommendedClassResponse;
import org.example.goalinproject.coaching_group.service.CoachingClassService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/classes")
@RequiredArgsConstructor
public class CoachingClassController {

    private final CoachingClassService coachingClassService;

    @GetMapping("/recommended")
    public ApiResponse<List<RecommendedClassResponse>> getRecommendedClasses(
            @CurrentUser User currentUser) {
        List<RecommendedClassResponse> response = coachingClassService.getRecommendedClasses(currentUser.getId());
        return ApiResponse.<List<RecommendedClassResponse>>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }

    // ============================================================
    // FIX: Sửa path variable từ {blueprint_id} thành {pathway_id}
    // ============================================================
    @PostMapping("/{pathway_id}/book")
    public ApiResponse<PaymentRedirectResponse> bookClass(
            @PathVariable("pathway_id") Long pathwayId,
            @RequestBody BookClassRequest request,
            @CurrentUser User currentUser,
            HttpServletRequest servletRequest) {

        String ip = servletRequest.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = servletRequest.getRemoteAddr();

        PaymentRedirectResponse response = coachingClassService.bookAndDeposit(currentUser.getId(), pathwayId, request, ip);

        return ApiResponse.<PaymentRedirectResponse>builder()
                .code(1000)
                .message("Tạo yêu cầu đặt cọc thành công. Vui lòng thanh toán qua VNPAY.")
                .result(response)
                .build();
    }

    // Đóng nốt 70%
    @PostMapping("/{matched_class_id}/pay-final")
    public ApiResponse<PaymentRedirectResponse> payFinal(
            @PathVariable("matched_class_id") Long matchedClassId,
            @RequestBody PayFinalRequest request,
            @CurrentUser User currentUser,
            HttpServletRequest servletRequest) {

        String ip = servletRequest.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = servletRequest.getRemoteAddr();

        PaymentRedirectResponse response = coachingClassService.payFinal(currentUser.getId(), matchedClassId, request, ip);

        String message = response.getPaymentUrl() == null
                ? "Thanh toán bằng ví thành công. Bạn đã vào lớp!"
                : "Đang chuyển hướng VNPAY để đóng phần tiền mặt còn lại.";

        return ApiResponse.<PaymentRedirectResponse>builder()
                .code(1000)
                .message(message)
                .result(response)
                .build();
    }

    @GetMapping("/{class_id}/cancel-preview")
    public ApiResponse<CancelPreviewResponse> previewCancel(
            @PathVariable("class_id") Long classId,
            @CurrentUser User currentUser) {

        CancelPreviewResponse response = coachingClassService.previewCancelRefund(currentUser.getId(), classId);

        return ApiResponse.<CancelPreviewResponse>builder()
                .code(1000)
                .message("Lấy thông tin hoàn tiền thành công")
                .result(response)
                .build();
    }

    @PostMapping("/{class_id}/cancel")
    public ApiResponse<CancelClassResponse> cancelClass(
            @PathVariable("class_id") Long classId,
            @RequestBody CancelClassRequest request,
            @CurrentUser User currentUser) {

        CancelClassResponse response = coachingClassService.cancelClassAndRefund(currentUser.getId(), classId, request);

        return ApiResponse.<CancelClassResponse>builder()
                .code(1000)
                .message("Hủy lớp thành công")
                .result(response)
                .build();
    }
}