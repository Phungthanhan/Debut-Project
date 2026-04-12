package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackResultResponse;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.service.FeedbackResultService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    public PageResponse<FeedbackResultResponse> getFeedbacksByClass(Long classId, int page, int size, String sortDir, String searchStudent) {

        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by("createdAt").ascending() : Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        // Xử lý search pattern cho JPA (Dùng % hoặc %% thay vì null)
        String searchPattern = (searchStudent != null && !searchStudent.trim().isEmpty())
                ? "%" + searchStudent.trim().toLowerCase() + "%"
                : "%%";

        Page<FeedbackResponse> pageData = responseRepo.findByClassAndFilters(classId, searchPattern, pageable);

        List<FeedbackResultResponse> dtoList = pageData.getContent().stream()
                .map(this::mapToSummaryDTO)
                .collect(Collectors.toList());

        return PageResponse.<FeedbackResultResponse>builder()
                .content(dtoList)
                .pageNo(page)
                .pageSize(size)
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .build();
    }

    // 2. Lấy danh sách tóm tắt theo giảng viên (Tương tự, cũng nên chuyển sang PageResponse)
    @Override
    public PageResponse<FeedbackResultResponse> getFeedbacksByInstructor(Long instructorId, int page, int size, String sortDir, String searchStudent) {

        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by("createdAt").ascending() : Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        String searchPattern = (searchStudent != null && !searchStudent.trim().isEmpty())
                ? "%" + searchStudent.trim().toLowerCase() + "%"
                : "%%";

        Page<FeedbackResponse> pageData = responseRepo.findByInstructorAndFilters(instructorId, searchPattern, pageable);

        List<FeedbackResultResponse> dtoList = pageData.getContent().stream()
                .map(this::mapToSummaryDTO)
                .collect(Collectors.toList());

        return PageResponse.<FeedbackResultResponse>builder()
                .content(dtoList)
                .pageNo(page)
                .pageSize(size)
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .build();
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
