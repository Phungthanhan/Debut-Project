// File: src/main/java/org/example/goalinproject/crm/controller/CrmConfigController.java
package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.response.ScoringRuleConfigDto;
import org.example.goalinproject.crm.service.CrmConfigService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm")
@RequiredArgsConstructor
public class CrmConfigController {

    private final CrmConfigService configService;

    // API-CRM-001: Lấy danh mục Tags (Giảng viên, Sale đều gọi được)
    @GetMapping("/tags")
    public ResponseEntity<?> getTags() {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Tags retrieved successfully")
                .result(configService.getActiveTags())
                .build());
    }

    // Lấy cấu hình hiện tại
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @GetMapping("/configs/scoring-rules")
    public ResponseEntity<?> getScoringRules() {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Rules retrieved successfully")
                .result(configService.getScoringRules())
                .build());
    }

    // API-CRM-002: Cập nhật cấu hình
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @PutMapping("/configs/scoring-rules")
    public ResponseEntity<?> updateScoringRules(@RequestBody ScoringRuleConfigDto configDto) {
        // Todo: Extract Admin ID from SecurityContext. Here we mock as 1L.
        Long adminId = 1L;

        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Scoring rules updated successfully")
                .result(configService.updateScoringRules(configDto, adminId))
                .build());
    }
}