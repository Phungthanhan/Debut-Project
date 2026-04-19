package org.example.goalinproject.coaching_group.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.SubmitSurveyRequest;
import org.example.goalinproject.coaching_group.dto.request.SurveyAnswerDto;
import org.example.goalinproject.coaching_group.dto.response.PendingSurveyResponse;
import org.example.goalinproject.coaching_group.dto.response.SubmitSurveyResponse;
import org.example.goalinproject.coaching_group.dto.response.SurveyQuestionDto;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.service.CoachingSurveyService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoachingSurveyServiceImpl implements CoachingSurveyService {

    private final ClassBookingRepository classBookingRepository;
    private final CoachingSurveyRepository coachingSurveyRepository;
    private final CoachingSurveyQuestionRepository coachingSurveyQuestionRepository;
    private final ObjectMapper objectMapper;
    private final CoachingSurveyResponseRepository surveyResponseRepository;
    private final CoachingSurveyTagMappingRepository mappingRepository;
    private final TagRepository tagRepository;
    private final UserTagRepository userTagRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final StudentProfileRepository studentProfileRepository;

    // Đã xóa StudentJourneyRepository ở đây vì không cần dùng nữa

    @Override
    public PendingSurveyResponse getPendingSurvey(Long userId) {
        log.info("Đang kiểm tra khảo sát nợ cho User ID: {}", userId);
        StudentProfiles studentProfiles = studentProfileRepository.findByUserId(userId).orElseThrow(
                () -> new RuntimeException("Khong tim thay student profiles")
        );

        // 1. Dùng Query lịch sử tham gia lớp để quét nợ Survey (Quét từ ClassParticipation)
        List<Long> pendingSurveys = classParticipationRepository.findPendingSurveyIds(userId, studentProfiles.getId());

        if (pendingSurveys == null || pendingSurveys.isEmpty()) {
            log.info("User {} không nợ bài khảo sát nào.", userId);
            return null; // Frontend nhận null sẽ ẩn màn hình làm bài
        }

        // Ưu tiên bài khảo sát của lớp gần nhất
        Long targetSurveyId = pendingSurveys.get(0);

        // 2. Lấy thông tin bài khảo sát
        CoachingSurvey survey = coachingSurveyRepository.findById(targetSurveyId)
                .orElseThrow(() -> new RuntimeException("Bài khảo sát không tồn tại"));

        // 3. Lấy danh sách câu hỏi
        List<CoachingSurveyQuestion> questions = coachingSurveyQuestionRepository.findBySurveyIdOrderByOrderIndexAsc(targetSurveyId);
        List<SurveyQuestionDto> questionDtos = new ArrayList<>();

        for (CoachingSurveyQuestion q : questions) {
            List<Map<String, String>> optionsList = new ArrayList<>();
            try {
                if (q.getOptionsJson() != null && !q.getOptionsJson().isBlank()) {
                    optionsList = objectMapper.readValue(q.getOptionsJson(), new TypeReference<List<Map<String, String>>>() {});
                }
            } catch (Exception e) {
                log.error("Lỗi parse JSON đáp án cho câu hỏi ID {}: {}", q.getId(), e.getMessage());
            }

            questionDtos.add(SurveyQuestionDto.builder()
                    .id(q.getId())
                    .type(q.getQuestionType())
                    .content(q.getQuestionText())
                    .options(optionsList)
                    .build());
        }

        return PendingSurveyResponse.builder()
                .surveyId(survey.getId())
                .title(survey.getTitle())
                .questions(questionDtos)
                .build();
    }

    @Override
    @Transactional
    public SubmitSurveyResponse submitSurvey(Long userId, Long surveyId, SubmitSurveyRequest request) {
        log.info("User {} đang nộp khảo sát {}", userId, surveyId);

        // ==========================================
        // PHẦN 1: LƯU ĐÁP ÁN
        // ==========================================
        String answersJson = "[]";
        try {
            answersJson = objectMapper.writeValueAsString(request.getAnswers());
        } catch (Exception e) {
            log.error("Lỗi parse JSON khi nộp khảo sát: ", e);
        }

        CoachingSurveyResponse surveyResponse = CoachingSurveyResponse.builder()
                .surveyId(surveyId)
                .studentId(userId)
                .answersJson(answersJson)
                .submittedAt(java.time.LocalDateTime.now())
                .build();
        surveyResponseRepository.save(surveyResponse);

        // ==========================================
        // PHẦN 2: CHẤM ĐIỂM & GẮN THẺ (PARSE TỪ JSON OPTIONS)
        // ==========================================
        List<String> newTags = new ArrayList<>();
        if (request.getAnswers() != null) {
            for (SurveyAnswerDto answer : request.getAnswers()) {

                if (answer.getQuestionId() == null) {
                    log.warn("⚠️ Cảnh báo: Frontend gửi lên questionId bị NULL. Dữ liệu answer: {}", answer);
                    continue; // Bỏ qua câu hỏi này, chạy tiếp câu khác
                }

                // 1. Tìm câu hỏi gốc trong DB
                CoachingSurveyQuestion question = coachingSurveyQuestionRepository.findById(answer.getQuestionId()).orElse(null);

                if (question != null && question.getOptionsJson() != null && !question.getOptionsJson().isBlank()) {
                    try {
                        // 2. Parse cái optionsJson ra thành List Map
                        List<Map<String, String>> options = objectMapper.readValue(
                                question.getOptionsJson(),
                                new TypeReference<List<Map<String, String>>>() {}
                        );

                        // 3. Tìm đúng Option mà User đã chọn (VD: user chọn "A")
                        for (Map<String, String> opt : options) {
                            if (answer.getSelectedOptionId() != null && answer.getSelectedOptionId().equals(opt.get("id"))) {

                                // 4. Lấy ra assignTagId (VD: "8")
                                String assignTagIdStr = opt.get("assignTagId");

                                if (assignTagIdStr != null && !assignTagIdStr.isBlank()) {
                                    Long tagId = Long.parseLong(assignTagIdStr);

                                    // 5. Query lấy Tag ra và gắn cho User
                                    Tag tag = tagRepository.findById(tagId).orElse(null);
                                    if (tag != null) {
                                        boolean alreadyHasTag = userTagRepository.existsByUserIdAndTagId(userId, tag.getId());
                                        if (!alreadyHasTag) {
                                            UserTag newUserTag = new UserTag();
                                            newUserTag.setUserId(userId);
                                            newUserTag.setTagId(tag.getId());
                                            newUserTag.setAssignedAt(java.time.LocalDateTime.now()); // Thêm tgian gán
                                            userTagRepository.save(newUserTag);
                                            newTags.add(tag.getTagKey());
                                        }
                                    }
                                }
                                break; // Tìm thấy đáp án rồi thì thoát vòng lặp options
                            }
                        }
                    } catch (Exception e) {
                        log.error("Lỗi khi parse optionsJson để lấy Tag cho câu hỏi {}: {}", question.getId(), e.getMessage());
                    }
                }
            }
        }

        // ==========================================
        // PHẦN 3: ĐÁNH THỨC HỌC VIÊN TRONG BỂ CHỜ
        // ==========================================
        classBookingRepository.findFirstByStudentIdAndStatusInOrderByUpdatedAtDesc(userId, List.of(BookingStatus.PENDING_SURVEY))
                .ifPresent(booking -> {
                    booking.setStatus(BookingStatus.WAITING);
                    classBookingRepository.save(booking);
                    log.info("🔓 Đã mở khóa Bể chờ cho User {} (Từ PENDING_SURVEY -> WAITING)", userId);
                });

        log.info("✅ Nộp khảo sát thành công. Đã gắn các thẻ mới cho User {}: {}", userId, newTags);

        return SubmitSurveyResponse.builder()
                .newTagsAssigned(newTags)
                .build();
    }
}