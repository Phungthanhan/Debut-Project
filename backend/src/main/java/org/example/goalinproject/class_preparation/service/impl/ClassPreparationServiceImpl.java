//package org.example.goalinproject.class_preparation.service.impl;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.example.goalinproject.class_preparation.dto.request.AIAdvisorRequest;
//import org.example.goalinproject.class_preparation.dto.request.CreateNoteRequest;
//import org.example.goalinproject.class_preparation.dto.response.AIAdvisorResponse;
//import org.example.goalinproject.class_preparation.dto.response.ClassInsightResponse;
//import org.example.goalinproject.class_preparation.dto.response.OrientationProfileResponse;
//import org.example.goalinproject.class_preparation.dto.response.StudentCardResponse;
//import org.example.goalinproject.class_preparation.enums.LeadStatus;
//import org.example.goalinproject.class_preparation.service.AIAdvisorService;
//import org.example.goalinproject.class_preparation.service.ClassPreparationService;
//import org.example.goalinproject.enrollment.enums.ParticipationStatus;
//import org.example.goalinproject.entity.*;
//import org.example.goalinproject.repository.*;
//import org.example.goalinproject.user.service.UserService;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.*;
//import java.util.function.Function;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class ClassPreparationServiceImpl implements ClassPreparationService {
//
//    private final ClassRepository classRepository;
//    private final ClassParticipationRepository classParticipationRepository;
//    private final StudentProfileRepository studentProfileRepository;
//    private final InstructorProfileRepository instructorProfileRepository;
//    private final ClassTypeRepository classTypeRepository;
//    private final CoachingSessionRepository coachingSessionRepository;
//    private final CoachingSlotRepository coachingSlotRepository;
//    private final AIAdvisorService aiAdvisorService;
//    private final StudentClassNoteRepository studentClassNoteRepository;
//    private final UserService userService;
//    private final ServiceRepository serviceRepository;
//
//    // private final CoachingSlotRepository coachingSlotRepository; // TODO: Inject thêm cái này để tính mood thật
//
//    // =========================================================================
//    // 1. DÀNH CHO LỚP HỌC / WORKSHOP (PUBLIC)
//    // =========================================================================
//    @Override
//    public ClassInsightResponse getClassInsights(Long classId, Long currentUserId) {
//        // 1. Lấy thông tin lớp
//        ClassEntity clazz = classRepository.findById(classId)
//                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại ID: " + classId));
//
//        String typeCode = "UNKNOWN";
//        if (clazz.getClassTypeId() != null) {
//            var typeOpt = classTypeRepository.findById(clazz.getClassTypeId());
//            if (typeOpt.isPresent()) {
//                typeCode = typeOpt.get().getCode().name();
//            }
//        }
//
//        // 2. Lấy danh sách tham gia (Bước 1 - Lấy ID học viên)
//        List<ParticipationStatus> activeStatuses = Arrays.asList(ParticipationStatus.registered, ParticipationStatus.studying);
//        List<ClassParticipation> participants = classParticipationRepository.findByClassIdAndStatusIn(classId, activeStatuses);
//
//        // 3. Lấy thông tin Student Profile (Bước 2 - Batch Fetch theo ID)
//        List<Long> studentIds = participants.stream()
//                .map(ClassParticipation::getStudentId)
//                .distinct() // Tránh trùng lặp nếu data lỗi
//                .collect(Collectors.toList());
//
//        List<StudentProfiles> students = new ArrayList<>();
//        if (!studentIds.isEmpty()) {
//            students = studentProfileRepository.findAllById(studentIds);
//        }
//
//        // 4. Build Response
//        return ClassInsightResponse.builder()
//                .classInfo(buildClassInfo(clazz.getId(), clazz.getTitle(), typeCode, "Tổng quan lớp học", 1, 10))
//                .demographics(calculateDemographics(students))
//                .psychometricStats(calculateDiscStats(students))
//                // Chỉ hiện metric chuyển đổi nếu là Workshop/Public
//                .conversionMetrics(isWorkshopOrPublic(typeCode) ? calculateConversionMetrics(participants) : null)
//                // Lớp Public thường không có Coaching Health
//                .coachingHealth(null)
//                .build();
//    }
//
//    // =========================================================================
//    // 2. DÀNH CHO COACHING 1-1
//    // =========================================================================
//    // =========================================================================
//    // 2. DÀNH CHO COACHING 1-1 (LOGIC THẬT)
//    // =========================================================================
//    @Override
//    public ClassInsightResponse getCoachingInsights(Long sessionId, Long currentUserId) {
//        // 1. Lấy thông tin Session (Khóa Coaching)
//        CoachingSession session = coachingSessionRepository.findById(sessionId)
//                .orElseThrow(() -> new RuntimeException("Coaching Session không tồn tại ID: " + sessionId));
//
//        // 2. Lấy thông tin học viên
//        StudentProfiles student = studentProfileRepository.findById(session.getStudentId())
//                .orElse(new StudentProfiles());
//
//        // 3. Lấy danh sách các Slot (Buổi học con) từ DB
//        List<CoachingSlot> slots = coachingSlotRepository.findBySessionId(sessionId);
//
//        // --- TÍNH TOÁN REAL-TIME ---
//
//        // A. Tính số buổi
//        // Lọc bỏ các buổi đã bị hủy (CANCELLED)
//        List<CoachingSlot> validSlots = slots.stream()
//                .filter(s -> !"CANCELLED".equalsIgnoreCase(s.getStatus()))
//                .toList();
//
//        int totalSessions = validSlots.size(); // Tổng số buổi trong lộ trình
//
//        // Số buổi đã hoàn thành
//        long completedCount = validSlots.stream()
//                .filter(s -> "COMPLETED".equalsIgnoreCase(s.getStatus()))
//                .count();
//
//        // Buổi hiện tại = Đã xong + 1 (Nếu đã xong hết thì giữ nguyên bằng Total)
//        int currentSession = (int) completedCount + 1;
//        if (currentSession > totalSessions && totalSessions > 0) {
//            currentSession = totalSessions;
//        }
//
//        // B. Tính điểm tâm trạng trung bình (Avg Mood)
//        // Chỉ tính trên các buổi đã có rating (thường là đã completed)
//        double avgMoodScore = validSlots.stream()
//                .filter(s -> s.getStudentMoodRating() != null && s.getStudentMoodRating() > 0)
//                .mapToInt(CoachingSlot::getStudentMoodRating)
//                .average()
//                .orElse(0.0); // Nếu chưa học buổi nào thì trả về 0.0
//
//        // Làm tròn 1 chữ số thập phân (VD: 8.666 -> 8.7)
//        avgMoodScore = Math.round(avgMoodScore * 10.0) / 10.0;
//
//        // C. Đánh giá trạng thái tiến độ (Logic nghiệp vụ)
//        String progressStatus = "NOT_STARTED";
//        if (completedCount > 0) {
//            if (avgMoodScore >= 8.0) progressStatus = "EXCELLENT";      // Rất tích cực
//            else if (avgMoodScore >= 5.0) progressStatus = "ON_TRACK";  // Ổn
//            else progressStatus = "NEEDS_ATTENTION";                    // Tiêu cực, cần quan tâm
//        }
//
//        // 4. Build Response
//        // Giả lập list students để tái sử dụng hàm tính DISC/Age cũ
//        List<StudentProfiles> studentsList = List.of(student);
//
//        return ClassInsightResponse.builder()
//                .classInfo(buildClassInfo(
//                        session.getId(),
//                        session.getTitle(),
//                        "COACHING_1_1",
//                        session.getDescription(),
//                        currentSession,
//                        totalSessions
//                ))
//                .demographics(calculateDemographics(studentsList))
//                .psychometricStats(calculateDiscStats(studentsList))
//                .conversionMetrics(null) // Coaching không cần conversion
//                .coachingHealth(ClassInsightResponse.CoachingHealth.builder()
//                        .avgMoodScore(avgMoodScore)
//                        .progressStatus(progressStatus)
//                        .build())
//                .build();
//    }
//
//    // ================= HELPER METHODS (LOGIC CỐT LÕI) =================
//
//    private ClassInsightResponse.ClassInfo buildClassInfo(Long id, String name, String type, String topic, int current, int total) {
//        return ClassInsightResponse.ClassInfo.builder()
//                .id(id)
//                .name(name)
//                .type(type)
//                .sessionTopic(topic != null ? topic : "Nội dung đang cập nhật")
//                .currentSession(current)
//                .totalSessions(total)
//                .build();
//    }
//
//    // --- 1. TÍNH TOÁN NHÂN KHẨU HỌC (Dựa trên Năm sinh) ---
//    private ClassInsightResponse.Demographics calculateDemographics(List<StudentProfiles> students) {
//        int total = students.size();
//        Map<String, Double> distribution = new HashMap<>();
//
//        if (total > 0) {
//            Map<String, Long> countByGrade = students.stream()
//                    .map(s -> calculateGradeFromDob(s.getDateOfBirth()))
//                    .collect(Collectors.groupingBy(g -> g, Collectors.counting()));
//
//            countByGrade.forEach((grade, count) -> {
//                double percentage = (count * 100.0) / total;
//                distribution.put(grade, Math.round(percentage * 10.0) / 10.0);
//            });
//        }
//
//        return ClassInsightResponse.Demographics.builder()
//                .totalParticipants(total)
//                .gradeDistribution(distribution)
//                .build();
//    }
//
//    // --- 2. TÍNH TOÁN DISC ---
//    private ClassInsightResponse.PsychometricStats calculateDiscStats(List<StudentProfiles> students) {
//        int total = students.size();
//        Map<String, Double> distribution = new HashMap<>();
//        String dominant = "N/A";
//
//        if (total > 0) {
//            Map<String, Long> countByType = students.stream()
//                    .filter(s -> s.getLatestDiscType() != null && !s.getLatestDiscType().isEmpty())
//                    .map(s -> s.getLatestDiscType().substring(0, 1).toUpperCase()) // Lấy chữ cái đầu (VD: "Di" -> "D")
//                    .collect(Collectors.groupingBy(t -> t, Collectors.counting()));
//
//            countByType.forEach((type, count) -> {
//                double percentage = (count * 100.0) / total;
//                distribution.put(type, Math.round(percentage * 10.0) / 10.0);
//            });
//
//            // Tìm nhóm chiếm đa số
//            dominant = countByType.entrySet().stream()
//                    .max(Map.Entry.comparingByValue())
//                    .map(Map.Entry::getKey)
//                    .orElse("N/A");
//        }
//
//        return ClassInsightResponse.PsychometricStats.builder()
//                .dominantDisc(dominant)
//                .discDistribution(distribution)
//                .build();
//    }
//
//    // --- 3. TÍNH TOÁN CHUYỂN ĐỔI (Dựa trên LeadStatus) ---
//    private ClassInsightResponse.ConversionMetrics calculateConversionMetrics(List<ClassParticipation> participants) {
//        if (participants == null || participants.isEmpty()) {
//            return ClassInsightResponse.ConversionMetrics.builder()
//                    .hotLeadsCount(0)
//                    .conversionProbability("LOW")
//                    .build();
//        }
//
//        // Đếm số lượng Hot Leads
//        long hotLeads = participants.stream()
//                .filter(p -> p.getLeadStatus() != null &&
//                        (p.getLeadStatus() == LeadStatus.POTENTIAL || p.getLeadStatus() == LeadStatus.CONTACTED))
//                .count();
//
//        String probability = "LOW";
//        double hotRate = (double) hotLeads / participants.size();
//
//        if (hotRate >= 0.5) probability = "HIGH";      // > 50%
//        else if (hotRate >= 0.2) probability = "MEDIUM"; // > 20%
//
//        return ClassInsightResponse.ConversionMetrics.builder()
//                .hotLeadsCount((int) hotLeads)
//                .conversionProbability(probability)
//                .build();
//    }
//
//    // --- UTILS ---
//    private String calculateGradeFromDob(LocalDate dob) {
//        if (dob == null) return "UNKNOWN";
//        int currentYear = LocalDate.now().getYear();
//        int birthYear = dob.getYear();
//        int age = currentYear - birthYear;
//
//        if (age == 14) return "GRADE_9";
//        if (age == 15) return "GRADE_10";
//        if (age == 16) return "GRADE_11";
//        if (age == 17) return "GRADE_12";
//        if (age >= 18) return "UNIVERSITY";
//
//        return "OTHER";
//    }
//
//    private boolean isWorkshopOrPublic(String type) {
//        return "WORKSHOP".equalsIgnoreCase(type) || "CLASS".equalsIgnoreCase(type);
//    }
//
//    private boolean isCoaching(String type) {
//        return "COACHING_1_1".equalsIgnoreCase(type);
//    }
//
//    // =========================================================================
//    // API 2: DANH SÁCH HỌC VIÊN (SMART ROSTER)
//    // =========================================================================
//    public List<StudentCardResponse> getClassParticipants(Long classId,  Long currentUserId) {
//        // 1. Lấy danh sách tham gia
//        List<ParticipationStatus> activeStatuses = Arrays.asList(ParticipationStatus.registered, ParticipationStatus.studying);
//        List<ClassParticipation> participations = classParticipationRepository.findByClassIdAndStatusIn(classId, activeStatuses);
//
//        if (participations.isEmpty()) {
//            return Collections.emptyList();
//        }
//
//        // 2. Lấy thông tin Profile (Batch Fetch)
//        List<Long> studentIds = participations.stream()
//                .map(ClassParticipation::getStudentId)
//                .distinct()
//                .collect(Collectors.toList());
//
//        List<StudentProfiles> profiles = studentProfileRepository.findAllById(studentIds);
//
//        // Tạo Map để tra cứu nhanh: StudentId -> Profile
//        Map<Long, StudentProfiles> profileMap = profiles.stream()
//                .collect(Collectors.toMap(StudentProfiles::getId, Function.identity()));
//
//        // 3. Map sang DTO Response
//        return participations.stream().map(p -> {
//            StudentProfiles profile = profileMap.get(p.getStudentId());
//
//            // Xử lý null safety
//            String name = (profile != null) ? profile.getFullName() : "Unknown";
//            String avatar = (profile != null) ? profile.getAvatar() : null;
//            String school = (profile != null) ? profile.getSchoolName() : "";
//            String disc = (profile != null) ? profile.getLatestDiscType() : "";
//            LocalDate dob = (profile != null) ? profile.getDateOfBirth() : null;
//
//            // Xử lý Lead Status
//            boolean isHot = (p.getLeadStatus() == LeadStatus.POTENTIAL || p.getLeadStatus() == LeadStatus.CONTACTED);
//
//            // Xử lý Pain Point (Lấy từ JSON registration_data nếu có - tạm thời để null hoặc logic parse JSON sau)
//            String painPoint = null;
//
//            return StudentCardResponse.builder()
//                    .studentId(p.getStudentId())
//                    .fullName(name)
//                    .avatar(avatar)
//                    .grade(calculateGradeFromDob(dob)) // Tái sử dụng hàm utils cũ
//                    .schoolName(school)
//                    .discType(disc)
//                    .leadStatus(p.getLeadStatus() != null ? p.getLeadStatus().name() : "NEW")
//                    .attendanceStatus(p.getStatus().name())
//                    .isHotLead(isHot)
//                    .painPoint(painPoint)
//                    .build();
//        }).collect(Collectors.toList());
//    }
//
//    @Override
//    public AIAdvisorResponse getAIAdvice(Long classId, Long coachingSessionId, AIAdvisorRequest request, Long currentUserId) {
//        // 1. Lấy dữ liệu Insight (như cũ)
//        ClassInsightResponse insights = (classId != null)
//                ? getClassInsights(classId, currentUserId)
//                : getCoachingInsights(coachingSessionId, currentUserId);
//
//        // --- [LOGIC MỚI] CHECK LOẠI LỚP & LẤY SERVICE INFO ---
//        String serviceDescription = "";
//        String classTopic = insights.getClassInfo().getSessionTopic(); // Chủ đề buổi học
//
//        if (classId != null) {
//            ClassEntity clazz = classRepository.findById(classId).orElseThrow();
//
//            // Check Class Type
//            String typeCode = "UNKNOWN";
//            if (clazz.getClassTypeId() != null) {
//                var typeOpt = classTypeRepository.findById(clazz.getClassTypeId());
//                if (typeOpt.isPresent()) {
//                    typeCode = typeOpt.get().getCode().name();
//                }
//            }
//
//            // CHẶN WORKSHOP
//            if ("WORKSHOP".equalsIgnoreCase(typeCode)) {
//                return AIAdvisorResponse.builder()
//                        .suggestionContent("Tính năng AI Advisor chỉ hỗ trợ cho các Lớp học chuyên sâu (Class) và Coaching 1-1. Workshop chỉ hiển thị thống kê.")
//                        .isCached(true)
//                        .build();
//            }
//
//            // LẤY MÔ TẢ SERVICE (KHÓA HỌC)
//            if (clazz.getServiceId() != null) {
//                var serviceOpt = serviceRepository.findById(clazz.getServiceId()); // Bạn cần inject ServiceRepository
//                if (serviceOpt.isPresent()) {
//                    serviceDescription = serviceOpt.get().getDescription();
//                    // Nếu buổi học chưa có chủ đề cụ thể, lấy tên gói dịch vụ làm chủ đề
//                    if (classTopic == null || classTopic.equals("Nội dung đang cập nhật")) {
//                        classTopic = serviceOpt.get().getName();
//                    }
//                }
//            }
//        }
//        // ----------------------------------------------------
//
//        // Gán lại topic đã được làm giàu thông tin vào insights để AI biết
//        insights.getClassInfo().setSessionTopic(classTopic + " (Mô tả gốc: " + serviceDescription + ")");
//
//        // 2. Gọi AI Service (Truyền thêm cờ forceUpdate nếu cần)
//        // Lưu ý: Logic check cache/force update sẽ nằm trong aiAdvisorService
//        return aiAdvisorService.getAdvice(classId, coachingSessionId, insights, request);
//    }
//
//    @Override
//    public OrientationProfileResponse getOrientationProfile(Long classId, Long studentId, Long currentUserId) {
//        // 1. Lấy thông tin học viên (Giữ nguyên)
//        StudentProfiles student = studentProfileRepository.findById(studentId)
//                .orElseThrow(() -> new RuntimeException("Học viên không tồn tại"));
//
//        // 2. Lấy Logs (Ghi chú) - Repo đã bỏ JOIN FETCH
//        List<StudentClassNote> notes = studentClassNoteRepository.findVisibleNotes(studentId, currentUserId);
//
//        // --- [LOGIC MỚI ĐÃ SỬA] LẤY TÊN TÁC GIẢ (USER/PROFILE) ---
//
//        // B1: Gom list ID tác giả
//        // B1: Gom tất cả authorId lại
//        Set<Long> authorIds = notes.stream()
//                .map(StudentClassNote::getAuthorId)
//                .collect(Collectors.toSet());
//
//        // [QUAN TRỌNG] Khởi tạo Map rỗng ngay từ đầu và KHÔNG bao giờ dùng dấu "=" để gán lại nó
//        Map<Long, String> authorNameMap = new HashMap<>();
//
//        if (!authorIds.isEmpty()) {
//            // [FIX LỖI 1] Chuyển Set thành List bằng new ArrayList<>(...)
//            List<User> users = userService.findAllById(new ArrayList<>(authorIds));
//
//            // [FIX LỖI 2] Thay vì gán "authorNameMap =", hãy tạo map phụ rồi putAll vào
//            Map<Long, String> emailMap = users.stream()
//                    .collect(Collectors.toMap(User::getId, User::getEmail));
//
//            // Đổ dữ liệu email vào map chính
//            authorNameMap.putAll(emailMap);
//
//            // Bước B: Cố gắng lấy Tên thật từ Instructor (Ghi đè lên Email)
//            try {
//                // Lưu ý: Đảm bảo Repo có hàm findByUserIdIn nhận List/Collection
//                var instructors = instructorProfileRepository.findByUserIdIn(authorIds);
//                for (var instr : instructors) {
//                    // Put đè tên thật vào (OK vì không thay đổi reference của map)
//                    if (instr.getUser() != null) {
//                        authorNameMap.put(instr.getUser().getId(), instr.getFullName());
//                    }
//                }
//            } catch (Exception e) {
//                // Bỏ qua nếu lỗi
//            }
//        }
//        // -----------------------------------------------------------
//
//        // 3. Map sang DTO
//        List<OrientationProfileResponse.JourneyLogDto> logsDto = notes.stream().map(note -> {
//            String classType = (note.getCoachingSessionId() != null) ? "COACHING_1_1" : "WORKSHOP/CLASS";
//
//            // Lấy tên từ Map (Ưu tiên Tên thật -> Email -> Unknown)
//            String authorName = authorNameMap.getOrDefault(note.getAuthorId(), "Unknown Author");
//
//            return OrientationProfileResponse.JourneyLogDto.builder()
//                    .id(note.getId())
//                    .date(note.getCreatedAt())
//                    .classType(classType)
//                    .noteType(note.getNoteType())
//                    .note(note.getContent())
//                    .author(authorName) // Đã có tên chuẩn
//                    .isPrivate(note.getIsPrivate())
//                    .build();
//        }).collect(Collectors.toList());
//
//        // 4. Build Response Final (Giữ nguyên)
//        return OrientationProfileResponse.builder()
//                .studentInfo(OrientationProfileResponse.StudentInfo.builder()
//                        .name(student.getFullName())
//                        .grade(calculateGradeFromDob(student.getDateOfBirth()))
//                        .school(student.getSchoolName())
//                        .avatar(student.getAvatar())
//                        .build())
//                .psychResults(OrientationProfileResponse.PsychResults.builder()
//                        .disc(student.getLatestDiscType())
//                        .hollandCode(null)
//                        .build())
//                .journeyLogs(logsDto)
//                .build();
//    }
//
//    // =========================================================================
//    // API 4.2: TẠO GHI CHÚ MỚI (NOTE)
//    // =========================================================================
//    @Override
//    @Transactional
//    public void createStudentNote(Long classId, Long coachingSessionId, Long studentId, CreateNoteRequest request, Long currentUserId) {
//        // Validation cơ bản
//        if (request.getContent() == null || request.getContent().isBlank()) {
//            throw new RuntimeException("Nội dung ghi chú không được để trống");
//        }
//
//        StudentClassNote note = new StudentClassNote();
//        note.setStudentId(studentId);
//        note.setAuthorId(currentUserId);
//
//        // --- [FIX LOGIC NGỮ CẢNH] ---
//        if (classId != null) {
//            note.setClassId(classId); // Gắn vào Lớp (Workshop)
//        } else if (coachingSessionId != null) {
//            note.setCoachingSessionId(coachingSessionId); // Gắn vào Coaching
//        } else {
//            throw new RuntimeException("Phải cung cấp classId hoặc coachingSessionId");
//        }
//        // -----------------------------
//
//        note.setContent(request.getContent());
//        note.setNoteType(request.getNoteType());
//
//        // Logic mặc định Type nếu Frontend không gửi (Optional - cho xịn hơn)
//        if (note.getNoteType() == null) {
//            if (classId != null) note.setNoteType("SALES_LEAD"); // Workshop mặc định Sales
//            else note.setNoteType("PEDAGOGICAL"); // Coaching mặc định Sư phạm
//        }
//
//        note.setIsPrivate(request.getIsPrivate() != null ? request.getIsPrivate() : true);
//        note.setCreatedAt(LocalDateTime.now());
//        note.setUpdatedAt(LocalDateTime.now());
//
//        studentClassNoteRepository.save(note);
//    }
//
//}
package org.example.goalinproject.class_preparation.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_preparation.dto.request.AIAdvisorRequest;
import org.example.goalinproject.class_preparation.dto.request.CreateNoteRequest;
import org.example.goalinproject.class_preparation.dto.response.*;
import org.example.goalinproject.class_preparation.enums.LeadStatus;
import org.example.goalinproject.class_preparation.service.AIAdvisorService;
import org.example.goalinproject.class_preparation.service.ClassPreparationService;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClassPreparationServiceImpl implements ClassPreparationService {

    private final ClassRepository classRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final ClassTypeRepository classTypeRepository;
    private final CoachingSessionRepository coachingSessionRepository;
    private final CoachingSlotRepository coachingSlotRepository;
    private final AIAdvisorService aiAdvisorService;
    private final StudentClassNoteRepository studentClassNoteRepository;
    private final UserService userService;
    private final ServiceRepository serviceRepository;
    private final ClassScheduleRepository classScheduleRepository;

    // =========================================================================
    // HELPER: VALIDATE OWNERSHIP (BẢO MẬT)
    // =========================================================================
    private void validateAccess(Long classId, Long coachingSessionId, Long currentUserId) {
        // Case 1: Check quyền Lớp học
        if (classId != null) {
            ClassEntity clazz = classRepository.findById(classId)
                    .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại ID: " + classId));

            // Logic: Người gọi phải là Giảng viên (TeacherId) của lớp này
            if (!clazz.getInstructorId().equals(instructorProfileRepository.findByUserId(currentUserId).get().getId())) {
                log.warn("Security Alert: User {} cố gắng truy cập Class {} của người khác", currentUserId, classId);
                throw new RuntimeException("Bạn không có quyền truy cập lớp học này (Không phải giảng viên chủ nhiệm).");
            }
        }

        // Case 2: Check quyền Coaching
        if (coachingSessionId != null) {
            CoachingSession session = coachingSessionRepository.findById(coachingSessionId)
                    .orElseThrow(() -> new RuntimeException("Coaching Session không tồn tại ID: " + coachingSessionId));

            log.warn("day la id cua current id1: {}", session.getInstructorId());
            // Logic: Người gọi phải là Coach của session này
            if (!session.getInstructorId().equals(currentUserId)) {
                log.warn("Security Alert: User {} cố gắng truy cập Session {} của người khác", currentUserId, coachingSessionId);
                throw new RuntimeException("Bạn không có quyền truy cập phiên Coaching này.");
            }
        }
    }

    // =========================================================================
    // 1. DÀNH CHO LỚP HỌC / WORKSHOP (PUBLIC)
    // =========================================================================
    @Override
    public ClassInsightResponse getClassInsights(Long classId, Long currentUserId) {
        // [SECURE] Validate trước khi làm bất cứ việc gì
        this.validateAccess(classId, null, currentUserId);

        // 1. Lấy thông tin lớp (Query lại cũng được, Hibernate có L1 Cache nên không sợ chậm)
        ClassEntity clazz = classRepository.findById(classId).orElseThrow();

        String typeCode = "UNKNOWN";
        if (clazz.getClassTypeId() != null) {
            var typeOpt = classTypeRepository.findById(clazz.getClassTypeId());
            if (typeOpt.isPresent()) {
                typeCode = typeOpt.get().getCode().name();
            }
        }

        // 2. Lấy danh sách tham gia
        List<ParticipationStatus> activeStatuses = Arrays.asList(ParticipationStatus.REGISTERED, ParticipationStatus.STUDYING);
        List<ClassParticipation> participants = classParticipationRepository.findByClassIdAndStatusIn(classId, activeStatuses);

        // 3. Lấy thông tin Student Profile
        List<Long> studentIds = participants.stream()
                .map(ClassParticipation::getStudentId)
                .distinct()
                .collect(Collectors.toList());

        List<StudentProfiles> students = new ArrayList<>();
        if (!studentIds.isEmpty()) {
            students = studentProfileRepository.findAllById(studentIds);
        }

        // 4. Build Response
        return ClassInsightResponse.builder()
                .classInfo(buildClassInfo(clazz.getId(), clazz.getTitle(), typeCode, "Tổng quan lớp học", 1, 10))
                .demographics(calculateDemographics(students))
                .psychometricStats(calculateDiscStats(students))
                .conversionMetrics(isWorkshopOrPublic(typeCode) ? calculateConversionMetrics(participants) : null)
                .coachingHealth(null)
                .build();
    }

    // =========================================================================
    // 2. DÀNH CHO COACHING 1-1
    // =========================================================================
    @Override
    public ClassInsightResponse getCoachingInsights(Long sessionId, Long currentUserId) {
        // [SECURE] Validate quyền sở hữu Session
        this.validateAccess(null, sessionId, currentUserId);

        // 1. Lấy thông tin Session
        CoachingSession session = coachingSessionRepository.findById(sessionId).orElseThrow();

        // 2. Lấy thông tin học viên
        StudentProfiles student = studentProfileRepository.findById(session.getStudentId())
                .orElse(new StudentProfiles());

        // 3. Lấy danh sách các Slot
        List<CoachingSlot> slots = coachingSlotRepository.findBySessionId(sessionId);

        // --- TÍNH TOÁN REAL-TIME ---
        List<CoachingSlot> validSlots = slots.stream()
                .filter(s -> !"CANCELLED".equalsIgnoreCase(s.getStatus()))
                .toList();

        int totalSessions = validSlots.size();
        long completedCount = validSlots.stream()
                .filter(s -> "COMPLETED".equalsIgnoreCase(s.getStatus()))
                .count();

        int currentSession = (int) completedCount + 1;
        if (currentSession > totalSessions && totalSessions > 0) {
            currentSession = totalSessions;
        }

        double avgMoodScore = validSlots.stream()
                .filter(s -> s.getStudentMoodRating() != null && s.getStudentMoodRating() > 0)
                .mapToInt(CoachingSlot::getStudentMoodRating)
                .average()
                .orElse(0.0);

        avgMoodScore = Math.round(avgMoodScore * 10.0) / 10.0;

        String progressStatus = "NOT_STARTED";
        if (completedCount > 0) {
            if (avgMoodScore >= 8.0) progressStatus = "EXCELLENT";
            else if (avgMoodScore >= 5.0) progressStatus = "ON_TRACK";
            else progressStatus = "NEEDS_ATTENTION";
        }

        List<StudentProfiles> studentsList = List.of(student);

        return ClassInsightResponse.builder()
                .classInfo(buildClassInfo(
                        session.getId(),
                        session.getTitle(),
                        "COACHING_1_1",
                        session.getDescription(),
                        currentSession,
                        totalSessions
                ))
                .demographics(calculateDemographics(studentsList))
                .psychometricStats(calculateDiscStats(studentsList))
                .conversionMetrics(null)
                .coachingHealth(ClassInsightResponse.CoachingHealth.builder()
                        .avgMoodScore(avgMoodScore)
                        .progressStatus(progressStatus)
                        .build())
                .build();
    }

    // =========================================================================
    // API 2: DANH SÁCH HỌC VIÊN
    // =========================================================================
    @Override
    public List<StudentCardResponse> getClassParticipants(Long classId, Long currentUserId) {
        // [SECURE] Validate quyền sở hữu Lớp
        this.validateAccess(classId, null, currentUserId);

        List<ParticipationStatus> activeStatuses = Arrays.asList(ParticipationStatus.REGISTERED, ParticipationStatus.STUDYING);
        List<ClassParticipation> participations = classParticipationRepository.findByClassIdAndStatusIn(classId, activeStatuses);

        if (participations.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> studentIds = participations.stream()
                .map(ClassParticipation::getStudentId)
                .distinct()
                .collect(Collectors.toList());

        List<StudentProfiles> profiles = studentProfileRepository.findAllById(studentIds);
        Map<Long, StudentProfiles> profileMap = profiles.stream()
                .collect(Collectors.toMap(StudentProfiles::getId, Function.identity()));

        return participations.stream().map(p -> {
            StudentProfiles profile = profileMap.get(p.getStudentId());
            String name = (profile != null) ? profile.getFullName() : "Unknown";
            String avatar = (profile != null) ? profile.getAvatar() : null;
            String school = (profile != null) ? profile.getSchoolName() : "";
            String disc = (profile != null) ? profile.getLatestDiscType() : "";
            LocalDate dob = (profile != null) ? profile.getDateOfBirth() : null;
            boolean isHot = (p.getLeadStatus() == LeadStatus.POTENTIAL || p.getLeadStatus() == LeadStatus.CONTACTED);

            return StudentCardResponse.builder()
                    .studentId(p.getStudentId())
                    .fullName(name)
                    .avatar(avatar)
                    .grade(calculateGradeFromDob(dob))
                    .schoolName(school)
                    .discType(disc)
                    .leadStatus(p.getLeadStatus() != null ? p.getLeadStatus().name() : "NEW")
                    .attendanceStatus(p.getStatus().name())
                    .isHotLead(isHot)
                    .build();
        }).collect(Collectors.toList());
    }

    // =========================================================================
    // API AI ADVISOR
    // =========================================================================
    @Override
    public AIAdvisorResponse getAIAdvice(Long classId, Long coachingSessionId, AIAdvisorRequest request, Long currentUserId) {
        // [SECURE] Validate quyền sở hữu (Hỗ trợ cả 2 trường hợp)
        this.validateAccess(classId, coachingSessionId, currentUserId);

        // 1. Lấy dữ liệu Insight
        ClassInsightResponse insights = (classId != null)
                ? getClassInsights(classId, currentUserId) // Hàm này đã check rồi, nhưng check lại cũng không sao
                : getCoachingInsights(coachingSessionId, currentUserId);

        // --- CHECK LOẠI LỚP & LẤY SERVICE INFO ---
        String serviceDescription = "";
        String classTopic = insights.getClassInfo().getSessionTopic();

        if (classId != null) {
            ClassEntity clazz = classRepository.findById(classId).orElseThrow();
            String typeCode = "UNKNOWN";
            if (clazz.getClassTypeId() != null) {
                var typeOpt = classTypeRepository.findById(clazz.getClassTypeId());
                if (typeOpt.isPresent()) {
                    typeCode = typeOpt.get().getCode().name();
                }
            }

            if ("WORKSHOP".equalsIgnoreCase(typeCode)) {
                return AIAdvisorResponse.builder()
                        .suggestionContent("Tính năng AI Advisor chỉ hỗ trợ cho các Lớp học chuyên sâu (Class) và Coaching 1-1. Workshop chỉ hiển thị thống kê.")
                        .isCached(true)
                        .build();
            }

            if (clazz.getServiceId() != null) {
                var serviceOpt = serviceRepository.findById(clazz.getServiceId());
                if (serviceOpt.isPresent()) {
                    serviceDescription = serviceOpt.get().getDescription();
                    if (classTopic == null || classTopic.equals("Nội dung đang cập nhật")) {
                        classTopic = serviceOpt.get().getName();
                    }
                }
            }
        }

        insights.getClassInfo().setSessionTopic(classTopic + " (Mô tả gốc: " + serviceDescription + ")");

        // 2. Gọi AI Service
        return aiAdvisorService.getAdvice(classId, coachingSessionId, insights, request);
    }

    // =========================================================================
    // API XEM PROFILE & LOGS
    // =========================================================================
    @Override
    public OrientationProfileResponse getOrientationProfile(Long classId, Long coachingSessionId, Long studentId, Long currentUserId) {
        // [SECURE] Validate quyền sở hữu Lớp (Nếu có classId)
        // Lưu ý: Nếu trong tương lai có thêm coachingSessionId ở param này, nhớ truyền vào hàm validateAccess
        if (classId != null) {
            this.validateAccess(classId, null, currentUserId);
        }

        // 1. Lấy thông tin học viên
        StudentProfiles student = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Học viên không tồn tại"));

        // 2. Lấy Logs (Ghi chú)
        List<StudentClassNote> notes = studentClassNoteRepository.findVisibleNotes(studentId, currentUserId);

        // B1: Gom list ID tác giả
        Set<Long> authorIds = notes.stream()
                .map(StudentClassNote::getAuthorId)
                .collect(Collectors.toSet());

        Map<Long, String> authorNameMap = new HashMap<>();

        if (!authorIds.isEmpty()) {
            List<User> users = userService.findAllById(new ArrayList<>(authorIds));
            Map<Long, String> emailMap = users.stream()
                    .collect(Collectors.toMap(User::getId, User::getEmail));
            authorNameMap.putAll(emailMap);

            try {
                var instructors = instructorProfileRepository.findByUserIdIn(authorIds);
                for (var instr : instructors) {
                    if (instr.getUser() != null) {
                        authorNameMap.put(instr.getUser().getId(), instr.getFullName());
                    }
                }
            } catch (Exception e) {
                // Ignore error
            }
        }

        // 3. Map sang DTO
        List<OrientationProfileResponse.JourneyLogDto> logsDto = notes.stream().map(note -> {
            String classType = (note.getCoachingSessionId() != null) ? "COACHING_1_1" : "WORKSHOP/CLASS";
            String authorName = authorNameMap.getOrDefault(note.getAuthorId(), "Unknown Author");

            return OrientationProfileResponse.JourneyLogDto.builder()
                    .id(note.getId())
                    .date(note.getCreatedAt())
                    .classType(classType)
                    .noteType(note.getNoteType())
                    .note(note.getContent())
                    .author(authorName)
                    .isPrivate(note.getIsPrivate())
                    .build();
        }).collect(Collectors.toList());

        return OrientationProfileResponse.builder()
                .studentInfo(OrientationProfileResponse.StudentInfo.builder()
                        .name(student.getFullName())
                        .grade(calculateGradeFromDob(student.getDateOfBirth()))
                        .school(student.getSchoolName())
                        .avatar(student.getAvatar())
                        .build())
                .psychResults(OrientationProfileResponse.PsychResults.builder()
                        .disc(student.getLatestDiscType())
                        .hollandCode(null)
                        .build())
                .journeyLogs(logsDto)
                .build();
    }

    // =========================================================================
    // API 4.2: TẠO GHI CHÚ MỚI (NOTE)
    // =========================================================================
    @Override
    @Transactional
    public void createStudentNote(Long classId, Long coachingSessionId, Long studentId, CreateNoteRequest request, Long currentUserId) {
        // [SECURE] Validate quyền sở hữu (Chặn ngay việc ghi note vào lớp người khác)
        this.validateAccess(classId, coachingSessionId, currentUserId);

        // Validation cơ bản
        if (request.getContent() == null || request.getContent().isBlank()) {
            throw new RuntimeException("Nội dung ghi chú không được để trống");
        }

        StudentClassNote note = new StudentClassNote();
        note.setStudentId(studentId);
        note.setAuthorId(currentUserId);

        if (classId != null) {
            note.setClassId(classId);
        } else if (coachingSessionId != null) {
            note.setCoachingSessionId(coachingSessionId);
        } else {
            throw new RuntimeException("Phải cung cấp classId hoặc coachingSessionId");
        }

        note.setContent(request.getContent());
        note.setNoteType(request.getNoteType());

        if (note.getNoteType() == null) {
            if (classId != null) note.setNoteType("SALES_LEAD");
            else note.setNoteType("PEDAGOGICAL");
        }

        note.setIsPrivate(request.getIsPrivate() != null ? request.getIsPrivate() : true);
        note.setCreatedAt(LocalDateTime.now());
        note.setUpdatedAt(LocalDateTime.now());

        studentClassNoteRepository.save(note);
    }

    // --- HELPER METHODS CŨ (GIỮ NGUYÊN) ---
    private ClassInsightResponse.ClassInfo buildClassInfo(Long id, String name, String type, String topic, int current, int total) {
        return ClassInsightResponse.ClassInfo.builder()
                .id(id)
                .name(name)
                .type(type)
                .sessionTopic(topic != null ? topic : "Nội dung đang cập nhật")
                .currentSession(current)
                .totalSessions(total)
                .build();
    }

    private ClassInsightResponse.Demographics calculateDemographics(List<StudentProfiles> students) {
        int total = students.size();
        Map<String, Double> distribution = new HashMap<>();

        if (total > 0) {
            Map<String, Long> countByGrade = students.stream()
                    .map(s -> calculateGradeFromDob(s.getDateOfBirth()))
                    .collect(Collectors.groupingBy(g -> g, Collectors.counting()));

            countByGrade.forEach((grade, count) -> {
                double percentage = (count * 100.0) / total;
                distribution.put(grade, Math.round(percentage * 10.0) / 10.0);
            });
        }

        return ClassInsightResponse.Demographics.builder()
                .totalParticipants(total)
                .gradeDistribution(distribution)
                .build();
    }

    private ClassInsightResponse.PsychometricStats calculateDiscStats(List<StudentProfiles> students) {
        int total = students.size();
        Map<String, Double> distribution = new HashMap<>();
        String dominant = "N/A";

        if (total > 0) {
            Map<String, Long> countByType = students.stream()
                    .filter(s -> s.getLatestDiscType() != null && !s.getLatestDiscType().isEmpty())
                    .map(s -> s.getLatestDiscType().substring(0, 1).toUpperCase())
                    .collect(Collectors.groupingBy(t -> t, Collectors.counting()));

            countByType.forEach((type, count) -> {
                double percentage = (count * 100.0) / total;
                distribution.put(type, Math.round(percentage * 10.0) / 10.0);
            });

            dominant = countByType.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("N/A");
        }

        return ClassInsightResponse.PsychometricStats.builder()
                .dominantDisc(dominant)
                .discDistribution(distribution)
                .build();
    }

    private ClassInsightResponse.ConversionMetrics calculateConversionMetrics(List<ClassParticipation> participants) {
        if (participants == null || participants.isEmpty()) {
            return ClassInsightResponse.ConversionMetrics.builder()
                    .hotLeadsCount(0)
                    .conversionProbability("LOW")
                    .build();
        }

        long hotLeads = participants.stream()
                .filter(p -> p.getLeadStatus() != null &&
                        (p.getLeadStatus() == LeadStatus.POTENTIAL || p.getLeadStatus() == LeadStatus.CONTACTED))
                .count();

        String probability = "LOW";
        double hotRate = (double) hotLeads / participants.size();

        if (hotRate >= 0.5) probability = "HIGH";
        else if (hotRate >= 0.2) probability = "MEDIUM";

        return ClassInsightResponse.ConversionMetrics.builder()
                .hotLeadsCount((int) hotLeads)
                .conversionProbability(probability)
                .build();
    }

    private String calculateGradeFromDob(LocalDate dob) {
        if (dob == null) return "UNKNOWN";
        int currentYear = LocalDate.now().getYear();
        int birthYear = dob.getYear();
        int age = currentYear - birthYear;

        if (age == 14) return "GRADE_9";
        if (age == 15) return "GRADE_10";
        if (age == 16) return "GRADE_11";
        if (age == 17) return "GRADE_12";
        if (age >= 18) return "UNIVERSITY";

        return "OTHER";
    }

    private boolean isWorkshopOrPublic(String type) {
        return "WORKSHOP".equalsIgnoreCase(type) || "CLASS".equalsIgnoreCase(type);
    }

    @Override
    public List<TeachingSlotResponse> getInstructorSchedule(Long instructorId, LocalDate fromDate, LocalDate toDate) {
        // [LOG 1] Kiểm tra đầu vào
        log.info("getInstructorSchedule START - InstructorID: {}, From: {}, To: {}", instructorId, fromDate, toDate);

        List<TeachingSlotResponse> schedule = new ArrayList<>();

        LocalDateTime startPeriod = fromDate.atStartOfDay();
        LocalDateTime endPeriod = toDate.atTime(23, 59, 59);

        // [LOG 2] Kiểm tra thời gian sau khi convert (Để debug lỗi timezone)
        log.info("Querying DB with Range: {} => {}", startPeriod, endPeriod);

        // =================================================================
        // A. LẤY COACHING SLOTS
        // =================================================================
        List<CoachingSlot> coachingSlots = coachingSlotRepository.findByInstructorAndDateRange(
                instructorProfileRepository.findByUserId(instructorId).get().getId(), startPeriod, endPeriod
        );

        // [LOG 3] Kết quả query Coaching
        log.info("Found {} coaching slots for Instructor ID {}", coachingSlots.size(), instructorId);

        for (CoachingSlot slot : coachingSlots) {
            var sessionOpt = coachingSessionRepository.findById(slot.getSessionId());

            String title = "Coaching 1-1";
            String studentName = "Học viên";
            Long sessionId = slot.getSessionId();

            if (sessionOpt.isPresent()) {
                CoachingSession session = sessionOpt.get();
                title = session.getTitle();

                var studentOpt = studentProfileRepository.findById(session.getStudentId());
                if (studentOpt.isPresent()) {
                    studentName = studentOpt.get().getFullName();
                }
            } else {
                // [LOG 4] Warning nếu data không đồng bộ (Có slot mà mất session)
                log.warn("Coaching Slot ID {} has invalid Session ID {}", slot.getId(), slot.getSessionId());
            }

            schedule.add(TeachingSlotResponse.builder()
                    .id(sessionId)
                    .subId(slot.getId())
                    .type("COACHING")
                    .title(title)
                    .startTime(slot.getStartTime())
                    .endTime(slot.getEndTime())
                    .status(slot.getStatus())
                    .location(slot.getMeetingLink())
                    .subtitle("HV: " + studentName)
                    .dashboardUrl("/coaching-sessions/" + sessionId + "/dashboard")
                    .build());
        }

        // =================================================================
        // B. LẤY LỊCH LỚP HỌC
        // =================================================================
        List<ClassSchedule> classSchedules = classScheduleRepository.findByInstructorAndDateRange(
                instructorProfileRepository.findByUserId(instructorId).get().getId(), startPeriod, endPeriod
        );

        // [LOG 5] Kết quả query Class
        log.info("Found {} class schedules for Instructor ID {}", classSchedules.size(), instructorId);

        for (ClassSchedule slot : classSchedules) {
            var classOpt = classRepository.findById(slot.getClassId());

            String classTitle = "Lớp học";
            String typeCode = "CLASS";
            int enrollment = 0;
            Long classId = slot.getClassId();

            if (classOpt.isPresent()) {
                ClassEntity clazz = classOpt.get();
                classTitle = clazz.getTitle();
                enrollment = clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 0;

                if (clazz.getClassTypeId() != null) {
                    var typeOpt = classTypeRepository.findById(clazz.getClassTypeId());
                    if (typeOpt.isPresent()) {
                        typeCode = typeOpt.get().getCode().name();
                    }
                }
            } else {
                // [LOG 6] Warning data rác
                log.warn("Class Schedule ID {} points to non-existent Class ID {}", slot.getId(), slot.getClassId());
            }

            schedule.add(TeachingSlotResponse.builder()
                    .id(classId)
                    .subId(slot.getId())
                    .type(typeCode)
                    .title(classTitle)
                    .startTime(slot.getStartTime())
                    .endTime(slot.getEndTime())
                    .status(slot.getIsCompleted() ? "COMPLETED" : "UPCOMING")
                    .location(slot.getMeetingUrl())
                    .subtitle("Sĩ số: " + enrollment)
                    .dashboardUrl("/classes/" + classId + "/dashboard")
                    .build());
        }

        schedule.sort(Comparator.comparing(TeachingSlotResponse::getStartTime));

        // [LOG 7] Tổng kết
        log.info("getInstructorSchedule END - Returning total {} items", schedule.size());

        return schedule;
    }

    @Override
    public List<StudentCardResponse> getCoachingParticipants(Long sessionId, Long currentUserId) {
        // 1. Validate quyền (Dùng lại hàm cũ)
        this.validateAccess(null, sessionId, currentUserId);

        // 2. Lấy Session
        CoachingSession session = coachingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session không tồn tại"));

        // 3. Lấy thông tin học viên
        StudentProfiles student = studentProfileRepository.findByUserId(session.getStudentId())
                .orElse(null);

        if (student == null) return Collections.emptyList();

        // 4. Map sang StudentCardResponse (Giả lập list 1 phần tử)
        return Collections.singletonList(StudentCardResponse.builder()
                .studentId(student.getId())
                .fullName(student.getFullName())
                .avatar(student.getAvatar())
                .grade(calculateGradeFromDob(student.getDateOfBirth()))
                .schoolName(student.getSchoolName())
                .discType(student.getLatestDiscType())
                .leadStatus("POTENTIAL") // Coaching thì thường là đã chốt hoặc tiềm năng cao
                .attendanceStatus("PRESENT")
                .isHotLead(true)
                .build());
    }
}