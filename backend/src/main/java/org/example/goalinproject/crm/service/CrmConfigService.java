package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.request.ScoringRuleConfigDto;
import org.example.goalinproject.entity.CrmTag;
import java.util.List;

public interface CrmConfigService {
    List<CrmTag> getActiveTags();
    ScoringRuleConfigDto getScoringRules();
    ScoringRuleConfigDto updateScoringRules(ScoringRuleConfigDto configDto, Long adminId);

}