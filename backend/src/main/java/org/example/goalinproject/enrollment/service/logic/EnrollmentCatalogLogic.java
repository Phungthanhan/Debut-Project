// backend/src/main/java/org/example/goalinproject/enrollment/service/logic/EnrollmentCatalogLogic.java
package org.example.goalinproject.enrollment.service.logic;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.enrollment.enums.EClassType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.dto.response.*;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.ParticipationStatus; // 🔥 Đã fix lỗi missing import
import org.example.goalinproject.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class EnrollmentCatalogLogic {

    private final ServiceRepository serviceRepository;
    private final ClassRepository classRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final WorkshopProposalRepository workshopProposalRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final CoachingPathwayRepository coachingPathwayRepository; // 🔥 Inject thêm Repo này
    private final ClassTypeRepository classTypeRepository;

    // 1. LẤY DANH SÁCH GÓI
    // 1. LẤY DANH SÁCH GÓI (Đã vá lỗi hiển thị sự kiện quá hạn)
    public Page<PackageResponse> getPackages(int page, int limit, String typeCode, String search) {
        if (page < 1) page = 1;
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<ServiceQueryResult> resultPage = serviceRepository.searchPackages(typeCode, search, pageable);

        List<PackageResponse> activePackages = resultPage.stream()
                .map(this::mapToPackageResponse)
                .filter(pkg -> {
                    if (pkg.getClassTypeCode() != null && "WORKSHOP".equals(pkg.getClassTypeCode().name())) {
                        List<ClassEntity> classes = classRepository.findAvailableClassesByService(
                                pkg.getId(), ClassStatus.OPEN, LocalDateTime.now());

                        if (classes.isEmpty()) return false;
                        ClassSchedule schedule = classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(classes.get(0).getId()).orElse(null);
                        if (schedule != null && schedule.getStartTime() != null && schedule.getStartTime().isBefore(LocalDateTime.now())) {
                            return false; // Thời gian sự kiện đã ở trong quá khứ -> Ẩn
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());

        return new org.springframework.data.domain.PageImpl<>(activePackages, pageable, resultPage.getTotalElements());
    }

    // Trong file EnrollmentCatalogLogic.java
    // Trong file: EnrollmentCatalogLogic.java
    private PackageResponse mapToPackageResponse(ServiceQueryResult queryResult) {
        ServiceEntity entity = queryResult.getService();
        String typeName = queryResult.getClassTypeName();

        org.example.goalinproject.enrollment.enums.EClassType classTypeCode = null;
        if (entity.getClassTypeId() != null) {
            classTypeCode = classTypeRepository.findById(entity.getClassTypeId())
                    .map(ClassType::getCode)
                    .orElse(null);
        }
        String thumbnailUrl = null;
        if (entity.getImages() != null && !entity.getImages().isEmpty()) {
            thumbnailUrl = entity.getImages().get(0);
        }

        return PackageResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .price(entity.getDefaultPrice())
                .description(entity.getDescription())
                .targetStudentCount(entity.getTargetStudentCount())
                .classTypeName(typeName != null ? typeName : "N/A")
                .classTypeCode(classTypeCode)
                .thumbnailUrl(thumbnailUrl) // 🔥 Gắn Thumbnail thật vào DTO
                .isPopular(false)
                .build();
    }

    public PackageDetailResponse getPackageDetail(Long packageId) {
        ServiceEntity pkg = serviceRepository.findById(packageId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // Lấy Top 3 Mentor hệ thống làm Social Proof
        List<ExpertProfileResponse> topMentors = instructorProfileRepository
                .findTopMentors(PageRequest.of(0, 3))
                .getContent()
                .stream().map(inst -> ExpertProfileResponse.builder()
                        .id(inst.getId())
                        .fullName(inst.getFullName())
                        .avatarUrl(inst.getAvatar())
                        .specialization(inst.getExpertise())
                        .build())
                .collect(Collectors.toList());

        List<ClassResponse> classes = classRepository.findAvailableClassesByService(
                        packageId, ClassStatus.OPEN, LocalDateTime.now())
                .stream()
                .map(this::mapToClassResponse)
                .collect(Collectors.toList());

        // XỬ LÝ AN TOÀN CHO CÁC TRƯỜNG CỦA PATHWAY & CLASS TYPE
        String thumbnailUrl = null;
        Integer totalEnrolled = 0;
        String difficultyLevel = "BEGINNER";
        String classTypeName = "N/A"; // Giá trị mặc định an toàn

        CoachingPathway pathway = coachingPathwayRepository.findById(packageId).orElse(null);
        if (pathway != null) {
            thumbnailUrl = pathway.getThumbnailUrl();
            totalEnrolled = pathway.getTotalEnrolled() != null ? pathway.getTotalEnrolled() : 0;
            if (pathway.getDifficultyLevel() != null) {
                difficultyLevel = pathway.getDifficultyLevel().name();
            }
        }

        return PackageDetailResponse.builder()
                .id(pkg.getId())
                .name(pkg.getName())
                .description(pkg.getDescription())
                .price(pkg.getDefaultPrice())
                .targetStudentCount(pkg.getTargetStudentCount())
                .classTypeName(classTypeName) // Đã fix cứng không gọi qua pkg nữa
                .thumbnailUrl(thumbnailUrl)
                .totalEnrolled(totalEnrolled)
                .difficultyLevel(difficultyLevel)
                .topMentors(topMentors)
                .availableClasses(classes)
                .build();
    }

    // 3. LẤY DANH SÁCH LỚP HỌC
    public Page<ClassResponse> getClasses(Long serviceId, Long instructorId, String statusStr, int page, int limit) {
        String statusParam = statusStr != null ? statusStr.toUpperCase() : "OPEN";
        Pageable pageable = PageRequest.of(page - 1, limit);
        return classRepository.searchClassesAvailable(serviceId, instructorId, statusParam, LocalDateTime.now(), pageable)
                .map(this::mapToClassResponse);
    }

    // 4. LẤY CHI TIẾT LỚP HỌC
    public ClassDetailResponse getClassDetail(Long classId) {
        ClassEntity tc = classRepository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));
        ClassResponse basicInfo = mapToClassResponse(tc);
        List<ClassDetailResponse.ScheduleDto> schedules = classScheduleRepository.findByClassIdOrderByStartTimeAsc(classId)
                .stream().map(s -> ClassDetailResponse.ScheduleDto.builder()
                        .id(s.getId()).startTime(s.getStartTime()).endTime(s.getEndTime()).content(s.getRecapContent()).build())
                .collect(Collectors.toList());
        return ClassDetailResponse.builder().basicInfo(basicInfo).description(tc.getDescription()).schedules(schedules).build();
    }

    // 5. LẤY CHI TIẾT WORKSHOP
    public WorkshopEnrollmentResponse getWorkshopDetailForEnrollment(Long packageId) {
        ServiceEntity service = serviceRepository.findById(packageId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // Note: Nếu bạn muốn khóa hiển thị hoàn toàn thì có thể bỏ logic ở hàm getPackages.
        // Còn ở đây là để chặn những ai có link cũ vẫn vào xem chi tiết nhưng không đăng ký được.
        List<ClassEntity> classes = classRepository.findAvailableClassesByService(
                packageId, ClassStatus.OPEN, LocalDateTime.now());

        if (classes.isEmpty()) throw new AppException(ErrorCode.CLASS_NOT_FOUND);

        ClassEntity clazz = classes.get(0);
        ClassSchedule schedule = classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(clazz.getId())
                .orElse(new ClassSchedule());

        WorkshopProposal proposal = null;
        if (clazz.getWorkshopProposalId() != null) {
            proposal = workshopProposalRepository.findById(clazz.getWorkshopProposalId()).orElse(null);
        }

        String instructorName = "Đội ngũ GoalIn";
        String instructorAvatar = null;
        String instructorBio = "Chuyên gia đào tạo";

        if (clazz.getInstructorId() != null) {
            InstructorProfile instructor = instructorProfileRepository.findById(clazz.getInstructorId()).orElse(null);
            if (instructor != null) {
                instructorName = instructor.getFullName();
                instructorAvatar = instructor.getAvatar();
                instructorBio = instructor.getExpertise();
            }
        }

        int capacity = clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 50;
        long enrolled = classParticipationRepository.countByClassIdAndStatus(clazz.getId(), ParticipationStatus.REGISTERED);
        long remaining = Math.max(0, capacity - enrolled);

        // ==========================================
        // 🔥 BỌC THÉP LOGIC: KIỂM TRA SỰ KIỆN QUÁ HẠN
        // ==========================================
        LocalDateTime startTime = schedule.getStartTime();
        boolean isExpired = startTime != null && startTime.isBefore(LocalDateTime.now());

        String displayStatus = "OPEN";
        if (isExpired) {
            displayStatus = "EXPIRED"; // Đã qua thời gian tổ chức
        } else if (remaining <= 0) {
            displayStatus = "FULL"; // Hết chỗ
        }

        return WorkshopEnrollmentResponse.builder()
                .id(service.getId())
                .classId(clazz.getId())
                .title(clazz.getTitle())
                .description(proposal != null ? proposal.getDescription() : clazz.getDescription())
                .contentDetail(proposal != null ? proposal.getOutline() : "")
                .thumbnail(clazz.getThumbnail())
                .price(clazz.getPrice())
                .startDate(schedule.getStartTime())
                .endDate(schedule.getEndTime())
                .duration(calculateDuration(schedule.getStartTime(), schedule.getEndTime()))
                .platform("Google Meet")
                .maxParticipants(capacity)
                .enrolledCount(enrolled)
                .remainingSlots(remaining)
                .status(displayStatus) // Trả về trạng thái chuẩn
                .instructorName(instructorName)
                .instructorAvatar(instructorAvatar)
                .instructorBio(instructorBio)
                .build();
    }

    // --- HELPER METHODS ---
    private ClassResponse mapToClassResponse(ClassEntity tc) {
        var firstSession = classScheduleRepository.findFirstSession(tc.getId()).orElse(null);
        LocalDateTime startDate = null;
        String scheduleTime = "Đang cập nhật";
        if (firstSession != null) {
            startDate = firstSession.getStartTime();
            scheduleTime = String.format("%02d:%02d - %02d:%02d",
                    firstSession.getStartTime().getHour(), firstSession.getStartTime().getMinute(),
                    firstSession.getEndTime().getHour(), firstSession.getEndTime().getMinute());
        }
        long enrolled = classParticipationRepository.countConfirmedParticipants(tc.getId());

        BigDecimal displayPrice = BigDecimal.ZERO;
        if (tc.getServiceId() != null) {
            ServiceEntity service = serviceRepository.findById(tc.getServiceId()).orElse(null);
            if (service != null) displayPrice = service.getDefaultPrice();
        }

        String instructorName = "N/A";
        String instructorAvatar = null;
        if (tc.getInstructorId() != null) {
            InstructorProfile instructor = instructorProfileRepository.findById(tc.getInstructorId()).orElse(null);
            if (instructor != null) {
                instructorName = instructor.getFullName();
                instructorAvatar = instructor.getAvatar();
            }
        }

        EClassType classTypeCode = null;
        if (tc.getClassTypeId() != null) {
            classTypeCode = classTypeRepository.findById(tc.getClassTypeId())
                    .map(ClassType::getCode) 
                    .orElse(null);
        }

        return ClassResponse.builder()
                .id(tc.getId())
                .title(tc.getTitle())
                .thumbnail(tc.getThumbnail())
                .price(displayPrice)
                .status(tc.getStatus().name())
                .instructorId(tc.getInstructorId())
                .instructorName(instructorName)
                .instructorAvatar(instructorAvatar)
                .startDate(startDate)
                .scheduleTime(scheduleTime)
                .capacity(tc.getTargetStudentCount())
                .enrolledCount((int) enrolled)
                .remainingSlots(tc.getTargetStudentCount() - (int) enrolled)
                .classType(classTypeCode)
                .build();
    }

    private Double calculateDuration(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return 0.0;
        long minutes = java.time.Duration.between(start, end).toMinutes();
        return Math.round((minutes / 60.0) * 10.0) / 10.0;
    }
}