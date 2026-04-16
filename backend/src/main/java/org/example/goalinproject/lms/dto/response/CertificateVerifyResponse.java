package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CertificateVerifyResponse {
    private boolean isValid;
    private String studentEmail;
    private String courseName;
    private Long courseId;
    private LocalDateTime issuedAt;
    private String certificateCode;
    private String message;
    private String pdfUrl; // 🔥 THÊM DÒNG NÀY
}