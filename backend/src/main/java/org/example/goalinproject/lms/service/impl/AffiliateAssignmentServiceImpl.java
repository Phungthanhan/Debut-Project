package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.affiliate.dto.response.AffiliateProfileResponse;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.lms.dto.request.AssignPathRequest;
import org.example.goalinproject.lms.dto.request.BulkAssignPathRequest;
import org.example.goalinproject.lms.dto.request.ExtendDeadlineRequest;
import org.example.goalinproject.lms.service.AffiliateAssignmentService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AffiliateAssignmentServiceImpl implements AffiliateAssignmentService {

    private final UserRepository userRepository;
    private final AffiliateProfileRepository profileRepository;
    private final AffiliateLearningPathRepository pathRepository;
    private final AffiliatePathCourseRepository pathCourseRepository;
    private final AffiliateCourseProgressRepository progressRepository;
    private final AffiliateQuizAttemptRepository attemptRepository;

    @Override
    public List<AffiliateProfileResponse> getAllAffiliatesWithPaths() {
        log.info("Bắt đầu lấy danh sách điều phối lộ trình (Optimized)...");
        List<User> employees = userRepository.findInternalStaff();
        if (employees.isEmpty()) return Collections.emptyList();
        List<Long> userIds = employees.stream().map(User::getId).toList();

        // 2. Gom 1 mẻ toàn bộ Profiles
        List<AffiliateProfile> profiles = profileRepository.findByUserIdIn((userIds));
        Map<Long, AffiliateProfile> profileMap = profiles.stream()
                .collect(Collectors.toMap(AffiliateProfile::getUserId, p -> p));

        // 3. Gom 1 mẻ toàn bộ Lộ trình & Khóa học trong lộ trình
        List<AffiliateLearningPath> allPaths = pathRepository.findAll();
        Map<Long, String> pathNameMap = allPaths.stream().collect(Collectors.toMap(AffiliateLearningPath::getId, AffiliateLearningPath::getTitle));

        List<AffiliatePathCourse> allPathCourses = pathCourseRepository.findAll();
        Map<Long, List<Long>> coursesInPathMap = allPathCourses.stream()
                .collect(Collectors.groupingBy(
                        AffiliatePathCourse::getPathId,
                        Collectors.mapping(AffiliatePathCourse::getCourseId, Collectors.toList())
                ));

        // 4. Gom 1 mẻ toàn bộ Tiến độ học (COMPLETED) của các User này
        List<AffiliateCourseProgress> allProgress = progressRepository.findByUserIdInAndStatus((userIds), "COMPLETED");
        // Map user -> Set các khóa học đã xem hết video
        Map<Long, Set<Long>> userCompletedCoursesMap = allProgress.stream()
                .filter(p -> p.getCourseId() != null)
                .collect(Collectors.groupingBy(
                        AffiliateCourseProgress::getUserId,
                        Collectors.mapping(AffiliateCourseProgress::getCourseId, Collectors.toSet())
                ));

        // 5. Gom 1 mẻ toàn bộ Bài Quiz đã Pass
        List<AffiliateQuizAttempt> passedAttempts = attemptRepository.findByUserIdInAndIsPassedTrue((userIds));
        // Map user -> Điểm số cao nhất hoặc chi tiết (Tối giản ở đây là lưu lại những khóa đã pass)
        Map<Long, List<AffiliateQuizAttempt>> userPassAttemptsMap = passedAttempts.stream()
                .collect(Collectors.groupingBy(AffiliateQuizAttempt::getUserId));

        // ==========================================
        // GHÉP DATA TRÊN RAM (Siêu tốc độ)
        // ==========================================
        return employees.stream().map(user -> {
            AffiliateProfile profile = profileMap.get(user.getId());

            Long pathId = null;
            String pathName = "Chưa gán";
            String phone = "N/A";
            Boolean isCompletedIntro = false;
            LocalDateTime pathDeadlineAt = null;

            int totalCourses = 0;
            int completedCourses = 0;
            int progressPercent = 0;
            String quizStatus = "N/A";
            Boolean isPassed = false;
            BigDecimal quizScore = BigDecimal.ZERO;

            if (profile != null) {
                phone = profile.getPhone() != null ? profile.getPhone() : "N/A";
                isCompletedIntro = profile.getIsCompletedIntro() != null ? profile.getIsCompletedIntro() : false;
                pathDeadlineAt = profile.getPathDeadlineAt();

                if (profile.getLearningPathId() != null) {
                    pathId = profile.getLearningPathId();
                    pathName = pathNameMap.getOrDefault(pathId, "Chưa gán");

                    // Tính tiến độ dựa trên Map đã gom
                    List<Long> requiredCourses = coursesInPathMap.getOrDefault(pathId, Collections.emptyList());
                    totalCourses = requiredCourses.size();

                    Set<Long> completedVideoCourses = userCompletedCoursesMap.getOrDefault(user.getId(), new HashSet<>());

                    if (totalCourses > 0) {
                        for (Long cId : requiredCourses) {
                            if (completedVideoCourses.contains(cId)) {
                                completedCourses++;
                            }
                        }
                        progressPercent = (completedCourses * 100) / totalCourses;
                        progressPercent = Math.min(100, Math.max(0, progressPercent));
                    }
                }
            }

            // Lấy thông tin bài Quiz cuối cùng (Để render nút Trượt/Đạt)
            List<AffiliateQuizAttempt> userAttempts = userPassAttemptsMap.getOrDefault(user.getId(), Collections.emptyList());
            if (!userAttempts.isEmpty()) {
                AffiliateQuizAttempt bestAttempt = userAttempts.get(0); // Giả sử list đã sort hoặc lấy cái đầu
                quizStatus = bestAttempt.getStatus();
                isPassed = bestAttempt.getIsPassed();
                quizScore = bestAttempt.getScore();
            }

            String displayName = user.getFullName() != null ? user.getFullName() : user.getEmail();

            return AffiliateProfileResponse.builder()
                    .userId(user.getId())
                    .fullName(displayName)
                    .phone(phone)
                    .currentPathId(pathId)
                    .currentPathName(pathName)
                    .isCompletedIntro(isCompletedIntro)
                    .pathDeadlineAt(pathDeadlineAt)
                    .progress(progressPercent)
                    .completedCourses(completedCourses)
                    .totalCourses(totalCourses)
                    .quizStatus(quizStatus)
                    .isPassed(isPassed)
                    .quizScore(quizScore)
                    .build();
        }).toList();
    }

    @Override
    @Transactional
    public void assignPathToAffiliate(AssignPathRequest request) {
        AffiliateProfile profile = getOrCreateProfile(request.getUserId());

        // Validate
        if (Boolean.TRUE.equals(profile.getIsCompletedIntro())) {
            throw new RuntimeException("Nhân sự này đã tốt nghiệp lộ trình cũ. Vui lòng reset trạng thái trước khi gán lộ trình mới.");
        }

        applyPathToProfile(profile, request.getPathId());
        profileRepository.save(profile);
    }

    @Override
    @Transactional
    public void bulkAssignPathToAffiliates(BulkAssignPathRequest request) {
        if (request.getUserIds() == null || request.getUserIds().isEmpty()) {
            throw new RuntimeException("Danh sách nhân sự trống!");
        }

        List<AffiliateProfile> profilesToUpdate = new ArrayList<>();
        for (Long userId : request.getUserIds()) {
            AffiliateProfile profile = getOrCreateProfile(userId);
            // Bỏ qua những người đã tốt nghiệp
            if (Boolean.TRUE.equals(profile.getIsCompletedIntro())) continue;

            applyPathToProfile(profile, request.getPathId());
            profilesToUpdate.add(profile);
        }
        profileRepository.saveAll(profilesToUpdate);
    }

    @Override
    @Transactional
    public void extendAffiliateDeadline(Long userId, ExtendDeadlineRequest request) {
        AffiliateProfile profile = profileRepository.findByUserId(userId);
        if (profile == null || profile.getLearningPathId() == null) {
            throw new RuntimeException("Nhân sự chưa được gán Lộ trình!");
        }
        if (Boolean.TRUE.equals(profile.getIsCompletedIntro())) {
            throw new RuntimeException("Nhân sự đã hoàn thành lộ trình, không thể gia hạn!");
        }

        profile.setPathDeadlineAt(request.getNewDeadline());
        profileRepository.save(profile);
    }

    // =====================================
    // HELPER METHODS
    // =====================================
    private AffiliateProfile getOrCreateProfile(Long userId) {
        AffiliateProfile profile = profileRepository.findByUserId(userId);
        if (profile == null) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy Nhân sự."));
            profile = AffiliateProfile.builder()
                    .userId(user.getId())
                    .fullName(user.getFullName() != null ? user.getFullName() : user.getEmail())
                    .isCompletedIntro(false)
                    .build();
        }
        return profile;
    }

    private void applyPathToProfile(AffiliateProfile profile, Long pathId) {
        profile.setLearningPathId(pathId);
        if (pathId != null) {
            AffiliateLearningPath path = pathRepository.findById(pathId)
                    .orElseThrow(() -> new RuntimeException("Lộ trình không tồn tại!"));

            profile.setPathAssignedAt(LocalDateTime.now());
            if (path.getDurationDays() != null && path.getDurationDays() > 0) {
                profile.setPathDeadlineAt(LocalDateTime.now().plusDays(path.getDurationDays()));
            } else {
                profile.setPathDeadlineAt(null);
            }
        } else {
            // Gỡ lộ trình
            profile.setPathAssignedAt(null);
            profile.setPathDeadlineAt(null);
        }
    }
}