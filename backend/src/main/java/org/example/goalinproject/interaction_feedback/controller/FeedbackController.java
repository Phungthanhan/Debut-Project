package org.example.goalinproject.interaction_feedback.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.Complaint;
import org.example.goalinproject.interaction_feedback.dto.request.ComplaintRequest;
import org.example.goalinproject.interaction_feedback.service.ComplaintService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {
    private final ComplaintService complaintService;

    // 1. Gửi Feedback / Khiếu nại mới
    @PostMapping
    public ApiResponse<Complaint> createFeedback(@RequestBody ComplaintRequest request) {
        return ApiResponse.<Complaint>builder()
                .result(complaintService.create(request))
                .message("Gửi góp ý thành công")
                .build();
    }

    // 2. Xem danh sách Feedback của tôi (Lịch sử gửi)
    @GetMapping("/me")
    public ApiResponse<List<Complaint>> getMyFeedbacks() {
        return ApiResponse.<List<Complaint>>builder()
                .result(complaintService.getMyFeedbacks())
                .build();
    }

    // 3. Xem chi tiết 1 Feedback
    @GetMapping("/{feedbackId}")
    public ApiResponse<Complaint> getFeedbackDetail(@PathVariable Long feedbackId) {
        return ApiResponse.<Complaint>builder()
                .result(complaintService.getDetail(feedbackId))
                .build();
    }
}
