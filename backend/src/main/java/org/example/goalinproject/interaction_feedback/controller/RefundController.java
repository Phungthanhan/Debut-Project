package org.example.goalinproject.interaction_feedback.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.RefundRequest;
import org.example.goalinproject.interaction_feedback.service.RefundService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/refunds")
@RequiredArgsConstructor
public class RefundController {
    private final RefundService refundService;

    @PostMapping
    public ApiResponse<RefundRequest> createRefund(@RequestBody RefundRequest req) {
        // Insert vào bảng refund_requests
        // Lưu ý: Map từ User -> Student nếu bảng này yêu cầu student_id, hoặc dùng user_id nếu có
        return ApiResponse.<RefundRequest>builder().result(refundService.create(req)).build();
    }

    @GetMapping("/me")
    public ApiResponse<List<RefundRequest>> getMyRefunds() {
        return ApiResponse.<List<RefundRequest>>builder().result(refundService.getMyRefunds()).build();
    }

    @GetMapping("/{refundId}")
    public ApiResponse<RefundRequest> getDetail(@PathVariable Long refundId) {
        return ApiResponse.<RefundRequest>builder().result(refundService.getDetail(refundId)).build();
    }
}
