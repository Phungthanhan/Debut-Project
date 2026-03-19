package org.example.goalinproject.coaching_group.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.*;
import org.example.goalinproject.coaching_group.service.AdminSurveyManagementService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.CoachingSurveyQuestionRepository;
import org.example.goalinproject.repository.CoachingSurveyRepository;
import org.example.goalinproject.repository.CoachingSurveyTagMappingRepository;
import org.example.goalinproject.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminSurveyManagementServiceImpl implements AdminSurveyManagementService {

    private final CoachingSurveyRepository coachingSurveyRepository;
    private final CoachingSurveyQuestionRepository surveyQuestionRepository;
    private final CoachingSurveyTagMappingRepository mappingRepository;
    private final TagRepository tagRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public Boolean configureSurveyRules(Long surveyId, ConfigureSurveyRulesRequest request) {
        log.info("Admin configuring rules for Survey ID: {}", surveyId);

        // 1. Kiểm tra Survey có tồn tại không
        if (!coachingSurveyRepository.existsById(surveyId)) {
            throw new RuntimeException("Bài khảo sát không tồn tại");
        }

        // 2. Xóa toàn bộ Mapping cũ của Survey này (Để ghi đè luật mới)
        mappingRepository.deleteBySurveyId(surveyId);

        // Nếu Request không có luật nào (Admin chỉ muốn xóa sạch luật) thì dừng ở đây
        if (request.getRules() == null || request.getRules().isEmpty()) {
            return true;
        }

        // ==========================================================
        // TỐI ƯU HÓA: KỸ THUẬT GOM QUERY (BATCH PROCESSING)
        // ==========================================================

        // Bước A: Gom toàn bộ các Tag ID cần dùng thành 1 tập hợp (Set) không trùng lặp
        Set<Long> tagIds = request.getRules().stream()
                .map(SurveyRuleDto::getAssignTagId)
                .collect(Collectors.toSet());

        // Bước B: Query 1 lần duy nhất để lấy tất cả Tag lên, rồi nhét vào Map để tra cứu siêu tốc bằng RAM
        Map<Long, Tag> tagMap = tagRepository.findAllById(tagIds).stream()
                .collect(Collectors.toMap(Tag::getId, Function.identity()));

        // Bước C: Chuẩn bị 1 danh sách rỗng để chứa các Mapping sắp tạo
        List<CoachingSurveyTagMapping> newMappings = new ArrayList<>();

        for (SurveyRuleDto rule : request.getRules()) {

            // Tra cứu Tag từ bộ nhớ RAM (Map) thay vì chọc xuống DB
            Tag tag = tagMap.get(rule.getAssignTagId());
            if (tag == null) {
                throw new RuntimeException("Không tìm thấy Thẻ với ID: " + rule.getAssignTagId());
            }

            // Tạo Entity Mapping bằng Builder (cho đồng bộ style)
            CoachingSurveyTagMapping mapping = CoachingSurveyTagMapping.builder()
                    .surveyId(surveyId)
                    .questionId(rule.getQuestionId())
                    .optionId(rule.getOptionId())
                    .tagKey(tag.getTagKey()) // Lưu tagKey vào DB để lúc làm bài tra cho nhanh
                    .build();

            newMappings.add(mapping);
        }

        // Bước D: Lưu toàn bộ danh sách xuống DB trong 1 câu lệnh duy nhất (Batch Insert)
        mappingRepository.saveAll(newMappings);

        log.info("Successfully configured {} rules for Survey ID: {}", newMappings.size(), surveyId);

        return true;
    }

    // =================================================================================
    // 1. TẠO MỚI KHẢO SÁT (Tự động lưu Câu hỏi, Đáp án (JSON) và Tag Rule)
    // =================================================================================
    @Override
    @Transactional
    public Boolean createFullSurvey(CreateSurveyRequest request) {
        log.info("Admin is creating a new Full Survey: {}", request.getTitle());

        // 1. Tạo bảng cha (CoachingSurvey)
        CoachingSurvey survey = CoachingSurvey.builder()
                .title(request.getTitle())
                .isActive(true)
                .isDeleted(false)
                .build();
        survey = coachingSurveyRepository.save(survey);

        // 2. Vòng lặp lưu Câu hỏi
        if (request.getQuestions() != null && !request.getQuestions().isEmpty()) {

            // Chuẩn bị 1 list Mapping để lưu Batch (Chống lỗi N+1 Query)
            List<CoachingSurveyTagMapping> mappingsToSave = new ArrayList<>();

            for (QuestionDto qDto : request.getQuestions()) {

                // Ép mảng Options thành chuỗi JSONB
                String optionsJson = "[]";
                try {
                    optionsJson = objectMapper.writeValueAsString(qDto.getOptions());
                } catch (JsonProcessingException e) {
                    log.error("Lỗi khi convert options sang JSON", e);
                    throw new RuntimeException("Lỗi định dạng đáp án JSON");
                }

                CoachingSurveyQuestion question = CoachingSurveyQuestion.builder()
                        .surveyId(survey.getId())
                        .questionText(qDto.getQuestionText())
                        .questionType(qDto.getQuestionType())
                        .optionsJson(optionsJson) // Ném chuỗi JSON vào đây
                        .orderIndex(qDto.getOrderIndex())
                        .build();

                question = surveyQuestionRepository.save(question);

                // 3. Quét các Đáp án xem có gán Tag (Luật rẽ nhánh) không
                if (qDto.getOptions() != null) {
                    for (OptionDto optDto : qDto.getOptions()) {

                        if (optDto.getAssignTagId() != null) {
                            Tag tag = tagRepository.findById(optDto.getAssignTagId())
                                    .orElseThrow(() -> new RuntimeException("Thẻ (Tag) không tồn tại với ID: " + optDto.getAssignTagId()));

                            CoachingSurveyTagMapping mapping = CoachingSurveyTagMapping.builder()
                                    .surveyId(survey.getId())
                                    .questionId(question.getId())
                                    .optionId(optDto.getId()) // Lưu String ID của option (VD: "opt_1")
                                    .tagKey(tag.getTagKey())
                                    .build();

                            mappingsToSave.add(mapping);
                        }
                    }
                }
            }

            // Lưu toàn bộ Rule rẽ nhánh trong 1 câu lệnh
            if (!mappingsToSave.isEmpty()) {
                mappingRepository.saveAll(mappingsToSave);
            }
        }
        return true;
    }

    // =================================================================================
    // 2. LẤY DANH SÁCH KHẢO SÁT (CMS hiển thị bảng)
    // =================================================================================
    @Override
    public List<CoachingSurvey> getAllSurveys() {
        log.info("Fetching all active surveys...");
        // Bác nhớ viết hàm findByIsDeletedFalse() trong Repo nhé
        return coachingSurveyRepository.findByIsDeletedFalse();
    }

    // =================================================================================
    // 3. LẤY CHI TIẾT 1 BÀI KHẢO SÁT (Kèm câu hỏi)
    // =================================================================================
    @Override
    public CreateSurveyRequest getSurveyDetail(Long surveyId) {
        log.info("Admin is fetching details for Survey ID: {}", surveyId);

        // 1. Tìm thông tin bài Khảo sát
        CoachingSurvey survey = coachingSurveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Khảo sát"));

        if (survey.getIsDeleted()) {
            throw new RuntimeException("Bài khảo sát này đã bị xóa");
        }

        // 2. Lấy danh sách Câu hỏi
        List<CoachingSurveyQuestion> questions = surveyQuestionRepository.findBySurveyIdOrderByOrderIndexAsc(surveyId);

        // 3. Lấy danh sách Mapping rẽ nhánh (Tag) của bài khảo sát này
        List<CoachingSurveyTagMapping> mappings = mappingRepository.findBySurveyId(surveyId);

        // TỐI ƯU HÓA: Tạo Map tra cứu nhanh Mapping: Key = "questionId_optionId", Value = tagKey
        Map<String, String> mappingLookup = mappings.stream()
                .collect(Collectors.toMap(
                        m -> m.getQuestionId() + "_" + m.getOptionId(),
                        CoachingSurveyTagMapping::getTagKey
                ));

        // TỐI ƯU HÓA: Tạo Map tra cứu Tag ID từ Tag Key (Vì FE cần ID để hiển thị Select box)
        List<Tag> allTags = tagRepository.findAll();
        Map<String, Long> tagKeyToIdMap = allTags.stream()
                .collect(Collectors.toMap(Tag::getTagKey, Tag::getId));

        // 4. Bắt đầu "Giải mã" JSON và Map dữ liệu
        List<QuestionDto> questionDtos = new ArrayList<>();

        for (CoachingSurveyQuestion q : questions) {
            QuestionDto qDto = new QuestionDto();
            qDto.setQuestionText(q.getQuestionText());
            qDto.setQuestionType(q.getQuestionType());
            qDto.setOrderIndex(q.getOrderIndex());

            // Parse chuỗi JSONB từ DB thành List<OptionDto>
            List<OptionDto> optionDtos = new ArrayList<>();
            if (q.getOptionsJson() != null && !q.getOptionsJson().isBlank()) {
                try {
                    // Dùng ObjectMapper của Jackson để đọc JSON
                    optionDtos = objectMapper.readValue(
                            q.getOptionsJson(),
                            new com.fasterxml.jackson.core.type.TypeReference<List<OptionDto>>() {}
                    );

                    // Gắn lại assignTagId cho từng Option (nếu đáp án này có luật rẽ nhánh)
                    for (OptionDto opt : optionDtos) {
                        String lookupKey = q.getId() + "_" + opt.getId(); // VD: "5_opt_1"

                        if (mappingLookup.containsKey(lookupKey)) {
                            String tagKey = mappingLookup.get(lookupKey);
                            Long tagId = tagKeyToIdMap.get(tagKey); // Dịch từ Key sang ID
                            opt.setAssignTagId(tagId);
                        }
                    }
                } catch (Exception e) {
                    log.error("Lỗi Parse JSON options của câu hỏi ID: {}", q.getId(), e);
                }
            }

            qDto.setOptions(optionDtos);
            questionDtos.add(qDto);
        }

        // 5. Đóng gói thành DTO trả về cho Frontend
        CreateSurveyRequest response = new CreateSurveyRequest();
        response.setTitle(survey.getTitle());
        // response.setDescription(survey.getDescription()); // Bỏ comment nếu DTO của bác có trường này
        response.setQuestions(questionDtos);

        return response;
    }

    // =================================================================================
    // 4. XÓA MỀM (SOFT DELETE) KHẢO SÁT
    // =================================================================================
    @Override
    @Transactional
    public Boolean deleteSurvey(Long surveyId) {
        CoachingSurvey survey = coachingSurveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Khảo sát"));

        // Thay vì xóa cứng (DELETE), ta đổi cờ isDeleted = true để giữ lại lịch sử data
        survey.setIsDeleted(true);
        survey.setIsActive(false);
        coachingSurveyRepository.save(survey);

        log.info("Soft deleted Survey ID: {}", surveyId);
        return true;
    }

    // =================================================================================
    // 5. CẬP NHẬT BÀI KHẢO SÁT (Tự động ghi đè Câu hỏi & Luật mới)
    // =================================================================================
    @Override
    @Transactional
    public Boolean updateFullSurvey(Long surveyId, CreateSurveyRequest request) {
        log.info("Admin is updating Full Survey ID: {}", surveyId);

        // 1. Cập nhật thông tin cơ bản của Survey
        CoachingSurvey survey = coachingSurveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Khảo sát"));

        survey.setTitle(request.getTitle());
        // survey.setDescription(request.getDescription()); // Bỏ comment nếu DB bác có trường mô tả
        coachingSurveyRepository.save(survey);

        // 2. Dọn dẹp: Xóa sạch Câu hỏi và Mapping (Luật) cũ của Survey này
        surveyQuestionRepository.deleteBySurveyId(surveyId);
        mappingRepository.deleteBySurveyId(surveyId);

        // 3. Thêm mới lại toàn bộ Câu hỏi và Mapping (Giống y hệt hàm Create)
        if (request.getQuestions() != null && !request.getQuestions().isEmpty()) {
            List<CoachingSurveyTagMapping> mappingsToSave = new ArrayList<>();

            for (QuestionDto qDto : request.getQuestions()) {

                String optionsJson = "[]";
                try {
                    optionsJson = objectMapper.writeValueAsString(qDto.getOptions());
                } catch (JsonProcessingException e) {
                    log.error("Lỗi khi convert options sang JSON", e);
                    throw new RuntimeException("Lỗi định dạng đáp án JSON");
                }

                CoachingSurveyQuestion question = CoachingSurveyQuestion.builder()
                        .surveyId(survey.getId())
                        .questionText(qDto.getQuestionText())
                        .questionType(qDto.getQuestionType())
                        .optionsJson(optionsJson)
                        .orderIndex(qDto.getOrderIndex())
                        .build();

                question = surveyQuestionRepository.save(question);

                if (qDto.getOptions() != null) {
                    for (OptionDto optDto : qDto.getOptions()) {
                        if (optDto.getAssignTagId() != null) {
                            Tag tag = tagRepository.findById(optDto.getAssignTagId())
                                    .orElseThrow(() -> new RuntimeException("Thẻ (Tag) không tồn tại"));

                            CoachingSurveyTagMapping mapping = CoachingSurveyTagMapping.builder()
                                    .surveyId(survey.getId())
                                    .questionId(question.getId())
                                    .optionId(optDto.getId())
                                    .tagKey(tag.getTagKey())
                                    .build();

                            mappingsToSave.add(mapping);
                        }
                    }
                }
            }
            if (!mappingsToSave.isEmpty()) {
                mappingRepository.saveAll(mappingsToSave);
            }
        }
        return true;
    }
}