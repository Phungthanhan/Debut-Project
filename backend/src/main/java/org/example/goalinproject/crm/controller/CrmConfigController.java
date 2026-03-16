package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
<<<<<<< HEAD
import org.example.goalinproject.crm.dto.response.ScoringRuleConfigDto;
=======
import org.example.goalinproject.common.constant.CrmPermissions; // Import hằng số
import org.example.goalinproject.crm.dto.request.ScoringRuleConfigDto;
>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869
import org.example.goalinproject.crm.service.CrmConfigService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm")
@RequiredArgsConstructor
public class CrmConfigController {

    private final CrmConfigService configService;

    @GetMapping("/tags")
    public ApiResponse<?> getTags() {
        return ApiResponse.success(configService.getActiveTags(), "Tags retrieved successfully");
    }

    // ĐỔI PHÂN QUYỀN VIEW Ở ĐÂY
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_CONFIG_VIEW + "')")
    @GetMapping("/configs/scoring-rules")
    public ApiResponse<?> getScoringRules() {
        return ApiResponse.success(configService.getScoringRules(), "Rules retrieved successfully");
    }

    // ĐỔI PHÂN QUYỀN UPDATE Ở ĐÂY
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_CONFIG_UPDATE + "')")
    @PutMapping("/configs/scoring-rules")
    public ApiResponse<?> updateScoringRules(@RequestBody ScoringRuleConfigDto configDto) {
        Long adminId = 1L;
        return ApiResponse.success(configService.updateScoringRules(configDto, adminId), "Scoring rules updated successfully");
    }
}