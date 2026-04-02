package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.lms.dto.response.CertificateVerifyResponse;
import org.example.goalinproject.lms.service.CertificateService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/certificates") // Root path chung cho toàn bộ module
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    // 1. API Xác thực (Public)
    @GetMapping("/public/verify/{code}")
    public ApiResponse<CertificateVerifyResponse> verifyCertificate(@PathVariable String code) {
        CertificateVerifyResponse result = certificateService.verify(code);
        if (!result.isValid()) {
            return ApiResponse.success(result, "Xác thực thất bại");
        }
        return ApiResponse.success(result, "Xác thực thành công");
    }

    // 2. API Tải file PDF
    @GetMapping("/download/{code}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable String code) {
        byte[] pdfBytes = certificateService.downloadPdf(code);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"CERTIFICATE_" + code + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    // 3. API Lấy chứng chỉ của tôi (Student)
    @GetMapping("/my-certificates")
    public ApiResponse<List<CertificateVerifyResponse>> getMyCertificates(@RequestParam Long userId) {
        // Thực tế: Lấy ID từ token bảo mật
        return ApiResponse.success(certificateService.getMyCertificates(userId));
    }

    // 4. API Cấp nhanh chứng chỉ (Test)
    @PostMapping("/issue")
    public ApiResponse<String> testIssueCertificate(@RequestParam Long userId, @RequestParam Long courseId) {
        var cert = certificateService.issueCertificate(userId, courseId);
        return ApiResponse.created("Đã tạo chứng chỉ: " + cert.getCertificateCode());
    }

    // =======================================================
    // 5. API Lưu cấu hình phôi Chứng Chỉ (Dành cho Admin)
    // =======================================================
    @PostMapping("/config/{courseId}")
    public ApiResponse<String> saveConfig(
            @PathVariable Long courseId,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam("configJson") String configJson) {

        certificateService.saveCertificateConfig(courseId, file, configJson);
        return ApiResponse.success("Lưu cấu hình phôi chứng chỉ thành công!");
    }
    @GetMapping("/fonts")
    public ApiResponse<List<String>> getAvailableFonts() {
        try {
            org.springframework.core.io.Resource resource = new org.springframework.core.io.ClassPathResource("fonts");
            java.io.File folder = resource.getFile();
            String[] files = folder.list((dir, name) -> name.toLowerCase().endsWith(".ttf"));
            return ApiResponse.success(files != null ? List.of(files) : List.of());
        } catch (java.io.IOException e) {
            return ApiResponse.success(List.of("arial.ttf"));
        }
    }
}