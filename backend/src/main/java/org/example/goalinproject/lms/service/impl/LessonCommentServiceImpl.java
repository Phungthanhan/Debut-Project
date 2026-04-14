package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.lms.dto.request.CommentRequest;
import org.example.goalinproject.lms.dto.response.AdminCommentResponse;
import org.example.goalinproject.lms.dto.response.CommentResponse;
import org.example.goalinproject.lms.service.LessonCommentService;
import org.example.goalinproject.repository.AffiliateCourseRepository;
import org.example.goalinproject.repository.AffiliateLessonRepository;
import org.example.goalinproject.repository.LessonCommentRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonCommentServiceImpl implements LessonCommentService {

    private final LessonCommentRepository commentRepository;
    private final UserRepository userRepository;
    private final AffiliateLessonRepository lessonRepository;
    private final AffiliateCourseRepository courseRepository;

    @Override
    public CommentResponse addComment(Long userId, CommentRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        LessonComment comment = LessonComment.builder()
                .lessonId(request.getLessonId())
                .user(user)
                .content(request.getContent())
                .parentId(request.getParentId())
                .build();

        LessonComment savedComment = commentRepository.save(comment);
        return mapToResponse(savedComment);
    }

    @Override
    public List<CommentResponse> getCommentsByLesson(Long lessonId) {
        // 1. Lấy toàn bộ comment của lesson này từ DB
        List<LessonComment> allComments = commentRepository.findByLessonIdOrderByCreatedAtAsc(lessonId);

        // 2. Chuyển đổi toàn bộ sang dạng DTO
        List<CommentResponse> allResponses = allComments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        // 3. Lọc ra danh sách các câu trả lời (có parentId) và gom nhóm chúng theo parentId
        Map<Long, List<CommentResponse>> repliesMap = allResponses.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(CommentResponse::getParentId));

        // 4. Lọc ra các câu hỏi gốc (không có parentId) và nhét câu trả lời vào trong chúng
        List<CommentResponse> rootComments = new ArrayList<>();
        for (CommentResponse response : allResponses) {
            if (response.getParentId() == null) {
                // Lấy danh sách câu trả lời con từ Map (nếu có), không có thì set list rỗng
                response.setReplies(repliesMap.getOrDefault(response.getId(), new ArrayList<>()));
                rootComments.add(response);
            }
        }

        // 5. Trả về cho Frontend danh sách Câu hỏi gốc (bên trong đã chứa sẵn các Replies)
        return rootComments;
    }

    // Hàm Helper để Map Entity -> DTO
    private CommentResponse mapToResponse(LessonComment comment) {
        User user = comment.getUser();
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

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

    @Override
    public List<AdminCommentResponse> getAllQuestionsForAdmin() {
        // 1. Lấy toàn bộ câu hỏi gốc (Parent = null)
        List<LessonComment> rootComments = commentRepository.findByParentIdIsNullOrderByCreatedAtDesc();

        if (rootComments.isEmpty()) return new ArrayList<>();

        // 2. Lấy danh sách Lesson liên quan (Gom ID lại gọi 1 lần cho tối ưu)
        Set<Long> lessonIds = rootComments.stream().map(LessonComment::getLessonId).collect(Collectors.toSet());
        List<AffiliateLesson> lessons = lessonRepository.findAllById(lessonIds);
        Map<Long, AffiliateLesson> lessonMap = lessons.stream()
                .collect(Collectors.toMap(AffiliateLesson::getId, l -> l));

        // 3. Lấy danh sách Course liên quan
        Set<Long> courseIds = lessons.stream().map(AffiliateLesson::getCourseId).collect(Collectors.toSet());
        List<AffiliateCourse> courses = courseRepository.findAllById(courseIds);
        Map<Long, AffiliateCourse> courseMap = courses.stream()
                .collect(Collectors.toMap(AffiliateCourse::getId, c -> c));

        // 4. Trộn dữ liệu thành AdminCommentResponse
        return rootComments.stream().map(comment -> {
            AffiliateLesson lesson = lessonMap.get(comment.getLessonId());
            AffiliateCourse course = null;
            if (lesson != null) {
                course = courseMap.get(lesson.getCourseId());
            }

            // Kiểm tra xem câu hỏi này đã có ai Reply chưa
            boolean hasReply = commentRepository.countByParentId(comment.getId()) > 0;

            return AdminCommentResponse.builder()
                    .commentId(comment.getId())
                    .userFullName(comment.getUser().getFullName())
                    .userAvatar(comment.getUser().getAvatar())
                    .content(comment.getContent())
                    .createdAt(comment.getCreatedAt())
                    .lessonId(comment.getLessonId())
                    .lessonTitle(lesson != null ? lesson.getTitle() : "Không xác định")
                    .courseId(course != null ? course.getId() : null)
                    .courseTitle(course != null ? course.getTitle() : "Không xác định")
                    .isAnswered(hasReply)
                    .build();
        }).collect(Collectors.toList());
    }
}