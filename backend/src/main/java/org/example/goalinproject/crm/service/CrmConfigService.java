package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.request.ScoringRuleConfigDto;
import org.example.goalinproject.entity.CrmTag;
import java.util.List;

public interface CrmConfigService {
    List<CrmTag> getActiveTags();
    ScoringRuleConfigDto getScoringRules();
    ScoringRuleConfigDto updateScoringRules(ScoringRuleConfigDto configDto, Long adminId);
    CrmTag createTag(org.example.goalinproject.crm.dto.request.CrmTagRequestDto request);
    CrmTag updateTag(Long tagId, org.example.goalinproject.crm.dto.request.CrmTagRequestDto request);
    void deleteTag(Long tagId);
}