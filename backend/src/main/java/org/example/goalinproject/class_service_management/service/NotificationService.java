package org.example.goalinproject.class_service_management.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class NotificationService {

    // --- ĐÃ XÓA NotificationRepository và EmailService ---
    // --- ĐÃ THÊM NotificationFacadeService ---
    private final NotificationFacadeService notificationFacadeService;

    private final ClassParticipationRepository participationRepository;
    private final UserRepository userRepository;
    private final InstructorProfileRepository instructorRepository;
    private final StudentProfileRepository studentRepository;

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;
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

        // 🔥 Sẽ đóng vai trò là "statusMessage" trong Payload
        String mailReason = String.format("Sĩ số hiện tại: %d/%d (Thiếu học viên)",
                clazz.getCurrentStudents() != null ? clazz.getCurrentStudents() : 0,
                clazz.getTargetStudentCount());

        String targetUrl = frontendUrl + "/admin/classes";

        // 1. Gửi cho Owner (Dùng ID để tìm)
        if (clazz.getOwnerId() != null) {
            userRepository.findById(clazz.getOwnerId()).ifPresent(owner -> {
                if (!sentEmails.contains(owner.getEmail())) {

                    // 🌟 CHUẨN ENTERPRISE: Thay Map bằng Payload
                    NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                            "Owner " + owner.getFullName(), // recipientName
                            clazz.getTitle(),               // classTitle
                            mailReason,                     // statusMessage (thay cho 'reason' cũ)
                            targetUrl                       // targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            owner.getId(), title, content,
                            targetUrl,
                            NotificationType.CLASS_PENDING_ALERT,
                            NotificationChannel.WEB_AND_EMAIL,
                            payload // 🔥 ĐÃ SỬA: Truyền object vào
                    );
                    sentEmails.add(owner.getEmail());
                }
            });
        }

        // 2. Gửi cho Admin (Query theo Role)
        List<User> admins = userRepository.findByRoles_Name("ADMIN");
        for (User admin : admins) {
            if (sentEmails.contains(admin.getEmail())) continue;

            // 🌟 CHUẨN ENTERPRISE: Thay Map bằng Payload
            NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                    "Quản trị viên",      // recipientName
                    clazz.getTitle(),     // classTitle
                    mailReason,           // statusMessage (thay cho 'reason' cũ)
                    targetUrl             // targetUrl
            );

            notificationFacadeService.sendNotification(
                    admin.getId(), title, content,
                    targetUrl,
                    NotificationType.CLASS_PENDING_ALERT,
                    NotificationChannel.WEB_AND_EMAIL,
                    payload // 🔥 ĐÃ SỬA: Truyền object vào
            );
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

        String tempDeadline = "";
        if (clazz.getRegistrationDeadline() != null) {
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            tempDeadline = clazz.getRegistrationDeadline().format(formatter);
        }
        final String formattedDeadline = tempDeadline;

        // --- A. GỬI CHO GIẢNG VIÊN ---
        if (clazz.getInstructorId() != null) {
            instructorRepository.findById(clazz.getInstructorId()).ifPresent(profile -> {
                User instUser = profile.getUser();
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
                    if (!iTitle.isEmpty() && !sentEmails.contains(instUser.getEmail())) {
                        String targetUrl = frontendUrl + "/instructor/classes";

                        // 🌟 CHUẨN PAYLOAD: Dùng ClassStatusPayload
                        NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                                profile.getFullName(),
                                classTitle,
                                "Trạng thái (" + decisionType + "): " + iMsg,
                                targetUrl
                        );

                        notificationFacadeService.sendNotification(
                                instUser.getId(), iTitle, iMsg, targetUrl,
                                NotificationType.LMS_CLASS_STATUS_UPDATE,
                                NotificationChannel.WEB_AND_EMAIL,
                                payload // 🔥 ĐÃ SỬA
                        );
                        sentEmails.add(instUser.getEmail());
                    }
                }
            });
        }

        // --- B. GỬI CHO HỌC VIÊN ---
        List<ClassParticipation> participations = participationRepository.findByClassId(clazz.getId());
        if (participations.isEmpty()) return;

        String tempTitle = "", tempMsg = "";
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

        final String sTitle = tempTitle;
        final String sMsg = tempMsg;

        if (sTitle.isEmpty()) return;

        for (ClassParticipation p : participations) {
            Long studentProfileId = p.getStudentId();
            if (studentProfileId == null) continue;

            studentRepository.findById(studentProfileId).ifPresent(sp -> {
                User student = sp.getUser();
                if (student != null && !sentEmails.contains(student.getEmail())) {
                    String targetUrl = frontendUrl + "/enrollment/my-learning";

                    // 🌟 CHUẨN PAYLOAD: Dùng ClassStatusPayload
                    NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                            sp.getFullName(),
                            classTitle,
                            sMsg,
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            student.getId(), sTitle, sMsg, targetUrl,
                            NotificationType.LMS_CLASS_STATUS_UPDATE,
                            NotificationChannel.WEB_AND_EMAIL,
                            payload // 🔥 ĐÃ SỬA
                    );
                    sentEmails.add(student.getEmail());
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

        String targetUrl = frontendUrl + "/instructor/classes";

        // 🌟 CHUẨN PAYLOAD: Dùng ClassTimeSensitivePayload
        NotificationPayloads.ClassTimeSensitivePayload payload = new NotificationPayloads.ClassTimeSensitivePayload(
                instructorUser.getFullName(),
                classTitle,
                startTime.toString(),
                targetUrl
        );

        notificationFacadeService.sendNotification(
                instructorUser.getId(), title, content, targetUrl,
                NotificationType.LMS_SUBSTITUTE_INVITE,
                NotificationChannel.WEB_AND_EMAIL,
                payload // 🔥 ĐÃ SỬA
        );
    }

    // ==========================================
// 4. GỬI LỜI MỜI WAITLIST (HỌC VIÊN)
// ==========================================
    @Transactional
    public void notifyWaitlistInvitation(User studentUser, String studentName, String classTitle, LocalDateTime expireTime, Long classId) {
        String title = "🎉 Lời mời vào lớp: " + classTitle;
        String content = String.format("Lớp %s đã có chỗ trống! Hạn chót thanh toán là %s. Vui lòng thanh toán để giữ chỗ!",
                classTitle, expireTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")));

        String targetUrl = frontendUrl + "/classes/" + classId;

        // 🌟 CHUẨN PAYLOAD: Dùng ClassTimeSensitivePayload
        NotificationPayloads.ClassTimeSensitivePayload payload = new NotificationPayloads.ClassTimeSensitivePayload(
                studentName,
                classTitle,
                expireTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")),
                targetUrl
        );

        notificationFacadeService.sendNotification(
                studentUser.getId(), title, content, targetUrl,
                NotificationType.LMS_WAITLIST_INVITATION,
                NotificationChannel.WEB_AND_EMAIL,
                payload // 🔥 ĐÃ SỬA
        );
    }

    // ==========================================
// 5. GỬI THÔNG BÁO CHO GIẢNG VIÊN ĐƯỢC PHÂN CÔNG
// ==========================================
    @Transactional
    public void notifyInstructorAssigned(User instructorUser, ClassEntity clazz) {
        String title = "🎓 Phân công giảng dạy lớp mới: " + clazz.getTitle();
        String content = String.format("Thầy/Cô đã được phân công giảng dạy lớp '%s'. Vui lòng kiểm tra lịch trình.", clazz.getTitle());

        String targetUrl = frontendUrl + "/instructor/classes/" + clazz.getId();

        // 🌟 CHUẨN PAYLOAD: Dùng ClassAssignmentPayload
        NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                instructorUser.getFullName(),
                "Giảng viên",
                clazz.getTitle(),
                "Thầy/Cô đã được phân công giảng dạy lớp",
                targetUrl
        );

        notificationFacadeService.sendNotification(
                instructorUser.getId(), title, content, targetUrl,
                NotificationType.LMS_INSTRUCTOR_ASSIGNED, NotificationChannel.WEB_AND_EMAIL,
                payload // 🔥 ĐÃ SỬA
        );
    }

    // ==========================================
// 6. GỬI LỜI MỜI CHO TRỢ GIẢNG (OPERATOR)
// ==========================================
    @Transactional
    public void notifyOperatorAssigned(User operatorUser, ClassEntity clazz) {
        String title = "🎧 Lời mời Trợ giảng lớp: " + clazz.getTitle();
        String content = String.format("Bạn đã được gán làm nhân viên hỗ trợ (Trợ giảng) cho lớp '%s'. Vui lòng vào hệ thống để XÁC NHẬN NHẬN LỚP.", clazz.getTitle());

        String targetUrl = frontendUrl + "/admin/classes/" + clazz.getId();

        // 🌟 CHUẨN PAYLOAD: Dùng ClassAssignmentPayload
        NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                operatorUser.getFullName(),
                "Trợ giảng",
                clazz.getTitle(),
                "Vui lòng vào hệ thống để XÁC NHẬN NHẬN LỚP",
                targetUrl
        );

        notificationFacadeService.sendNotification(
                operatorUser.getId(), title, content, targetUrl,
                NotificationType.LMS_OPERATOR_ASSIGNED, NotificationChannel.WEB_AND_EMAIL,
                payload // 🔥 ĐÃ SỬA
        );
    }

    // ==========================================
// 7. GỬI THÔNG BÁO CHO TRỢ GIẢNG KHI BỊ GỠ (OPERATOR REMOVED)
// ==========================================
    @Transactional
    public void notifyOperatorRemoved(User operatorUser, ClassEntity clazz) {
        String title = "🚫 Thông báo: Ngừng phụ trách lớp " + clazz.getTitle();
        String content = String.format("Bạn đã được quản trị viên gỡ khỏi vai trò Trợ giảng của lớp '%s'. Bạn sẽ không còn phụ trách lớp học này nữa.", clazz.getTitle());

        String targetUrl = frontendUrl + "/admin/classes";

        // 🌟 CHUẨN PAYLOAD: Dùng ClassStatusPayload
        NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                operatorUser.getFullName(),
                clazz.getTitle(),
                "Gỡ vai trò Trợ giảng",
                targetUrl
        );

        notificationFacadeService.sendNotification(
                operatorUser.getId(), title, content, targetUrl,
                NotificationType.LMS_OPERATOR_REMOVED, NotificationChannel.WEB_AND_EMAIL,
                payload // 🔥 ĐÃ SỬA
        );
    }

    // ==========================================
