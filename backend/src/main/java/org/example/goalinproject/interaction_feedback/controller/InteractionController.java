    package org.example.goalinproject.interaction_feedback.controller;

    import lombok.RequiredArgsConstructor;
    import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
    import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
    import org.example.goalinproject.class_service_management.dto.response.FeedbackQuestionResponse;
    import org.example.goalinproject.common.response.ApiResponse;
    import org.example.goalinproject.entity.PaymentTransaction;
    import org.example.goalinproject.interaction_feedback.service.InteractionService;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;

    @RestController
    @RequestMapping("/interaction")
    @RequiredArgsConstructor
    public class InteractionController {
        private final InteractionService interactionService;
        // 1. FEEDBACK & ĐÁNH GIÁ

        // API 1: Lấy danh sách câu hỏi dựa trên Workshop của lớp học
        @GetMapping("/class/{classId}/questions")
        public ApiResponse<List<FeedbackQuestionResponse>> getFeedbackQuestions(@PathVariable Long classId) {
            return ApiResponse.<List<FeedbackQuestionResponse>>builder()
                    .result(interactionService.getFeedbackQuestionsByClass(classId))
                    .build();
        }

        // API 2: Gửi đánh giá (Submit Form)
        @PostMapping("/feedback/submit")
        public ApiResponse<String> submitSurvey(@RequestBody SurveySubmitRequest request) {
            interactionService.submitSurvey(request);
            return ApiResponse.<String>builder()
                    .result("Gửi đánh giá thành công")
                    .build();
        }

        // API 3: Xem lại đánh giá đã gửi (Chế độ ReadOnly)
        @GetMapping("/class/{classId}/my-response")
        public ApiResponse<FeedbackDetailResponse> getMyResponse(@PathVariable Long classId) {
            return ApiResponse.<FeedbackDetailResponse>builder()
                    .result(interactionService.getSavedRating(classId))
                    .build();
        }

        // 2. LỊCH SỬ GIAO DỊCH (TRANSACTION)

        // API 4: Lấy danh sách giao dịch của tôi
        @GetMapping("/transactions/me")
        public ApiResponse<List<PaymentTransaction>> getMyTransactions() {
            return ApiResponse.<List<PaymentTransaction>>builder()
                    .result(interactionService.getMyTransactions())
                    .build();
        }
    }
