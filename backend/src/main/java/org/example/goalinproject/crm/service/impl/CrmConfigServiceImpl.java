package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.crm.dto.request.ScoringRuleConfigDto;
import org.example.goalinproject.repository.CrmScoringRuleRepository;
import org.example.goalinproject.repository.CrmTagRepository;
import org.example.goalinproject.entity.CrmScoringRule;
import org.example.goalinproject.entity.CrmTag;
import org.example.goalinproject.crm.service.CrmConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmConfigServiceImpl implements CrmConfigService {

    private final CrmTagRepository tagRepository;
    private final CrmScoringRuleRepository ruleRepository;

    @Override
    public List<CrmTag> getActiveTags() {
        return tagRepository.findByIsActiveTrue();
    }

    @Override
    public ScoringRuleConfigDto getScoringRules() {
        CrmScoringRule rule = ruleRepository.findById(1L)
                .orElseGet(this::createDefaultRule);

        return ScoringRuleConfigDto.builder()
                .ratingWeight(rule.getRatingWeights())
                .discWeight(rule.getDiscWeights())
                .attendanceWeight(rule.getAttendanceWeights())
                .threshold(rule.getThresholds())
                .build();
    }

    @Override
    @Transactional
    public ScoringRuleConfigDto updateScoringRules(ScoringRuleConfigDto configDto, Long adminId) {
        CrmScoringRule rule = ruleRepository.findById(1L)
                .orElseGet(this::createDefaultRule);

        // Lưu trực tiếp các Object từ DTO vào Entity
        rule.setRatingWeights(configDto.getRatingWeight());
        rule.setDiscWeights(configDto.getDiscWeight());
        rule.setAttendanceWeights(configDto.getAttendanceWeight());
        rule.setThresholds(configDto.getThreshold());
        rule.setUpdatedBy(adminId);

        ruleRepository.save(rule);
        return configDto;
    }

    private CrmScoringRule createDefaultRule() {
        // ĐÃ FIX: Dùng new Object() thay cho Map.of()
        return CrmScoringRule.builder()
                .id(1L)
                .ratingWeights(new ScoringRuleConfigDto.RatingWeight(50, 30, 10))
                .discWeights(new ScoringRuleConfigDto.DiscWeight(15, 30))
                .attendanceWeights(new ScoringRuleConfigDto.AttendanceWeight(20, 0))
                .thresholds(new ScoringRuleConfigDto.Threshold(80, 50))
                .build();
    }

    // ====================================================================
    // 🌟 QUẢN LÝ TAG (CRUD)
    // ====================================================================
    @Override
    @Transactional
    public CrmTag createTag(org.example.goalinproject.crm.dto.request.CrmTagRequestDto request) {
        // Kiểm tra xem mã Tag đã tồn tại chưa
        if (tagRepository.findByCodeIgnoreCase(request.getCode()).isPresent()) {
            throw new RuntimeException("Mã Tag này đã tồn tại trong hệ thống!");
        }

        CrmTag tag = CrmTag.builder()
                .name(request.getName())
                .code(request.getCode())
                .color(request.getColor() != null ? request.getColor() : "#6366f1") // Màu mặc định
                .isActive(true)
                .build();
        return tagRepository.save(tag);
    }

    @Override
    @Transactional
    public CrmTag updateTag(Long tagId, org.example.goalinproject.crm.dto.request.CrmTagRequestDto request) {
        CrmTag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Nhãn (Tag) này!"));

        // Nếu Admin đổi mã code, phải check xem có bị trùng với code khác không
        if (!tag.getCode().equalsIgnoreCase(request.getCode())) {
            if (tagRepository.findByCodeIgnoreCase(request.getCode()).isPresent()) {
                throw new RuntimeException("Mã Tag này đã tồn tại trong hệ thống!");
            }
        }

        tag.setName(request.getName());
        tag.setCode(request.getCode());
        if (request.getColor() != null) tag.setColor(request.getColor());

        return tagRepository.save(tag);
    }

    @Override
    @Transactional
    public void deleteTag(Long tagId) {
        CrmTag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Nhãn (Tag) này!"));

        // Soft delete: Chỉ ẩn đi để không làm mất dữ liệu báo cáo cũ
        tag.setIsActive(false);
        tagRepository.save(tag);
    }
}