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
    private final UserLearningPathRepository userPathRepository;

    @Override
    public List<AffiliateProfileResponse> getAllAffiliatesWithPaths() {
        List<User> employees = userRepository.findLmsEligibleUsers();
        if (employees.isEmpty()) return Collections.emptyList();
        List<Long> userIds = employees.stream().map(User::getId).toList();

        // 1. Gom 1 mẻ toàn bộ Profiles
        List<AffiliateProfile> profiles = profileRepository.findByUserIdIn((userIds));
        Map<Long, AffiliateProfile> profileMap = profiles.stream()
                .collect(Collectors.toMap(AffiliateProfile::getUserId, p -> p));

        // 🔥 2. Gom 1 mẻ toàn bộ Lộ trình của các User này từ Bảng Trung Gian
        List<UserLearningPath> allUserPaths = userPathRepository.findByUserIdIn(userIds);
        Map<Long, List<UserLearningPath>> userPathsMap = allUserPaths.stream()
                .collect(Collectors.groupingBy(UserLearningPath::getUserId));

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
        Map<Long, Set<Long>> userCompletedCoursesMap = allProgress.stream()
                .filter(p -> p.getCourseId() != null)
                .collect(Collectors.groupingBy(
                        AffiliateCourseProgress::getUserId,
                        Collectors.mapping(AffiliateCourseProgress::getCourseId, Collectors.toSet())
                ));

        // 5. Gom 1 mẻ toàn bộ Bài Quiz đã Pass
        List<AffiliateQuizAttempt> passedAttempts = attemptRepository.findByUserIdInAndIsPassedTrue((userIds));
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

                // 🔥 SỬ DỤNG DỮ LIỆU TỪ BẢNG TRUNG GIAN THAY VÌ PROFILE
                List<UserLearningPath> pathsOfUser = userPathsMap.getOrDefault(user.getId(), Collections.emptyList());

                if (!pathsOfUser.isEmpty()) {
                    // Lấy lộ trình đầu tiên / mới nhất để hiển thị ra Dashboard cũ
                    UserLearningPath currentPath = pathsOfUser.get(0);

                    pathId = currentPath.getPathId();
                    pathName = pathNameMap.getOrDefault(pathId, "Chưa gán");
                    pathDeadlineAt = currentPath.getDeadlineAt();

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

            // Lấy thông tin bài Quiz cuối cùng
            List<AffiliateQuizAttempt> userAttempts = userPassAttemptsMap.getOrDefault(user.getId(), Collections.emptyList());
            if (!userAttempts.isEmpty()) {
                AffiliateQuizAttempt bestAttempt = userAttempts.get(0);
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

        if (Boolean.TRUE.equals(profile.getIsCompletedIntro())) {
            throw new RuntimeException("Nhân sự này đã tốt nghiệp lộ trình cũ. Vui lòng reset trạng thái trước khi gán lộ trình mới.");
        }

        // 🔥 Ghi vào bảng trung gian
        boolean alreadyAssigned = userPathRepository.existsByUserIdAndPathId(request.getUserId(), request.getPathId());
        if (!alreadyAssigned) {
            AffiliateLearningPath path = pathRepository.findById(request.getPathId())
                    .orElseThrow(() -> new RuntimeException("Lộ trình không tồn tại!"));

            LocalDateTime deadline = (path.getDurationDays() != null && path.getDurationDays() > 0)
                    ? LocalDateTime.now().plusDays(path.getDurationDays()) : null;

            UserLearningPath userPath = UserLearningPath.builder()
                    .userId(request.getUserId())
                    .pathId(request.getPathId())
                    .assignedAt(LocalDateTime.now())
                    .deadlineAt(deadline)
                    .status("NOT_STARTED")
                    .progress(0)
                    .build();
            userPathRepository.save(userPath);
        }

        profileRepository.save(profile);
    }

    @Override
    @Transactional
    public void bulkAssignPathToAffiliates(BulkAssignPathRequest request) {
        if (request.getUserIds() == null || request.getUserIds().isEmpty()) {
            throw new RuntimeException("Danh sách nhân sự trống!");
        }

        AffiliateLearningPath path = pathRepository.findById(request.getPathId())
                .orElseThrow(() -> new RuntimeException("Lộ trình học tập không tồn tại!"));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = (path.getDurationDays() != null && path.getDurationDays() > 0)
                ? now.plusDays(path.getDurationDays()) : null;

        List<UserLearningPath> pathsToSave = new ArrayList<>();
        List<AffiliateProfile> profilesToSave = new ArrayList<>();

        for (Long userId : request.getUserIds()) {
            AffiliateProfile profile = getOrCreateProfile(userId);
            if (Boolean.TRUE.equals(profile.getIsCompletedIntro())) continue;

            profilesToSave.add(profile); // Lưu profile phòng khi mới tạo

            boolean alreadyAssigned = userPathRepository.existsByUserIdAndPathId(userId, request.getPathId());
            if (!alreadyAssigned) {
                UserLearningPath userPath = UserLearningPath.builder()
                        .userId(userId)
                        .pathId(request.getPathId())
                        .assignedAt(now)
                        .deadlineAt(deadline)
                        .status("NOT_STARTED")
                        .progress(0)
                        .build();
                pathsToSave.add(userPath);
            }
        }

        if (!profilesToSave.isEmpty()) profileRepository.saveAll(profilesToSave);
        if (!pathsToSave.isEmpty()) userPathRepository.saveAll(pathsToSave);
    }

    @Override
    @Transactional
    public void extendAffiliateDeadline(Long userId, ExtendDeadlineRequest request) {
        UserLearningPath userPath = userPathRepository.findByUserIdAndPathId(userId, request.getPathId())
                .orElseThrow(() -> new RuntimeException("Nhân sự chưa được gán Lộ trình này!"));

        if ("COMPLETED".equals(userPath.getStatus())) {
            throw new RuntimeException("Nhân sự đã hoàn thành lộ trình, không thể gia hạn!");
        }

        userPath.setDeadlineAt(request.getNewDeadline());
        userPathRepository.save(userPath);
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
}