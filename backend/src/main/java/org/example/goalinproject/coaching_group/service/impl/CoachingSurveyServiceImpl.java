package org.example.goalinproject.coaching_group.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.SubmitSurveyRequest;
import org.example.goalinproject.coaching_group.dto.request.SurveyAnswerDto;
import org.example.goalinproject.coaching_group.dto.response.PendingSurveyResponse;
import org.example.goalinproject.coaching_group.dto.response.SubmitSurveyResponse;
import org.example.goalinproject.coaching_group.dto.response.SurveyQuestionDto;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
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
    private final StudentJourneyRepository studentJourneyRepository;

    @Override
    public PendingSurveyResponse getPendingSurvey(Long userId) {
        log.info("Đang kiểm tra khảo sát nợ cho User ID: {}", userId);

        // 1. Dùng "Thần kiếm" Query lấy ra 1 ID khảo sát đang nợ
        Long targetSurveyId = classBookingRepository.findFirstPendingSurveyId(userId);

        if (targetSurveyId == null) {
            log.info("User {} không nợ bài khảo sát nào.", userId);
            return null; // Frontend nhận null sẽ ẩn màn hình làm bài
        }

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
        // PHẦN 2: CHẤM ĐIỂM & GẮN THẺ (Luật rẽ nhánh)
        // ==========================================
        List<String> newTags = new ArrayList<>();
        if (request.getAnswers() != null) {
            for (SurveyAnswerDto answer : request.getAnswers()) {

                // Ở đây optionId đang là String (A, B, C...) nhé bác, nhớ check lại DTO
                List<CoachingSurveyTagMapping> mappings = mappingRepository
                        .findBySurveyIdAndQuestionIdAndOptionId(surveyId, answer.getQuestionId(), answer.getSelectedOptionId());

                for (CoachingSurveyTagMapping mapping : mappings) {
                    String tagKey = mapping.getTagKey();
                    Tag tag = tagRepository.findByTagKey(tagKey).orElse(null);
                    if (tag != null) {
                        boolean alreadyHasTag = userTagRepository.existsByUserIdAndTagId(userId, tag.getId());
                        if (!alreadyHasTag) {
                            UserTag newUserTag = new UserTag();
                            newUserTag.setUserId(userId);
                            newUserTag.setTagId(tag.getId());
                            userTagRepository.save(newUserTag);
                            newTags.add(tagKey);
                        }
                    }
                }
            }
        }

        // ==========================================
        // PHẦN 3: ĐỘNG CƠ PHÂN LUỒNG (DYNAMIC ROUTING)
        // ==========================================
        handleStudentRoutingAfterSurvey(userId);

        return SubmitSurveyResponse.builder()
                .newTagsAssigned(newTags)
                .build();
    }

    /**
     * Hàm phụ trợ xử lý việc chia bài và ném học sinh vào Bể chờ chặng tiếp theo
     */
    private void handleStudentRoutingAfterSurvey(Long userId) {
        StudentJourney journey = studentJourneyRepository
                .findByStudentIdAndStatus(userId, JourneyStatus.IN_PROGRESS)
                .orElse(null);

        if (journey == null) {
            log.warn("Không tìm thấy hành trình IN_PROGRESS cho user {}. Bỏ qua bước routing.", userId);
            return;
        }

        int currentIndex = journey.getCurrentSessionIndex();
        int totalSessions = journey.getTotalPurchasedSessions();

        if (currentIndex < totalSessions) {
            int nextIndex = currentIndex + 1;
            journey.setCurrentSessionIndex(nextIndex);
            studentJourneyRepository.save(journey);

            try {
                JsonNode snapshotArray = objectMapper.readTree(journey.getPathwaySnapshot());
                Long nextBlueprintId = null;

                for (JsonNode node : snapshotArray) {
                    if (node.get("session_index").asInt() == nextIndex) {
                        nextBlueprintId = node.get("blueprint_id").asLong();
                        break;
                    }
                }

                if (nextBlueprintId != null) {
                    ClassBooking newBooking = new ClassBooking();
                    newBooking.setStudentId(userId);
                    newBooking.setBlueprintId(nextBlueprintId);

                    // 🔥 FIX 1: Gắn bùa VIP (Đã đóng 100% tiền) cho chặng tiếp theo
                    newBooking.setStatus(BookingStatus.CONFIRMED);

                    newBooking.setTargetSessionIndex(nextIndex);

                    // 🔥 FIX 2: Bắt buộc truyền ID Gói Lộ Trình để tính tiền không bị 0 đồng
                    newBooking.setPathwayId(journey.getPathwayId());

                    classBookingRepository.save(newBooking);
                    log.info("🚀 Routing: Đã đưa học sinh {} vào Bể chờ Buổi {} với BÙA VIP (Blueprint: {})", userId, nextIndex, nextBlueprintId);
                }
            } catch (Exception e) {
                log.error("Lỗi khi parse JSON pathway_snapshot của user {}: {}", userId, e.getMessage());
            }
        } else {
            journey.setStatus(JourneyStatus.COMPLETED);
            studentJourneyRepository.save(journey);
            log.info("🎓 Chúc mừng! Học sinh {} đã hoàn thành toàn bộ lộ trình.", userId);
        }
    }

}