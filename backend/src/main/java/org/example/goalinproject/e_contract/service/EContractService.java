package org.example.goalinproject.e_contract.service;

import org.example.goalinproject.e_contract.dto.request.BulkAssignContractRequest;
import org.example.goalinproject.e_contract.dto.request.SignDocumentRequest;
import org.example.goalinproject.e_contract.dto.response.BulkAssignResponse;
import org.example.goalinproject.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface EContractService {
    // Admin
    List<Map<String, Object>> getAllContracts();
    void createTemplate(User admin, MultipartFile file, String dataJson);
    BulkAssignResponse bulkAssignContracts(BulkAssignContractRequest request, Long adminId);

    // User
    List<Map<String, Object>>  getPendingContracts(Long userId);
    byte[] streamTemplatePdf(String code);
    String signContract(User user, SignDocumentRequest request, String ipAddress, String userAgent);
}