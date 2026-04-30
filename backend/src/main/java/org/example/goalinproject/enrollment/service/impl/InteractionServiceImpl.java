package org.example.goalinproject.enrollment.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.enums.ECoachingStatus;
import org.example.goalinproject.enrollment.dto.request.FeedbackDataResponse;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.service.InteractionService;
import org.example.goalinproject.repository.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InteractionServiceImpl implements InteractionService {
    private final InstructorProfileRepository instructorProfileRepository;
    private final ClassRepository classRepository;
    private final CoachingSessionRepository coachingRepo;
    private final StudentProfileRepository studentRepository;
    private final UserRepository userRepository;
    private final FeedbackResponseRepository feedbackResponseRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;
    private final FeedbackQuestionRepository questionRepository;
    private final WorkshopProposalRepository workshopRepository;
    private final ClassParticipationRepository participationRepository;
    private final CoachingPathwayRepository coachingPathwayRepository;
    private final FeedbackFormRepository feedbackFormRepository;

    @Override
    public FeedbackDataResponse getFeedbackDataForStudent(Long classId, String targetType) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email).orElseThrow();

        Long[] tempFormId = { null };

        // 1. LẤY FORM ID
        if ("COACHING_1_1".equalsIgnoreCase(targetType)) {
            CoachingSession session = coachingRepo.findById(classId).orElseThrow(() -> new RuntimeException("Buổi Coaching không tồn tại"));
            tempFormId[0] = session.getFeedbackFormId();
        } else if ("GROUP_COACHING".equalsIgnoreCase(targetType)) {
            CoachingPathway pathway = coachingPathwayRepository.findById(classId).orElseThrow(() -> new RuntimeException("Lộ trình không tồn tại"));
            tempFormId[0] = pathway.getFeedbackFormId();
        } else {
            ClassEntity classEntity = classRepository.findById(classId).orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));
            tempFormId[0] = classEntity.getFeedbackFormId();
            if (tempFormId[0] == null && classEntity.getWorkshopProposalId() != null) {
                tempFormId[0] = workshopRepository.findById(classEntity.getWorkshopProposalId())
                        .map(w -> (w.getFeedbackFormId() != null) ? w.getFeedbackFormId() : null).orElse(null);
            }
        }

        if (tempFormId[0] == null) throw new RuntimeException("Mục này chưa được cài đặt Form đánh giá!");

        // 🌟 2. LẤY CẤU HÌNH FORM ĐỂ XEM CÓ ĐƯỢC ĐÁNH GIÁ GV KHÔNG
        FeedbackForm form = feedbackFormRepository.findById(tempFormId[0])
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Form"));

        final List<FeedbackDataResponse.MentorInfo> mentors = new ArrayList<>();

        // 🌟 CHỈ LẤY GIẢNG VIÊN NẾU FORM ĐƯỢC BẬT ĐÁNH GIÁ
        if (Boolean.TRUE.equals(form.getIsEvaluateInstructor())) {
            if ("COACHING_1_1".equalsIgnoreCase(targetType)) {
                coachingRepo.findById(classId).ifPresent(session -> {
                    if (session.getInstructorId() != null) {
                        userRepository.findById(session.getInstructorId()).ifPresent(inst ->
                                mentors.add(FeedbackDataResponse.MentorInfo.builder().id(inst.getId()).fullName(inst.getFullName()).build())
                        );
                    }
                });
            } else if ("GROUP_COACHING".equalsIgnoreCase(targetType)) {
                List<User> pathwayInstructors = userRepository.findInstructorsByStudentPathway(currentUser.getId(), classId);
                mentors.addAll(pathwayInstructors.stream().map(inst ->
                        FeedbackDataResponse.MentorInfo.builder().id(inst.getId()).fullName(inst.getFullName()).build()
                ).collect(Collectors.toList()));
            } else {
                ClassEntity classEntity = classRepository.findById(classId).get();
                if (Long.valueOf(4).equals(classEntity.getClassTypeId())) {
                    List<User> pathwayInstructors = userRepository.findInstructorsByStudentPathway(currentUser.getId(), classId);
                    mentors.addAll(pathwayInstructors.stream().map(inst ->
                            FeedbackDataResponse.MentorInfo.builder().id(inst.getId()).fullName(inst.getFullName()).build()
                    ).collect(Collectors.toList()));
                } else if (classEntity.getInstructorId() != null) {
                    // Dịch từ Profile ID sang User ID (Chỗ này sếp lưu ý dịch nhé)
                    instructorProfileRepository.findById(classEntity.getInstructorId()).ifPresent(profile -> {
                        if (profile.getUser() != null) {
                            mentors.add(FeedbackDataResponse.MentorInfo.builder().id(profile.getUser().getId()).fullName(profile.getUser().getFullName()).build());
                        }
                    });
                }
            }
        }

        List<FeedbackFormQuestion> questions = questionRepository.findByFeedbackFormIdOrderByOrderIndexAsc(tempFormId[0]);
        return FeedbackDataResponse.builder().questions(questions).mentorsToRate(mentors).build();
    }

    @Override
    @Transactional
    public void submitSurvey(SurveySubmitRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email).orElseThrow();

        if (feedbackResponseRepository.findByStudentIdAndClassIdAndTargetType(currentUser.getId(), request.getClassId(), request.getTargetType()).isPresent()) {
            throw new RuntimeException("Bạn đã gửi đánh giá cho mục này rồi.");
        }

        Long finalFormId;
        Long instructorId = null;

        if ("COACHING_1_1".equalsIgnoreCase(request.getTargetType())) {
            CoachingSession session = coachingRepo.findById(request.getClassId())
                    .orElseThrow(() -> new RuntimeException("Buổi Coaching không tồn tại"));
            finalFormId = session.getFeedbackFormId();
            instructorId = session.getInstructorId();
        }  else if ("GROUP_COACHING".equalsIgnoreCase(request.getTargetType())) {
        CoachingPathway pathway = coachingPathwayRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Lộ trình không tồn tại"));
        finalFormId = pathway.getFeedbackFormId();
        } else {
            ClassEntity classEntity = classRepository.findById(request.getClassId())
                    .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

            Long profileId = classEntity.getInstructorId();
            if (profileId != null) {
                InstructorProfile profile = instructorProfileRepository.findById(profileId).orElse(null);
                if (profile != null && profile.getUser() != null) {
                    instructorId = profile.getUser().getId();
                }
            }

            finalFormId = classEntity.getFeedbackFormId();
            if (finalFormId == null && classEntity.getWorkshopProposalId() != null) {
                finalFormId = workshopRepository.findById(classEntity.getWorkshopProposalId())
                        .map(w -> (w.getFeedbackFormId() != null) ? w.getFeedbackFormId() : null)
                        .orElse(null);
            }
        }

        if (finalFormId == null) throw new RuntimeException("Mục này chưa được cài đặt Form đánh giá!");

        FeedbackResponse response = new FeedbackResponse();
        response.setStudentId(currentUser.getId());
        response.setClassId(request.getClassId());
        response.setTargetType(request.getTargetType());
        response.setInstructorId(instructorId);
        response.setFormId(finalFormId);
        response.setCreatedAt(LocalDateTime.now());
        response.setClassRating(request.getClassRating());
        response.setClassRatingReason(request.getClassRatingReason());

        FeedbackResponse savedResponse = feedbackResponseRepository.save(response);

        List<FeedbackAnswer> answers = request.getAnswers().stream().map(item -> {
            FeedbackAnswer ans = new FeedbackAnswer();
            ans.setFeedbackResponseId(savedResponse.getId());
            ans.setQuestionId(item.getQuestionId());
            ans.setTargetId(item.getTargetId());

            if (item.getAnswerRating() != null && item.getAnswerRating() > 0) {
                ans.setRating(item.getAnswerRating());
            }
            if (item.getAnswerText() != null && !item.getAnswerText().trim().isEmpty()) {
                ans.setAnswerValue(item.getAnswerText());
            }
            return ans;
        }).collect(Collectors.toList());
        feedbackAnswerRepository.saveAll(answers);

        if ("COACHING_1_1".equalsIgnoreCase(request.getTargetType())) {
            coachingRepo.findById(request.getClassId()).ifPresent(session -> {
                session.setStatus(ECoachingStatus.RATED);
                coachingRepo.save(session);
            });
        } else if ("GROUP_COACHING".equalsIgnoreCase(request.getTargetType())) {
        } else {
            studentRepository.findByUserId(currentUser.getId()).ifPresent(student ->
                    participationRepository.findByStudentIdAndClassId(student.getId(), request.getClassId())
                            .ifPresent(p -> {
                                p.setStatus(ParticipationStatus.RATED);
                                participationRepository.save(p);
                            })
            );
        }
    }

    @Override
    public FeedbackDetailResponse getSavedRating(Long classId, String targetType) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔥 SỬ DỤNG TARGET TYPE ĐỂ TÌM KIẾM ĐÁNH GIÁ
        FeedbackResponse response = feedbackResponseRepository
                .findByStudentIdAndClassIdAndTargetType(currentUser.getId(), classId, targetType)
                .orElse(null);

        if (response == null) {
            return null;
        }

        String displayName = "N/A";

        if ("COACHING_1_1".equalsIgnoreCase(targetType)) {
            displayName = coachingRepo.findById(classId)
                    .map(CoachingSession::getTitle)
                    .orElse("Phiên Coaching 1-1");
            // 🌟 THÊM NHÁNH NÀY
        } else if ("GROUP_COACHING".equalsIgnoreCase(targetType)) {
            displayName = coachingPathwayRepository.findById(classId)
                    .map(CoachingPathway::getName)
                    .orElse("Lộ trình Coaching Nhóm");
        } else {
            displayName = classRepository.findById(classId)
                    .map(ClassEntity::getTitle)
                    .orElse("Lớp học");
        }

        List<FeedbackAnswer> rawAnswers = feedbackAnswerRepository.findByFeedbackResponseId(response.getId());
        List<FeedbackDetailResponse.AnswerDTO> answerDTOs = rawAnswers.stream().map(ans ->
                FeedbackDetailResponse.AnswerDTO.builder()
                        .questionId(ans.getQuestionId())
                        .answerRating(ans.getRating() != null ? ans.getRating() : 0.0)
                        .answerValue(ans.getAnswerValue())
                        .targetId(ans.getTargetId())
                        .build()
        ).collect(Collectors.toList());

        return FeedbackDetailResponse.builder()
                .studentName(currentUser.getFullName())
                .className(displayName)
                .answers(answerDTOs)
                .classRating(response.getClassRating())
                .submittedAt(response.getCreatedAt())
                .build();
    }
}