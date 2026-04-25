package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.lms.dto.request.SubmitGradeRequest;
import org.example.goalinproject.lms.dto.response.GradingDetailResponse;
import org.example.goalinproject.lms.service.AffiliateGradingService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AffiliateGradingServiceImpl implements AffiliateGradingService {

    private final AffiliateQuizAttemptRepository attemptRepository;
    private final AffiliateQuizEssayAnswerRepository essayAnswerRepository;
    private final AffiliateQuizQuestionRepository questionRepository;
    private final AffiliateQuizRepository quizRepository;
    private final AffiliateProfileRepository profileRepository;
    private final NotificationFacadeService notificationFacadeService;

    @Override
    public List<AffiliateQuizAttempt> getPendingAttempts() {
        // Đổi hàm Repository gọi API (Chỉ lấy bài PENDING và KHÔNG phải Practice)
        return attemptRepository.findByStatusAndIsPracticeFalseOrderByIdAsc("PENDING");
    }

    @Override
    public GradingDetailResponse getAttemptDetailForGrading(Long attemptId) {
        AffiliateQuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài nộp"));

        AffiliateQuiz quiz = quizRepository.findById(attempt.getQuizId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài thi"));

        String userName = "User ID: " + attempt.getUserId();
        AffiliateProfile profile = profileRepository.findByUserId(attempt.getUserId());
        if (profile != null && profile.getFullName() != null) {
            userName = profile.getFullName();
        }

        List<AffiliateQuizEssayAnswer> answers = essayAnswerRepository.findByAttemptId(attemptId);

        List<Long> questionIds = answers.stream().map(AffiliateQuizEssayAnswer::getQuestionId).toList();
        List<AffiliateQuizQuestion> questions = questionRepository.findAllById(questionIds);

        Map<Long, AffiliateQuizQuestion> questionMap = questions.stream()
                .collect(Collectors.toMap(AffiliateQuizQuestion::getId, q -> q));

        List<GradingDetailResponse.EssayAnswerDetail> essayDetails = answers.stream().map(ans -> {
            AffiliateQuizQuestion q = questionMap.get(ans.getQuestionId());
            return GradingDetailResponse.EssayAnswerDetail.builder()
                    .questionId(ans.getQuestionId())
                    .questionContent(q != null ? q.getContent() : "Nội dung câu hỏi không tồn tại")
                    .sampleAnswer(q != null ? q.getExplanation() : "")
                    .studentAnswer(ans.getAnswerText())
                    .build();
        }).toList();

        return GradingDetailResponse.builder()
                .attemptId(attempt.getId())
                .userId(attempt.getUserId())
                .userName(userName)
                .quizTitle(quiz.getTitle())
                .objectiveScore(attempt.getObjectiveScore())
                .attemptedAt(attempt.getAttemptedAt())
                .essayAnswers(essayDetails)
                .build();
    }

    @Override
    @Transactional
    public void submitGrade(Long attemptId, SubmitGradeRequest request) {
        AffiliateQuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài nộp"));

        AffiliateQuiz quiz = quizRepository.findById(attempt.getQuizId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài thi"));

        // 1. Lấy điểm tự luận từ Request
        BigDecimal essayScore = request.getEssayScore() != null ? request.getEssayScore() : BigDecimal.ZERO;

        // 🔥 VALIDATE 1: Chống Hacker hack điểm (Tổng không được vượt quá 100%)
        BigDecimal maxAllowedEssayScore = new BigDecimal(100).subtract(attempt.getObjectiveScore());
        if (essayScore.compareTo(maxAllowedEssayScore) > 0) {
            throw new RuntimeException("Lỗi bảo mật: Điểm tự luận (" + essayScore + "%) vượt quá mức tối đa cho phép (" + maxAllowedEssayScore + "%)");
        }

        // 🔥 VALIDATE 2: Bắt buộc nhập nhận xét nếu cho 0 điểm
        if (essayScore.compareTo(BigDecimal.ZERO) == 0 &&
                (request.getFeedback() == null || request.getFeedback().trim().isEmpty())) {
            throw new RuntimeException("Vui lòng nhập nhận xét giải thích vì sao học viên bị 0 điểm phần tự luận.");
        }

        attempt.setEssayScore(essayScore);
        attempt.setFeedback(request.getFeedback());

        // 2. Tính tổng điểm
        BigDecimal totalScore = attempt.getObjectiveScore().add(essayScore);
        attempt.setScore(totalScore);

        // 3. Quyết định Đậu hay Rớt
        boolean isPassed = totalScore.doubleValue() >= quiz.getPassScore();
        attempt.setIsPassed(isPassed);
        attempt.setStatus("COMPLETED");

        attemptRepository.save(attempt);

        // 5. 🌟 GỬI THÔNG BÁO CHO HỌC VIÊN
        try {
            String title = isPassed ? "🎉 Bạn đã vượt qua bài kiểm tra!" : "📝 Đã có kết quả bài kiểm tra";
            String content = "Chuyên gia đã chấm xong phần tự luận bài thi [" + quiz.getTitle() + "]. " +
                    "Tổng điểm của bạn là " + totalScore + "%. " +
                    (isPassed ? "Chúc mừng bạn!" : "Rất tiếc bạn chưa đạt đủ điểm đỗ. Hãy vào xem nhận xét và làm lại nhé.");

            // 🌟 ĐÃ SỬA: Thay vì gửi URL cứng, ta gửi Action Code kèm ID khóa học
            // Định dạng: "ACTION:COURSE_DETAIL:{courseId}"
            String targetUrl = "ACTION:COURSE_DETAIL:" + quiz.getCourseId();

            notificationFacadeService.sendNotification(
                    attempt.getUserId(),
                    title,
                    content,
                    targetUrl,
                    null,
                    NotificationChannel.WEB_ONLY
            );
            log.info("Đã gửi thông báo kết quả thi cho User {}", attempt.getUserId());
        } catch (Exception e) {
            log.error("Lỗi gửi thông báo chấm điểm cho User {}", attempt.getUserId(), e);
        }
    }
}