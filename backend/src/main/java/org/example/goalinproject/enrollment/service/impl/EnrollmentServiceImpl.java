// backend/src/main/java/org/example/goalinproject/enrollment/service/impl/EnrollmentServiceImpl.java
package org.example.goalinproject.enrollment.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.EClassType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.dto.request.BookingRequest;
import org.example.goalinproject.enrollment.dto.request.ConsultationRequestModel;
import org.example.goalinproject.enrollment.dto.response.*;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.enrollment.repository.*;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.example.goalinproject.enrollment.service.logic.EnrollmentCatalogLogic;
import org.example.goalinproject.enrollment.service.logic.EnrollmentPaymentLogic;
import org.example.goalinproject.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    // Inject 2 "đệ tử" giải quyết nghiệp vụ nặng
    private final EnrollmentCatalogLogic catalogLogic;
    private final EnrollmentPaymentLogic paymentLogic;

    // Inject Repos cho phần Student riêng
    private final StudentProfileRepository studentRepository;
    private final ClassParticipationRepository participationRepository;
    private final ClassRepository classRepository;
    private final ClassScheduleRepository scheduleRepository;
    private final ClassTypeRepository classTypeRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final ConsultationRequestRepository consultationRepository;
    private final ServiceRepository serviceRepository;

    @Override
    public Page<PackageResponse> getPackages(int page, int limit, String typeCode, String search) {
        return catalogLogic.getPackages(page, limit, typeCode, search);
    }

    @Override
    public PackageDetailResponse getPackageDetail(Long packageId) {
        return catalogLogic.getPackageDetail(packageId);
    }

    @Override
    public Page<ClassResponse> getClasses(Long serviceId, Long instructorId, String statusStr, int page, int limit) {
        return catalogLogic.getClasses(serviceId, instructorId, statusStr, page, limit);
    }

    @Override
    public ClassDetailResponse getClassDetail(Long classId) {
        return catalogLogic.getClassDetail(classId);
    }

    @Override
    public WorkshopEnrollmentResponse getWorkshopDetailForEnrollment(Long packageId) {
        return catalogLogic.getWorkshopDetailForEnrollment(packageId);
    }

    @Override
    public BookingResponse createBooking(BookingRequest request, User currentUser, String clientIp) {
        return paymentLogic.createBooking(request, currentUser, clientIp);
    }

    @Override
    public BookingResponse createCoachingPayment(Long sessionId, User currentUser, String clientIp) {
        return paymentLogic.createCoachingPayment(sessionId, currentUser, clientIp);
    }

    @Override
    public Map<String, Object> registerFreeClass(Long classId, User currentUser) {
        return paymentLogic.registerFreeClass(classId, currentUser);
    }

    @Override
    public void cancelBooking(Long bookingId, String reason, User currentUser) {
        paymentLogic.cancelBooking(bookingId, reason, currentUser);
    }

    @Override
    public void handlePaymentCallback(HttpServletRequest request) {
        paymentLogic.handlePaymentCallback(request);
    }

    @Override
    public VnPayIpnResponse processVnPayIPN(HttpServletRequest request) {
        return paymentLogic.processVnPayIPN(request);
    }
    @Override
    public void registerWaitlist(Long classId, User currentUser) {
        paymentLogic.registerWaitlist(classId, currentUser);
    }

    // =================================================================
    // CÁC HÀM CỦA HỌC VIÊN (GIỮ NGUYÊN HOÀN TOÀN TỪ CODE CŨ CỦA BẠN)
    // =================================================================

    @Override
    public Page<MyClassResponse> getMyClasses(int page, int limit, String statusStr, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);
        StudentProfiles student = studentRepository.findByUserId(currentUser.getId()).orElseThrow();
        Pageable pageable = PageRequest.of(page - 1, limit);

        ParticipationStatus statusEnum = null;
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            try {
                statusEnum = ParticipationStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                statusEnum = null;
            }
        }

        Page<ClassParticipation> participationPage;
        if (statusEnum == null) {
            participationPage = participationRepository.findByStudentId(student.getId(), pageable);
        } else {
            participationPage = participationRepository.findByStudentIdAndStatus(student.getId(), statusEnum, pageable);
        }

        return participationPage.map(p -> {
            Long classId = p.getClassId();
            ClassEntity tc = classRepository.findById(classId).orElse(null);

            String pStatusName = p.getStatus() != null ? p.getStatus().name() : "REGISTERED";
            int pProgress = (p.getStatus() != null && p.getStatus() == ParticipationStatus.COMPLETED) ? 100 : 0;

            if (tc == null) {
                return MyClassResponse.builder()
                        .participationId(p.getId())
                        .classId(classId).title("Lớp học không tồn tại")
                        .participationStatus(pStatusName).build();
            }

            LocalDateTime start = scheduleRepository.findStartDateByClassId(tc.getId());
            LocalDateTime end = scheduleRepository.findEndDateByClassId(tc.getId());
            LocalDateTime nextSession = scheduleRepository.findNextSession(tc.getId(), LocalDateTime.now()).orElse(null);

            EClassType classTypeName = null;
            if (tc.getClassTypeId() != null) {
                classTypeName = classTypeRepository.findById(tc.getClassTypeId())
                        .map(ClassType::getCode).orElse(null);
            }

            String instructorName = "Đang cập nhật";
            if (tc.getInstructorId() != null) {
                instructorName = instructorProfileRepository.findById(tc.getInstructorId())
                        .map(InstructorProfile::getFullName).orElse("Đang cập nhật");
            }

            return MyClassResponse.builder()
                    .packageId(tc.getServiceId())
                    .participationId(p.getId())
                    .packageId(tc.getServiceId()) // 🔥 FIX: Lấy Service ID (Package ID) gán vào DTO
                    .classId(tc.getId())
                    .title(tc.getTitle())
                    .thumbnail(tc.getThumbnail())
                    .instructorName(instructorName)
                    .classTypeName(classTypeName)
                    .startTime(start != null ? start : LocalDateTime.now().plusDays(7))
                    .endTime(end)
                    .nextSession(nextSession)
                    .participationStatus(pStatusName)
                    .progressPercent(pProgress)
                    .isRated(false)
                    .build();
        });
    }

    @Override
    public Map<String, Object> getJoinInfo(Long classId, User currentUser) {
        return Map.of("message", "Please use ClassService.joinClass() instead");
    }

    @Override
    public void createConsultationRequest(ConsultationRequestModel req, User currentUser) {
        ConsultationRequest entity = ConsultationRequest.builder().fullName(req.getFullName()).phoneNumber(req.getPhoneNumber()).email(req.getEmail()).content(req.getContent()).preferredTime(req.getPreferredTime()).build();
        if (currentUser != null) studentRepository.findByUserId(currentUser.getId()).ifPresent(entity::setStudent);
        if (req.getServiceId() != null) serviceRepository.findById(req.getServiceId()).ifPresent(entity::setService);
        consultationRepository.save(entity);
    }

    @Override
    public List<ClassResponse> getAvailableClassesForReschedule(Long participationId, User currentUser) {
        // 1. Tìm bản ghi đăng ký
        ClassParticipation participation = participationRepository.findById(participationId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // 2. Tìm lớp hiện tại để lấy serviceId
        ClassEntity currentClass = classRepository.findById(participation.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));

        Long serviceId = currentClass.getServiceId();

        // 3. Sử dụng Query có sẵn trong Repo để lấy danh sách lớp CÙNG GÓI, ĐANG MỞ và CÒN HẠN ĐĂNG KÝ
        List<ClassEntity> availableClasses = classRepository.findAvailableClassesByService(
                        serviceId,
                        ClassStatus.OPEN,
                        LocalDateTime.now()
                ).stream()
                .filter(c -> !c.getId().equals(currentClass.getId())) // Bỏ qua lớp hiện tại đang học
                .filter(c -> {
                    // Kiểm tra lớp có còn chỗ trống không (Dùng @Formula)
                    int enrolled = c.getCurrentStudents() != null ? c.getCurrentStudents() : 0;
                    return c.getTargetStudentCount() == null || enrolled < c.getTargetStudentCount();
                })
                .collect(Collectors.toList());

        // 4. Trả về danh sách ClassResponse
        return availableClasses.stream().map(c -> {
            // Lấy ngày khai giảng
            LocalDateTime start = scheduleRepository.findStartDateByClassId(c.getId());

            // Xử lý thông tin giảng viên
            String instructorName = "Đang cập nhật";
            String instructorAvatar = null;
            if (c.getInstructorId() != null) {
                var instructorOpt = instructorProfileRepository.findById(c.getInstructorId());
                if (instructorOpt.isPresent()) {
                    instructorName = instructorOpt.get().getFullName();
                    instructorAvatar = instructorOpt.get().getAvatar();
                }
            }

            // Xử lý thông tin chỗ ngồi
            int enrolled = c.getCurrentStudents() != null ? c.getCurrentStudents() : 0;
            int capacity = c.getTargetStudentCount() != null ? c.getTargetStudentCount() : 0;
            int remaining = (capacity > enrolled) ? (capacity - enrolled) : 0;

            // Xử lý ClassType
            EClassType classTypeEnum = null;
            if (c.getClassTypeId() != null) {
                classTypeEnum = classTypeRepository.findById(c.getClassTypeId())
                        .map(ClassType::getCode).orElse(null);
            }

            // Build DTO trả về cho Frontend
            return ClassResponse.builder()
                    .id(c.getId())
                    .title(c.getTitle())
                    .thumbnail(c.getThumbnail())
                    .price(c.getPrice())
                    .status(c.getStatus() != null ? c.getStatus().name() : "OPEN")
                    .instructorId(c.getInstructorId())
                    .instructorName(instructorName)
                    .instructorAvatar(instructorAvatar)
                    .startDate(start)
                    .scheduleTime(c.getSchedulePattern()) // Lấy schedulePattern từ Entity
                    .capacity(capacity)
                    .enrolledCount(enrolled)
                    .remainingSlots(remaining)
                    .classType(classTypeEnum)
                    .build();
        }).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public void rescheduleClass(Long participationId, Long newClassId, User currentUser) {
        // 1. Kiểm tra User & Participation
        StudentProfiles student = studentRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        ClassParticipation participation = participationRepository.findById(participationId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // 2. Validate quyền sở hữu
        if (!participation.getStudentId().equals(student.getId())) {
            throw new AppException(ErrorCode.PERMISSION_DENIED);
        }

        // 3. Validate số lượt đổi
        if (participation.getRescheduleCount() <= 0) {
            throw new AppException(ErrorCode.ACTION_NOT_ALLOWED);
        }

        // 4. Lấy thông tin lớp cũ và kiểm tra thời gian
        ClassEntity oldClass = classRepository.findById(participation.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));

        LocalDateTime oldStart = scheduleRepository.findStartDateByClassId(oldClass.getId());
        if (oldStart != null && LocalDateTime.now().isAfter(oldStart)) {
            throw new AppException(ErrorCode.ACTION_NOT_ALLOWED);
        }

        // 5. Kiểm tra lớp mới
        ClassEntity newClass = classRepository.findById(newClassId)
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));

        LocalDateTime newStart = scheduleRepository.findStartDateByClassId(newClass.getId());
        if (newStart != null && LocalDateTime.now().isAfter(newStart)) {
            throw new AppException(ErrorCode.ACTION_NOT_ALLOWED);
        }

        // 6. Kiểm tra xem có cùng Service không
        if (!oldClass.getServiceId().equals(newClass.getServiceId())) { // Đã sửa thành getServiceId
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        // 7. Kiểm tra sức chứa của lớp mới (Dùng luôn @Formula)
        int enrolledCount = newClass.getCurrentStudents() != null ? newClass.getCurrentStudents() : 0;
        if (newClass.getTargetStudentCount() != null && enrolledCount >= newClass.getTargetStudentCount()) {
            throw new AppException(ErrorCode.CLASS_IS_FULL);
        }

        // 8. Thực thi cập nhật
        participation.setClassId(newClassId);
        participation.setRescheduleCount(participation.getRescheduleCount() - 1); // Trừ 1 lượt đổi
        participation.setUpdatedAt(LocalDateTime.now());
        participationRepository.save(participation);
    }

    @Override
    public Page<ConsultationRequest> getMyConsultationRequests(int page, int limit) {
        return Page.empty();
    }

    @Override
    public Page<Object> getMyBookings(int page, int limit) {
        return Page.empty();
    }
}