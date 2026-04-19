package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.CreateBlueprintRequest;
import org.example.goalinproject.coaching_group.dto.response.BlueprintResponse;
import org.example.goalinproject.coaching_group.service.BlueprintManagementService;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.entity.BlueprintMatchingTag;
import org.example.goalinproject.entity.SessionBlueprint;
import org.example.goalinproject.entity.Tag;
import org.example.goalinproject.repository.BlueprintMatchingTagRepository;
import org.example.goalinproject.repository.SessionBlueprintRepository;
import org.example.goalinproject.repository.TagRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlueprintManagementServiceImpl implements BlueprintManagementService {

    private final SessionBlueprintRepository sessionBlueprintRepository;
    private final TagRepository tagRepository;
    private final BlueprintMatchingTagRepository blueprintMatchingTagRepository;
    private final AuditlogService auditlogService;

    @Override
    @Transactional
    public BlueprintResponse createBlueprint(CreateBlueprintRequest request, Long adminId) {
        log.info("Admin is creating a new Blueprint: {}", request.getName());

        // 1. Tạo Entity bằng Builder
        SessionBlueprint bp = SessionBlueprint.builder()
                .name(request.getName())
                .description(request.getDescription())
                .prerequisiteBlueprintId(request.getPrerequisiteId())
                .surveyId(request.getSurveyId())
                .durationMinutes(120) // Hoặc lấy từ request nếu có
                .matchingRule(request.getMatchingRule() != null ? request.getMatchingRule() : "TAG_DRIVEN") // 🔥 Bổ sung dòng này
                .isActive(true)
                .build();

        bp = sessionBlueprintRepository.save(bp);
        List<String> savedTags = new ArrayList<>();

        // 2. Map các thẻ "Phân loại ghép lớp" (Matching Tags)
        if (request.getMatchingTags() != null && !request.getMatchingTags().isEmpty()) {

            List<Tag> foundTags = tagRepository.findByTagKeyIn(request.getMatchingTags());

            if (foundTags.size() != request.getMatchingTags().size()) {
                throw new RuntimeException("Một hoặc nhiều Thẻ phân loại không tồn tại trong hệ thống!");
            }

            List<BlueprintMatchingTag> matchingTagsToSave = new ArrayList<>();
            for (Tag tag : foundTags) {
                BlueprintMatchingTag matchingTag = new BlueprintMatchingTag();
                matchingTag.setBlueprintId(bp.getId());
                matchingTag.setTagId(tag.getId());
                matchingTagsToSave.add(matchingTag);

                savedTags.add(tag.getTagKey()); // Lưu lại để trả về DTO
                log.info("Added matching tag {} for blueprint {}", tag.getTagKey(), bp.getId());
            }

            blueprintMatchingTagRepository.saveAll(matchingTagsToSave);
        }

        auditlogService.logAction(adminId, "CREATE", "SessionBlueprint", bp.getId(), null, bp);

        // 3. Trả về kết quả (Đã fix thêm description và surveyId)
        return BlueprintResponse.builder()
                .id(bp.getId())
                .name(bp.getName())
                .isActive(bp.getIsActive())
                .description(bp.getDescription()) // 🔥 Thêm dòng này
                .surveyId(bp.getSurveyId())       // 🔥 Thêm dòng này
                .matchingRule(bp.getMatchingRule())
                .matchingTags(savedTags)
                .build();
    }

    @Override
    public List<BlueprintResponse> getAllBlueprints() {
        log.info("Fetching all session blueprints");

        // TỐI ƯU HÓA: Lấy toàn bộ Blueprints, Tags và Mapping trong 3 câu Query
        // Ép cứng sắp xếp theo ID giảm dần (Mới nhất lên đầu), vĩnh viễn không bị nhảy hàng
        List<SessionBlueprint> blueprints = sessionBlueprintRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<BlueprintMatchingTag> allMappings = blueprintMatchingTagRepository.findAll();
        Map<Long, String> tagIdToKeyMap = tagRepository.findAll().stream()
                .collect(Collectors.toMap(Tag::getId, Tag::getTagKey));

        // Nhóm các TagKey theo BlueprintId
        Map<Long, List<String>> tagsByBlueprint = allMappings.stream()
                .filter(m -> tagIdToKeyMap.containsKey(m.getTagId()))
                .collect(Collectors.groupingBy(
                        BlueprintMatchingTag::getBlueprintId,
                        Collectors.mapping(m -> tagIdToKeyMap.get(m.getTagId()), Collectors.toList())
                ));

        // Map sang DTO (Đã fix thêm description và surveyId)
        return blueprints.stream().map(bp ->
                BlueprintResponse.builder()
                        .id(bp.getId())
                        .name(bp.getName())
                        .durationMinutes(bp.getDurationMinutes())
                        .isActive(bp.getIsActive())
                        .description(bp.getDescription())
                        .surveyId(bp.getSurveyId())
                        .matchingRule(bp.getMatchingRule()) // 🔥 Bổ sung dòng này
                        .matchingTags(tagsByBlueprint.getOrDefault(bp.getId(), new ArrayList<>()))
                        .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BlueprintResponse updateBlueprint(Long id, CreateBlueprintRequest request, Long adminId) {
        log.info("Admin is updating Blueprint ID: {}", id);

        SessionBlueprint bp = sessionBlueprintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Blueprint không tồn tại!"));
        SessionBlueprint oldBp = SessionBlueprint.builder().name(bp.getName()).description(bp.getDescription()).build();

        // Sửa các trường an toàn
        bp.setName(request.getName());
        bp.setDescription(request.getDescription());
        bp.setPrerequisiteBlueprintId(request.getPrerequisiteId());
        bp.setDurationMinutes(request.getDurationMinutes());
        bp.setSurveyId(request.getSurveyId());
        if (request.getMatchingRule() != null) {
            bp.setMatchingRule(request.getMatchingRule()); // 🔥 Bổ sung dòng này
        }
        bp = sessionBlueprintRepository.save(bp);

        auditlogService.logAction(adminId, "UPDATE", "SessionBlueprint", bp.getId(), oldBp, bp);

        // 🔥 Xử lý Tag: Xóa toàn bộ Tag cũ của Blueprint này, sau đó Insert lại Tag mới
        blueprintMatchingTagRepository.deleteByBlueprintId(id);

        List<String> savedTags = new ArrayList<>();
        if (request.getMatchingTags() != null && !request.getMatchingTags().isEmpty()) {
            List<Tag> foundTags = tagRepository.findByTagKeyIn(request.getMatchingTags());
            List<BlueprintMatchingTag> matchingTagsToSave = new ArrayList<>();

            for (Tag tag : foundTags) {
                BlueprintMatchingTag matchingTag = new BlueprintMatchingTag();
                matchingTag.setBlueprintId(bp.getId());
                matchingTag.setTagId(tag.getId());
                matchingTagsToSave.add(matchingTag);
                savedTags.add(tag.getTagKey());
            }
            blueprintMatchingTagRepository.saveAll(matchingTagsToSave);
        }

        // Trả về DTO (Đã fix thêm description và surveyId)
        return BlueprintResponse.builder()
                .id(bp.getId())
                .name(bp.getName())
                .isActive(bp.getIsActive())
                .description(bp.getDescription()) // 🔥 Thêm dòng này
                .surveyId(bp.getSurveyId())       // 🔥 Thêm dòng này
                .matchingTags(savedTags)
                .matchingRule(bp.getMatchingRule())
                .build();
    }

    @Override
    @Transactional
    public Boolean toggleBlueprintStatus(Long id, Long adminId) {
        SessionBlueprint bp = sessionBlueprintRepository.findById(id).orElseThrow();
        Boolean oldStatus = bp.getIsActive();

        bp.setIsActive(!oldStatus);
        sessionBlueprintRepository.save(bp);

        // 🔥 GHI LOG
        auditlogService.logAction(adminId, "TOGGLE_STATUS", "SessionBlueprint", bp.getId(),
                "Active: " + oldStatus, "Active: " + bp.getIsActive());

        return bp.getIsActive();
    }
}