package org.example.goalinproject.lms.dto.request;

import lombok.Data;

@Data
public class CertificateFieldDto {
    private String type;     // STUDENT_NAME, COURSE_NAME, CERT_CODE, ISSUED_AT
    private float x;
    private float y;
    private float fontSize;
    private String fontName;
    // Trong file CertificateFieldDto.java
    private Float width;
}