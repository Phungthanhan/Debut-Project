package org.example.goalinproject.crm.controller;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.repository.CrmTemplateRepository;
import org.example.goalinproject.entity.CrmTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/crm/templates")
@RequiredArgsConstructor
public class CrmTemplateController {
    private final CrmTemplateRepository templateRepository;

    @GetMapping
    public ApiResponse<List<CrmTemplate>> getAllTemplates(
            @RequestParam(required = false) String discType) {

        List<CrmTemplate> allTemplates = templateRepository.findAll();

        if (discType != null && !discType.isBlank()) {
            List<CrmTemplate> filteredTemplates = allTemplates.stream()
                    .filter(t -> t.getName().contains("Nhóm " + discType) || t.getName().contains("Chung"))
                    .collect(Collectors.toList());

            return ApiResponse.<List<CrmTemplate>>builder()
                    .code(1000)
                    .result(filteredTemplates)
                    .build();
        }

        // Nếu không truyền, trả về tất cả
        return ApiResponse.<List<CrmTemplate>>builder()
                .code(1000)
                .result(allTemplates)
                .build();
    }
}
