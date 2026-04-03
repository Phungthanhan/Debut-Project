package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.entity.AffiliateCourse;
import org.example.goalinproject.entity.LmsCertificate;
import org.example.goalinproject.lms.dto.response.CertificateVerifyResponse;
import org.example.goalinproject.repository.AffiliateCourseRepository;
import org.example.goalinproject.repository.LmsCertificateRepository;
import org.example.goalinproject.lms.service.CertificatePdfGenerator;
import org.example.goalinproject.lms.service.CertificateService;
import org.example.goalinproject.common.media.service.FileStorageService; // Nhúng Service upload của bạn

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final LmsCertificateRepository certificateRepository;
    private final CertificatePdfGenerator pdfGenerator;
    private final AffiliateCourseRepository courseRepository;
    private final FileStorageService fileStorageService; // Dùng Interface theo chuẩn SOLID

    @Override
    public LmsCertificate issueCertificate(Long userId, Long courseId) {
        if (certificateRepository.existsByUserIdAndCourseId(userId, courseId)) {
            throw new RuntimeException("Chứng chỉ đã được cấp cho khóa học này!");
        }

        String uniqueCode = "CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        LmsCertificate cert = LmsCertificate.builder()
                .userId(userId)
                .courseId(courseId)
                .certificateCode(uniqueCode)
                .build();

        return certificateRepository.save(cert);
    }

    @Override
    public CertificateVerifyResponse verify(String code) {
        Map<String, Object> details = certificateRepository.getCertificateDetailsForVerification(code);

        if (details == null || details.isEmpty()) {
            return CertificateVerifyResponse.builder().isValid(false).build();
        }

        // Cách lấy ngày an toàn nhất cho mọi Driver:
        Object issuedAtObj = details.get("issuedat");
        LocalDateTime issuedAt = null;

        if (issuedAtObj instanceof java.sql.Timestamp) {
            issuedAt = ((java.sql.Timestamp) issuedAtObj).toLocalDateTime();
        } else if (issuedAtObj instanceof LocalDateTime) {
            issuedAt = (LocalDateTime) issuedAtObj;
        } else if (issuedAtObj instanceof java.time.OffsetDateTime) {
            issuedAt = ((java.time.OffsetDateTime) issuedAtObj).toLocalDateTime();
        }

        return CertificateVerifyResponse.builder()
                .isValid(true)
                .certificateCode(code)
                .studentEmail((String) details.get("studentemail"))
                .courseName((String) details.get("coursename"))
                .issuedAt(issuedAt) // Trả về LocalDateTime
                .build();
    }

    @Override
    public byte[] downloadPdf(String code) {
        Map<String, Object> details = certificateRepository.getCertificateDetailsForVerification(code);
        if (details == null || details.isEmpty()) {
            throw new RuntimeException("Không tìm thấy chứng chỉ");
        }

        String studentEmail = (String) details.get("studentemail");
        String courseName = (String) details.get("coursename");

        // --- XỬ LÝ NGÀY THÁNG AN TOÀN ---
        Object issuedAtObj = details.get("issuedat");
        LocalDateTime issuedAt;

        if (issuedAtObj instanceof java.time.Instant) {
            issuedAt = LocalDateTime.ofInstant((java.time.Instant) issuedAtObj, java.time.ZoneId.systemDefault());
        } else if (issuedAtObj instanceof java.sql.Timestamp) {
            issuedAt = ((java.sql.Timestamp) issuedAtObj).toLocalDateTime();
        } else if (issuedAtObj instanceof java.time.LocalDateTime) {
            issuedAt = (java.time.LocalDateTime) issuedAtObj;
        } else {
            issuedAt = LocalDateTime.now(); // Fallback
        }
        // -------------------------------

        // Lấy courseId an toàn từ Map
        Long courseId = Long.valueOf(details.get("course_id").toString());

        Map<String, String> dataMap = new HashMap<>();
        dataMap.put("STUDENT_NAME", studentEmail);
        dataMap.put("COURSE_NAME", courseName);
        dataMap.put("CERT_CODE",code);
        dataMap.put("ISSUED_AT",issuedAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        // Lấy cấu hình thực tế từ DB
        String templateUrl = null;
        String configJson = null;

        AffiliateCourse course = courseRepository.findById(courseId).orElse(null);
        if (course != null) {
            templateUrl = course.getCertificateTemplateUrl();
            configJson = course.getCertificateConfig();
        }

        return pdfGenerator.generateDynamicPdf(templateUrl, configJson, dataMap);
    }

    @Override
    public List<CertificateVerifyResponse> getMyCertificates(Long userId) {
        List<LmsCertificate> certs = certificateRepository.findByUserIdOrderByIssuedAtDesc(userId);

        return certs.stream().map(cert -> {
            return this.verify(cert.getCertificateCode());
        }).collect(Collectors.toList());
    }

    // ==========================================
    // LƯU CẤU HÌNH & UPLOAD CLOUDINARY
    // ==========================================
    @Override
    @Transactional
    public void saveCertificateConfig(Long courseId, MultipartFile file, String configJson) {
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));

        // Nếu Admin có upload phôi mới thì up lên Cloudinary
        if (file != null && !file.isEmpty()) {
            try {
                // Sử dụng hàm uploadFile của bạn, truyền folderName là "certificates"
                String cloudinaryUrl = fileStorageService.uploadFile(file, "certificates");
                course.setCertificateTemplateUrl(cloudinaryUrl);
                log.info("Đã upload phôi PDF lên Cloudinary: {}", cloudinaryUrl);
            } catch (Exception e) {
                log.error("Lỗi upload file PDF lên Cloudinary: ", e);
                throw new RuntimeException("Không thể tải phôi chứng chỉ lên Cloudinary.");
            }
        }

        // Lưu JSON config tọa độ
        course.setCertificateConfig(configJson);
        courseRepository.save(course);

        log.info("Đã lưu cấu hình chứng chỉ cho khóa học {}", courseId);
    }
}