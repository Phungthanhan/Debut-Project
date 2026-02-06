package org.example.goalinproject.enrollment.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.enrollment.enums.*;
import org.example.goalinproject.enrollment.dto.request.BookingRequest;
import org.example.goalinproject.enrollment.dto.request.ConsultationRequestModel;
import org.example.goalinproject.enrollment.dto.response.*;
import org.example.goalinproject.enrollment.repository.*;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.example.goalinproject.enrollment.service.VnPayService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.dto.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.VoucherValidateResult;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.repository.SlotLockRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
// ❌ Đã xóa import SecurityUtil
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    // Các Repository
    private final EnrollmentServiceRepository serviceRepository;
    private final EnrollmentClassRepository classRepository;
    private final EnrollmentTransactionRepository transactionRepository;
    private final SlotLockRepository slotLockRepository;
    private final EnrollmentClassParticipationRepository participationRepository;
    private final StudentProfileRepository studentRepository;
    private final EnrollmentScheduleRepository scheduleRepository;
    private final ConsultationRequestRepository consultationRepository;
    private final RefundRequestRepository refundRepository;

    // Service VNPAY & Promotion
    private final VnPayService vnPayService;
    private final PromotionService promotionService;

    // In-memory Rate Limiter (Chống Spam)
    private final Map<Long, Long> bookingRateLimit = new ConcurrentHashMap<>();

    // ========================================================================
    // 1. API LẤY DANH SÁCH GÓI (PACKAGES) - Logic giữ nguyên
    // ========================================================================
    @Override
    public Page<PackageResponse> getPackages(int page, int limit, String typeCode, String search) {
        if (page < 1) page = 1;
        Pageable pageable = PageRequest.of(page - 1, limit);
        return serviceRepository.searchPackages(typeCode, search, pageable)
                .map(this::mapToPackageResponse);
    }

    private PackageResponse mapToPackageResponse(ServiceEntity entity) {
        return PackageResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .price(entity.getDefaultPrice())
                .description(entity.getDescription())
                .targetStudentCount(entity.getTargetStudentCount())
                .classTypeName(entity.getClassType() != null ? entity.getClassType().getName() : "N/A")
                .isPopular(false)
                .build();
    }

    // ========================================================================
    // 2. API TẠO BOOKING (ĐÃ SỬA: NHẬN USER TỪ CONTROLLER)
    // ========================================================================
    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request, User currentUser, String clientIp) {
        // [A] Validate Input
        if (request.getClassId() == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        // [B] Validate User (Được inject từ Controller)
        if (currentUser == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        Long userId = currentUser.getId(); // 🔥 Dùng ID trực tiếp từ User object

        // Rate Limit Check
        long currentTime = System.currentTimeMillis();
        if (bookingRateLimit.containsKey(userId)) {
            long lastTime = bookingRateLimit.get(userId);
            if (currentTime - lastTime < 3000) {
                throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
            }
        }
        bookingRateLimit.put(userId, currentTime);

        // Tìm Profile Học viên
        StudentProfiles student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // [C] Lấy Class & Service (Package)
        ClassEntity clazz = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        ServiceEntity parentPackage = clazz.getService();
        if (parentPackage == null) {
            throw new AppException(ErrorCode.RESOURCE_NOT_FOUND);
        }

        // [D] Check Slot
        long confirmed = participationRepository.countConfirmedParticipants(clazz.getId());
        long locked = slotLockRepository.countByTeachingClassIdAndExpiredAtAfter(clazz.getId(), LocalDateTime.now());

        if (confirmed + locked >= clazz.getTargetStudentCount()) {
            throw new AppException(ErrorCode.CLASS_IS_FULL);
        }

        if (participationRepository.existsByStudentIdAndTeachingClassId(student.getId(), clazz.getId())) {
            throw new AppException(ErrorCode.ALREADY_ENROLLED);
        }

        // [E] Tính toán giá
        BigDecimal originalPrice = parentPackage.getDefaultPrice();
        BigDecimal finalAmount = originalPrice;

        // 1. Voucher
        if (request.getVoucherCode() != null && !request.getVoucherCode().isEmpty()) {
            try {
                VoucherValidateResult vRes = promotionService.validateVoucher(request.getVoucherCode(), originalPrice);
                if (vRes.isValid()) {
                    finalAmount = finalAmount.subtract(vRes.getDiscountAmount());
                } else {
                    throw new AppException(ErrorCode.INVALID_VOUCHER);
                }
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage());
            }
        }

        // 2. Referral
        if (request.getReferralCode() != null && !request.getReferralCode().isEmpty()) {
            try {
                ReferralValidateResult rRes = promotionService.validateReferral(request.getReferralCode(), userId);
                if (rRes.isValid()) {
                    finalAmount = finalAmount.subtract(rRes.getDiscountAmount());
                }
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage());
            }
        }

        // 3. Chốt không âm
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            finalAmount = BigDecimal.ZERO;
        }

        // [F] Tạo Slot Lock
        SlotLock lock = SlotLock.builder()
                .teachingClass(clazz)
                .student(student)
                .lockType(LockType.REGISTER)
                .expiredAt(LocalDateTime.now().plusMinutes(15))
                .build();
        slotLockRepository.save(lock);

        // [G] Lưu Transaction
        String txnRef = "ORD-" + System.currentTimeMillis() + "-" + userId;

        PaymentTransaction txn = PaymentTransaction.builder()
                .student(student)
                .teachingClass(clazz)
                .txnRef(txnRef)
                .amount(originalPrice)
                .finalAmount(finalAmount)
                .transactionType(TransactionType.CLASS)
                .status(PaymentStatus.PENDING)
                .paymentMethod("VNPAY")
                .build();

        transactionRepository.save(txn);

        // [H] Tạo link VNPAY
        String paymentUrl = vnPayService.createPaymentUrl(finalAmount.longValue(), txnRef, clientIp);

        return BookingResponse.builder()
                .transactionId(txn.getId())
                .finalAmount(finalAmount)
                .paymentUrl(paymentUrl)
                .build();
    }

    // =================================================================
    // 3. XỬ LÝ CALLBACK TỪ VNPAY (Public - Không cần User)
    // =================================================================
    @Override
    @Transactional
    public void handlePaymentCallback(HttpServletRequest request) {
        // A. Lấy tham số
        String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
        String vnp_TxnRef = request.getParameter("vnp_TxnRef");

        // B. Tìm giao dịch
        PaymentTransaction txn = transactionRepository.findByTxnRef(vnp_TxnRef)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // C. Check Idempotency
        if (txn.getStatus() == PaymentStatus.PAID || txn.getStatus() == PaymentStatus.FAILED) {
            return;
        }

        // D. Xử lý kết quả
        if ("00".equals(vnp_ResponseCode)) {
            // SUCCESS
            txn.setStatus(PaymentStatus.PAID);
            txn.setPaymentTime(LocalDateTime.now());
            transactionRepository.save(txn);

            if (!participationRepository.existsByStudentIdAndTeachingClassId(
                    txn.getStudent().getId(), txn.getTeachingClass().getId())) {

                ClassParticipation participation = new ClassParticipation();
                participation.setStudent(txn.getStudent());
                participation.setTeachingClass(txn.getTeachingClass());
                participation.setStatus(ParticipationStatus.REGISTERED);
                participationRepository.save(participation);
            }

            slotLockRepository.deleteByStudentIdAndTeachingClassId(
                    txn.getStudent().getId(),
                    txn.getTeachingClass().getId()
            );

        } else {
            // FAILED
            txn.setStatus(PaymentStatus.FAILED);
            transactionRepository.save(txn);
            slotLockRepository.deleteByStudentIdAndTeachingClassId(
                    txn.getStudent().getId(),
                    txn.getTeachingClass().getId()
            );
        }
    }

    @Override
    @Transactional
    public VnPayIpnResponse processVnPayIPN(HttpServletRequest request) {
        try {
            if (!vnPayService.validateSignature(request)) {
                return new VnPayIpnResponse("97", "Invalid Checksum");
            }

            String vnp_TxnRef = request.getParameter("vnp_TxnRef");
            String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
            String vnp_Amount = request.getParameter("vnp_Amount");

            PaymentTransaction txn = transactionRepository.findByTxnRef(vnp_TxnRef).orElse(null);

            if (txn == null) return new VnPayIpnResponse("01", "Order not found");

            long vnpAmount = Long.parseLong(vnp_Amount) / 100;
            if (vnpAmount != txn.getFinalAmount().longValue()) {
                return new VnPayIpnResponse("04", "Invalid Amount");
            }

            if (txn.getStatus() == PaymentStatus.PAID) {
                return new VnPayIpnResponse("02", "Order already confirmed");
            }

            if ("00".equals(vnp_ResponseCode)) {
                ClassEntity clazz = txn.getTeachingClass();
                long currentConfirmed = participationRepository.countConfirmedParticipants(clazz.getId());

                if (currentConfirmed >= clazz.getTargetStudentCount()) {
                    txn.setStatus(PaymentStatus.REFUND_NEEDED);
                    txn.setPaymentTime(LocalDateTime.now());
                    transactionRepository.save(txn);
                    return new VnPayIpnResponse("00", "Confirm Success (Refund Needed)");
                }

                txn.setStatus(PaymentStatus.PAID);
                txn.setPaymentTime(LocalDateTime.now());
                transactionRepository.save(txn);

                ClassParticipation participation = new ClassParticipation();
                participation.setStudent(txn.getStudent());
                participation.setTeachingClass(txn.getTeachingClass());
                participation.setStatus(ParticipationStatus.REGISTERED);
                participationRepository.save(participation);

                slotLockRepository.deleteByStudentIdAndTeachingClassId(
                        txn.getStudent().getId(), txn.getTeachingClass().getId());
            } else {
                txn.setStatus(PaymentStatus.FAILED);
                transactionRepository.save(txn);
                slotLockRepository.deleteByStudentIdAndTeachingClassId(
                        txn.getStudent().getId(), txn.getTeachingClass().getId());
            }

            return new VnPayIpnResponse("00", "Confirm Success");

        } catch (Exception e) {
            return new VnPayIpnResponse("99", "Unknown Error");
        }
    }

    // =================================================================
    // 4. CÁC API KHÁC (ĐÃ SỬA NHẬN USER)
    // =================================================================

    @Override
    public PackageDetailResponse getPackageDetail(Long packageId) {
        ServiceEntity pkg = serviceRepository.findById(packageId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        List<ClassResponse> classes = classRepository.findByServiceIdAndStatus(packageId, ClassStatus.OPEN)
                .stream().map(this::mapToClassResponse).toList();

        return PackageDetailResponse.builder()
                .id(pkg.getId())
                .name(pkg.getName())
                .description(pkg.getDescription())
                .price(pkg.getDefaultPrice())
                .targetStudentCount(pkg.getTargetStudentCount())
                .classTypeName(pkg.getClassType() != null ? pkg.getClassType().getName() : "")
                .availableClasses(classes)
                .build();
    }

    @Override
    public Page<ClassResponse> getClasses(Long serviceId, Long instructorId, String statusStr, int page, int limit) {
        String statusParam = statusStr != null ? statusStr.toUpperCase() : "OPEN";
        Pageable pageable = PageRequest.of(page - 1, limit);
        return classRepository.searchClasses(serviceId, instructorId, statusParam, pageable)
                .map(this::mapToClassResponse);
    }

    private ClassResponse mapToClassResponse(ClassEntity tc) {
        var firstSession = scheduleRepository.findFirstSession(tc.getId()).orElse(null);
        LocalDateTime startDate = null;
        String scheduleTime = "Đang cập nhật";

        if (firstSession != null) {
            startDate = firstSession.getStartTime();
            String startStr = String.format("%02d:%02d", firstSession.getStartTime().getHour(), firstSession.getStartTime().getMinute());
            String endStr = String.format("%02d:%02d", firstSession.getEndTime().getHour(), firstSession.getEndTime().getMinute());
            scheduleTime = startStr + " - " + endStr;
        }

        long enrolled = participationRepository.countConfirmedParticipants(tc.getId());
        BigDecimal displayPrice = tc.getService() != null ? tc.getService().getDefaultPrice() : BigDecimal.ZERO;

        return ClassResponse.builder()
                .id(tc.getId())
                .title(tc.getTitle())
                .thumbnail(tc.getThumbnail())
                .price(displayPrice)
                .status(tc.getStatus().name())
                .instructorId(tc.getInstructor() != null ? tc.getInstructor().getId() : null)
                .instructorName(tc.getInstructor() != null ? tc.getInstructor().getFullName() : "N/A")
                .instructorAvatar(tc.getInstructor() != null ? tc.getInstructor().getAvatar() : null)
                .startDate(startDate)
                .scheduleTime(scheduleTime)
                .capacity(tc.getTargetStudentCount())
                .enrolledCount((int) enrolled)
                .remainingSlots(tc.getTargetStudentCount() - (int) enrolled)
                .build();
    }

    @Override
    public ClassDetailResponse getClassDetail(Long classId) {
        ClassEntity tc = classRepository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        ClassResponse basicInfo = mapToClassResponse(tc);

        List<ClassDetailResponse.ScheduleDto> schedules = scheduleRepository.findByTeachingClassIdOrderByStartTimeAsc(classId)
                .stream().map(s -> ClassDetailResponse.ScheduleDto.builder()
                        .id(s.getId())
                        .startTime(s.getStartTime())
                        .endTime(s.getEndTime())
                        .content(s.getRecapContent())
                        .build()).toList();

        return ClassDetailResponse.builder()
                .basicInfo(basicInfo)
                .description(tc.getDescription())
                .schedules(schedules)
                .build();
    }

    @Override
    public Page<Object> getMyBookings(int page, int limit) {
        return Page.empty();
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId, String reason, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);
        Long userId = currentUser.getId();

        PaymentTransaction txn = transactionRepository.findById(bookingId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (!txn.getStudent().getUser().getId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        if (txn.getStatus() == PaymentStatus.PENDING) {
            txn.setStatus(PaymentStatus.FAILED);
            slotLockRepository.deleteByStudentIdAndTeachingClassId(txn.getStudent().getId(), txn.getTeachingClass().getId());
            transactionRepository.save(txn);
        } else if (txn.getStatus() == PaymentStatus.PAID) {
            RefundRequest req = RefundRequest.builder()
                    .transaction(txn)
                    .amount(txn.getAmount())
                    .reason(reason)
                    .build();
            refundRepository.save(req);
        } else {
            throw new AppException(ErrorCode.CANNOT_CANCEL);
        }
    }

    @Override
    public Page<MyClassResponse> getMyClasses(int page, int limit, String statusStr, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);
        Long userId = currentUser.getId();

        StudentProfiles student = studentRepository.findByUserId(userId).orElseThrow();
        Pageable pageable = PageRequest.of(page - 1, limit);
        String dbStatus = statusStr != null && !statusStr.isEmpty() ? statusStr.toUpperCase() : null;

        return participationRepository.findMyClasses(student.getId(), dbStatus, pageable)
                .map(p -> {
                    ClassEntity tc = p.getTeachingClass();
                    LocalDateTime start = scheduleRepository.findStartDateByClassId(tc.getId());
                    LocalDateTime end = scheduleRepository.findEndDateByClassId(tc.getId());
                    LocalDateTime nextSession = scheduleRepository.findNextSession(tc.getId(), LocalDateTime.now()).orElse(null);
                    int progress = (p.getStatus() == ParticipationStatus.COMPLETED) ? 100 : 0;

                    return MyClassResponse.builder()
                            .classId(tc.getId())
                            .title(tc.getTitle())
                            .thumbnail(tc.getThumbnail())
                            .instructorName(tc.getInstructor() != null ? tc.getInstructor().getFullName() : "Đang cập nhật")
                            .startTime(start != null ? start : LocalDateTime.now().plusDays(7))
                            .endTime(end)
                            .nextSession(nextSession)
                            .participationStatus(p.getStatus().name())
                            .progressPercent(progress)
                            .isRated(false)
                            .build();
                });
    }

    @Override
    public Map<String, Object> getJoinInfo(Long classId, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);
        Long userId = currentUser.getId();

        StudentProfiles student = studentRepository.findByUserId(userId).orElseThrow();

        var participation = participationRepository.findByStudentIdAndTeachingClassIdAndStatusIn(
                student.getId(), classId, List.of(ParticipationStatus.REGISTERED, ParticipationStatus.STUDYING)
        ).orElseThrow(() -> new AppException(ErrorCode.ACCESS_DENIED));

        return Map.of(
                "class_id", classId,
                "meeting_url", "https://meet.google.com/demo-link",
                "materials_url", "https://drive.google.com/demo-folder"
        );
    }

    @Override
    public void createConsultationRequest(ConsultationRequestModel req, User currentUser) {
        ConsultationRequest entity = ConsultationRequest.builder()
                .fullName(req.getFullName())
                .phoneNumber(req.getPhoneNumber())
                .email(req.getEmail())
                .content(req.getContent())
                .preferredTime(req.getPreferredTime())
                .build();

        // Nếu user đã login thì link vào profile student
        if (currentUser != null) {
            try {
                studentRepository.findByUserId(currentUser.getId()).ifPresent(entity::setStudent);
            } catch (Exception e) {}
        }

        if (req.getServiceId() != null) {
            serviceRepository.findById(req.getServiceId()).ifPresent(entity::setService);
        }
        consultationRepository.save(entity);
    }

    @Override
    public Page<ConsultationRequest> getMyConsultationRequests(int page, int limit) {
        // Hàm này logic cũ dùng SecurityUtil, nhưng trong Controller chưa thấy gọi.
        // Tạm thời để null hoặc refactor sau nếu cần.
        return Page.empty();
    }
}