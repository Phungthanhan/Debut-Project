package org.example.goalinproject.class_service_management.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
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
        String mailReason = String.format("Sĩ số hiện tại: %d/%d (Thiếu học viên)",
                clazz.getCurrentStudents() != null ? clazz.getCurrentStudents() : 0,
                clazz.getTargetStudentCount());

        // 1. Gửi cho Owner (Dùng ID để tìm)
        if (clazz.getOwnerId() != null) {
            userRepository.findById(clazz.getOwnerId()).ifPresent(owner -> {
                if (!sentEmails.contains(owner.getEmail())) {
                    Map<String, Object> params = new HashMap<>();
                    params.put("operatorName", "Owner " + owner.getFullName());
                    params.put("classTitle", clazz.getTitle());
                    params.put("reason", mailReason);
                    String targetUrl = frontendUrl + "/admin/classes";
                    notificationFacadeService.sendNotification(
                            owner.getId(), title, content,
                            targetUrl,
                            NotificationType.CLASS_PENDING_ALERT, NotificationChannel.WEB_AND_EMAIL, params
                    );
                    sentEmails.add(owner.getEmail());
                }
            });
        }

        // 2. Gửi cho Admin (Query theo Role)
        List<User> admins = userRepository.findByRoles_Name("ADMIN");
        for (User admin : admins) {
            if (sentEmails.contains(admin.getEmail())) continue;

            Map<String, Object> params = new HashMap<>();
            params.put("operatorName", "Quản trị viên");
            params.put("classTitle", clazz.getTitle());
            params.put("reason", mailReason);
            String targetUrl = frontendUrl + "/admin/classes";
            notificationFacadeService.sendNotification(
                    admin.getId(), title, content,
                    targetUrl,
                    NotificationType.CLASS_PENDING_ALERT, NotificationChannel.WEB_AND_EMAIL, params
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
                        Map<String, Object> params = new HashMap<>();
                        params.put("recipientName", profile.getFullName());
                        params.put("classTitle", classTitle);
                        params.put("status", decisionType);
                        params.put("message", iMsg);
                        String targetUrl = frontendUrl + "/instructor/classes";
                        notificationFacadeService.sendNotification(
                                instUser.getId(), iTitle, iMsg, targetUrl,
                                NotificationType.CLASS_STATUS_UPDATE, NotificationChannel.WEB_AND_EMAIL, params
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
                    Map<String, Object> params = new HashMap<>();
                    params.put("recipientName", sp.getFullName());
                    params.put("classTitle", classTitle);
                    params.put("status", decisionType);
                    params.put("message", sMsg);
                    String targetUrl = frontendUrl + "/enrollment/my-learning";
                    notificationFacadeService.sendNotification(
                            student.getId(), sTitle, sMsg, targetUrl,
                            NotificationType.CLASS_STATUS_UPDATE, NotificationChannel.WEB_AND_EMAIL, params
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

        Map<String, Object> params = new HashMap<>();
        params.put("instructorName", instructorUser.getFullName());
        params.put("classTitle", classTitle);
        params.put("startTime", startTime.toString()); // Ép sang chuỗi ISO để Router parse lại
        String targetUrl = frontendUrl + "/instructor/classes";
        notificationFacadeService.sendNotification(
                instructorUser.getId(), title, content, targetUrl,
                NotificationType.SUBSTITUTE_INVITE, NotificationChannel.WEB_AND_EMAIL, params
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

        Map<String, Object> params = new HashMap<>();
        params.put("studentName", studentName);
        params.put("classTitle", classTitle);
        params.put("expireTime", expireTime.toString()); // Ép sang chuỗi ISO
        params.put("classId", classId);
        String targetUrl = frontendUrl + "/classes/" + classId;
        notificationFacadeService.sendNotification(
                studentUser.getId(), title, content, targetUrl,
                NotificationType.WAITLIST_INVITE, NotificationChannel.WEB_AND_EMAIL, params
        );
    }
    // ==========================================
    // 5. GỬI THÔNG BÁO CHO GIẢNG VIÊN ĐƯỢC PHÂN CÔNG
    // ==========================================
    @Transactional
    public void notifyInstructorAssigned(User instructorUser, ClassEntity clazz) {
        String title = "🎓 Phân công giảng dạy lớp mới: " + clazz.getTitle();
        String content = String.format("Thầy/Cô đã được phân công giảng dạy lớp '%s'. Vui lòng kiểm tra lịch trình.", clazz.getTitle());

        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", instructorUser.getFullName());
        params.put("classTitle", clazz.getTitle());
        params.put("classId", clazz.getId());
        String targetUrl = frontendUrl + "/instructor/classes/" + clazz.getId();
        // Thay NotificationType.CLASS_STATUS_UPDATE bằng Enum phù hợp của bạn nếu có (VD: CLASS_ASSIGNMENT)
        notificationFacadeService.sendNotification(
                instructorUser.getId(), title, content, targetUrl,
                NotificationType.CLASS_STATUS_UPDATE, NotificationChannel.WEB_AND_EMAIL, params
        );
    }

    // ==========================================
    // 6. GỬI LỜI MỜI CHO TRỢ GIẢNG (OPERATOR)
    // ==========================================
    @Transactional
    public void notifyOperatorAssigned(User operatorUser, ClassEntity clazz) {
        String title = "🎧 Lời mời Trợ giảng lớp: " + clazz.getTitle();
        String content = String.format("Bạn đã được gán làm nhân viên hỗ trợ (Trợ giảng) cho lớp '%s'. Vui lòng vào hệ thống để XÁC NHẬN NHẬN LỚP.", clazz.getTitle());

        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", operatorUser.getFullName());
        params.put("classTitle", clazz.getTitle());
        params.put("classId", clazz.getId());
        String targetUrl = frontendUrl + "/admin/classes/" + clazz.getId();
        notificationFacadeService.sendNotification(
                operatorUser.getId(), title, content, targetUrl,
                NotificationType.CLASS_STATUS_UPDATE, NotificationChannel.WEB_AND_EMAIL, params
        );
    }
    // ==========================================
    // 7. GỬI THÔNG BÁO CHO TRỢ GIẢNG KHI BỊ GỠ (OPERATOR REMOVED)
    // ==========================================
    @Transactional
    public void notifyOperatorRemoved(User operatorUser, ClassEntity clazz) {
        String title = "🚫 Thông báo: Ngừng phụ trách lớp " + clazz.getTitle();
        String content = String.format("Bạn đã được quản trị viên gỡ khỏi vai trò Trợ giảng của lớp '%s'. Bạn sẽ không còn phụ trách lớp học này nữa.", clazz.getTitle());

        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", operatorUser.getFullName());
        params.put("classTitle", clazz.getTitle());
        params.put("classId", clazz.getId());
        String targetUrl = frontendUrl + "/admin/classes"; // Đẩy về trang danh sách lớp chung

        notificationFacadeService.sendNotification(
                operatorUser.getId(), title, content, targetUrl,
                NotificationType.CLASS_STATUS_UPDATE, NotificationChannel.WEB_AND_EMAIL, params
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

        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", studentName);
        params.put("classTitle", clazz.getTitle());
        params.put("reason", safeReason);
        params.put("actionRequired", "Vui lòng đăng nhập và chọn phương án xử lý.");

        // Đưa học viên về thẳng Không gian học tập, nơi sẽ hiển thị Banner màu cam bắt họ chọn
        String targetUrl = frontendUrl + "/enrollment/my-learning";

        // Tái sử dụng NotificationType.CLASS_STATUS_UPDATE hoặc tạo type mới tùy hệ thống của bạn
        notificationFacadeService.sendNotification(
                studentUser.getId(), title, content, targetUrl,
                NotificationType.CLASS_STATUS_UPDATE, NotificationChannel.WEB_AND_EMAIL, params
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

        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", instructorUser.getFullName());
        params.put("classTitle", classTitle);
        params.put("status", "CANCEL");
        params.put("message", content);

        String targetUrl = frontendUrl + "/instructor/dashboard";

        notificationFacadeService.sendNotification(
                instructorUser.getId(), title, content, targetUrl,
                NotificationType.CLASS_STATUS_UPDATE, NotificationChannel.WEB_AND_EMAIL, params
        );
    }
}