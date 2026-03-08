package org.example.goalinproject.disc.test.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.disc.test.dto.request.HollandAnswerDto;
import org.example.goalinproject.disc.test.dto.request.SubmitHollandTestRequest;
import org.example.goalinproject.disc.test.dto.response.HollandQuestionClientResponse;
import org.example.goalinproject.disc.test.dto.response.HollandSessionResponse;
import org.example.goalinproject.disc.test.dto.response.HollandSubmitResponse;
import org.example.goalinproject.disc.test.service.ClientHollandService;
import org.example.goalinproject.disc.test.service.DiscAiGenerationService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientHollandServiceImpl implements ClientHollandService {

    private final HollandTestAttemptRepository hollandAttemptRepository;
    private final DiscTestAttemptRepository discAttemptRepository;
    private final HollandQuestionRepository hollandQuestionRepository;
    private final HollandAnswerRepository hollandAnswerRepository;
    private final HollandResultRepository hollandResultRepository;
    private final DiscAiGenerationService discAiGenerationService;

    @Override
    @Transactional
    public HollandSessionResponse startSession(Long userId, Long discAttemptId) {

        // 1. Kiểm tra bài thi DISC gốc
        DiscTestAttempt discAttempt = discAttemptRepository.findById(discAttemptId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy kết quả DISC"));
        // Thay bằng AppException(ErrorCode.ATTEMPT_NOT_FOUND) nếu có

        // 2. Validate quyền sở hữu (Bảo mật: Tránh lấy ID người khác)
        if (!discAttempt.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền truy cập bài test này");
        }

        // 3. Validate logic: Bài test DISC này có cấu hình làm Holland không?
        if (!Boolean.TRUE.equals(discAttempt.getDiscTest().getHasHollandTest())) {
            throw new RuntimeException("Bài test này không có cấu hình làm bài trắc nghiệm Holland");
        }

        // 4. Kiểm tra Idempotent (Đã có Attempt trước đó chưa?)
        // Cơ chế này giúp frontend gọi API nhiều lần vẫn an toàn, trả về cùng 1 ID đang làm dở
        Optional<HollandTestAttempt> existingAttempt = hollandAttemptRepository.findByDiscAttemptId(discAttemptId);

        if (existingAttempt.isPresent()) {
            HollandTestAttempt attempt = existingAttempt.get();
            return HollandSessionResponse.builder()
                    .hollandAttemptId(attempt.getId())
                    .status(attempt.getStatus())
                    .build();
        }

        // 5. Khởi tạo Lượt làm bài mới
        HollandTestAttempt newAttempt = new HollandTestAttempt();
        newAttempt.setStudentId(userId);
        newAttempt.setDiscAttemptId(discAttemptId);
        newAttempt.setStatus("IN_PROGRESS");
        newAttempt.setStartedAt(Instant.now());

        newAttempt = hollandAttemptRepository.save(newAttempt);

        // 6. Map và trả về
        return HollandSessionResponse.builder()
                .hollandAttemptId(newAttempt.getId())
                .status(newAttempt.getStatus())
                .build();
    }

    @Override
    public List<HollandQuestionClientResponse> getActiveQuestions() {
        // 1. Lấy danh sách câu hỏi đang Active từ DB
        List<HollandQuestion> activeQuestions = hollandQuestionRepository.findByIsActiveTrueOrderByIdAsc();

        // 2. Map Entity sang DTO siêu nhẹ (Giấu nhóm RIASEC đi)
        return activeQuestions.stream()
                .map(q -> HollandQuestionClientResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .build())
                .toList(); // Hoặc .collect(Collectors.toList())
    }

    @Override
    @Transactional
    public HollandSubmitResponse submitTest(Long userId, Long attemptId, SubmitHollandTestRequest request) {

        // 1. Kiểm tra Lượt làm bài
        HollandTestAttempt attempt = hollandAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lượt làm bài Holland này"));

        if (!attempt.getStudentId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền nộp bài cho lượt làm bài này");
        }

        if ("COMPLETED".equals(attempt.getStatus())) {
            throw new RuntimeException("Bài test này đã được nộp trước đó");
        }

        // 2. Lấy tất cả câu hỏi trong DB ra để đối chiếu (giảm số lần query)
        List<HollandQuestion> allQuestions = hollandQuestionRepository.findAll();
        Map<Long, String> questionCategoryMap = allQuestions.stream()
                .collect(Collectors.toMap(HollandQuestion::getId, HollandQuestion::getRiasecCategory));

        // 3. Khởi tạo bảng điểm 6 nhóm bằng 0
        Map<String, Integer> scoreMap = new HashMap<>(Map.of("R", 0, "I", 0, "A", 0, "S", 0, "E", 0, "C", 0));

        // 4. Duyệt câu trả lời, lưu vào DB và cộng điểm
        List<HollandAnswer> answerEntities = new ArrayList<>();

        for (HollandAnswerDto ans : request.getAnswers()) {
            String category = questionCategoryMap.get(ans.getQuestionId());
            if (category == null) continue; // Bỏ qua nếu ID câu hỏi không hợp lệ

            // Cộng điểm vào bảng
            scoreMap.put(category, scoreMap.get(category) + ans.getScore());

            // Lưu lịch sử trả lời
            HollandAnswer entity = new HollandAnswer();
            entity.setAttemptId(attemptId);
            entity.setQuestionId(ans.getQuestionId());
            entity.setScore(ans.getScore());
            answerEntities.add(entity);
        }
        hollandAnswerRepository.saveAll(answerEntities); // Lưu bulk cho tối ưu

        // 5. Thuật toán tìm TOP 3 mã RIASEC (hollandCode)
        String hollandCode = scoreMap.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()) // Sắp xếp điểm giảm dần
                .limit(3) // Lấy Top 3
                .map(Map.Entry::getKey) // Lấy chữ cái (R, I, A...)
                .collect(Collectors.joining()); // Ghép lại (VD: IRE)

        // 6. Lưu kết quả vào HollandResult
        HollandResult result = new HollandResult();
        result.setAttemptId(attemptId);
        result.setHollandCode(hollandCode);
        result.setRScore(scoreMap.get("R"));
        result.setIScore(scoreMap.get("I"));
        result.setAScore(scoreMap.get("A"));
        result.setSScore(scoreMap.get("S"));
        result.setEScore(scoreMap.get("E"));
        result.setCScore(scoreMap.get("C"));
        hollandResultRepository.save(result);

        // 7. Đóng Lượt làm bài
        attempt.setStatus("COMPLETED");
        attempt.setCompletedAt(Instant.now());
        hollandAttemptRepository.save(attempt);

        // 8. Định tuyến bước tiếp theo (Next Step Logic)
        DiscTestAttempt discAttempt = discAttemptRepository.findById(attempt.getDiscAttemptId())
                .orElseThrow(() -> new RuntimeException("Lỗi đồng bộ bài test DISC"));

        String nextStep = "GO_TO_REPORT";
        Long surveyId = null;

        if (discAttempt.getDiscTest().getLinkedSurveyId() != null) {
            // Có Survey -> Chuyển sang Survey (AI sẽ được trigger sau khi nộp Survey)
            nextStep = "GO_TO_SURVEY";
            surveyId = discAttempt.getDiscTest().getLinkedSurveyId();
        } else {
            // KHÔNG có Survey -> Trạm cuối -> BẮT BUỘC PHẢI KHỞI ĐỘNG AI TẠI ĐÂY!
            // (Gọi hàm chạy Async ngầm để không block API)
            discAiGenerationService.generateReportAsync(discAttempt.getId());
        }

        // 9. Trả về kết quả
        return HollandSubmitResponse.builder()
                .hollandCode(hollandCode)
                .scores(scoreMap)
                .nextStep(nextStep)
                .surveyId(surveyId)
                .build();
    }
}
