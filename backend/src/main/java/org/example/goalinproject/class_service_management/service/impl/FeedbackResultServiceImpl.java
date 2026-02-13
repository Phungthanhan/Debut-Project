package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackResultResponse;
import org.example.goalinproject.class_service_management.service.FeedbackResultService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackResultServiceImpl implements FeedbackResultService {
    private final FeedbackResponseRepository responseRepo;
    private final UserRepository userRepo;
    private final ClassRepository classRepo;
    private final FeedbackFormRepository formRepo;
    private final FeedbackQuestionRepository questionRepo;
    private final FeedbackAnswerRepository answerRepo;

    @Override
    public List<FeedbackResultResponse> getFeedbacksByClass(Long classId) {
        return responseRepo.findByClassId(classId).stream()
                .map(this::mapToSummaryDTO)
                .collect(Collectors.toList());
    }

    // 2. Lấy danh sách tóm tắt theo giảng viên
    @Override
    public List<FeedbackResultResponse> getFeedbacksByInstructor(Long instructorId) {
        return responseRepo.findByInstructorId(instructorId).stream()
                .map(this::mapToSummaryDTO)
                .collect(Collectors.toList());
    }

    // 3. Xem chi tiết 1 bài đánh giá
    @Override
    public FeedbackDetailResponse getFeedbackDetail(Long id) {
        FeedbackResponse r = responseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

        List<FeedbackAnswer> rawAnswers = answerRepo.findByFeedbackResponseId(r.getId());
        List<Long> questionIds = rawAnswers.stream()
                .map(FeedbackAnswer::getQuestionId)
                .collect(Collectors.toList());

        Map<Long, String> questionMap = questionRepo.findAllById(questionIds).stream()
                .collect(Collectors.toMap(FeedbackFormQuestion::getId, FeedbackFormQuestion::getContent));

        List<FeedbackDetailResponse.AnswerDTO> answerDTOs = rawAnswers.stream().map(a -> {
            String content = questionMap.getOrDefault(a.getQuestionId(), "Câu hỏi đã bị xóa");

            return FeedbackDetailResponse.AnswerDTO.builder()
                    .questionContent(content)
                    .answerValue(a.getAnswerValue())
                    .note(a.getNote())
                    .build();
        }).collect(Collectors.toList());

        // 4. Build kết quả trả về (Giữ nguyên)
        return FeedbackDetailResponse.builder()
                .id(r.getId())
                .studentName(getUserName(r.getStudentId()))
                .className(getClassName(r.getClassId()))
                .formName(getFormName(r.getFormId()))
                .submittedAt(r.getCreatedAt())
                .answers(answerDTOs)
                .build();
    }

    // Helper: Map sang bản tóm tắt (cho danh sách)
    private FeedbackResultResponse mapToSummaryDTO(FeedbackResponse r) {
        return FeedbackResultResponse.builder()
                .id(r.getId())
                .studentName(getUserName(r.getStudentId()))
                .className(getClassName(r.getClassId()))
                .formName(getFormName(r.getFormId()))
                .submittedAt(r.getCreatedAt())
                .build();
    }

    // Helper methods lấy tên (Null Safety)
    private String getUserName(Long id) {
        return userRepo.findById(id).map(User::getEmail).orElse("Unknown User");
    }

    private String getClassName(Long id) {
        return classRepo.findById(id).map(ClassEntity::getTitle).orElse("Unknown Class");
    }

    private String getFormName(Long id) {
        return formRepo.findById(id).map(FeedbackForm::getCode).orElse("Unknown Form"); // Hoặc .getName()
    }
}
