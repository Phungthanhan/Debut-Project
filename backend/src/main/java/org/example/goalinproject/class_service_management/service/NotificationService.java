package org.example.goalinproject.class_service_management.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ClassParticipationRepository participationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    // 🔥 Inject thêm các Repo này để tìm thông tin từ ID
    private final InstructorProfileRepository instructorRepository;
    private final StudentProfileRepository studentRepository;

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    // ==========================================
    // 1. GỬI CẢNH BÁO CHO QUẢN LÝ (Admin + Owner)
    // ==========================================
    @Transactional
    public void notifyAdminPendingClass(ClassEntity clazz) {
        String title = "⚠️ Cảnh báo: Lớp cần duyệt gấp";
        String content = String.format("Lớp '%s' (ID: %d) đã hết hạn đăng ký nhưng thiếu học viên (%d/%d). Vui lòng ra quyết định.",
                clazz.getTitle(), clazz.getId(),
                clazz.getCurrentStudents() != null ? clazz.getCurrentStudents() : 0,
                clazz.getTargetStudentCount());

        Set<String> sentEmails = new HashSet<>();
        String mailReason = String.format("Sĩ số hiện tại: %d/%d (Thiếu học viên)",
                clazz.getCurrentStudents() != null ? clazz.getCurrentStudents() : 0,
                clazz.getTargetStudentCount());

        // 1. Gửi cho Owner (Dùng ID để tìm)
        if (clazz.getOwnerId() != null) {
            userRepository.findById(clazz.getOwnerId()).ifPresent(owner -> {
                saveNotification(owner.getId(), title, content);

                if (!sentEmails.contains(owner.getEmail())) {
                    emailService.sendClassPendingAlert(owner.getEmail(), "Owner " + owner.getFullName(), clazz.getTitle(), mailReason);
                    sentEmails.add(owner.getEmail());
                }
            });
        }

        // 2. Gửi cho Admin (Query theo Role)
        List<User> admins = userRepository.findByRoles_Name("ADMIN");
        for (User admin : admins) {
            if (sentEmails.contains(admin.getEmail())) continue;

            saveNotification(admin.getId(), title, content);
            emailService.sendClassPendingAlert(admin.getEmail(), "Quản trị viên", clazz.getTitle(), mailReason);
            sentEmails.add(admin.getEmail());
        }
    }

    // ==========================================
    // 2. GỬI QUYẾT ĐỊNH (GV + HV)
    // ==========================================
    @Transactional
    public void notifyStudentsClassDecision(ClassEntity clazz, String decisionType, String extraInfo) {
        String classTitle = clazz.getTitle();
        Set<String> sentEmails = new HashSet<>();

        // 1. Tính toán giá trị ngày tháng trước
        String tempDeadline = "";
        if (clazz.getRegistrationDeadline() != null) {
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            tempDeadline = clazz.getRegistrationDeadline().format(formatter);
        }

// 2. Gán vào một biến FINAL để dùng cho Lambda phía dưới
        final String formattedDeadline = tempDeadline;

        // --- A. GỬI CHO GIẢNG VIÊN (Dùng ID) ---
        if (clazz.getInstructorId() != null) {
            instructorRepository.findById(clazz.getInstructorId()).ifPresent(profile -> {
                User instUser = profile.getUser(); // Giả sử Profile vẫn link với User
                if (instUser != null) {
                    String iTitle = "", iMsg = "";
                    switch (decisionType) {
                        case "FORCE_OPEN" -> {
                            iTitle = "✅ Lớp học đã được xác nhận mở";
                            iMsg = "Lớp đã được Admin xác nhận. Thầy/Cô vui lòng chuẩn bị giáo án.";
                        }
                        case "EXTEND" -> {
                            iTitle = "📅 Lớp học gia hạn tuyển sinh";
                            iMsg = "Lớp gia hạn đến " + formattedDeadline + ". Lịch dạy dự kiến sẽ thay đổi.";
                        }
                        case "CANCEL" -> {
                            iTitle = "❌ Lớp học đã bị hủy";
                            iMsg = "Lớp bị hủy do: " + extraInfo + ". Lịch dạy của Thầy/Cô đã được giải phóng.";
                        }
                    }
                    if (!iTitle.isEmpty()) {
                        saveNotification(instUser.getId(), iTitle, iMsg);
                        emailService.sendClassStatusUpdate(instUser.getEmail(), profile.getFullName(), classTitle, decisionType, iMsg);
                        sentEmails.add(instUser.getEmail());
                    }
                }
            });
        }

        // --- B. GỬI CHO HỌC VIÊN (Dùng ID) ---
        // Lưu ý: Repo đã sửa hàm findByClassId
        List<ClassParticipation> participations = participationRepository.findByClassId(clazz.getId());
        if (participations.isEmpty()) return;

        // 1. Tính toán nội dung tin nhắn cho học viên (Khai báo biến tạm trước)
        String tempTitle = "";
        String tempMsg = "";

        switch (decisionType) {
            case "FORCE_OPEN" -> {
                tempTitle = "✅ Lớp học chính thức bắt đầu";
                tempMsg = "Lớp học sẽ bắt đầu đúng kế hoạch. Vui lòng chuẩn bị tham gia.";
            }
            case "EXTEND" -> {
                tempTitle = "📅 Thông báo gia hạn tuyển sinh";
                tempMsg = "Lớp được gia hạn đăng ký đến: " + formattedDeadline + ".";
            }
            case "CANCEL" -> {
                tempTitle = "❌ Thông báo hủy lớp";
                tempMsg = "Lớp bị hủy do: " + extraInfo + ". Bộ phận CSKH sẽ liên hệ hoàn tiền.";
            }
        }

        // 2. 🔥 QUAN TRỌNG: Gán sang biến FINAL để dùng trong Lambda bên dưới
        final String sTitle = tempTitle;
        final String sMsg = tempMsg;

        // Nếu title rỗng (action không hợp lệ) thì bỏ qua
        if (sTitle.isEmpty()) return;

        for (ClassParticipation p : participations) {
            Long studentProfileId = p.getStudentId();
            if (studentProfileId == null) continue;

            studentRepository.findById(studentProfileId).ifPresent(sp -> {
                User student = sp.getUser();
                if (student != null) {
                    // 👇 Lúc này sTitle và sMsg đã là final -> Hết lỗi đỏ
                    saveNotification(student.getId(), sTitle, sMsg);

                    if (!sentEmails.contains(student.getEmail())) {
                        emailService.sendClassStatusUpdate(
                                student.getEmail(),
                                sp.getFullName(),
                                classTitle,
                                decisionType,
                                sMsg
                        );
                        sentEmails.add(student.getEmail());
                    }
                }
            });
        }
    }

    // ==========================================
    // 3. GỬI LỜI MỜI DẠY THAY
    // ==========================================
    @Transactional
    public void sendSubstituteInvitation(User instructorUser, String classTitle, LocalDateTime startTime) {
        String title = "🔥 CƠ HỘI: Lời mời dạy thay lớp " + classTitle;
        String content = String.format("Lớp %s cần người dạy thay vào lúc %s. Bấm để nhận ngay!",
                classTitle, startTime.toString().replace("T", " "));

        saveNotification(instructorUser.getId(), title, content);

        if (instructorUser.getEmail() != null && !instructorUser.getEmail().isEmpty()) {
            emailService.sendSubstituteInvite(
                    instructorUser.getEmail(),
                    instructorUser.getFullName(),   // Tên người nhận
                    classTitle,                     // Tên lớp
                    startTime                       // Thời gian dạy
            );
        }
    }

    public void saveNotification(Long userId, String title, String content) {
        Notification noti = Notification.builder()
                .userId(userId)
                .title(title)
                .content(content)
                .isRead(false)
                .build();
        notificationRepository.save(noti);
    }

    // ==========================================
    // 4. GỬI LỜI MỜI WAITLIST (HỌC VIÊN)
    // ==========================================
    @Transactional
    public void notifyWaitlistInvitation(User studentUser, String studentName, String classTitle, LocalDateTime expireTime, Long classId) {
        String title = "🎉 Lời mời vào lớp: " + classTitle;
        String content = String.format("Lớp %s đã có chỗ trống! Hạn chót thanh toán là %s. Vui lòng thanh toán để giữ chỗ!",
                classTitle, expireTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")));

        // Lưu thông báo quả chuông trên web
        saveNotification(studentUser.getId(), title, content);

        // Bắn email
        if (studentUser.getEmail() != null && !studentUser.getEmail().isEmpty()) {
            emailService.sendWaitlistInvitation(
                    studentUser.getEmail(),
                    studentName,
                    classTitle,
                    expireTime,
                    classId
            );
        }
    }

}