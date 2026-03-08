package org.example.goalinproject.disc.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.DiscPermissions;
import org.example.goalinproject.common.constant.HollandPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.request.CreateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateAssessmentMatrixRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.response.AssessmentMatrixResponse;
import org.example.goalinproject.disc.admin.dto.response.HollandQuestionResponse;
import org.example.goalinproject.disc.admin.service.AssessmentMatrixAdminService;
import org.example.goalinproject.disc.admin.service.HollandAdminService;
import org.example.goalinproject.entity.AssessmentMatrixMapping;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/holland")
@RequiredArgsConstructor
public class HollandAdminController {

    private final HollandAdminService hollandAdminService;


    @PostMapping("/questions")
    @PreAuthorize("hasAuthority('" + HollandPermissions.HOLLAND_QUESTION_MANAGE + "')")
    public ApiResponse<HollandQuestionResponse> createQuestion(
            @CurrentUser User user,
            @RequestBody @Valid CreateHollandQuestionRequest request) {

        HollandQuestionResponse result = hollandAdminService.createQuestion(user.getId(), request);

        return ApiResponse.<HollandQuestionResponse>builder()
                .code(1000)
                .message("Thêm câu hỏi Holland thành công")
                .result(result)
                .build();
    }

    @PutMapping("/questions/{id}")
    @PreAuthorize("hasAuthority('" + HollandPermissions.HOLLAND_QUESTION_MANAGE + "')")
    public ApiResponse<HollandQuestionResponse> updateQuestion(
            @CurrentUser User user,
            @PathVariable Long id,
            @RequestBody @Valid UpdateHollandQuestionRequest request) {

        HollandQuestionResponse result = hollandAdminService.updateQuestion(user.getId(), id, request);

        return ApiResponse.<HollandQuestionResponse>builder()
                .code(1000)
                .message("Cập nhật câu hỏi Holland thành công")
                .result(result)
                .build();
    }

    @GetMapping("/questions")
    @PreAuthorize("hasAuthority('" + HollandPermissions.HOLLAND_QUESTION_VIEW + "')")
    public ApiResponse<List<HollandQuestionResponse>> getAllQuestions() {

        List<HollandQuestionResponse> result = hollandAdminService.getAllQuestions();

        return ApiResponse.<List<HollandQuestionResponse>>builder()
                .code(1000)
                .message("Lấy danh sách câu hỏi Holland thành công")
                .result(result)
                .build();
    }
}