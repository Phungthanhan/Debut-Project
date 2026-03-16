package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
<<<<<<< HEAD
import org.example.goalinproject.crm.dto.response.ScoringRuleConfigDto;
import org.example.goalinproject.entity.CrmScoringRule;
import org.example.goalinproject.entity.CrmTag;
=======
import org.example.goalinproject.crm.dto.request.ScoringRuleConfigDto;
>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869
import org.example.goalinproject.crm.repository.CrmScoringRuleRepository;
import org.example.goalinproject.crm.repository.CrmTagRepository;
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
}