package org.example.goalinproject.enrollment.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.enrollment.enums.*;
import org.example.goalinproject.enrollment.model.request.BookingRequest;
import org.example.goalinproject.enrollment.model.request.ConsultationRequestModel;
import org.example.goalinproject.enrollment.model.response.*;
import org.example.goalinproject.enrollment.repository.*;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.example.goalinproject.enrollment.service.VnPayService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.dto.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.VoucherValidateResult;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.repository.SlotLockRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.utils.SecurityUtil;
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
                .price(entity.getDefaultPrice()) // Giá hiển thị lấy từ Service
                .description(entity.getDescription())
                .targetStudentCount(entity.getTargetStudentCount())
                .classTypeName(entity.getClassType() != null ? entity.getClassType().getName() : "N/A")
                .isPopular(false)
                .build();
    }

    // ========================================================================
    // 2. API TẠO BOOKING (CẬP NHẬT LOGIC LẤY GIÁ TỪ PACKAGE)
    // ========================================================================
    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request, String clientIp) {
        // [A] Validate Input
        if (request.getClassId() == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        // [B] Lấy User & Check Rate Limit (Chống Spam 3s)
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) throw new AppException(ErrorCode.UNAUTHORIZED);

        long currentTime = System.currentTimeMillis();
        if (bookingRateLimit.containsKey(userId)) {
            long lastTime = bookingRateLimit.get(userId);
            if (currentTime - lastTime < 3000) {
                throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
            }
        }
        bookingRateLimit.put(userId, currentTime);

        StudentProfiles student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // [C] Lấy Class & Service (Package)
        ClassEntity clazz = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // 🔥 UPDATE LOGIC: Lấy giá từ Service cha, không phải từ Class con
        ServiceEntity parentPackage = clazz.getService();
        if (parentPackage == null) {
            throw new AppException(ErrorCode.RESOURCE_NOT_FOUND); // Lớp học không thuộc gói nào
        }

        // [D] Check Slot (Concurrency Control)
        long confirmed = participationRepository.countConfirmedParticipants(clazz.getId());
        long locked = slotLockRepository.countByTeachingClassIdAndExpiredAtAfter(clazz.getId(), LocalDateTime.now());

        if (confirmed + locked >= clazz.getTargetStudentCount()) {
            throw new AppException(ErrorCode.CLASS_IS_FULL);
        }

        if (participationRepository.existsByStudentIdAndTeachingClassId(student.getId(), clazz.getId())) {
            throw new AppException(ErrorCode.ALREADY_ENROLLED);
        }

        // [E] Tính toán giá (Lấy giá gốc từ Package)
        BigDecimal originalPrice = parentPackage.getDefaultPrice(); // 🔥 SỬA: Lấy giá gói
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

        // [F] Tạo Slot Lock (15 phút)
        SlotLock lock = SlotLock.builder()
                .teachingClass(clazz)
                .student(student)
                .lockType(LockType.REGISTER)
                .expiredAt(LocalDateTime.now().plusMinutes(15))
                .build();
        slotLockRepository.save(lock);

        // [G] Lưu Transaction (PENDING)
        String txnRef = "ORD-" + System.currentTimeMillis() + "-" + userId;

        PaymentTransaction txn = PaymentTransaction.builder()
                .student(student)
                .teachingClass(clazz)
                .txnRef(txnRef)
                .amount(originalPrice)      // Giá gốc (Giá của gói)
                .finalAmount(finalAmount)   // Giá thực trả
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
    // 3. XỬ LÝ CALLBACK TỪ VNPAY (RETURN URL - QUAN TRỌNG KHI CHẠY LOCALHOST)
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

        // C. Check Idempotency (Nếu đã xử lý rồi thì thôi)
        // Tránh trường hợp IPN đã xử lý trước đó (nếu chạy trên Server thật)
        if (txn.getStatus() == PaymentStatus.PAID || txn.getStatus() == PaymentStatus.FAILED) {
            return;
        }

        // D. Xử lý kết quả
        if ("00".equals(vnp_ResponseCode)) {
            // --- THÀNH CÔNG ---

            // 1. Update Transaction
            txn.setStatus(PaymentStatus.PAID);
            txn.setPaymentTime(LocalDateTime.now());
            transactionRepository.save(txn);

            // 2. 🔥 TẠO CLASS PARTICIPATION (ĐÂY LÀ BƯỚC BỊ THIẾU)
            // Kiểm tra xem đã có chưa để tránh duplicate (dù xác suất thấp)
            if (!participationRepository.existsByStudentIdAndTeachingClassId(
                    txn.getStudent().getId(), txn.getTeachingClass().getId())) {

                ClassParticipation participation = new ClassParticipation();
                participation.setStudent(txn.getStudent());
                participation.setTeachingClass(txn.getTeachingClass());
                participation.setStatus(ParticipationStatus.REGISTERED); // Enum REGISTERED

                participationRepository.save(participation);
            }

            // 3. Xóa Slot Lock (Giải phóng chỗ)
            slotLockRepository.deleteByStudentIdAndTeachingClassId(
                    txn.getStudent().getId(),
                    txn.getTeachingClass().getId()
            );

        } else {
            // --- THẤT BẠI ---
            txn.setStatus(PaymentStatus.FAILED);
            transactionRepository.save(txn);

            // Xóa lock để người khác mua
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
            // 1. Checksum
            if (!vnPayService.validateSignature(request)) {
                return new VnPayIpnResponse("97", "Invalid Checksum");
            }

            // 2. Lấy data
            String vnp_TxnRef = request.getParameter("vnp_TxnRef");
            String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
            String vnp_Amount = request.getParameter("vnp_Amount");

            PaymentTransaction txn = transactionRepository.findByTxnRef(vnp_TxnRef).orElse(null);

            // 3. Validate Transaction
            if (txn == null) return new VnPayIpnResponse("01", "Order not found");

            long vnpAmount = Long.parseLong(vnp_Amount) / 100;
            if (vnpAmount != txn.getFinalAmount().longValue()) {
                return new VnPayIpnResponse("04", "Invalid Amount");
            }

            if (txn.getStatus() == PaymentStatus.PAID) {
                return new VnPayIpnResponse("02", "Order already confirmed");
            }

            if ("00".equals(vnp_ResponseCode)) {
                // --- THÀNH CÔNG ---

                // 🔥 CASE 1: CHECK LẠI SĨ SỐ TRƯỚC KHI CHỐT
                ClassEntity clazz = txn.getTeachingClass();
                long currentConfirmed = participationRepository.countConfirmedParticipants(clazz.getId());

                if (currentConfirmed >= clazz.getTargetStudentCount()) {
                    txn.setStatus(PaymentStatus.REFUND_NEEDED);
                    txn.setPaymentTime(LocalDateTime.now());
                    transactionRepository.save(txn);
                    return new VnPayIpnResponse("00", "Confirm Success (Refund Needed: Class Full)");
                }

                // Nếu còn chỗ -> PAID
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
                // FAILED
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

    // ========================================================================
    // 4. API CHI TIẾT GÓI (HIỂN THỊ DANH SÁCH LỚP ĐỂ CHỌN)
    // ========================================================================
    @Override
    public PackageDetailResponse getPackageDetail(Long packageId) {
        ServiceEntity pkg = serviceRepository.findById(packageId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // Lấy danh sách lớp OPEN thuộc gói này
        List<ClassResponse> classes = classRepository.findByServiceIdAndStatus(packageId, ClassStatus.OPEN)
                .stream().map(this::mapToClassResponse).toList();

        return PackageDetailResponse.builder()
                .id(pkg.getId())
                .name(pkg.getName())
                .description(pkg.getDescription())
                .price(pkg.getDefaultPrice()) // Giá chung cho toàn gói
                .targetStudentCount(pkg.getTargetStudentCount())
                .classTypeName(pkg.getClassType() != null ? pkg.getClassType().getName() : "")
                .availableClasses(classes)
                .build();
    }

    // ========================================================================
    // 5. API TÌM LỚP (UPDATE: CÓ THỂ LỌC THEO NGÀY)
    // ========================================================================
    @Override
    public Page<ClassResponse> getClasses(Long serviceId, Long instructorId, String statusStr, int page, int limit) {
        // Mặc định lấy lớp OPEN
        String statusParam = statusStr != null ? statusStr.toUpperCase() : "OPEN";
        Pageable pageable = PageRequest.of(page - 1, limit);

        // Logic search hiện tại đã hỗ trợ lọc theo serviceId.
        // Nếu muốn lọc theo ngày, bạn cần truyền thêm param (fromDate, toDate) vào controller
        // và update Repository query native.
        // Hiện tại dùng hàm searchClasses có sẵn:
        return classRepository.searchClasses(serviceId, instructorId, statusParam, pageable)
                .map(this::mapToClassResponse);
    }

    // Helper map Class Entity -> DTO
    private ClassResponse mapToClassResponse(ClassEntity tc) {
        // Lấy lịch bắt đầu (để user biết ngày nào học)
        LocalDateTime startDate = scheduleRepository.findStartDateByClassId(tc.getId());
        long enrolled = participationRepository.countConfirmedParticipants(tc.getId());

        // 🔥 UPDATE: Giá của lớp hiển thị theo giá của Gói (Package)
        BigDecimal displayPrice = tc.getService() != null ? tc.getService().getDefaultPrice() : BigDecimal.ZERO;

        return ClassResponse.builder()
                .id(tc.getId())
                .title(tc.getTitle()) // VD: "Lớp A1 - Tối T2/T6"
                .thumbnail(tc.getThumbnail())
                .price(displayPrice) // Giá hiển thị thống nhất theo gói
                .status(tc.getStatus().name())
                .instructorId(tc.getInstructor() != null ? tc.getInstructor().getId() : null)
                .instructorName(tc.getInstructor() != null ? tc.getInstructor().getFullName() : "N/A")
                .instructorAvatar(tc.getInstructor() != null ? tc.getInstructor().getAvatar() : null)
                .startDate(startDate)
                .capacity(tc.getTargetStudentCount())
                .enrolledCount((int) enrolled)
                .remainingSlots(tc.getTargetStudentCount() - (int) enrolled)
                .build();
    }

    // ========================================================================
    // 6. CÁC API KHÁC (MY CLASSES, CANCEL, JOIN...) - Giữ nguyên logic
    // ========================================================================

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
        // Logic lấy lịch sử thanh toán (đã có ở các phiên bản trước hoặc cần bổ sung sau)
        return Page.empty();
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId, String reason) {
        Long userId = SecurityUtil.getCurrentUserId();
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
    public Page<MyClassResponse> getMyClasses(int page, int limit, String statusStr) {
        Long userId = SecurityUtil.getCurrentUserId();
        StudentProfiles student = studentRepository.findByUserId(userId).orElseThrow();
        Pageable pageable = PageRequest.of(page - 1, limit);
        String dbStatus = statusStr != null && !statusStr.isEmpty() ? statusStr.toUpperCase() : null;

        return participationRepository.findMyClasses(student.getId(), dbStatus, pageable)
                .map(p -> {
                    ClassEntity tc = p.getTeachingClass();

                    // Lấy ngày khai giảng & kết thúc
                    LocalDateTime start = scheduleRepository.findStartDateByClassId(tc.getId());
                    LocalDateTime end = scheduleRepository.findEndDateByClassId(tc.getId());

                    // 🔥 [MỚI] TÍNH TOÁN BUỔI HỌC TIẾP THEO (NEXT SESSION)
                    // Logic: Tìm trong lịch, buổi nào > giờ hiện tại và gần nhất
                    LocalDateTime nextSession = scheduleRepository.findNextSession(tc.getId(), LocalDateTime.now())
                            .orElse(null); // Nếu học xong hết rồi hoặc chưa có lịch thì null

                    int progress = (p.getStatus() == ParticipationStatus.COMPLETED) ? 100 : 0;

                    return MyClassResponse.builder()
                            .classId(tc.getId())
                            .title(tc.getTitle())
                            .thumbnail(tc.getThumbnail())
                            .instructorName(tc.getInstructor() != null ? tc.getInstructor().getFullName() : "Đang cập nhật")
                            .startTime(start != null ? start : LocalDateTime.now().plusDays(7))
                            .endTime(end)

                            // 🔥 Map vào DTO
                            .nextSession(nextSession)

                            .participationStatus(p.getStatus().name())
                            .progressPercent(progress)
                            .isRated(false)
                            .build();
                });
    }

    @Override
    public Map<String, Object> getJoinInfo(Long classId) {
        Long userId = SecurityUtil.getCurrentUserId();
        StudentProfiles student = studentRepository.findByUserId(userId).orElseThrow();

        // ⚠️ Lưu ý: Trong ClassServiceImpl (Controller riêng) đã xử lý logic này kỹ hơn.
        // Hàm này ở đây để dự phòng hoặc phục vụ API nội bộ.
        // Logic: Phải query đúng StudentID

        var participation = participationRepository.findByStudentIdAndTeachingClassIdAndStatusIn(
                student.getId(), classId, List.of(ParticipationStatus.REGISTERED, ParticipationStatus.STUDYING)
        ).orElseThrow(() -> new AppException(ErrorCode.ACCESS_DENIED));

        return Map.of(
                "class_id", classId,
                "meeting_url", "https://meet.google.com/demo-link", // Nên lấy từ bảng Schedule hoặc ClassEntity
                "materials_url", "https://drive.google.com/demo-folder"
        );
    }

    @Override
    public void createConsultationRequest(ConsultationRequestModel req) {
        ConsultationRequest entity = ConsultationRequest.builder()
                .fullName(req.getFullName())
                .phoneNumber(req.getPhoneNumber())
                .email(req.getEmail())
                .content(req.getContent())
                .preferredTime(req.getPreferredTime())
                .build();
        try {
            Long userId = SecurityUtil.getCurrentUserId();
            studentRepository.findByUserId(userId).ifPresent(entity::setStudent);
        } catch (Exception e) { }

        if (req.getServiceId() != null) {
            serviceRepository.findById(req.getServiceId()).ifPresent(entity::setService);
        }
        consultationRepository.save(entity);
    }

    @Override
    public Page<ConsultationRequest> getMyConsultationRequests(int page, int limit) {
        Long userId = SecurityUtil.getCurrentUserId();
        StudentProfiles student = studentRepository.findByUserId(userId).orElseThrow();
        return consultationRepository.findByStudentId(student.getId(), PageRequest.of(page - 1, limit));
    }
}