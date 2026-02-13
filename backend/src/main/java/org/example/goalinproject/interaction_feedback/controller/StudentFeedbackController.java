package org.example.goalinproject.interaction_feedback.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.service.FeedbackService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.FeedbackFormQuestion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/feedback-questions")
@RequiredArgsConstructor
public class StudentFeedbackController {
    private final FeedbackService feedbackService;

    // API: Lấy danh sách câu hỏi theo ID lớp học
    // GET /api/v1/feedback-questions/class/{classId}
    @GetMapping("/class/{classId}")
    public ApiResponse<List<FeedbackFormQuestion>> getQuestionsByClass(@PathVariable Long classId) {

        List<FeedbackFormQuestion> questions = feedbackService.getQuestionsByClassId(classId);

        return ApiResponse.<List<FeedbackFormQuestion>>builder()
                .result(questions)
                .build();
    }
}
