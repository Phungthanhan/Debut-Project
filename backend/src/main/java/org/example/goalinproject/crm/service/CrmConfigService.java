package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.response.ScoringRuleConfigDto;
import org.example.goalinproject.entity.CrmTag;
import java.util.List;

public interface CrmConfigService {
    List<CrmTag> getActiveTags();
    ScoringRuleConfigDto getScoringRules();
    ScoringRuleConfigDto updateScoringRules(ScoringRuleConfigDto configDto, Long adminId);
    //tui chua sửa lại phần score hay gì cả, tôi mới làm phần khung kanban và giao diện chủ yếu của bên portal,
}