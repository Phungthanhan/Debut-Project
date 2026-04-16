package org.example.goalinproject.lms.service;

import org.example.goalinproject.entity.LmsCertificate;
import org.example.goalinproject.lms.dto.response.CertificateVerifyResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CertificateService {
    LmsCertificate issueCertificate(Long userId, Long courseId);
    CertificateVerifyResponse verify(String code);
    byte[] downloadPdf(String code);
    List<CertificateVerifyResponse> getMyCertificates(Long userId);
    void saveCertificateConfig(Long courseId, MultipartFile file, String configJson);
    void generateAndSavePdfAsync(Long certId);
}