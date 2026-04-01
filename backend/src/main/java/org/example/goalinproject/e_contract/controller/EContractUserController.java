package org.example.goalinproject.e_contract.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.e_contract.dto.request.SignDocumentRequest;
import org.example.goalinproject.e_contract.service.EContractService;
import org.example.goalinproject.entity.User;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/e-contracts")
@RequiredArgsConstructor
public class EContractUserController {

    private final EContractService eContractService;

    @GetMapping("/pending")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<Map<String, Object>>> getPendingContracts(@CurrentUser User user) {
        return ApiResponse.success(eContractService.getPendingContracts(user.getId()));
    }

    @GetMapping(value = "/templates/{code}/stream", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("isAuthenticated()")
    public byte[] streamTemplatePdf(@PathVariable String code) {
        return eContractService.streamTemplatePdf(code);
    }

    @PostMapping("/sign")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<String> signContract(
            @CurrentUser User user,
            @RequestBody SignDocumentRequest request,
            HttpServletRequest httpRequest) {

        String ipAddress = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");
        String resultUrl = eContractService.signContract(user, request, ipAddress, userAgent);

        return ApiResponse.success(resultUrl);
    }
}