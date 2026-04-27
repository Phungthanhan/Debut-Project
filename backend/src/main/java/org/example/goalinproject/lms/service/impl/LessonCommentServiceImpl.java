package org.example.goalinproject.lms.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.lms.dto.request.CommentRequest;
import org.example.goalinproject.lms.dto.response.AdminCommentResponse;
import org.example.goalinproject.lms.dto.response.AdminCourseQAResponse;
import org.example.goalinproject.lms.dto.response.CommentResponse;
import org.example.goalinproject.lms.service.LessonCommentService;
import org.example.goalinproject.repository.AffiliateCourseRepository;
import org.example.goalinproject.repository.AffiliateLessonRepository;
import org.example.goalinproject.repository.LessonCommentRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonCommentServiceImpl implements LessonCommentService {

    private final LessonCommentRepository commentRepository;
    private final UserRepository userRepository;
    private final AffiliateLessonRepository lessonRepository;
    private final AffiliateCourseRepository courseRepository;

    // 🔥 INJECT SERVICE THÔNG BÁO VÀO ĐÂY
    private final NotificationFacadeService notificationService;

    @Override
    public CommentResponse addComment(Long userId, CommentRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // Lấy thông tin Bài giảng và Khóa học để làm link thông báo
        AffiliateLesson lesson = lessonRepository.findById(request.getLessonId()).orElse(null);
        Long courseId = (lesson != null) ? lesson.getCourseId() : null;
        String lessonTitle = (lesson != null) ? lesson.getTitle() : "một bài giảng";

        // =========================================================
        // KỊCH BẢN 1: ADMIN TRẢ LỜI CÂU HỎI (Có parentId)
        // =========================================================
        if (request.getParentId() != null) {
            LessonComment parent = commentRepository.findById(request.getParentId()).orElse(null);
            if (parent != null) {
                parent.setIsPublic(true); // Auto-Public
                // 🔥 AUTO UNLOCK: Trả lời xong thì nhả khóa ra cho nhẹ DB
                parent.setLockedByUserId(null);
                parent.setLockedAt(null);
                commentRepository.save(parent);

                // 🔥 BẮN THÔNG BÁO CHO HỌC VIÊN
                // Link trỏ về trang học tập của khóa học đó
                String targetUrl = "/portal/affiliate/courses/" + courseId;
                String title = "Giảng viên đã giải đáp thắc mắc 💡";
                String content = "Câu hỏi của bạn trong '" + lessonTitle + "' đã được giảng viên trả lời. Nhấn để xem ngay!";

                notificationService.sendNotification(
                        parent.getUser().getId(),
                        title,
                        content,
                        targetUrl,
                        NotificationType.SYSTEM, // Dùng SYSTEM hoặc Enum tương ứng của bạn
                        NotificationChannel.WEB_ONLY // Chỉ báo chuông trên Web
                );
            }
        }

        // =========================================================
        // KỊCH BẢN 2: HỌC VIÊN ĐẶT CÂU HỎI MỚI (Không có parentId)
        // =========================================================
        else {
            // 🔥 BẮN THÔNG BÁO CHO ADMIN
            String targetUrl = "/admin/lms-qa"; // Link màn hình quản lý Q&A của Admin
            String title = "Có câu hỏi mới từ " + user.getFullName() + " 🙋‍♂️";
            String content = "Khóa học ID #" + courseId + " vừa nhận được 1 câu hỏi mới cần giải đáp.";

            // Lấy danh sách các Admin và gửi thông báo cho từng người
            List<User> admins = userRepository.findAdminsToNotify();
            for (User admin : admins) {
                notificationService.sendNotification(
                        admin.getId(),
                        title,
                        content,
                        targetUrl,
                        NotificationType.SYSTEM,
                        NotificationChannel.WEB_ONLY
                );
            }
        }

        // Lõi logic phân loại:
        // Nếu là Câu trả lời (Admin đang trả lời, parentId != null) -> Public luôn
        // Nếu là Câu hỏi mới (Học viên hỏi, parentId == null) -> Private (false), chờ Admin duyệt
        boolean isPublicComment = (request.getParentId() != null);

        // Lưu câu hỏi/câu trả lời vào Database
        LessonComment comment = LessonComment.builder()
                .lessonId(request.getLessonId())
                .user(user)
                .content(request.getContent())
                .parentId(request.getParentId())
                .isPublic(isPublicComment) // 🔥 Đã khôi phục logic tiền kiểm duyệt
                .build();

        LessonComment savedComment = commentRepository.save(comment);
        return mapToResponse(savedComment);
    }



    @Override
    public List<CommentResponse> getCommentsByLesson(Long lessonId, Long userId) {
        // 🌟 ĐÃ SỬA: Chỉ lấy Public HOẶC của chính mình
        List<LessonComment> allComments = commentRepository.findVisibleCommentsByLesson(lessonId, userId);

        List<CommentResponse> allResponses = allComments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        Map<Long, List<CommentResponse>> repliesMap = allResponses.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(CommentResponse::getParentId));

        List<CommentResponse> rootComments = new ArrayList<>();
        for (CommentResponse response : allResponses) {
            if (response.getParentId() == null) {
                response.setReplies(repliesMap.getOrDefault(response.getId(), new ArrayList<>()));
                rootComments.add(response);
            }
        }
        return rootComments;
    }

    @Override
    public List<AdminCourseQAResponse> getCourseQASummary() {
        List<LessonComment> rootComments = commentRepository.findByParentIdIsNullOrderByCreatedAtAsc();
        if (rootComments.isEmpty()) return new ArrayList<>();

        // Fetch Lessons & Courses
        Set<Long> lessonIds = rootComments.stream().map(LessonComment::getLessonId).collect(Collectors.toSet());
        List<AffiliateLesson> lessons = lessonRepository.findAllById(lessonIds);

        Set<Long> courseIds = lessons.stream().map(AffiliateLesson::getCourseId).collect(Collectors.toSet());
        List<AffiliateCourse> courses = courseRepository.findAllById(courseIds);
        Map<Long, AffiliateCourse> courseMap = courses.stream().collect(Collectors.toMap(AffiliateCourse::getId, c -> c));

        // Gom nhóm đếm số lượng theo khóa học
        Map<Long, AdminCourseQAResponse.AdminCourseQAResponseBuilder> builders = new HashMap<>();

        for (LessonComment comment : rootComments) {
            AffiliateLesson lesson = lessons.stream().filter(l -> l.getId().equals(comment.getLessonId())).findFirst().orElse(null);
            if (lesson == null) continue;

            AffiliateCourse course = courseMap.get(lesson.getCourseId());
            if (course == null) continue;

            boolean isAnswered = commentRepository.countByParentId(comment.getId()) > 0;

            builders.putIfAbsent(course.getId(), AdminCourseQAResponse.builder()
                    .courseId(course.getId())
                    .courseTitle(course.getTitle())
                    .totalQuestions(0)
                    .pendingQuestions(0));

            AdminCourseQAResponse.AdminCourseQAResponseBuilder builder = builders.get(course.getId());
            builder.totalQuestions(builder.build().getTotalQuestions() + 1);
            if (!isAnswered) {
                builder.pendingQuestions(builder.build().getPendingQuestions() + 1);
            }
        }

        return builders.values().stream().map(AdminCourseQAResponse.AdminCourseQAResponseBuilder::build).collect(Collectors.toList());
    }

    @Override
    public List<AdminCommentResponse> getQuestionsByCourseForAdmin(Long courseId) {
        List<LessonComment> rootComments = commentRepository.findByParentIdIsNullOrderByCreatedAtAsc();

        // Fetch Lessons cho course này
        List<AffiliateLesson> courseLessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId); // Hãy chắc chắn Repo bạn có hàm này, nếu không hãy dùng findAll rồi filter
        Set<Long> validLessonIds = courseLessons.stream().map(AffiliateLesson::getId).collect(Collectors.toSet());

        AffiliateCourse course = courseRepository.findById(courseId).orElse(null);
        String courseTitle = course != null ? course.getTitle() : "Không xác định";

        return rootComments.stream()
                .filter(c -> validLessonIds.contains(c.getLessonId()))
                .map(comment -> {
                    AffiliateLesson lesson = courseLessons.stream().filter(l -> l.getId().equals(comment.getLessonId())).findFirst().orElse(null);
                    boolean isAnswered = commentRepository.countByParentId(comment.getId()) > 0;

                    return AdminCommentResponse.builder()
                            .commentId(comment.getId())
                            .userFullName(comment.getUser().getFullName())
                            .userAvatar(comment.getUser().getAvatar())
                            .content(comment.getContent())
                            .createdAt(comment.getCreatedAt())
                            .lessonId(comment.getLessonId())
                            .lessonTitle(lesson != null ? lesson.getTitle() : "Không xác định")
                            .courseId(courseId)
                            .courseTitle(courseTitle)
                            .isAnswered(isAnswered)
                            .lockedByUserId(comment.getLockedByUserId()) // 🔥 BỔ SUNG DÒNG NÀY
                            .build();
                }).collect(Collectors.toList());
    }

    // =========================================================
    // 🌟 PHASE 1: LẤY LUỒNG HỘI THOẠI (CHAT THREAD)
    // =========================================================
    @Override
    public List<CommentResponse> getCommentThreadForAdmin(Long rootCommentId) {
        // 1. Lấy câu hỏi gốc
        LessonComment root = commentRepository.findById(rootCommentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi gốc"));

        CommentResponse rootResponse = mapToResponse(root);

        // 2. Lấy danh sách các câu trả lời
        List<LessonComment> replies = commentRepository.findByParentIdOrderByCreatedAtAsc(rootCommentId);
        List<CommentResponse> replyResponses = replies.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        // 3. Gắn câu trả lời vào câu gốc
        rootResponse.setReplies(replyResponses);

        // Trả về một mảng chứa câu gốc (bên trong có các replies)
        return List.of(rootResponse);
    }

    // =========================================================
    // 🌟 PHASE 1: SỬA CÂU TRẢ LỜI
    // =========================================================
    @Override
    @Transactional
    public CommentResponse updateComment(Long commentId, CommentRequest request) {
        LessonComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu trả lời/câu hỏi này"));

        comment.setContent(request.getContent());
        LessonComment updatedComment = commentRepository.save(comment);

        return mapToResponse(updatedComment);
    }

    // =========================================================
    // 🌟 PHASE 1: XÓA THÔNG MINH (SMART DELETE)
    // =========================================================
    @Override
    @Transactional
    public void deleteComment(Long id) {
        LessonComment comment = commentRepository.findById(id).orElse(null);
        if (comment == null) return;

        Long parentId = comment.getParentId();

        // TRƯỜNG HỢP 1: XÓA CÂU HỎI GỐC (Học viên hỏi)
        if (parentId == null) {
            // Xóa sạch các câu trả lời con để tránh mồ côi dữ liệu
            commentRepository.deleteByParentId(comment.getId());
            commentRepository.delete(comment);
        }
        // TRƯỜNG HỢP 2: XÓA CÂU TRẢ LỜI (Admin đáp)
        else {
            commentRepository.delete(comment);

            // 🔥 LOGIC ENTERPRISE: Đếm xem câu gốc còn câu trả lời nào không
            long remainingReplies = commentRepository.countByParentId(parentId);

            if (remainingReplies == 0) {
                // Nếu xóa câu trả lời duy nhất -> Tự động đưa câu gốc về Pending (Private)
                LessonComment parent = commentRepository.findById(parentId).orElse(null);
                if (parent != null) {
                    parent.setIsPublic(false);
                    commentRepository.save(parent);
                }
            }
        }
    }

    private CommentResponse mapToResponse(LessonComment comment) {
        User user = comment.getUser();
        List<String> roles = user.getRoles().stream().map(Role::getName).collect(Collectors.toList());

        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .userFullName(user.getFullName())
                .userAvatar(user.getAvatar())
                .userRoles(roles)
                .createdAt(comment.getCreatedAt() != null ? comment.getCreatedAt() : LocalDateTime.now())
                .parentId(comment.getParentId())
                .replies(new ArrayList<>())
                .build();
    }

    // =========================================================
    // 🌟 PHASE 2: CƠ CHẾ KHÓA / MỞ KHÓA TICKET
    // =========================================================
    private static final int LOCK_TIMEOUT_MINUTES = 30; // Hết hạn sau 30 phút

    @Override
    @Transactional
    public void lockComment(Long commentId, Long adminId) {
        LessonComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi"));

        // Nếu câu hỏi đang bị khóa bởi MỘT NGƯỜI KHÁC
        if (comment.getLockedByUserId() != null && !comment.getLockedByUserId().equals(adminId)) {
            // Kiểm tra xem khóa đã quá hạn 30 phút chưa
            if (comment.getLockedAt() != null &&
                    comment.getLockedAt().plusMinutes(LOCK_TIMEOUT_MINUTES).isAfter(LocalDateTime.now())) {
                throw new RuntimeException("Câu hỏi này đang được xử lý bởi một Admin khác!");
            }
            // Nếu đã quá 30 phút -> Bỏ qua lỗi, cho phép Admin mới cướp cờ (Takeover)
        }

        // Cấp cờ khóa cho Admin hiện tại
        comment.setLockedByUserId(adminId);
        comment.setLockedAt(LocalDateTime.now());
        commentRepository.save(comment);
    }

    @Override
    @Transactional
    public void unlockComment(Long commentId, Long adminId) {
        LessonComment comment = commentRepository.findById(commentId).orElse(null);
        if (comment == null) return;

        // Chỉ người đang giữ khóa (hoặc cơ chế tự động) mới được mở
        if (adminId.equals(comment.getLockedByUserId())) {
            comment.setLockedByUserId(null);
            comment.setLockedAt(null);
            commentRepository.save(comment);
        }
    }
}