package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.entity.AffiliateCourse;
import org.example.goalinproject.entity.LmsCertificate;
import org.example.goalinproject.lms.dto.response.CertificateVerifyResponse;
import org.example.goalinproject.repository.AffiliateCourseRepository;
import org.example.goalinproject.repository.LmsCertificateRepository;
import org.example.goalinproject.lms.service.CertificatePdfGenerator;
import org.example.goalinproject.lms.service.CertificateService;
import org.example.goalinproject.common.media.service.FileStorageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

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
    private final FileStorageService fileStorageService;

    @org.springframework.context.annotation.Lazy
    @org.springframework.beans.factory.annotation.Autowired
    private CertificateService self;

    // 🌟 1. THAY THẾ EmailService BẰNG NotificationFacadeService
    @Autowired
    private NotificationFacadeService notificationFacadeService;

    @Override
    public LmsCertificate issueCertificate(Long userId, Long courseId) {
        if (certificateRepository.existsByUserIdAndCourseId(userId, courseId)) {
            throw new RuntimeException("Chứng chỉ đã được cấp cho khóa học này!");
        }

        String uniqueCode = "CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LmsCertificate cert = LmsCertificate.builder()
                .userId(userId).courseId(courseId).certificateCode(uniqueCode).build();

        cert = certificateRepository.save(cert);

        // Gọi luồng ngầm đi vẽ PDF
        self.generateAndSavePdfAsync(cert.getId());

        return cert;
    }

    @Override
    public CertificateVerifyResponse verify(String code) {
        log.info("🔍 [DEBUG] Đang kiểm tra chứng chỉ: {}", code);
        Map<String, Object> details = certificateRepository.getCertificateDetailsForVerification(code);

        if (details == null || details.isEmpty()) {
            return CertificateVerifyResponse.builder().isValid(false).build();
        }

        // 🔥 TÌM THẲNG ENTITY BẰNG MÃ CODE (Không phụ thuộc vào user_id nữa)
        String pdfUrl = null;
        LmsCertificate certEntity = null;
        try {
            certEntity = certificateRepository.findByCertificateCode(code);
            if (certEntity != null) {
                pdfUrl = certEntity.getPdfUrl();
            }
        } catch (Exception e) {
            log.warn("💥 [DEBUG] Lỗi khi tìm Entity bằng Code: ", e);
        }

        // 🔥 KÍCH HOẠT AUTO-HEAL: Nếu chưa có PDF thì ép in bù!
        if ((pdfUrl == null || pdfUrl.isEmpty()) && certEntity != null) {
            log.warn("⚠️ [DEBUG] PDF rỗng! Đang ép chạy in bù cho ID: {}", certEntity.getId());
            final Long idToFix = certEntity.getId();
            java.util.concurrent.CompletableFuture.runAsync(() -> {
                this.generateAndSavePdfAsync(idToFix);
            });
        }

        // Lấy ngày tháng và thông tin phụ an toàn
        Object issuedAtObj = details.get("issuedat") != null ? details.get("issuedat") : details.get("ISSUEDAT");
        LocalDateTime issuedAt = LocalDateTime.now();
        if (issuedAtObj instanceof java.sql.Timestamp) {
            issuedAt = ((java.sql.Timestamp) issuedAtObj).toLocalDateTime();
        } else if (issuedAtObj instanceof LocalDateTime) {
            issuedAt = (LocalDateTime) issuedAtObj;
        }

        Long courseId = details.get("course_id") != null ? Long.valueOf(details.get("course_id").toString()) :
                (details.get("courseid") != null ? Long.valueOf(details.get("courseid").toString()) : null);

        String sEmail = details.get("studentemail") != null ? details.get("studentemail").toString() : "";
        String cName = details.get("coursename") != null ? details.get("coursename").toString() : "";

        return CertificateVerifyResponse.builder()
                .isValid(true)
                .certificateCode(code)
                .studentEmail(sEmail)
                .courseName(cName)
                .courseId(courseId)
                .issuedAt(issuedAt)
                .pdfUrl(pdfUrl) // 🔥 Trả link về cho Frontend
                .build();
    }

    @Override
    @Async("certificateTaskExecutor")
    public void generateAndSavePdfAsync(Long certId) {
        log.info("⚙️ [ASYNC] Bắt đầu luồng in PDF cho Cert ID: {} trên Thread: {}", certId, Thread.currentThread().getName());
        try {
            Thread.sleep(2000);
            LmsCertificate cert = certificateRepository.findById(certId).orElse(null);

            if (cert == null) {
                log.error("❌ [ASYNC] Không tìm thấy Cert ID {} trong luồng ngầm!", certId);
                return;
            }

            // 1. TẠO PDF VÀ UPLOAD LÊN CLOUDINARY
            log.info("🎨 [ASYNC] Đang vẽ PDF cho mã: {}", cert.getCertificateCode());
            byte[] pdfBytes = this.downloadPdf(cert.getCertificateCode());

            log.info("☁️ [ASYNC] Đang upload lên Cloudinary (Dung lượng: {} bytes)...", pdfBytes.length);
            String cloudinaryUrl = fileStorageService.uploadFile(pdfBytes, "certificates", "CERT_" + cert.getCertificateCode());

            // 2. LƯU LINK VÀO DATABASE
            cert.setPdfUrl(cloudinaryUrl);
            certificateRepository.save(cert);
            log.info("✅ [ASYNC] HOÀN TẤT VẼ PDF! Link: {}", cloudinaryUrl);

            // 3. ✉️ BẮN EMAIL CHO HỌC VIÊN
            Map<String, Object> details = certificateRepository.getCertificateDetailsForVerification(cert.getCertificateCode());

            if (details != null) {
                String studentEmail = (String) details.get("studentemail");
                String courseName = (String) details.get("coursename");
                String studentName = details.get("studentname") != null ? (String) details.get("studentname") : "Học viên";

                if (studentEmail != null && !studentEmail.isEmpty()) {

                    // 🌟 3. ĐÓNG GÓI DỮ LIỆU BẰNG PAYLOAD CHUẨN (Thay cho Map)
                    NotificationPayloads.CertificatePayload payload = new NotificationPayloads.CertificatePayload(
                            studentName,  // recipientName
                            courseName,   // courseName
                            cloudinaryUrl // actionUrl (Link tải PDF)
                    );

                    // Gọi sang Facade để đưa vào hàng đợi
                    notificationFacadeService.sendCrmEmailToGuest(
                            studentEmail,
                            NotificationType.LMS_CERTIFICATE_ISSUED.getFallbackTemplateId(),
                            payload // 🔥 ĐÃ SỬA: Truyền object payload thay vì params
                    );

                    log.info("📧 [ASYNC] Đã đẩy email chứa chứng chỉ vào Queue cho: {}", studentEmail);
                } else {
                    log.warn("⚠️ [ASYNC] Học viên không có Email, bỏ qua bước gửi mail cho chứng chỉ {}", cert.getCertificateCode());
                }
            } else {
                log.warn("⚠️ [ASYNC] Không truy vấn được details để gửi email cho chứng chỉ {}", cert.getCertificateCode());
            }

        } catch (Exception e) {
            log.error("💀 [ASYNC] THẤT BẠI CHÍ MẠNG LỖI HỆ THỐNG: ", e);
        }
    }

    @Override
    public byte[] downloadPdf(String code) {
        Map<String, Object> details = certificateRepository.getCertificateDetailsForVerification(code);
        if (details == null || details.isEmpty()) {
            throw new RuntimeException("Không tìm thấy chứng chỉ");
        }

        String studentEmail = (String) details.get("studentemail");
        String courseName = (String) details.get("coursename");

        // XỬ LÝ NGÀY THÁNG AN TOÀN
        Object issuedAtObj = details.get("issuedat");
        LocalDateTime issuedAt;

        if (issuedAtObj instanceof java.time.Instant) {
            issuedAt = LocalDateTime.ofInstant((java.time.Instant) issuedAtObj, java.time.ZoneId.systemDefault());
        } else if (issuedAtObj instanceof java.sql.Timestamp) {
            issuedAt = ((java.sql.Timestamp) issuedAtObj).toLocalDateTime();
        } else if (issuedAtObj instanceof java.time.LocalDateTime) {
            issuedAt = (java.time.LocalDateTime) issuedAtObj;
        } else {
            issuedAt = LocalDateTime.now();
        }

        // 🔥 FIX BỆNH 2: Quét an toàn
        Long courseId = null;
        if (details.get("course_id") != null) courseId = Long.valueOf(details.get("course_id").toString());
        else if (details.get("courseid") != null) courseId = Long.valueOf(details.get("courseid").toString());

        Map<String, String> dataMap = new HashMap<>();
        dataMap.put("STUDENT_NAME", studentEmail);
        dataMap.put("COURSE_NAME", courseName);
        dataMap.put("CERT_CODE", code);
        dataMap.put("ISSUED_AT", issuedAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        String templateUrl = null;
        String configJson = null;

        if (courseId != null) {
            AffiliateCourse course = courseRepository.findById(courseId).orElse(null);
            if (course != null) {
                templateUrl = course.getCertificateTemplateUrl();
                configJson = course.getCertificateConfig();
            }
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

    @Override
    @Transactional
    public void saveCertificateConfig(Long courseId, MultipartFile file, String configJson) {
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));

        if (file != null && !file.isEmpty()) {
            try {
                String cloudinaryUrl = fileStorageService.uploadFile(file, "certificates");
                course.setCertificateTemplateUrl(cloudinaryUrl);
                log.info("Đã upload phôi PDF lên Cloudinary: {}", cloudinaryUrl);
            } catch (Exception e) {
                log.error("Lỗi upload file PDF lên Cloudinary: ", e);
                throw new RuntimeException("Không thể tải phôi chứng chỉ lên Cloudinary.");
            }
        }

        course.setCertificateConfig(configJson);
        courseRepository.save(course);
        log.info("Đã lưu cấu hình chứng chỉ cho khóa học {}", courseId);
    }
}