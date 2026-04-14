package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.BookClassRequest;
import org.example.goalinproject.coaching_group.dto.request.BookingSlotDto;
import org.example.goalinproject.coaching_group.dto.request.PayFinalRequest;
import org.example.goalinproject.coaching_group.dto.response.*;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.DayOfWeekEnum;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
import org.example.goalinproject.coaching_group.enums.WalletTransactionType;
import org.example.goalinproject.coaching_group.service.CoachingClassService;
import org.example.goalinproject.coaching_group.dto.request.CancelClassRequest;
import org.example.goalinproject.common.payment.vnpay.service.VnPayService;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoachingClassServiceImpl implements CoachingClassService {

    private final SessionBlueprintRepository sessionBlueprintRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final TagRepository tagRepository;
    private final ClassBookingRepository classBookingRepository;
    private final BookingTimeSlotRepository bookingTimeSlotRepository;
    private final UserWalletRepository userWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final ClassRepository classRepository;
    private final CoachingRefundRuleRepository coachingRefundRuleRepository;
    private final ClassScheduleRepository classScheduleRepository;

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final VnPayService vnPayService;

    // === CÁC REPO MỚI THEO KIẾN TRÚC ADAPTIVE LEARNING ===
    private final CoachingPathwayRepository coachingPathwayRepository;
    private final PathwaySessionRepository pathwaySessionRepository;
    private final StudentJourneyRepository studentJourneyRepository;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    // =================================================================
    // 1. GỢI Ý GÓI LỘ TRÌNH (THAY VÌ GỢI Ý BLUEPRINT)
    // =================================================================
    @Override
    public List<RecommendedClassResponse> getRecommendedClasses(Long userId) {
        StudentProfiles profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy profile học viên"));

        String targetType = profile.getTargetType(); // VD: TARGET_9_11 hoặc TARGET_12
        log.info("Đang tìm Gói Lộ Trình (Pathway) cho User {} với Target: {}", userId, targetType);

        // Lấy các Gói Lộ Trình (Pathway) đang Active
        List<CoachingPathway> activePathways = coachingPathwayRepository.findByIsActiveTrue();
        List<RecommendedClassResponse> recommendedClasses = new ArrayList<>();

        for (CoachingPathway pathway : activePathways) {
            // Lọc: Chỉ gợi ý những gói đúng độ tuổi của học viên
            if (targetType != null && targetType.equals(pathway.getTargetAgeGroup())) {

                recommendedClasses.add(RecommendedClassResponse.builder()
                        .id(pathway.getId())
                        // Lưu ý: DTO cũ của bác dùng blueprintId, tôi mượn nó để chứa pathwayId luôn cho FE đỡ phải sửa
                        .blueprintId(pathway.getId())
                        .name(pathway.getName())
                        .defaultPrice(pathway.getPrice()) // Giá lấy từ Pathway
                        .matchScore(100) // Khớp đúng độ tuổi là 100%
                        .matchedTags(List.of(targetType))
                        .description("Gói lộ trình " + pathway.getTotalSessions() + " buổi. Sĩ số: " + pathway.getMinStudents() + "-" + pathway.getMaxStudents() + " học viên.")
                        .build());
            }
        }

        return recommendedClasses;
    }

    // =================================================================
    // 2. MUA GÓI VÀ ĐẶT CỌC 30%
    // =================================================================
    @Override
    @Transactional
    public PaymentRedirectResponse bookAndDeposit(Long userId, Long pathwayId, BookClassRequest request, String clientIp) {
        log.info("User {} đặt cọc mua Gói lộ trình (Pathway) {}", userId, pathwayId);

        // 🔥 CHỐT CHẶN: Kiểm tra xem học sinh có đang học dở dang gói nào không?
        boolean isCurrentlyStudying = studentJourneyRepository.findByStudentIdAndStatus(userId, JourneyStatus.IN_PROGRESS).isPresent();
        if (isCurrentlyStudying) {
            throw new RuntimeException("Bạn đang có một Lộ trình học dở dang. Vui lòng hoàn thành lộ trình hiện tại trước khi đăng ký gói mới!");
        }

        // 🔥 CHỐT CHẶN 2: Kiểm tra xem học sinh có đang kẹt ở Bể chờ hoặc chưa thanh toán xong không?
        List<BookingStatus> blockingStatuses = Arrays.asList(
                BookingStatus.PENDING_DEPOSIT, BookingStatus.WAITING,
                BookingStatus.PROPOSED_MATCH, BookingStatus.MATCHED, BookingStatus.CONFIRMED
        );
        boolean isStuckInPool = classBookingRepository.findFirstByStudentIdAndStatusInOrderByUpdatedAtDesc(userId, blockingStatuses).isPresent();
        if (isStuckInPool) {
            throw new RuntimeException("Bạn đang có một yêu cầu đăng ký chưa hoàn tất hoặc đang chờ xếp lớp. Vui lòng kiểm tra lại 'Không gian học tập'!");
        }
        // 1. Lấy thông tin Gói Lộ Trình
        CoachingPathway pathway = coachingPathwayRepository.findById(pathwayId)
                .orElseThrow(() -> new RuntimeException("Gói Lộ trình không tồn tại"));

        // 2. Tìm Blueprint của Buổi số 1 để ném học sinh vào Bể chờ
        PathwaySession firstSession = pathwaySessionRepository.findByPathwayIdAndSessionIndex(pathwayId, 1)
                .orElseThrow(() -> new RuntimeException("Lỗi cấu hình: Gói lộ trình này chưa có Buổi học số 1!"));

        // 3. Tính 30% giá tiền của GÓI
        BigDecimal depositAmount = pathway.getPrice().multiply(new BigDecimal("0.30"));

        // 4. Tạo Bể chờ (Cho Blueprint của buổi 1)
        ClassBooking booking = new ClassBooking();
        booking.setStudentId(userId);
        booking.setBlueprintId(firstSession.getBlueprintId()); // Chờ ghép lớp cho Buổi 1
        booking.setPathwayId(pathway.getId()); // Lưu lại ID của Gói để lúc thanh toán xong còn biết đường in Vé
        booking.setTargetSessionIndex(1);
        booking.setStatus(BookingStatus.PENDING_DEPOSIT);
        booking.setDepositAmount(depositAmount);
        booking = classBookingRepository.save(booking);

        // 5. Lưu lịch rảnh (Giữ nguyên logic của bác)
        if (request.getAvailableSlots() != null && !request.getAvailableSlots().isEmpty()) {
            for (BookingSlotDto slotDto : request.getAvailableSlots()) {
                BookingTimeSlot timeSlot = new BookingTimeSlot();
                timeSlot.setBookingId(booking.getId());
                timeSlot.setDayOfWeek(DayOfWeekEnum.valueOf(slotDto.getDayOfWeek().toUpperCase()));
                timeSlot.setTimeSlot(slotDto.getTimeSlot());
                bookingTimeSlotRepository.save(timeSlot);
            }
        }

        // 6. Tạo Transaction VNPAY
        String txnRef = "DEP_" + booking.getId() + "_" + System.currentTimeMillis();
        PaymentTransaction txn = new PaymentTransaction();
        txn.setUserId(userId);
        txn.setStudentId(studentProfileRepository.findByUserId(userId).get().getId());
        txn.setAmount(depositAmount);
        txn.setOriginalAmount(pathway.getPrice());
        txn.setTransactionType(TransactionType.COACHING_PACKAGE);
        txn.setStatus(TransactionStatus.PENDING);
        txn.setTxnRef(txnRef);
        paymentTransactionRepository.save(txn);

        String paymentUrl = vnPayService.createPaymentUrl(depositAmount.longValue(), txnRef, clientIp, frontendUrl + "/enrollment/coaching-group/payment-result");

        return PaymentRedirectResponse.builder()
                .status(booking.getStatus().name())
                .bookingId(booking.getId())
                .paymentUrl(paymentUrl)
                .build();
    }

    // =================================================================
    // 3. THANH TOÁN 70% CÒN LẠI
    // =================================================================
    @Override
    @Transactional
    public PaymentRedirectResponse payFinal(Long userId, Long matchedClassId, PayFinalRequest request, String clientIp) {
        log.info("User {} paying final amount for class {}", userId, matchedClassId);

        ClassBooking booking = classBookingRepository.findByStudentIdAndMatchedClassIdAndStatus(
                        userId, matchedClassId, BookingStatus.MATCHED)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu MATCHED cho lớp này"));

        // Lấy giá từ Gói Lộ Trình (CoachingPathway) thay vì Blueprint
        CoachingPathway pathway = coachingPathwayRepository.findById(booking.getPathwayId())
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Gói Lộ Trình gốc."));

        BigDecimal finalAmount = pathway.getPrice().multiply(new BigDecimal("0.70"));
        BigDecimal amountToPayCash = finalAmount;

        // ... [GIỮ NGUYÊN TOÀN BỘ LOGIC TRỪ VÍ INTERNAL CREDIT CỦA BÁC Ở ĐÂY] ...
        if (Boolean.TRUE.equals(request.getUseCredit())) {
            UserWallet wallet = userWalletRepository.findByUserId(userId).orElse(null);
            if (wallet != null && wallet.getAvailableCredit().compareTo(BigDecimal.ZERO) > 0) {
                if (wallet.getAvailableCredit().compareTo(finalAmount) >= 0) {
                    wallet.setAvailableCredit(wallet.getAvailableCredit().subtract(finalAmount));
                    userWalletRepository.save(wallet);

                    WalletTransaction wTxn = new WalletTransaction();
                    wTxn.setWalletId(wallet.getId());
                    wTxn.setAmount(finalAmount.negate());
                    wTxn.setTransactionType(WalletTransactionType.PAYMENT);
                    wTxn.setReferenceId(booking.getId());
                    wTxn.setNote("Trừ ví hoàn tất thanh toán lớp " + matchedClassId);
                    walletTransactionRepository.save(wTxn);

                    confirmClassAndAddStudent(booking, userId, matchedClassId);

                    return PaymentRedirectResponse.builder()
                            .status("CONFIRMED")
                            .bookingId(booking.getId())
                            .paymentUrl(null)
                            .build();
                } else {
                    amountToPayCash = finalAmount.subtract(wallet.getAvailableCredit());
                    WalletTransaction wTxn = new WalletTransaction();
                    wTxn.setWalletId(wallet.getId());
                    wTxn.setAmount(wallet.getAvailableCredit().negate());
                    wTxn.setTransactionType(WalletTransactionType.PAYMENT);
                    wTxn.setReferenceId(booking.getId());
                    wTxn.setNote("Trừ sạch ví thanh toán 1 phần lớp " + matchedClassId);
                    walletTransactionRepository.save(wTxn);

                    wallet.setAvailableCredit(BigDecimal.ZERO);
                    userWalletRepository.save(wallet);
                }
            }
        }

        // TẠO GIAO DỊCH VNPAY (Giá trị truyền vào VNPAY là phần còn thiếu)
        String txnRef = "FIN_" + booking.getId() + "_" + System.currentTimeMillis();
        PaymentTransaction txn = new PaymentTransaction();
        txn.setUserId(userId);
        txn.setStudentId(studentProfileRepository.findByUserId(userId).get().getId());
        txn.setAmount(amountToPayCash);
        txn.setOriginalAmount(pathway.getPrice());
        txn.setTransactionType(TransactionType.COACHING_PACKAGE);
        txn.setStatus(TransactionStatus.PENDING);
        txn.setTxnRef(txnRef);
        paymentTransactionRepository.save(txn);

        String paymentUrl = vnPayService.createPaymentUrl(amountToPayCash.longValue(), txnRef, clientIp, frontendUrl + "/enrollment/coaching-group/payment-result");

        return PaymentRedirectResponse.builder()
                .status("PENDING_FINAL_PAYMENT")
                .bookingId(booking.getId())
                .paymentUrl(paymentUrl)
                .build();
    }

    private void confirmClassAndAddStudent(ClassBooking booking, Long userId, Long classId) {
        booking.setStatus(BookingStatus.CONFIRMED);
        classBookingRepository.save(booking);

        ClassParticipation participation = new ClassParticipation();
        participation.setClassId(classId);
        participation.setStudentId(studentProfileRepository.findByUserId(userId).get().getId());
        participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
        classParticipationRepository.save(participation);
    }

    // =================================================================
    // 4. XEM TRƯỚC HỦY VÀ HOÀN TIỀN
    // =================================================================
    @Override
    public CancelPreviewResponse previewCancelRefund(Long userId, Long pathwayId) {
        log.info("Preview refund for User {} and Pathway ID {}", userId, pathwayId);

        // 1. Tìm Booking (Vé) của học sinh dựa trên Gói lộ trình
        List<BookingStatus> activeStatuses = Arrays.asList(
                BookingStatus.WAITING, BookingStatus.PROPOSED_MATCH,
                BookingStatus.MATCHED, BookingStatus.CONFIRMED
        );

        ClassBooking booking = classBookingRepository.findFirstByStudentIdAndPathwayIdAndStatusInOrderByUpdatedAtDesc(
                userId, pathwayId, activeStatuses
        ).orElseThrow(() -> new RuntimeException("Không tìm thấy dữ liệu đặt cọc hợp lệ hoặc bạn đã hoàn thành lộ trình (Không thể tự hủy)."));

        CoachingPathway pathway = coachingPathwayRepository.findById(booking.getPathwayId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Gói Lộ Trình tương ứng."));

        // 2. Tính tiền gốc đã nộp
        BigDecimal totalPaid = BigDecimal.ZERO;
        if (booking.getStatus() == BookingStatus.WAITING || booking.getStatus() == BookingStatus.MATCHED || booking.getStatus() == BookingStatus.PROPOSED_MATCH) {
            totalPaid = booking.getDepositAmount() != null ? booking.getDepositAmount() : BigDecimal.ZERO; // Mới đóng 30%
        } else if (booking.getStatus() == BookingStatus.CONFIRMED) {
            totalPaid = pathway.getPrice(); // Đã đóng 100%
        }

        // 3. Khởi tạo biến luật hoàn tiền
        String ruleCode = "WAITING_POOL";
        BigDecimal refundAmount = BigDecimal.ZERO;
        BigDecimal feeAmount = BigDecimal.ZERO;
        String ruleDescription = "";

        StudentJourney journey = studentJourneyRepository.findByStudentIdAndStatus(userId, JourneyStatus.IN_PROGRESS).orElse(null);

        // 4. KIỂM TRA LUẬT CHO NGƯỜI ĐÃ ĐÓNG FULL TIỀN (CONFIRMED)
        if (booking.getStatus() == BookingStatus.CONFIRMED) {

            if (journey != null && journey.getCurrentSessionIndex() > 1) {
                // Đã học buổi 2 trở đi
                ruleCode = "AFTER_START";
                CoachingRefundRule rule = coachingRefundRuleRepository.findByRuleCodeAndIsActiveTrue(ruleCode).orElseThrow();
                ruleDescription = rule.getDescription();

                long totalSessions = journey.getTotalPurchasedSessions();
                long pastSessions = journey.getCurrentSessionIndex() - 1; // Số buổi ĐÃ HỌC XONG

                if (totalSessions > 0) {
                    BigDecimal pricePerSession = totalPaid.divide(BigDecimal.valueOf(totalSessions), 2, java.math.RoundingMode.HALF_UP);
                    feeAmount = pricePerSession.multiply(BigDecimal.valueOf(pastSessions));
                    refundAmount = totalPaid.subtract(feeAmount);
                }
            } else {
                // Chưa khai giảng (hoặc đang kẹt ở bể chờ nhưng đóng full)
                ClassSchedule firstSchedule = null;
                if (booking.getMatchedClassId() != null) {
                    firstSchedule = classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(booking.getMatchedClassId()).orElse(null);
                }

                if (firstSchedule == null) {
                    ruleCode = "WAITING_POOL";
                } else {
                    long hoursUntilStart = java.time.temporal.ChronoUnit.HOURS.between(LocalDateTime.now(), firstSchedule.getStartTime());
                    if (hoursUntilStart >= 48) {
                        ruleCode = "BEFORE_48H";
                    } else {
                        ruleCode = "LESS_THAN_48H";
                    }
                }

                CoachingRefundRule rule = coachingRefundRuleRepository.findByRuleCodeAndIsActiveTrue(ruleCode).orElseThrow();
                ruleDescription = rule.getDescription();
                feeAmount = totalPaid.multiply(rule.getFeePercentage()).divide(new BigDecimal("100"), 0, java.math.RoundingMode.HALF_UP);
                refundAmount = totalPaid.subtract(feeAmount);
            }
        }
        // 5. KIỂM TRA LUẬT CHO NGƯỜI MỚI CỌC 30% (WAITING, MATCHED)
        else {
            CoachingRefundRule rule = coachingRefundRuleRepository.findByRuleCodeAndIsActiveTrue(ruleCode).orElseThrow();
            ruleDescription = rule.getDescription();
            feeAmount = totalPaid.multiply(rule.getFeePercentage()).divide(new BigDecimal("100"), 0, java.math.RoundingMode.HALF_UP);
            refundAmount = totalPaid.subtract(feeAmount);
        }

        if (refundAmount.compareTo(BigDecimal.ZERO) < 0) refundAmount = BigDecimal.ZERO;

        return CancelPreviewResponse.builder()
                .totalPaid(totalPaid)
                .feeAmount(feeAmount)
                .refundAmount(refundAmount)
                .appliedRule(ruleDescription)
                .build();
    }

    // =================================================================
    // 5. CHỐT HỦY LỚP VÀ HOÀN TIỀN
    // =================================================================
    @Override
    @Transactional
    public CancelClassResponse cancelClassAndRefund(Long userId, Long pathwayId, CancelClassRequest request) {
        log.info("User {} confirms canceling pathway ID {}", userId, pathwayId);

        if (!Boolean.TRUE.equals(request.getConfirm())) {
            throw new RuntimeException("Bạn chưa xác nhận thao tác hủy lớp.");
        }

        // Gọi lại hàm Preview ở trên để lấy chính xác số tiền
        CancelPreviewResponse preview = this.previewCancelRefund(userId, pathwayId);

        List<BookingStatus> activeStatuses = Arrays.asList(
                BookingStatus.WAITING, BookingStatus.PROPOSED_MATCH,
                BookingStatus.MATCHED, BookingStatus.CONFIRMED
        );

        ClassBooking booking = classBookingRepository.findFirstByStudentIdAndPathwayIdAndStatusInOrderByUpdatedAtDesc(
                userId, pathwayId, activeStatuses
        ).orElseThrow(() -> new RuntimeException("Không tìm thấy dữ liệu lớp học có thể hủy của bạn."));

        // Hủy Booking
        booking.setStatus(BookingStatus.CANCELLED);
        classBookingRepository.save(booking);

        // Hủy Vé Tàu (Student Journey)
        studentJourneyRepository.findByStudentIdAndStatus(userId, JourneyStatus.IN_PROGRESS)
                .ifPresent(journey -> {
                    journey.setStatus(JourneyStatus.CANCELLED);
                    studentJourneyRepository.save(journey);
                });

        // Xóa khỏi danh sách lớp thực tế
        if (booking.getMatchedClassId() != null) {
            classParticipationRepository.findByClassIdAndStudentId(booking.getMatchedClassId(), userId)
                    .ifPresent(participation -> {
                        participation.setStatus(ParticipationStatus.CANCELLED);
                        participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CLOSED);
                        classParticipationRepository.save(participation);
                    });
        }

        // Bơm tiền vào ví
        BigDecimal refundAmount = preview.getRefundAmount();
        if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            UserWallet wallet = userWalletRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        UserWallet newWallet = new UserWallet();
                        newWallet.setUserId(userId);
                        newWallet.setAvailableCredit(BigDecimal.ZERO);
                        newWallet.setCreatedAt(LocalDateTime.now());
                        newWallet.setUpdatedAt(LocalDateTime.now());
                        return userWalletRepository.save(newWallet);
                    });

            wallet.setAvailableCredit(wallet.getAvailableCredit().add(refundAmount));
            wallet.setUpdatedAt(LocalDateTime.now());
            userWalletRepository.save(wallet);

            WalletTransaction walletTxn = new WalletTransaction();
            walletTxn.setWalletId(wallet.getId());
            walletTxn.setAmount(refundAmount);
            walletTxn.setTransactionType(WalletTransactionType.REFUND);
            walletTxn.setReferenceId(booking.getId());
            walletTxn.setNote(String.format("Hoàn tiền hủy Lộ trình. (Luật áp dụng: %s). Bị trừ phí: %s",
                    preview.getAppliedRule(), preview.getFeeAmount().toString()));
            walletTxn.setCreatedAt(LocalDateTime.now());
            walletTransactionRepository.save(walletTxn);
        }

        return CancelClassResponse.builder()
                .refundedAmount(refundAmount)
                .refundTo("INTERNAL_CREDIT")
                .build();
    }
}