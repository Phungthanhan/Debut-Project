package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.CreateBlueprintRequest;
import org.example.goalinproject.coaching_group.dto.response.BlueprintResponse;
import org.example.goalinproject.coaching_group.service.BlueprintManagementService;
import org.example.goalinproject.entity.BlueprintRequiredTag;
import org.example.goalinproject.entity.SessionBlueprint;
import org.example.goalinproject.entity.Tag;
import org.example.goalinproject.repository.BlueprintRequiredTagRepository;
import org.example.goalinproject.repository.SessionBlueprintRepository;
import org.example.goalinproject.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlueprintManagementServiceImpl implements BlueprintManagementService {

    private final SessionBlueprintRepository sessionBlueprintRepository;
    private final TagRepository tagRepository;
    private final BlueprintRequiredTagRepository blueprintRequiredTagRepository;

    @Override
    @Transactional
    public BlueprintResponse createBlueprint(CreateBlueprintRequest request) {
        log.info("Admin is creating a new Blueprint: {}", request.getName());

        // 1. Tạo Entity bằng Builder (Không còn defaultPrice nữa)
        SessionBlueprint bp = SessionBlueprint.builder()
                .name(request.getName())
                .description(request.getDescription())
                .prerequisiteBlueprintId(request.getPrerequisiteId())
                .surveyId(request.getSurveyId()) // <== NGÒI NỔ KHẢO SÁT CHÍNH LÀ ĐÂY
                .isActive(true)
                .build();

        bp = sessionBlueprintRepository.save(bp);

        // 2. Map (Gắn) các thẻ điều kiện (Required Tags) vào Mẫu buổi học này
        if (request.getRequiredTags() != null && !request.getRequiredTags().isEmpty()) {

            // TỐI ƯU HÓA: Tìm tất cả các Tags trong 1 câu Query thay vì dùng vòng lặp For chọc DB n lần
            List<Tag> foundTags = tagRepository.findByTagKeyIn(request.getRequiredTags());

            if (foundTags.size() != request.getRequiredTags().size()) {
                throw new RuntimeException("Một hoặc nhiều Thẻ (Tag) yêu cầu không tồn tại trong hệ thống!");
            }

            // TỐI ƯU HÓA: Gom vào 1 list để SaveAll
            List<BlueprintRequiredTag> requiredTagsToSave = new ArrayList<>();
            for (Tag tag : foundTags) {
                BlueprintRequiredTag requiredTag = new BlueprintRequiredTag();
                requiredTag.setBlueprintId(bp.getId());
                requiredTag.setTagId(tag.getId());
                requiredTagsToSave.add(requiredTag);
                log.info("Added required tag {} for blueprint {}", tag.getTagKey(), bp.getId());
            }

            blueprintRequiredTagRepository.saveAll(requiredTagsToSave);
        }

        // 3. Trả về kết quả
        return BlueprintResponse.builder()
                .id(bp.getId())
                .name(bp.getName())
                .build();
    }

    @Override
    public List<BlueprintResponse> getAllBlueprints() {
        log.info("Fetching all session blueprints");
        return sessionBlueprintRepository.findAll().stream().map(bp ->
                BlueprintResponse.builder()
                        .id(bp.getId())
                        .name(bp.getName())
                        // .defaultPrice(bp.getDefaultPrice()) <== Đã xóa
                        .build()
        ).collect(Collectors.toList());
    }
}