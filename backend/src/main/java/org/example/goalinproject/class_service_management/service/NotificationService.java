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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationFacadeService notificationFacadeService;
    private final ClassParticipationRepository participationRepository;
    private final UserRepository userRepository;
    private final InstructorProfileRepository instructorRepository;
    private final StudentProfileRepository studentRepository;

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    // ==========================================
    // 🌟 HÀM HELPER: TỰ ĐỘNG DÒ TÌM ĐÚNG ENUM THEO LOẠI LỚP
    // ==========================================
    private NotificationType getEnumForClass(Long classTypeId, String actionCategory) {
        // Mặc định an toàn là Public Class nếu không xác định được
        if (classTypeId == null) return NotificationType.valueOf("PUBLIC_CLASS_" + actionCategory);

        return switch (classTypeId.intValue()) {
            case 1 -> NotificationType.valueOf("COACHING_11_" + actionCategory);
            case 2 -> NotificationType.valueOf("COACHING_GROUP_" + actionCategory);
            case 3 -> NotificationType.valueOf("WORKSHOP_" + actionCategory);
            case 4 -> NotificationType.valueOf("PUBLIC_CLASS_" + actionCategory);
            default -> NotificationType.valueOf("PUBLIC_CLASS_" + actionCategory);
        };
    }

    // 🌟 HÀM HELPER: Thêm Tiền tố vào Tên lớp cho đẹp Email
    private String getFormattedClassTitle(ClassEntity clazz) {
        if (clazz.getClassTypeId() == null) return clazz.getTitle();
        return switch (clazz.getClassTypeId().intValue()) {
            case 1 -> "Coaching 1-1: " + clazz.getTitle();
            case 2 -> "Coaching Group: " + clazz.getTitle();
            case 3 -> "Workshop: " + clazz.getTitle();
            case 4 -> "Lớp Public: " + clazz.getTitle();
            default -> clazz.getTitle();
        };
    }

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

        String targetUrl = frontendUrl + "/admin/classes";

        if (clazz.getOwnerId() != null) {
            userRepository.findById(clazz.getOwnerId()).ifPresent(owner -> {
                if (!sentEmails.contains(owner.getEmail())) {

                    NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                            "Owner " + owner.getFullName(),
                            getFormattedClassTitle(clazz), // 🔥 Dùng tiền tố
                            mailReason,
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            owner.getId(), title, content, targetUrl,
                            getEnumForClass(clazz.getClassTypeId(), "ADMIN_ALERT"), // ✅ Tự động lấy: PUBLIC_CLASS_ADMIN_ALERT / COACHING_...
                            NotificationChannel.WEB_AND_EMAIL,
                            payload
                    );
                    sentEmails.add(owner.getEmail());
                }
            });
        }
    }

    // ==========================================
    // 2. GỬI QUYẾT ĐỊNH (GV + HV)
    // ==========================================
    @Transactional
    public void notifyStudentsClassDecision(ClassEntity clazz, String decisionType, String extraInfo) {
        String classTitleWithPrefix = getFormattedClassTitle(clazz);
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

                        NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                                profile.getFullName(),
                                classTitleWithPrefix, // 🔥 Dùng tiền tố
                                "Trạng thái (" + decisionType + "): " + iMsg,
                                targetUrl
                        );

                        notificationFacadeService.sendNotification(
                                instUser.getId(), iTitle, iMsg, targetUrl,
                                getEnumForClass(clazz.getClassTypeId(), "STATUS_UPDATE"), // ✅ Tự động lấy Enum tương ứng
                                NotificationChannel.WEB_AND_EMAIL,
                                payload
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

                    NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                            sp.getFullName(),
                            classTitleWithPrefix, // 🔥 Dùng tiền tố
                            sMsg,
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            student.getId(), sTitle, sMsg, targetUrl,
                            getEnumForClass(clazz.getClassTypeId(), "STATUS_UPDATE"), // ✅ Tự động lấy
                            NotificationChannel.WEB_AND_EMAIL,
                            payload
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
    public void sendSubstituteInvitation(User instructorUser, String classTitle, LocalDateTime startTime, Long classTypeId) {
        String title = "🔥 CƠ HỘI: Lời mời dạy thay lớp " + classTitle;
        String content = String.format("Lớp %s cần người dạy thay vào lúc %s. Bấm để nhận ngay!",
                classTitle, startTime.toString().replace("T", " "));

        String targetUrl = frontendUrl + "/instructor/classes";

        NotificationPayloads.ClassTimeSensitivePayload payload = new NotificationPayloads.ClassTimeSensitivePayload(
                instructorUser.getFullName(),
                classTitle,
                startTime.toString(),
                targetUrl
        );

        notificationFacadeService.sendNotification(
                instructorUser.getId(), title, content, targetUrl,
                getEnumForClass(classTypeId, "SUBSTITUTE_INVITE"), // ✅ Tự động lấy
                NotificationChannel.WEB_AND_EMAIL,
                payload
        );
    }

    // ==========================================
    // 4. GỬI LỜI MỜI WAITLIST (HỌC VIÊN)
    // ==========================================
    @Transactional
    public void notifyWaitlistInvitation(User studentUser, String studentName, String classTitle, LocalDateTime expireTime, Long classId, Long classTypeId) {
        String title = "🎉 Lời mời vào lớp: " + classTitle;
        String content = String.format("Lớp %s đã có chỗ trống! Hạn chót thanh toán là %s. Vui lòng thanh toán để giữ chỗ!",
                classTitle, expireTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")));

        String targetUrl = frontendUrl + "/classes/" + classId;

        NotificationPayloads.ClassTimeSensitivePayload payload = new NotificationPayloads.ClassTimeSensitivePayload(
                studentName,
                classTitle,
                expireTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")),
                targetUrl
        );

        notificationFacadeService.sendNotification(
                studentUser.getId(), title, content, targetUrl,
                getEnumForClass(classTypeId, "WAITLIST_INVITATION"), // ✅ Tự động lấy
                NotificationChannel.WEB_AND_EMAIL,
                payload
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

        NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                instructorUser.getFullName(),
                "Giảng viên",
                getFormattedClassTitle(clazz), // 🔥 Tiền tố
                "Thầy/Cô đã được phân công giảng dạy lớp",
                targetUrl
        );

        notificationFacadeService.sendNotification(
                instructorUser.getId(), title, content, targetUrl,
                getEnumForClass(clazz.getClassTypeId(), "INSTRUCTOR_ASSIGNED"), // ✅ Tự động lấy
                NotificationChannel.WEB_AND_EMAIL,
                payload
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

        NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                operatorUser.getFullName(),
                "Trợ giảng",
                getFormattedClassTitle(clazz), // 🔥 Tiền tố
                "Vui lòng vào hệ thống để XÁC NHẬN NHẬN LỚP",
                targetUrl
        );

        notificationFacadeService.sendNotification(
                operatorUser.getId(), title, content, targetUrl,
                getEnumForClass(clazz.getClassTypeId(), "OPERATOR_INVITE"), // ✅ Tự động lấy
                NotificationChannel.WEB_AND_EMAIL,
                payload
        );
    }

    // ==========================================
    // 7. GỬI THÔNG BÁO CHO TRỢ GIẢNG KHI BỊ GỠ
    // ==========================================
    @Transactional
    public void notifyOperatorRemoved(User operatorUser, ClassEntity clazz) {
        String title = "🚫 Thông báo: Ngừng phụ trách lớp " + clazz.getTitle();
        String content = String.format("Bạn đã được quản trị viên gỡ khỏi vai trò Trợ giảng của lớp '%s'. Bạn sẽ không còn phụ trách lớp học này nữa.", clazz.getTitle());

        String targetUrl = frontendUrl + "/admin/classes";

        NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                operatorUser.getFullName(),
                getFormattedClassTitle(clazz), // 🔥 Tiền tố
                "Gỡ vai trò Trợ giảng",
                targetUrl
        );

        notificationFacadeService.sendNotification(
                operatorUser.getId(), title, content, targetUrl,
                getEnumForClass(clazz.getClassTypeId(), "OPERATOR_REMOVED"), // ✅ Tự động lấy
                NotificationChannel.WEB_AND_EMAIL,
                payload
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

        NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                studentName,
                getFormattedClassTitle(clazz), // 🔥 Tiền tố
                "Yêu cầu xử lý: " + safeReason,
                targetUrl
        );

        notificationFacadeService.sendNotification(
                studentUser.getId(), title, content, targetUrl,
                getEnumForClass(clazz.getClassTypeId(), "STATUS_UPDATE"), // ✅ Tự động lấy
                NotificationChannel.WEB_AND_EMAIL,
                payload
        );
    }

    // ==========================================
    // 9. GỬI CẢNH CÁO VÀ PHẠT ĐIỂM GIẢNG VIÊN
    // ==========================================
    @Transactional
    public void notifyInstructorPenalty(User instructorUser, String classTitle, int penaltyPoints, Long classTypeId) {
        String title = "🚨 CẢNH CÁO VÀ TRỪ ĐIỂM UY TÍN";
        String content = String.format("Bạn đã vắng mặt tại lớp '%s' mà không có người dạy thay. Điểm uy tín của bạn bị TRỪ %d ĐIỂM.",
                classTitle, penaltyPoints);

        String targetUrl = frontendUrl + "/instructor/dashboard";

        NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                instructorUser.getFullName(),
                classTitle,
                content,
                targetUrl
        );

        notificationFacadeService.sendNotification(
                instructorUser.getId(), title, content, targetUrl,
                getEnumForClass(classTypeId, "STATUS_UPDATE"), // ✅ Tự động lấy
                NotificationChannel.WEB_AND_EMAIL,
                payload
        );
    }
}