package org.example.goalinproject.enrollment.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.dto.request.BookingRequest;
import org.example.goalinproject.enrollment.dto.request.ConsultationRequestModel;
import org.example.goalinproject.enrollment.dto.response.*;
import org.example.goalinproject.enrollment.enums.*; // Import Enum cũ (ParticipationStatus...)
import org.example.goalinproject.enrollment.repository.*;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.example.goalinproject.enrollment.service.VnPayService;
import org.example.goalinproject.promotion.dto.response.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.response.VoucherValidateResult;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.repository.*; // Import SlotLock, RefundRequest...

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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    // Repository
    private final EnrollmentServiceRepository serviceRepository;
    private final EnrollmentClassRepository classRepository;
    private final PaymentTransactionRepository transactionRepository; // Đã đổi tên Repo
    private final SlotLockRepository slotLockRepository;
    private final EnrollmentClassParticipationRepository participationRepository;
    private final StudentProfileRepository studentRepository;
    private final EnrollmentScheduleRepository scheduleRepository;
    private final ConsultationRequestRepository consultationRepository;
    private final RefundRequestRepository refundRepository;

    // Services
    private final VnPayService vnPayService;
    private final PromotionService promotionService;
    private final VoucherRepository voucherRepository;
    private final VoucherIssuanceRepository issuanceRepository;

    // In-memory Rate Limiter
    private final Map<Long, Long> bookingRateLimit = new ConcurrentHashMap<>();

    // ========================================================================
    // 1. LẤY DANH SÁCH GÓI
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
    // 2. TẠO BOOKING (ĐÃ FIX CHO ENTITY TRANSACTION MỚI)
    // ========================================================================
    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request, User currentUser, String clientIp) {
        // [A] Validate
        if (request.getClassId() == null) throw new AppException(ErrorCode.INVALID_REQUEST);
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);
        Long userId = currentUser.getId();

        // Rate Limit
        long currentTime = System.currentTimeMillis();
        if (bookingRateLimit.containsKey(userId)) {
            if (currentTime - bookingRateLimit.get(userId) < 3000) throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
        }
        bookingRateLimit.put(userId, currentTime);

        // [B] Get Data
        StudentProfiles student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        ClassEntity clazz = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));
        ServiceEntity parentPackage = clazz.getService();
        if (parentPackage == null) throw new AppException(ErrorCode.RESOURCE_NOT_FOUND);

        // [C] Check Slots
        long confirmed = participationRepository.countConfirmedParticipants(clazz.getId());
        long locked = slotLockRepository.countByTeachingClassIdAndExpiredAtAfter(clazz.getId(), LocalDateTime.now());
        if (confirmed + locked >= clazz.getTargetStudentCount()) throw new AppException(ErrorCode.CLASS_IS_FULL);
        if (participationRepository.existsByStudentIdAndTeachingClassId(student.getId(), clazz.getId())) throw new AppException(ErrorCode.ALREADY_ENROLLED);

        // [D] Calculate Price & Apply Voucher
        BigDecimal originalPrice = parentPackage.getDefaultPrice();
        BigDecimal finalAmount = originalPrice;
        VoucherIssuance issuance = null; // Biến lưu bản ghi cấp phát voucher

        // 1. Voucher Logic
        if (request.getVoucherCode() != null && !request.getVoucherCode().isEmpty()) {
            VoucherValidateResult vRes = promotionService.validateVoucher(
                    request.getVoucherCode(), originalPrice, clazz.getService().getId(), currentUser
            );

            if (vRes.isValid()) {
                finalAmount = finalAmount.subtract(vRes.getDiscountAmount());

                // 🔥 TẠO VOUCHER ISSUANCE (Trạng thái: Chưa dùng)
                Voucher voucherEntity = voucherRepository.findByCode(request.getVoucherCode())
                        .orElseThrow(() -> new AppException(ErrorCode.INVALID_VOUCHER));

                issuance = new VoucherIssuance();
                issuance.setVoucher(voucherEntity);
                issuance.setStudent(student);
                issuance.setIssuedReason("Booking Class: " + clazz.getTitle());
                issuance.setUsedAt(null); // NULL = Chưa dùng thật (chỉ giữ chỗ)
                issuanceRepository.save(issuance);

            } else {
                throw new AppException(ErrorCode.INVALID_VOUCHER);
            }
        }

        // 2. Referral Logic
        if (request.getReferralCode() != null && !request.getReferralCode().isEmpty()) {
            ReferralValidateResult rRes = promotionService.validateReferral(request.getReferralCode(), userId);
            if (rRes.isValid()) {
                finalAmount = finalAmount.subtract(rRes.getDiscountAmount());
            }
        }

        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) finalAmount = BigDecimal.ZERO;

        // [E] Slot Lock
        SlotLock lock = SlotLock.builder()
                .teachingClass(clazz)
                .student(student)
                .lockType(LockType.REGISTER)
                .expiredAt(LocalDateTime.now().plusMinutes(15))
                .build();
        slotLockRepository.save(lock);

        // [F] Create Transaction
        String txnRef = "ORD-" + System.currentTimeMillis() + "-" + userId;

        PaymentTransaction txn = PaymentTransaction.builder()
                .user(currentUser)
                .student(student)
                .classId(clazz.getId())
                .txnRef(txnRef)
                .amount(finalAmount)
                .originalAmount(originalPrice)
                .transactionType(TransactionType.CLASS)
                .status(TransactionStatus.PENDING)
                .provider("VNPAY")
                .currency("VND")
                .voucherIssuance(issuance) // 🔥 Link Voucher vào Transaction
                .build();

        transactionRepository.save(txn);

        // [G] VNPAY URL
        String paymentUrl = vnPayService.createPaymentUrl(finalAmount.longValue(), txnRef, clientIp);

        return BookingResponse.builder()
                .transactionId(txn.getId())
                .finalAmount(finalAmount)
                .paymentUrl(paymentUrl)
                .build();
    }

    // =================================================================
    // 3. CALLBACK VNPAY
    // =================================================================
    @Override
    @Transactional
    public void handlePaymentCallback(HttpServletRequest request) {
        String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
        String vnp_TxnRef = request.getParameter("vnp_TxnRef");

        PaymentTransaction txn = transactionRepository.findByTxnRef(vnp_TxnRef)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // Idempotency Check
        if (txn.getStatus() == TransactionStatus.PAID || txn.getStatus() == TransactionStatus.FAILED) return;

        StudentProfiles student = txn.getStudent();
        if(student == null) student = studentRepository.findByUserId(txn.getUser().getId()).orElse(null);
        ClassEntity clazz = classRepository.findById(txn.getClassId()).orElseThrow();

        if ("00".equals(vnp_ResponseCode)) {
            // === SUCCESS ===
            txn.setStatus(TransactionStatus.PAID);
            txn.setPaymentTime(LocalDateTime.now());
            transactionRepository.save(txn);

            // Add to Class
            if (student != null && !participationRepository.existsByStudentIdAndTeachingClassId(student.getId(), clazz.getId())) {
                ClassParticipation p = new ClassParticipation();
                p.setStudent(student);
                p.setTeachingClass(clazz);
                p.setStatus(ParticipationStatus.REGISTERED);
                participationRepository.save(p);
            }
            if(student != null) slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());

            // 🔥 CONFIRM VOUCHER USAGE
            if (txn.getVoucherIssuance() != null) {
                VoucherIssuance issuance = txn.getVoucherIssuance();
                Voucher voucher = issuance.getVoucher();

                // Chỉ trừ nếu chưa trừ
                if (issuance.getUsedAt() == null) {
                    issuance.setUsedAt(LocalDateTime.now());
                    issuanceRepository.save(issuance);

                    // Trừ lượt dùng
                    voucher.setUsedCount(voucher.getUsedCount() + 1);
                    if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
                        voucher.setStatus(VoucherStatus.DISABLED);
                    }
                    voucherRepository.save(voucher);
                }
            }

        } else {
            // === FAILED ===
            txn.setStatus(TransactionStatus.FAILED);
            // 🔥 RELEASE VOUCHER: Gỡ voucher ra để user dùng lại được
            if (txn.getVoucherIssuance() != null) {
                VoucherIssuance issuance = txn.getVoucherIssuance();
                txn.setVoucherIssuance(null); // Gỡ link transaction
                issuanceRepository.delete(issuance); // Xóa bản ghi giữ chỗ
            }
            transactionRepository.save(txn);

            if(student != null) slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());
        }
    }

    // =================================================================
    // 4. VNPAY IPN (Server-to-Server)
    // =================================================================
    @Override
    @Transactional
    public VnPayIpnResponse processVnPayIPN(HttpServletRequest request) {
        try {
            if (!vnPayService.validateSignature(request)) return new VnPayIpnResponse("97", "Invalid Checksum");

            String vnp_TxnRef = request.getParameter("vnp_TxnRef");
            String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
            String vnp_Amount = request.getParameter("vnp_Amount");

            PaymentTransaction txn = transactionRepository.findByTxnRef(vnp_TxnRef).orElse(null);
            if (txn == null) return new VnPayIpnResponse("01", "Order not found");

            long vnpAmount = Long.parseLong(vnp_Amount) / 100;
            if (vnpAmount != txn.getAmount().longValue()) return new VnPayIpnResponse("04", "Invalid Amount");
            if (txn.getStatus() == TransactionStatus.PAID) return new VnPayIpnResponse("02", "Order already confirmed");

            ClassEntity clazz = classRepository.findById(txn.getClassId()).orElse(null);
            StudentProfiles student = (txn.getStudent() != null) ? txn.getStudent() : studentRepository.findByUserId(txn.getUser().getId()).orElse(null);

            if (clazz == null || student == null) return new VnPayIpnResponse("99", "Data Integrity Error");

            if ("00".equals(vnp_ResponseCode)) {
                // Check Full Slot -> Refund Needed
                long currentConfirmed = participationRepository.countConfirmedParticipants(clazz.getId());
                if (currentConfirmed >= clazz.getTargetStudentCount()) {
                    txn.setStatus(TransactionStatus.REFUNDED);
                    transactionRepository.save(txn);
                    return new VnPayIpnResponse("00", "Confirm Success (Refund Needed)");
                }

                // SUCCESS
                txn.setStatus(TransactionStatus.PAID);
                txn.setPaymentTime(LocalDateTime.now());
                transactionRepository.save(txn);

                ClassParticipation p = new ClassParticipation();
                p.setStudent(student);
                p.setTeachingClass(clazz);
                p.setStatus(ParticipationStatus.REGISTERED);
                participationRepository.save(p);

                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());

                // 🔥 CONFIRM VOUCHER USAGE (IPN)
                if (txn.getVoucherIssuance() != null) {
                    VoucherIssuance issuance = txn.getVoucherIssuance();
                    Voucher voucher = issuance.getVoucher();

                    if (issuance.getUsedAt() == null) {
                        issuance.setUsedAt(LocalDateTime.now());
                        issuanceRepository.save(issuance);

                        voucher.setUsedCount(voucher.getUsedCount() + 1);
                        if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
                            voucher.setStatus(VoucherStatus.DISABLED);
                        }
                        voucherRepository.save(voucher);
                    }
                }

            } else {
                // FAILED
                txn.setStatus(TransactionStatus.FAILED);
                // 🔥 RELEASE VOUCHER
                if (txn.getVoucherIssuance() != null) {
                    VoucherIssuance issuance = txn.getVoucherIssuance();
                    txn.setVoucherIssuance(null);
                    issuanceRepository.delete(issuance);
                }
                transactionRepository.save(txn);
                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());
            }

            return new VnPayIpnResponse("00", "Confirm Success");

        } catch (Exception e) {
            e.printStackTrace();
            return new VnPayIpnResponse("99", "Unknown Error");
        }
    }

    // =================================================================
    // 4. CÁC API KHÁC
    // =================================================================

    @Override
    public PackageDetailResponse getPackageDetail(Long packageId) {
        ServiceEntity pkg = serviceRepository.findById(packageId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        List<ClassResponse> classes = classRepository.findByServiceIdAndStatus(packageId, ClassStatus.OPEN)
                .stream().map(this::mapToClassResponse).collect(Collectors.toList());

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
            scheduleTime = String.format("%02d:%02d - %02d:%02d",
                    firstSession.getStartTime().getHour(), firstSession.getStartTime().getMinute(),
                    firstSession.getEndTime().getHour(), firstSession.getEndTime().getMinute());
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
                        .build()).collect(Collectors.toList());

        return ClassDetailResponse.builder()
                .basicInfo(basicInfo)
                .description(tc.getDescription())
                .schedules(schedules)
                .build();
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId, String reason, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);

        PaymentTransaction txn = transactionRepository.findById(bookingId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (!txn.getUser().getId().equals(currentUser.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        ClassEntity clazz = classRepository.findById(txn.getClassId()).orElse(null);
        if(clazz == null) throw new AppException(ErrorCode.RESOURCE_NOT_FOUND);

        StudentProfiles student = txn.getStudent();
        if(student == null) student = studentRepository.findByUserId(txn.getUser().getId()).orElse(null);

        if (txn.getStatus() == TransactionStatus.PENDING) {
            txn.setStatus(TransactionStatus.FAILED);
            if(student != null) {
                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());
            }
            transactionRepository.save(txn);
        } else if (txn.getStatus() == TransactionStatus.PAID) {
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
        StudentProfiles student = studentRepository.findByUserId(currentUser.getId()).orElseThrow();
        Pageable pageable = PageRequest.of(page - 1, limit);
        String dbStatus = statusStr != null && !statusStr.isEmpty() ? statusStr.toUpperCase() : null;

        return participationRepository.findMyClasses(student.getId(), dbStatus, pageable)
                .map(p -> {
                    ClassEntity tc = p.getTeachingClass();
                    LocalDateTime start = scheduleRepository.findStartDateByClassId(tc.getId());
                    LocalDateTime end = scheduleRepository.findEndDateByClassId(tc.getId());
                    LocalDateTime nextSession = scheduleRepository.findNextSession(tc.getId(), LocalDateTime.now()).orElse(null);

                    return MyClassResponse.builder()
                            .classId(tc.getId())
                            .title(tc.getTitle())
                            .thumbnail(tc.getThumbnail())
                            .instructorName(tc.getInstructor() != null ? tc.getInstructor().getFullName() : "Đang cập nhật")
                            .startTime(start != null ? start : LocalDateTime.now().plusDays(7))
                            .endTime(end)
                            .nextSession(nextSession)
                            .participationStatus(p.getStatus().name())
                            .progressPercent((p.getStatus() == ParticipationStatus.COMPLETED) ? 100 : 0)
                            .isRated(false)
                            .build();
                });
    }

    // Logic này đã chuyển sang ClassServiceImpl.java, giữ lại để tương thích nếu cần
    @Override
    public Map<String, Object> getJoinInfo(Long classId, User currentUser) {
        return Map.of("message", "Please use ClassService.joinClass() instead");
    }

    // ... Giữ nguyên các hàm Consultation ...
    @Override
    public void createConsultationRequest(ConsultationRequestModel req, User currentUser) {
        ConsultationRequest entity = ConsultationRequest.builder()
                .fullName(req.getFullName())
                .phoneNumber(req.getPhoneNumber())
                .email(req.getEmail())
                .content(req.getContent())
                .preferredTime(req.getPreferredTime())
                .build();
        if (currentUser != null) {
            studentRepository.findByUserId(currentUser.getId()).ifPresent(entity::setStudent);
        }
        if (req.getServiceId() != null) {
            serviceRepository.findById(req.getServiceId()).ifPresent(entity::setService);
        }
        consultationRepository.save(entity);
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