// 8. GỬI YÊU CẦU CHỌN PHƯƠNG ÁN (HOÀN TIỀN / ĐỔI LỚP)
// ==========================================
    @Transactional
    public void notifyStudentPendingResolution(User studentUser, String studentName, ClassEntity clazz, String reason) {
        String title = "⚠️ Cập nhật quan trọng: Yêu cầu xử lý lớp học " + clazz.getTitle();
        String safeReason = (reason != null && !reason.trim().isEmpty()) ? reason : "Thay đổi kế hoạch giảng dạy từ trung tâm";
        String content = String.format("Rất tiếc, lớp học '%s' đã bị hủy/thay đổi với lý do: %s. " +
                        "Để đảm bảo quyền lợi, vui lòng truy cập hệ thống để lựa chọn phương án: HOÀN TIỀN hoặc ĐỔI SANG LỚP KHÁC.",
                clazz.getTitle(), safeReason);

        String targetUrl = frontendUrl + "/enrollment/my-learning";

        // 🌟 CHUẨN PAYLOAD: Dùng ClassStatusPayload
        NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                studentName,
                clazz.getTitle(),
                "Yêu cầu xử lý: " + safeReason,
                targetUrl
        );

        notificationFacadeService.sendNotification(
                studentUser.getId(), title, content, targetUrl,
                NotificationType.LMS_CLASS_STATUS_UPDATE, NotificationChannel.WEB_AND_EMAIL,
                payload // 🔥 ĐÃ SỬA
        );
    }
    // ==========================================
    // 9. GỬI CẢNH CÁO VÀ PHẠT ĐIỂM GIẢNG VIÊN (SOS FAILED)
    // ==========================================
    @Transactional
    public void notifyInstructorPenalty(User instructorUser, String classTitle, int penaltyPoints) {
        String title = "🚨 CẢNH CÁO VÀ TRỪ ĐIỂM UY TÍN";
        String content = String.format("Bạn đã vắng mặt tại lớp '%s' mà không có người dạy thay. Điểm uy tín của bạn bị TRỪ %d ĐIỂM.",
                classTitle, penaltyPoints);

        String targetUrl = frontendUrl + "/instructor/dashboard";

        // 🔥 CHUẨN PAYLOAD: Dùng ClassStatusPayload thay cho Map
        NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                instructorUser.getFullName(),
                classTitle,
                content, // Truyền trực tiếp nội dung phạt vào đây
                targetUrl
        );

        notificationFacadeService.sendNotification(
                instructorUser.getId(), title, content, targetUrl,
                NotificationType.LMS_CLASS_STATUS_UPDATE, // 🔥 ĐÃ SỬA: Thêm tiền tố LMS_
                NotificationChannel.WEB_AND_EMAIL,
                payload // 🔥 ĐÃ SỬA: Dùng payload thay vì params
        );
    }
}