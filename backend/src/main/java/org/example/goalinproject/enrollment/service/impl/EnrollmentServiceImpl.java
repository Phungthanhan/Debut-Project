package org.example.goalinproject.enrollment.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.payment.vnpay.service.VnPayService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.enrollment.dto.request.BookingRequest;
import org.example.goalinproject.enrollment.dto.request.ConsultationRequestModel;
import org.example.goalinproject.enrollment.dto.response.*;
import org.example.goalinproject.enrollment.enums.*;
import org.example.goalinproject.enrollment.repository.*;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.example.goalinproject.promotion.dto.response.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.response.VoucherValidateResult;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.*;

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

    // --- Repositories ---
    private final ServiceRepository serviceRepository;
    private final ClassRepository classRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final SlotLockRepository slotLockRepository;
    private final ClassParticipationRepository participationRepository;
    private final StudentProfileRepository studentRepository;
    private final ClassScheduleRepository scheduleRepository;
    private final ConsultationRequestRepository consultationRepository;
    private final RefundRequestRepository refundRepository;
    private final InstructorProfileRepository instructorRepository; // Thêm repo giảng viên

    // Voucher & Referral Repos
    private final VoucherRepository voucherRepository;
    private final VoucherIssuanceRepository issuanceRepository;
    private final ReferralCodeRepository referralCodeRepository;

    // --- Services ---
    private final VnPayService vnPayService;
    private final PromotionService promotionService;
    private final ReferralService referralService;

    // Utils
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
        // Cần lấy tên ClassType từ ID
        String classTypeName = "N/A";
        // Giả sử bạn có repo hoặc logic để lấy tên loại lớp từ classTypeId nếu cần
        // Nếu entity vẫn còn relationship classType (dù đã chuyển sang ID ở entity khác), thì cần check lại Entity ServiceEntity.
        // Ở đây giả định ServiceEntity đã chuyển sang dùng classTypeId.

        return PackageResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .price(entity.getDefaultPrice())
                .description(entity.getDescription())
                .targetStudentCount(entity.getTargetStudentCount())
                .classTypeName(classTypeName) // Cập nhật logic lấy tên nếu cần
                .isPopular(false)
                .build();
    }

    // ========================================================================
    // 2. TẠO BOOKING (ĐÃ FIX ID REFERENCE)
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

        // Sửa: Lấy Service từ serviceId
        if (clazz.getServiceId() == null) throw new AppException(ErrorCode.RESOURCE_NOT_FOUND);
        ServiceEntity parentPackage = serviceRepository.findById(clazz.getServiceId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // [C] Check Slots
        long confirmed = participationRepository.countConfirmedParticipants(clazz.getId());
        long locked = slotLockRepository.countByTeachingClassIdAndExpiredAtAfter(clazz.getId(), LocalDateTime.now());
        if (confirmed + locked >= clazz.getTargetStudentCount()) throw new AppException(ErrorCode.CLASS_IS_FULL);
        if (participationRepository.existsByStudentIdAndClassId(student.getId(), clazz.getId()))
            throw new AppException(ErrorCode.ALREADY_ENROLLED);

        // [D] Calculate Price
        BigDecimal originalPrice = parentPackage.getDefaultPrice();
        BigDecimal finalAmount = originalPrice;

        Long voucherIssuanceId = null;
        Long referralCodeId = null;

        // 1. Voucher Logic
        if (request.getVoucherCode() != null && !request.getVoucherCode().isEmpty()) {
            VoucherValidateResult vRes = promotionService.validateVoucher(
                    request.getVoucherCode(), originalPrice, parentPackage.getId(), currentUser
            );

            if (vRes.isValid()) {
                finalAmount = finalAmount.subtract(vRes.getDiscountAmount());

                Voucher voucherEntity = voucherRepository.findByCode(request.getVoucherCode())
                        .orElseThrow(() -> new AppException(ErrorCode.INVALID_VOUCHER));

                // Fix: Lưu ID thay vì Object
                VoucherIssuance issuance = new VoucherIssuance();
                issuance.setVoucherId(voucherEntity.getId());
                issuance.setStudentId(student.getId());
                issuance.setIssuedReason("Booking Class: " + clazz.getTitle());
                issuance.setUsedAt(null);

                issuance = issuanceRepository.save(issuance);
                voucherIssuanceId = issuance.getId();

            } else {
                throw new AppException(ErrorCode.INVALID_VOUCHER);
            }
        }

        // 2. Referral Logic
        if (request.getReferralCode() != null && !request.getReferralCode().isEmpty()) {
            ReferralValidateResult rRes = promotionService.validateReferral(request.getReferralCode(), userId);

            if (rRes.isValid()) {
                finalAmount = finalAmount.subtract(rRes.getDiscountAmount());

                if ("REFERRAL".equals(rRes.getType())) {
                    ReferralCode ref = referralCodeRepository.findByCode(request.getReferralCode()).orElse(null);
                    if (ref != null) referralCodeId = ref.getId();
                }
            }
        }

        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) finalAmount = BigDecimal.ZERO;

        // [E] Slot Lock
        // Cập nhật: Sử dụng ID cho SlotLock nếu Entity SlotLock đã chuyển sang dùng ID
        SlotLock lock = SlotLock.builder()
                .teachingClass(clazz) // Nếu SlotLock entity dùng object thì giữ nguyên, nếu dùng ID thì đổi thành .teachingClassId(clazz.getId())
                .student(student)     // Tương tự cho student
                .lockType(LockType.REGISTER)
                .expiredAt(LocalDateTime.now().plusMinutes(15))
                .build();
        slotLockRepository.save(lock);

        // [F] Create Transaction
        String txnRef = "ORD-" + System.currentTimeMillis() + "-" + userId;

        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId) // Fix: Lưu ID
                .studentId(student.getId()) // Fix: Lưu ID
                .classId(clazz.getId())
                .txnRef(txnRef)
                .amount(finalAmount)
                .originalAmount(originalPrice)
                .transactionType(TransactionType.CLASS) // Enum từ package enrollment
                .status(TransactionStatus.PENDING) // Enum từ package promotion
                .provider("VNPAY")
                .currency("VND")
                .voucherIssuanceId(voucherIssuanceId) // Fix: Lưu ID
                .referralCodeId(referralCodeId) // Fix: Lưu ID
                .build();

        transactionRepository.save(txn);

        // [G] VNPAY URL
        String paymentUrl = vnPayService.createPaymentUrl(finalAmount.longValue(), txnRef, clientIp, null);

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
        // 1. KIỂM TRA CHỮ KÝ BẢO MẬT (BẮT BUỘC PHẢI CÓ)
        if (!vnPayService.validateSignature(request)) {
            throw new AppException(ErrorCode.INVALID_REQUEST); // Sai chữ ký -> Báo lỗi ngay
        }

        String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
        String vnp_TxnRef = request.getParameter("vnp_TxnRef");

        // Lấy giao dịch từ DB
        PaymentTransaction txn = transactionRepository.findByTxnRef(vnp_TxnRef)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (txn.getStatus() == TransactionStatus.PAID || txn.getStatus() == TransactionStatus.FAILED) return;

        StudentProfiles student = null;
        if (txn.getStudentId() != null) {
            student = studentRepository.findById(txn.getStudentId()).orElse(null);
        } else {
            student = studentRepository.findByUserId(txn.getUserId()).orElse(null);
        }

        ClassEntity clazz = classRepository.findById(txn.getClassId()).orElseThrow();

        // 2. KIỂM TRA MÃ PHẢN HỒI (00 LÀ THÀNH CÔNG)
        if ("00".equals(vnp_ResponseCode)) {
            // === SUCCESS ===
            txn.setStatus(TransactionStatus.PAID);
            txn.setPaymentTime(LocalDateTime.now());
            transactionRepository.save(txn);

            if (student != null && !participationRepository.existsByStudentIdAndClassId(student.getId(), clazz.getId())) {
                ClassParticipation p = new ClassParticipation();
                p.setStudentId(student.getId());
                p.setClassId(clazz.getId());
                p.setStatus(ParticipationStatus.REGISTERED);
                participationRepository.save(p);
            }
            if (student != null) slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());

            // A. CONFIRM VOUCHER
            if (txn.getVoucherIssuanceId() != null) {
                VoucherIssuance issuance = issuanceRepository.findById(txn.getVoucherIssuanceId()).orElse(null);
                if (issuance != null && issuance.getUsedAt() == null) {
                    Voucher voucher = voucherRepository.findById(issuance.getVoucherId()).orElse(null);
                    issuance.setUsedAt(LocalDateTime.now());
                    issuanceRepository.save(issuance);

                    if (voucher != null) {
                        voucher.setUsedCount(voucher.getUsedCount() + 1);
                        if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
                            voucher.setStatus(VoucherStatus.DISABLED);
                        }
                        voucherRepository.save(voucher);
                    }
                }
            }

            // B. CONFIRM REFERRAL
            referralService.processReferralSuccess(txn.getId());

        } else {
            // === FAILED ===
            txn.setStatus(TransactionStatus.FAILED);
            // Hủy Voucher
            if (txn.getVoucherIssuanceId() != null) {
                issuanceRepository.deleteById(txn.getVoucherIssuanceId());
                txn.setVoucherIssuanceId(null);
            }
            transactionRepository.save(txn);
            if (student != null) slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());
        }
    }

    // =================================================================
    // 4. VNPAY IPN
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

            StudentProfiles student = null;
            if (txn.getStudentId() != null) student = studentRepository.findById(txn.getStudentId()).orElse(null);
            else student = studentRepository.findByUserId(txn.getUserId()).orElse(null);

            if (clazz == null || student == null) return new VnPayIpnResponse("99", "Data Integrity Error");

            if ("00".equals(vnp_ResponseCode)) {
                // Check Full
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
                p.setStudentId(student.getId()); // Fix: Set ID
                p.setClassId(clazz.getId());     // Fix: Set ID
                p.setStatus(ParticipationStatus.REGISTERED);
                participationRepository.save(p);
                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), clazz.getId());

                // CONFIRM VOUCHER
                if (txn.getVoucherIssuanceId() != null) {
                    VoucherIssuance issuance = issuanceRepository.findById(txn.getVoucherIssuanceId()).orElse(null);
                    if (issuance != null && issuance.getUsedAt() == null) {
                        Voucher voucher = voucherRepository.findById(issuance.getVoucherId()).orElse(null);

                        issuance.setUsedAt(LocalDateTime.now());
                        issuanceRepository.save(issuance);

                        if (voucher != null) {
                            voucher.setUsedCount(voucher.getUsedCount() + 1);
                            if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
                                voucher.setStatus(VoucherStatus.DISABLED);
                            }
                            voucherRepository.save(voucher);
                        }
                    }
                }

                // CONFIRM REFERRAL
                referralService.processReferralSuccess(txn.getId());

            } else {
                // FAILED
                txn.setStatus(TransactionStatus.FAILED);
                if (txn.getVoucherIssuanceId() != null) {
                    issuanceRepository.deleteById(txn.getVoucherIssuanceId());
                    txn.setVoucherIssuanceId(null);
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

    // ... (Giữ nguyên các method Helper/Getter khác, nhớ sửa txn.getUser() thành txn.getUserId() nếu có dùng)
    @Override
    public PackageDetailResponse getPackageDetail(Long packageId) {
        ServiceEntity pkg = serviceRepository.findById(packageId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // 🔥 SỬA TẠI ĐÂY: Thêm ClassStatus.OPEN và LocalDateTime.now()
        List<ClassResponse> classes = classRepository.findAvailableClassesByService(
                        packageId,
                        ClassStatus.OPEN,
                        LocalDateTime.now() // Chỉ lấy những lớp chưa hết hạn
                )
                .stream()
                .map(this::mapToClassResponse)
                .collect(Collectors.toList());

        return PackageDetailResponse.builder()
                .id(pkg.getId())
                .name(pkg.getName())
                .description(pkg.getDescription())
                .price(pkg.getDefaultPrice())
                .targetStudentCount(pkg.getTargetStudentCount())
                .availableClasses(classes) // Danh sách này giờ đã "sạch"
                .build();
    }

    @Override
    public Page<ClassResponse> getClasses(Long serviceId, Long instructorId, String statusStr, int page, int limit) {
        String statusParam = statusStr != null ? statusStr.toUpperCase() : "OPEN";
        Pageable pageable = PageRequest.of(page - 1, limit);
        return classRepository.searchClassesAvailable(serviceId, instructorId, statusParam,LocalDateTime.now(), pageable).map(this::mapToClassResponse);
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

        // Fix: Lấy price từ Service thông qua serviceId
        BigDecimal displayPrice = BigDecimal.ZERO;
        if (tc.getServiceId() != null) {
            ServiceEntity service = serviceRepository.findById(tc.getServiceId()).orElse(null);
            if (service != null) displayPrice = service.getDefaultPrice();
        }

        // Fix: Lấy thông tin Instructor từ instructorId
        String instructorName = "N/A";
        String instructorAvatar = null;
        if (tc.getInstructorId() != null) {
            InstructorProfile instructor = instructorRepository.findById(tc.getInstructorId()).orElse(null);
            if (instructor != null) {
                instructorName = instructor.getFullName();
                instructorAvatar = instructor.getAvatar();
            }
        }

        return ClassResponse.builder()
                .id(tc.getId()).title(tc.getTitle()).thumbnail(tc.getThumbnail()).price(displayPrice)
                .status(tc.getStatus().name())
                .instructorId(tc.getInstructorId()) // Fix: Dùng ID
                .instructorName(instructorName)
                .instructorAvatar(instructorAvatar)
                .startDate(startDate).scheduleTime(scheduleTime).capacity(tc.getTargetStudentCount())
                .enrolledCount((int) enrolled).remainingSlots(tc.getTargetStudentCount() - (int) enrolled).build();
    }

    @Override
    public ClassDetailResponse getClassDetail(Long classId) {
        ClassEntity tc = classRepository.findById(classId).orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));
        ClassResponse basicInfo = mapToClassResponse(tc);
        List<ClassDetailResponse.ScheduleDto> schedules = scheduleRepository.findByClassIdOrderByStartTimeAsc(classId)
                .stream().map(s -> ClassDetailResponse.ScheduleDto.builder().id(s.getId()).startTime(s.getStartTime()).endTime(s.getEndTime()).content(s.getRecapContent()).build()).collect(Collectors.toList());
        return ClassDetailResponse.builder().basicInfo(basicInfo).description(tc.getDescription()).schedules(schedules).build();
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId, String reason, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);
        PaymentTransaction txn = transactionRepository.findById(bookingId).orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (!txn.getUserId().equals(currentUser.getId())) throw new AppException(ErrorCode.UNAUTHORIZED);

        // Fix: Dùng classId
        Long classId = txn.getClassId();
        // ClassEntity clazz = classRepository.findById(txn.getClassId()).orElse(null); // Không cần load object nếu chỉ dùng ID để xóa lock

        StudentProfiles student = null;
        if (txn.getStudentId() != null) student = studentRepository.findById(txn.getStudentId()).orElse(null);

        if (txn.getStatus() == TransactionStatus.PENDING) {
            txn.setStatus(TransactionStatus.FAILED);
            if (txn.getVoucherIssuanceId() != null) {
                issuanceRepository.deleteById(txn.getVoucherIssuanceId());
                txn.setVoucherIssuanceId(null);
            }
            if (student != null && classId != null)
                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), classId);
            transactionRepository.save(txn);
        } else if (txn.getStatus() == TransactionStatus.PAID) {
            RefundRequest req = RefundRequest.builder().paymentTransactionId(txn.getId()).amount(txn.getAmount()).reason(reason).build();
            refundRepository.save(req);
        } else {
            throw new AppException(ErrorCode.CANNOT_CANCEL);
        }
    }
    // ... imports

    @Override
    public Page<MyClassResponse> getMyClasses(int page, int limit, String statusStr, User currentUser) {
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHORIZED);
        StudentProfiles student = studentRepository.findByUserId(currentUser.getId()).orElseThrow();
        Pageable pageable = PageRequest.of(page - 1, limit);

        // 1. Parse Status từ String -> Enum
        ParticipationStatus statusEnum = null;
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            try {
                statusEnum = ParticipationStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                statusEnum = null; // Status rác -> coi như null (lấy tất cả)
            }
        }

        // 2. 🔥 FIX: Chọn hàm Repo phù hợp (Tránh lỗi NULL SQL)
        Page<ClassParticipation> participationPage;
        if (statusEnum == null) {
            // Nếu không có status -> Gọi hàm tìm tất cả
            participationPage = participationRepository.findByStudentId(student.getId(), pageable);
        } else {
            // Nếu có status -> Gọi hàm tìm theo status
            participationPage = participationRepository.findByStudentIdAndStatus(student.getId(), statusEnum, pageable);
        }

        // 3. Map dữ liệu (Giữ nguyên logic cũ)
        return participationPage.map(p -> {
            Long classId = p.getClassId();
            ClassEntity tc = classRepository.findById(classId).orElse(new ClassEntity());

            LocalDateTime start = scheduleRepository.findStartDateByClassId(tc.getId());
            LocalDateTime end = scheduleRepository.findEndDateByClassId(tc.getId());
            LocalDateTime nextSession = scheduleRepository.findNextSession(tc.getId(), LocalDateTime.now()).orElse(null);

            String instructorName = "Đang cập nhật";
            // Logic lấy tên giảng viên...

            return MyClassResponse.builder()
                    .classId(tc.getId())
                    .title(tc.getTitle())
                    .thumbnail(tc.getThumbnail())
                    .instructorName(instructorName)
                    .startTime(start != null ? start : LocalDateTime.now().plusDays(7))
                    .endTime(end)
                    .nextSession(nextSession)
                    .participationStatus(p.getStatus().name())
                    .progressPercent((p.getStatus() == ParticipationStatus.COMPLETED) ? 100 : 0)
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
    public Page<ConsultationRequest> getMyConsultationRequests(int page, int limit) {
        return Page.empty();
    }

    @Override
    public Page<Object> getMyBookings(int page, int limit) {
        return Page.empty();
    }
}