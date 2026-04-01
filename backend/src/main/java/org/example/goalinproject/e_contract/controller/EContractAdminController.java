package org.example.goalinproject.e_contract.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.EContractPermission;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.e_contract.dto.request.BulkAssignContractRequest;
import org.example.goalinproject.e_contract.dto.response.BulkAssignResponse;
import org.example.goalinproject.e_contract.service.EContractService;
import org.example.goalinproject.entity.DocumentTemplate;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.DocumentTemplateRepository;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/e-contracts")
@RequiredArgsConstructor
public class EContractAdminController {

    private final EContractService eContractService;
    private final DocumentTemplateRepository documentTemplateRepository;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('" + EContractPermission.E_CONTRACT_MANAGE + "')")
    public ApiResponse<List<Map<String, Object>>> getAllContracts() {
        return ApiResponse.success(eContractService.getAllContracts());
    }

    @PostMapping(value = "/templates", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @PreAuthorize("hasAuthority('" + EContractPermission.E_CONTRACT_MANAGE + "')")
    public ApiResponse<String> createTemplate(
            @CurrentUser User admin,
            @RequestParam("file") MultipartFile file,
            @RequestParam("data") String dataJson) {

        eContractService.createTemplate(admin, file, dataJson);
        return ApiResponse.success("Tạo mẫu Hợp đồng thành công!");
    }

    @PostMapping("/assign/bulk")
    @PreAuthorize("hasAuthority('" + EContractPermission.E_CONTRACT_MANAGE + "')")
    public ApiResponse<BulkAssignResponse> bulkAssignContract(
            @CurrentUser User admin,
            @RequestBody BulkAssignContractRequest request) {

        if (request.getEmails() == null || request.getEmails().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập ít nhất 1 email để gửi!");
        }
        return ApiResponse.success(eContractService.bulkAssignContracts(request, admin.getId()));
    }
    @GetMapping("/more-templates")
    @PreAuthorize("hasAuthority('" + EContractPermission.E_CONTRACT_MANAGE + "')")
    public ApiResponse<List<DocumentTemplate>> getAllTemplates() {
        return ApiResponse.success(documentTemplateRepository.findAll());
    }
}