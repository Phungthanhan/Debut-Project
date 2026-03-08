package org.example.goalinproject.disc.test.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.test.dto.request.SubmitHollandTestRequest;
import org.example.goalinproject.disc.test.dto.response.HollandQuestionClientResponse;
import org.example.goalinproject.disc.test.dto.response.HollandSessionResponse;
import org.example.goalinproject.disc.test.dto.response.HollandSubmitResponse;
import org.example.goalinproject.disc.test.service.ClientHollandService;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/holland")
@RequiredArgsConstructor
public class ClientHollandController {

    private final ClientHollandService hollandService;

    @PostMapping("/start")
    @PreAuthorize("isAuthenticated()") // Yêu cầu đăng nhập là đủ
    public ApiResponse<HollandSessionResponse> startSession(
            @CurrentUser User user,
            @RequestParam Long discAttemptId) { // Nhận params từ URL: ?discAttemptId=...

        HollandSessionResponse result = hollandService.startSession(user.getId(), discAttemptId);

        return ApiResponse.<HollandSessionResponse>builder()
                .code(1000)
                .message("Khởi tạo lượt làm bài Holland thành công")
                .result(result)
                .build();
    }

    @GetMapping("/questions")
    @PreAuthorize("isAuthenticated()") // Học sinh đăng nhập là xem được đề
    public ApiResponse<List<HollandQuestionClientResponse>> getQuestions() {

        List<HollandQuestionClientResponse> result = hollandService.getActiveQuestions();

        return ApiResponse.<List<HollandQuestionClientResponse>>builder()
                .code(1000)
                .message("Lấy danh sách câu hỏi Holland thành công")
                .result(result)
                .build();
    }

    @PostMapping("/sessions/{attemptId}/submit")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<HollandSubmitResponse> submitTest(
            @CurrentUser User user,
            @PathVariable Long attemptId,
            @RequestBody @Valid SubmitHollandTestRequest request) {

        HollandSubmitResponse result = hollandService.submitTest(user.getId(), attemptId, request);

        return ApiResponse.<HollandSubmitResponse>builder()
                .code(1000)
                .message("Nộp bài trắc nghiệm Holland thành công")
                .result(result)
                .build();
    }
}
