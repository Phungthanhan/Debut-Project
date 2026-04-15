package org.example.goalinproject.lms.service.impl;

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
                            .build();
                }).collect(Collectors.toList());
    }

    @Override
    public void deleteComment(Long id) {
        commentRepository.deleteById(id); // Xóa âm thầm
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
}