package org.example.goalinproject.enrollment.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.commission.service.CommissionEngineService;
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

@Slf4j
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
    // Thêm vào đầu class EnrollmentServiceImpl
    private final CoachingSessionRepository coachingRepository; // 🔥 Thêm cái này

    private final CommissionEngineService commissionEngineService;

    private final ClassScheduleRepository classScheduleRepository;
    private final WorkshopProposalRepository workshopProposalRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final ClassTypeRepository classTypeRepository;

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

        // Gọi repo mới trả về DTO trung gian
        Page<ServiceQueryResult> resultPage = serviceRepository.searchPackages(typeCode, search, pageable);

        // Map từ DTO trung gian sang Response
        return resultPage.map(this::mapToPackageResponse);
    }

    // Sửa tham số đầu vào là ServiceQueryResult
    private PackageResponse mapToPackageResponse(ServiceQueryResult queryResult) {
        ServiceEntity entity = queryResult.getService(); // Lấy entity từ DTO
        String typeName = queryResult.getClassTypeName(); // Lấy tên loại lớp từ DTO

        return PackageResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .price(entity.getDefaultPrice())
                .description(entity.getDescription())
                .targetStudentCount(entity.getTargetStudentCount())
                // 🔥 Gán giá trị lấy được từ query vào đây
                .classTypeName(typeName != null ? typeName : "N/A")
                .isPopular(false)
                .build();
    }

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

        BigDecimal originalPrice = clazz.getPrice();
        ServiceEntity parentPackage = null;

        if (clazz.getServiceId() != null) {
            parentPackage = serviceRepository.findById(clazz.getServiceId()).orElse(null);
            if (originalPrice == null && parentPackage != null) {
                originalPrice = parentPackage.getDefaultPrice();
            }
        }

        if (originalPrice == null) originalPrice = BigDecimal.ZERO;

        // [C] Check Slots
        long confirmed = classParticipationRepository.countByClassIdAndStatus(clazz.getId(), ParticipationStatus.REGISTERED);
        long locked = slotLockRepository.countByTeachingClassIdAndExpiredAtAfter(clazz.getId(), LocalDateTime.now());
        int targetCount = clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 50;

        if (confirmed + locked >= targetCount) throw new AppException(ErrorCode.CLASS_IS_FULL);
        if (classParticipationRepository.existsByStudentIdAndClassId(student.getId(), clazz.getId()))
            throw new AppException(ErrorCode.ALREADY_ENROLLED);

        // [D] Calculate Price
        BigDecimal finalAmount = originalPrice;
        Long voucherIssuanceId = null;
        Long referralCodeId = null;

        // 1. Voucher Logic
        if (request.getVoucherCode() != null && !request.getVoucherCode().isEmpty()) {
            Long serviceId = parentPackage != null ? parentPackage.getId() : null;
            VoucherValidateResult vRes = promotionService.validateVoucher(
                    request.getVoucherCode(), originalPrice, serviceId, currentUser
            );

            if (vRes.isValid()) {
                finalAmount = finalAmount.subtract(vRes.getDiscountAmount());
                Voucher voucherEntity = voucherRepository.findByCode(request.getVoucherCode())
                        .orElseThrow(() -> new AppException(ErrorCode.INVALID_VOUCHER));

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

        // ====================================================================
        // [E] 🔥 XỬ LÝ MIỄN PHÍ HOẶC GIẢM GIÁ VỀ 0 ĐỒNG (ĐÃ FIX LỖI)
        // ====================================================================
        if (finalAmount.compareTo(BigDecimal.ZERO) <= 0) {

            // 1. Vào lớp học luôn (Tạo ClassParticipation)
            ClassParticipation participation = new ClassParticipation();
            participation.setStudentId(student.getId());
            participation.setClassId(clazz.getId());
            participation.setStatus(ParticipationStatus.REGISTERED);
            participation.setCreatedAt(LocalDateTime.now());
            classParticipationRepository.save(participation);

            // 2. ✅ FIX: Đồng bộ trừ số lượng Voucher tổng (Y hệt luồng VNPay)
            if (voucherIssuanceId != null) {
                issuanceRepository.findById(voucherIssuanceId).ifPresent(issuance -> {
                    issuance.setUsedAt(LocalDateTime.now());
                    issuanceRepository.save(issuance);

                    // Tăng UsedCount của kho tổng
                    voucherRepository.findById(issuance.getVoucherId()).ifPresent(voucher -> {
                        voucher.setUsedCount((voucher.getUsedCount() == null ? 0 : voucher.getUsedCount()) + 1);
                        if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
                            voucher.setStatus(VoucherStatus.DISABLED);
                        }
                        voucherRepository.save(voucher);
                    });
                });
            }

            // 3. ✅ FIX: Tạo Transaction 0đ để lưu vết kế toán
            String txnRef0 = "ORD-" + System.currentTimeMillis() + "-" + userId;
            PaymentTransaction txn0 = PaymentTransaction.builder()
                    .userId(userId)
                    .studentId(student.getId())
                    .classId(clazz.getId())
                    .txnRef(txnRef0)
                    .amount(BigDecimal.ZERO)
                    .originalAmount(originalPrice)
                    .transactionType(TransactionType.CLASS)
                    .status(TransactionStatus.PAID) // Trạng thái là PAID vì 0đ
                    .provider("SYSTEM_FREE")
                    .currency("VND")
                    .voucherIssuanceId(voucherIssuanceId)
                    .referralCodeId(referralCodeId)
                    .paymentTime(LocalDateTime.now())
                    .build();

            // Bắt buộc phải lưu và gán lại biến để lấy ID
            txn0 = transactionRepository.save(txn0);

            // 4. ✅ FIX: Kích hoạt Referral Reward cho đơn 0đ
            try {
                referralService.processReferralSuccess(txn0.getId());
            } catch (Exception e) {
                log.error("Lỗi chia thưởng Referral cho đơn 0đ: {}", e.getMessage());
            }

            // 5. Trả về thành công
            return BookingResponse.builder()
                    .transactionId(txn0.getId())
                    .finalAmount(BigDecimal.ZERO)
                    .paymentUrl(null)
                    .build();
        }

        // ====================================================================
        // [F] XỬ LÝ CÓ PHÍ (TẠO LINK VNPAY)
        // ====================================================================
        SlotLock lock = SlotLock.builder()
                .teachingClass(clazz)
                .student(student)
                .lockType(LockType.REGISTER)
                .expiredAt(LocalDateTime.now().plusMinutes(15))
                .build();
        slotLockRepository.save(lock);

        String txnRef = "ORD-" + System.currentTimeMillis() + "-" + userId;

        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId)
                .studentId(student.getId())
                .classId(clazz.getId())
                .txnRef(txnRef)
                .amount(finalAmount)
                .originalAmount(originalPrice)
                .transactionType(TransactionType.CLASS)
                .status(TransactionStatus.PENDING)
                .provider("VNPAY")
                .currency("VND")
                .voucherIssuanceId(voucherIssuanceId)
                .referralCodeId(referralCodeId)
                .build();

        transactionRepository.save(txn);

        String paymentUrl = vnPayService.createPaymentUrl(finalAmount.longValue(), txnRef, clientIp, null);

        return BookingResponse.builder()
                .transactionId(txn.getId())
                .finalAmount(finalAmount)
                .paymentUrl(paymentUrl)
                .build();
    }

    @Override
    @Transactional
    public void handlePaymentCallback(HttpServletRequest request) {
        // 1. KIỂM TRA CHỮ KÝ BẢO MẬT
        if (!vnPayService.validateSignature(request)) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
        String vnp_TxnRef = request.getParameter("vnp_TxnRef");

        // Lấy giao dịch từ DB
        PaymentTransaction txn = transactionRepository.findByTxnRef(vnp_TxnRef)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (txn.getStatus() == TransactionStatus.PAID || txn.getStatus() == TransactionStatus.FAILED) return;

        // Lấy thông tin học viên (nếu có)
        StudentProfiles student = null;
        if (txn.getStudentId() != null) {
            student = studentRepository.findById(txn.getStudentId()).orElse(null);
        } else if (txn.getUserId() != null) {
            student = studentRepository.findByUserId(txn.getUserId()).orElse(null);
        }

        // 2. XỬ LÝ KẾT QUẢ GIAO DỊCH
        if ("00".equals(vnp_ResponseCode)) {
            // === SUCCESS (THANH TOÁN THÀNH CÔNG) ===
            txn.setStatus(TransactionStatus.PAID);
            txn.setPaymentTime(LocalDateTime.now());
            transactionRepository.save(txn);

            // 🔥 LOGIC MỚI: PHÂN LOẠI LOẠI GIAO DỊCH
            if (txn.getTransactionType() == TransactionType.CLASS || txn.getTransactionType() == TransactionType.WORKSHOP) {
                // --- XỬ LÝ CHO LỚP HỌC / WORKSHOP ---
                if (txn.getClassId() != null) {
                    ClassEntity clazz = classRepository.findById(txn.getClassId()).orElse(null);

                    if (clazz != null && student != null && !participationRepository.existsByStudentIdAndClassId(student.getId(), clazz.getId())) {
                        ClassParticipation p = new ClassParticipation();
                        p.setStudentId(student.getId());
                        p.setClassId(clazz.getId());
                        p.setStatus(ParticipationStatus.REGISTERED);
                        participationRepository.save(p);
                    }
                    // Xóa Slot Lock sau khi thanh toán xong
                    if (student != null) {
                        slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), txn.getClassId());
                    }
                }
            }
            else if (txn.getTransactionType() == TransactionType.COACHING_1_1) {
                // --- XỬ LÝ CHO COACHING 1-1 ---
                // Sử dụng coachingSessionId thay vì classId
                if (txn.getCoachingSessionId() != null) {
                    // Bạn cần Inject CoachingSessionRepository vào đầu file service này nhé!
                    // private final CoachingSessionRepository coachingRepository;
                    CoachingSession session = coachingRepository.findById(txn.getCoachingSessionId()).orElse(null);

                    if (session != null) {
                        session.setIsPaid(true);
                        // Có thể đổi status sang CONFIRMED nếu quy trình yêu cầu
                        // session.setStatus(ECoachingStatus.CONFIRMED);
                        coachingRepository.save(session);
                    }
                }
            }

            // A. CONFIRM VOUCHER (Logic chung)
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

            // B. CONFIRM REFERRAL (Logic chung)
            referralService.processReferralSuccess(txn.getId());

        } else {
            // === FAILED (THANH TOÁN THẤT BẠI) ===
            txn.setStatus(TransactionStatus.FAILED);

            // Hủy Voucher (Hoàn lại mã)
            if (txn.getVoucherIssuanceId() != null) {
                issuanceRepository.deleteById(txn.getVoucherIssuanceId());
                txn.setVoucherIssuanceId(null);
            }
            transactionRepository.save(txn);

            // Chỉ xóa Lock nếu là Class (Coaching không dùng cơ chế SlotLock này)
            if (txn.getTransactionType() == TransactionType.CLASS && student != null && txn.getClassId() != null) {
                slotLockRepository.deleteByStudentIdAndTeachingClassId(student.getId(), txn.getClassId());
            }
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
            // 1. Lưu request xin hoàn tiền của khách (Code cũ của bạn)
            RefundRequest req = RefundRequest.builder()
                    .paymentTransactionId(txn.getId())
                    .amount(txn.getAmount())
                    .reason(reason).build();
            refundRepository.save(req);

            // 2. 🔥 GỌI HÀM THU HỒI HOA HỒNG CTV (Chống gian lận)
            commissionEngineService.revokeCommissionOnRefund(txn.getId());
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

        // 3. Map dữ liệu
        return participationPage.map(p -> {
            Long classId = p.getClassId();

            // Xử lý null an toàn cho classEntity
            ClassEntity tc = classRepository.findById(classId).orElse(null);

            String pStatusName = p.getStatus() != null ? p.getStatus().name() : "REGISTERED"; // Mặc định nếu DB bị Null
            int pProgress = (p.getStatus() != null && p.getStatus() == ParticipationStatus.COMPLETED) ? 100 : 0;

            if (tc == null) {
                // Nếu không tìm thấy class thực tế, trả về một response rỗng/mặc định
                return MyClassResponse.builder()
                        .classId(classId)
                        .title("Lớp học không tồn tại")
                        .participationStatus(p.getStatus().name())
                        .build();
            }

            LocalDateTime start = scheduleRepository.findStartDateByClassId(tc.getId());
            LocalDateTime end = scheduleRepository.findEndDateByClassId(tc.getId());
            LocalDateTime nextSession = scheduleRepository.findNextSession(tc.getId(), LocalDateTime.now()).orElse(null);

            // ==========================================
            // 🔥 ĐÃ FIX: Bọc Optional và Check Null Cẩn Thận
            // ==========================================

            // 1. Lấy Class Type Name
            EClassType classTypeName = null; // Hoặc kiểu Enum mặc định nếu có
            if (tc.getClassTypeId() != null) {
                classTypeName = classTypeRepository.findById(tc.getClassTypeId())
                        .map(ClassType::getCode) // Map lấy code nếu tìm thấy
                        .orElse(null); // Trả null nếu id có mà bảng ClassType không có data
            }

            // 2. Lấy Tên Giảng Viên
            String instructorName = "Đang cập nhật";
            if (tc.getInstructorId() != null) {
                instructorName = instructorProfileRepository.findById(tc.getInstructorId())
                        .map(InstructorProfile::getFullName)
                        .orElse("Đang cập nhật");
            }

            return MyClassResponse.builder()
                    .classId(tc.getId())
                    .title(tc.getTitle())
                    .thumbnail(tc.getThumbnail())
                    .instructorName(instructorName)
                    .classTypeName(classTypeName) // Frontend sẽ nhận được enum này để filter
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
    public Page<ConsultationRequest> getMyConsultationRequests(int page, int limit) {
        return Page.empty();
    }

    @Override
    public Page<Object> getMyBookings(int page, int limit) {
        return Page.empty();
    }

    @Override
    public WorkshopEnrollmentResponse getWorkshopDetailForEnrollment(Long packageId) {
        // 1. Tìm Gói dịch vụ
        ServiceEntity service = serviceRepository.findById(packageId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // 2. Tìm Lớp học đang mở (OPEN) thuộc gói này
        // Giả định Workshop chỉ có 1 lớp active tại 1 thời điểm.
        // Lấy lớp có ngày bắt đầu gần nhất trong tương lai.
        List<ClassEntity> classes = classRepository.findAvailableClassesByService(
                packageId,
                ClassStatus.OPEN,
                LocalDateTime.now()
        );

        if (classes.isEmpty()) {
            throw new AppException(ErrorCode.CLASS_NOT_FOUND); // Hoặc trả về DTO rỗng tùy logic
        }

        // Lấy lớp đầu tiên (Sớm nhất)
        ClassEntity clazz = classes.get(0);

        // 3. Lấy thông tin Lịch học (Schedule)
        ClassSchedule schedule = classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(clazz.getId())
                .orElse(new ClassSchedule()); // Tránh null pointer

        // 4. Lấy thông tin Proposal (Nội dung gốc)
        WorkshopProposal proposal = null;
        if (clazz.getWorkshopProposalId() != null) {
            proposal = workshopProposalRepository.findById(clazz.getWorkshopProposalId()).orElse(null);
        }

        // 5. Lấy thông tin Giảng viên
        String instructorName = "Đội ngũ GoalIn";
        String instructorAvatar = null;
        String instructorBio = "Chuyên gia đào tạo";

        if (clazz.getInstructorId() != null) {
            InstructorProfile instructor = instructorRepository.findByUserId(clazz.getInstructorId()).orElse(null);
            if (instructor != null) {
                instructorName = instructor.getUser().getFullName();
                instructorAvatar = instructor.getAvatar();
                instructorBio = instructor.getExpertise(); // Hoặc bio
            }
        }

        // 6. Tính toán slot
        int capacity = clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 50;
        // Cần query count số lượng đã đăng ký
        long enrolled = classParticipationRepository.countByClassIdAndStatus(clazz.getId(), ParticipationStatus.REGISTERED); // Giả sử status
        long remaining = Math.max(0, capacity - enrolled);

        // 7. Map dữ liệu ra DTO
        return WorkshopEnrollmentResponse.builder()
                .id(service.getId())
                .classId(clazz.getId())
                .title(clazz.getTitle()) // Lấy title của lớp (thường update từ proposal)
                // Ưu tiên lấy description từ Proposal vì nó chi tiết hơn, nếu ko có lấy từ Class
                .description(proposal != null ? proposal.getDescription() : clazz.getDescription())
                .contentDetail(proposal != null ? proposal.getOutline() : "")
                .thumbnail(clazz.getThumbnail()) // Ảnh bìa
                .price(clazz.getPrice())

                // Schedule
                .startDate(schedule.getStartTime())
                .endDate(schedule.getEndTime())
                .duration(calculateDuration(schedule.getStartTime(), schedule.getEndTime()))
                .platform("Google Meet") // Hoặc logic check isCustomLink

                // Status
                .maxParticipants(capacity)
                .enrolledCount(enrolled)
                .remainingSlots(remaining)
                .status(remaining > 0 ? "OPEN" : "FULL")

                // Instructor
                .instructorName(instructorName)
                .instructorAvatar(instructorAvatar)
                .instructorBio(instructorBio)
                .build();
    }

    // Helper tính giờ
    private Double calculateDuration(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return 0.0;
        long minutes = java.time.Duration.between(start, end).toMinutes();
        return Math.round((minutes / 60.0) * 10.0) / 10.0;
    }

    // Trong EnrollmentServiceImpl implements
    @Override
    public BookingResponse createCoachingPayment(Long sessionId, User currentUser, String clientIp) {
        // 1. Lấy thông tin phiên Coaching
        CoachingSession session = coachingRepository.findById(sessionId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // 2. Validate
        if (!session.getStudentId().equals(currentUser.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        if (session.getIsPaid()) {
            throw new AppException(ErrorCode.PAYMENT_ALREADY_PROCESSED);
        }
        log.info("Hello toi day roi 1");

        // 3. Tìm Transaction đã được tạo sẵn lúc Admin xếp lịch (trong CoachingServiceImpl)
        PaymentTransaction txn = transactionRepository.findFirstByCoachingSessionIdAndUserIdAndTransactionTypeAndStatus(
                session.getId(),
                currentUser.getId(),
                TransactionType.COACHING_1_1,
                TransactionStatus.PENDING
        ).orElseThrow(() -> new AppException(ErrorCode.TRANSACTION_NOT_FOUND));
        log.info("Hello toi day roi 2");

        // 4. Tạo URL thanh toán VNPAY dựa trên Transaction cũ
        // Lưu ý: txnRef phải giữ nguyên để IPN còn tìm thấy
        String paymentUrl = vnPayService.createPaymentUrl(
                txn.getAmount().longValue(),
                txn.getTxnRef(),
                clientIp,
                null // <--- QUAN TRỌNG: Để null để VNPAY dùng link mặc định trong config
        );
        log.info("Payment URL created: {}", paymentUrl);
        return BookingResponse.builder()
                .transactionId(txn.getId())
                .finalAmount(txn.getAmount())
                .paymentUrl(paymentUrl)
                .build();
    }

    // ========================================================================
    // ĐĂNG KÝ TRỰC TIẾP LỚP HỌC MIỄN PHÍ (WORKSHOP)
    // ========================================================================
    @Override
    @Transactional
    public Map<String, Object> registerFreeClass(Long classId, User currentUser) {
        // 1. Kiểm tra User đăng nhập
        if (currentUser == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        Long userId = currentUser.getId();

        StudentProfiles student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // 2. Tìm lớp học
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (clazz.getStatus() != ClassStatus.OPEN) {
            throw new AppException(ErrorCode.INVALID_REQUEST); // Lớp không mở
        }

        // 3. ĐẢM BẢO LỚP NÀY MIỄN PHÍ 100% (Chống hack gọi API này cho lớp có phí)
        BigDecimal originalPrice = clazz.getPrice();
        if (originalPrice == null && clazz.getServiceId() != null) {
            ServiceEntity parentPackage = serviceRepository.findById(clazz.getServiceId()).orElse(null);
            if (parentPackage != null) {
                originalPrice = parentPackage.getDefaultPrice();
            }
        }
        if (originalPrice == null) originalPrice = BigDecimal.ZERO;

        if (originalPrice.compareTo(BigDecimal.ZERO) > 0) {
            throw new AppException(ErrorCode.INVALID_REQUEST); // Lớp có phí phải qua API Booking/VNPAY
        }

        // 4. Kiểm tra sĩ số (Slots)
        long confirmed = classParticipationRepository.countByClassIdAndStatus(clazz.getId(), ParticipationStatus.REGISTERED);
        long locked = slotLockRepository.countByTeachingClassIdAndExpiredAtAfter(clazz.getId(), LocalDateTime.now());
        int targetCount = clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 50;

        if (confirmed + locked >= targetCount) {
            throw new AppException(ErrorCode.CLASS_IS_FULL); // Đã hết chỗ
        }

        // 5. Kiểm tra xem đã đăng ký chưa (Chống spam)
        if (classParticipationRepository.existsByStudentIdAndClassId(student.getId(), clazz.getId())) {
            throw new AppException(ErrorCode.ALREADY_ENROLLED); // Bạn đã đăng ký rồi
        }

        // 6. LƯU VÀO DATABASE (Ghi danh thành công)
        ClassParticipation participation = new ClassParticipation();
        participation.setStudentId(student.getId());
        participation.setClassId(clazz.getId());
        participation.setStatus(ParticipationStatus.REGISTERED); // Trạng thái Đã Đăng Ký
        participation.setCreatedAt(LocalDateTime.now());
        classParticipationRepository.save(participation);

        // 7. (Tùy chọn) Lưu một Transaction 0đ để lưu vết kế toán cho đồng bộ dữ liệu hệ thống
        String txnRef = "FREE-" + System.currentTimeMillis() + "-" + userId;
        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId)
                .studentId(student.getId())
                .classId(clazz.getId())
                .txnRef(txnRef)
                .amount(BigDecimal.ZERO)
                .originalAmount(BigDecimal.ZERO)
                .transactionType(TransactionType.CLASS)
                .status(TransactionStatus.PAID)
                .provider("SYSTEM_FREE")
                .currency("VND")
                .paymentTime(LocalDateTime.now())
                .build();
        transactionRepository.save(txn);

        // Trả về JSON thông báo thành công cho Frontend
        return Map.of(
                "status", "SUCCESS",
                "message", "Đăng ký lớp học miễn phí thành công",
                "classId", clazz.getId()
        );
    }
}