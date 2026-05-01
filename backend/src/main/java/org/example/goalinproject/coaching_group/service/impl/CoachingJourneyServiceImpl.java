package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.DiscResultRequest;
import org.example.goalinproject.coaching_group.dto.request.TargetTypeRequest;
import org.example.goalinproject.coaching_group.dto.response.DiscResultResponse;
import org.example.goalinproject.coaching_group.dto.response.JourneyStatusResponse;
import org.example.goalinproject.coaching_group.dto.response.TargetTypeResponse;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
import org.example.goalinproject.coaching_group.service.CoachingJourneyService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoachingJourneyServiceImpl implements CoachingJourneyService {

    private final StudentProfileRepository studentProfileRepository;
    private final TagRepository tagRepository;
    private final UserTagRepository userTagRepository;
    private final UserWalletRepository userWalletRepository;
    private final ClassBookingRepository classBookingRepository;
    private final FeedbackResponseRepository feedbackResponseRepository;
    private final StudentJourneyRepository studentJourneyRepository;
    private final CoachingPathwayRepository coachingPathwayRepository;
    private final ClassRepository classRepository;
    private final BookingTimeSlotRepository bookingTimeSlotRepository;

    @Override
    @Transactional
    public TargetTypeResponse updateTargetType(Long userId, TargetTypeRequest request) {
        log.info("Updating target type for user: {}", userId);

        StudentProfiles profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ học viên cho user ID: " + userId));

        // 1. Cập nhật Profile
        String targetTypeCode = request.getTargetType().name(); // VD: TARGET_9_11
        profile.setTargetType(targetTypeCode);
        studentProfileRepository.save(profile);

        // 2. Tự động sinh Tag và gắn cho học sinh (Giống hệt DISC)
        Tag tag = tagRepository.findByTagKey(targetTypeCode)
                .orElseGet(() -> {
                    log.warn("Tag {} chưa có trong DB. Đang tự động tạo mới...", targetTypeCode);
                    Tag newTag = Tag.builder()
                            .tagKey(targetTypeCode)
                            .tagName(targetTypeCode.equals("TARGET_9_11") ? "Lớp 9-11" : "Lớp 12")
                            .isSystem(true)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();
                    return tagRepository.save(newTag);
                });

        boolean isAlreadyAssigned = userTagRepository.existsByUserIdAndTagId(userId, tag.getId());
        if (!isAlreadyAssigned) {
            UserTag userTag = UserTag.builder()
                    .userId(userId)
                    .tagId(tag.getId())
                    .assignedAt(LocalDateTime.now())
                    .build();
            userTagRepository.save(userTag);
        }

        return TargetTypeResponse.builder()
                .userId(userId)
                .targetType(profile.getTargetType())
                .build();
    }

    @Override
    @Transactional
    public DiscResultResponse saveDiscResult(Long userId, DiscResultRequest request) {
        log.info("Saving DISC result for user: {}", userId);

        StudentProfiles profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ học viên cho user ID: " + userId));

        profile.setLatestDiscType(request.getDiscType());
        profile.setLatestDiscDate(LocalDateTime.now());
        studentProfileRepository.save(profile);

        String tagKey = "DISC_" + request.getDiscType().toUpperCase();

        Tag tag = tagRepository.findByTagKey(tagKey)
                .orElseGet(() -> {
                    log.warn("Tag {} chưa có trong DB. Đang tự động tạo mới...", tagKey);
                    Tag newTag = Tag.builder()
                            .tagKey(tagKey)
                            .tagName("Nhóm tính cách " + request.getDiscType().toUpperCase())
                            .isSystem(true)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();
                    return tagRepository.save(newTag);
                });

        boolean isAlreadyAssigned = userTagRepository.existsByUserIdAndTagId(userId, tag.getId());
        if (!isAlreadyAssigned) {
            UserTag userTag = UserTag.builder()
                    .userId(userId)
                    .tagId(tag.getId())
                    .assignedAt(LocalDateTime.now())
                    .build();
            userTagRepository.save(userTag);
        }

        return DiscResultResponse.builder()
                .assignedTags(List.of(tagKey))
                .build();
    }

    @Override
    public JourneyStatusResponse getJourneyStatus(Long userId) {
        log.info("Checking journey status for user: {}", userId);

        List<String> currentTags = tagRepository.findTagKeysByUserId(userId);

        String currentStage = "NO_PACKAGE";
        String pathwayName = null;
        Integer targetSessionIndex = 0;
        Integer totalSessions = 0;
        Long currentPathwayId = null;

        Long matchedClassId = null;
        String className = null;
        BigDecimal totalPrice = BigDecimal.ZERO;
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal depositAmount = BigDecimal.ZERO;
        BigDecimal finalAmount = BigDecimal.ZERO;

        Integer daysWaiting = 0;
        List<String> selectedSlots = new ArrayList<>();
        boolean isRated = false;

        // =================================================================
        // 1. QUÉT HÀNH TRÌNH CHUNG (Macro-state) TRƯỚC
        // =================================================================
        List<StudentJourney> journeys = studentJourneyRepository.findAllByStudentId(userId);
        StudentJourney activeJourney = journeys.stream()
                .filter(j -> j.getStatus() == JourneyStatus.IN_PROGRESS || j.getStatus() == JourneyStatus.COMPLETED)
                .findFirst()
                .orElse(null);

        if (activeJourney != null) {
            targetSessionIndex = activeJourney.getCurrentSessionIndex();
            totalSessions = activeJourney.getTotalPurchasedSessions();
            currentPathwayId = activeJourney.getPathwayId();

            if (currentPathwayId != null) {
                pathwayName = coachingPathwayRepository.findById(currentPathwayId)
                        .map(CoachingPathway::getName)
                        .orElse("Lộ trình Coaching chuyên sâu");

                Optional<FeedbackResponse> fb = feedbackResponseRepository
                        .findByStudentIdAndClassIdAndTargetType(userId, currentPathwayId, "PATHWAY");
                isRated = fb.isPresent();
            }
        }

        // =================================================================
        // 2. QUÉT BỂ CHỜ (Micro-state) ĐỂ QUYẾT ĐỊNH MÀN HÌNH FRONTEND
        // =================================================================
        // 🔥 FIX 1: Bổ sung PENDING_SURVEY
        List<BookingStatus> activeStatuses = Arrays.asList(
                BookingStatus.WAITING,
                BookingStatus.PROPOSED_MATCH,
                BookingStatus.MATCHED,
                BookingStatus.CONFIRMED,
                BookingStatus.PENDING_SURVEY,
                BookingStatus.COMPLETED
        );

        Optional<ClassBooking> activeBooking = classBookingRepository
                .findFirstByStudentIdAndStatusInOrderByUpdatedAtDesc(userId, activeStatuses);

        // 🔥 FIX 2: BẢNG CỬU CHƯƠNG TRẠNG THÁI
        if (activeJourney != null && activeJourney.getStatus() == JourneyStatus.COMPLETED) {
            currentStage = "COMPLETED"; // Ưu tiên 1: Đã tốt nghiệp thì chốt luôn
        }
        else if (activeBooking.isPresent()) {
            // Đang học dở (IN_PROGRESS) -> Xem Booking nó đang ở bước nào
            ClassBooking booking = activeBooking.get();
            BookingStatus status = booking.getStatus();
            matchedClassId = booking.getMatchedClassId();
            targetSessionIndex = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : targetSessionIndex;
            currentPathwayId = booking.getPathwayId();

            // Tính tiền
            if (booking.getPathwayId() != null) {
                CoachingPathway pathway = coachingPathwayRepository.findById(booking.getPathwayId()).orElse(null);
                if (pathway != null) {
                    pathwayName = pathway.getName();
                    totalSessions = pathway.getTotalSessions();
                    totalPrice = pathway.getPrice();

                    // Lấy discount từ database lên (Nếu có)
                    discountAmount = booking.getDiscountAmount() != null ? booking.getDiscountAmount() : BigDecimal.ZERO;

                    depositAmount = booking.getDepositAmount() != null ? booking.getDepositAmount() : totalPrice.multiply(new BigDecimal("0.30"));

                    // Trừ cả cọc và discount
                    finalAmount = totalPrice.subtract(depositAmount).subtract(discountAmount);

                    // Tránh trường hợp âm tiền
                    if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
                        finalAmount = BigDecimal.ZERO;
                    }
                }
            }

            // Tính số ngày đã chờ
            daysWaiting = (int) java.time.temporal.ChronoUnit.DAYS.between(
                    booking.getWaitingSince() != null ? booking.getWaitingSince() : booking.getCreatedAt(),
                    LocalDateTime.now()
            );
            if (daysWaiting < 1) daysWaiting = 1;

            // Xử lý Slot...
            List<BookingTimeSlot> timeSlots = bookingTimeSlotRepository.findByBookingId(booking.getId());
            for (BookingTimeSlot ts : timeSlots) {
                String dayName = "Chưa rõ";
                if (ts.getDayOfWeek() != null) {
                    switch (ts.getDayOfWeek()) {
                        case MON: dayName = "Thứ 2"; break;
                        case TUE: dayName = "Thứ 3"; break;
                        case WED: dayName = "Thứ 4"; break;
                        case THU: dayName = "Thứ 5"; break;
                        case FRI: dayName = "Thứ 6"; break;
                        case SAT: dayName = "Thứ 7"; break;
                        case SUN: dayName = "Chủ nhật"; break;
                    }
                }
                String timeLabel = ts.getTimeSlot();
                if (timeLabel != null) {
                    switch (timeLabel.toUpperCase()) {
                        case "MORNING": timeLabel = "Sáng (08:00 - 12:00)"; break;
                        case "AFTERNOON": timeLabel = "Chiều (13:00 - 17:00)"; break;
                        case "EVENING": timeLabel = "Tối (18:00 - 22:00)"; break;
                    }
                }
                selectedSlots.add(dayName + " - " + timeLabel);
            }

            // Lấy tên lớp
            if (matchedClassId != null) {
                className = classRepository.findById(matchedClassId)
                        .map(ClassEntity::getTitle) // Nếu có class, lấy Title
                        .orElse(className);         // Nếu không có, giữ nguyên giá trị cũ của className
            }

            // 🔥 QUYẾT ĐỊNH FRONTEND RENDER MÀN NÀO DỰA VÀO BOOKING
            switch (status) {
                case PENDING_SURVEY:
                    currentStage = "PENDING_SURVEY"; // UI sẽ hiển thị Nút làm bài Survey
                    break;
                case COMPLETED:
                    currentStage = "COMPLETED";
                    break;
                case WAITING:
                case PROPOSED_MATCH:
                    currentStage = "WAITING_POOL"; // UI sẽ hiển thị Màn hình "Đang chờ xếp lớp"
                    break;
                case MATCHED:
                    currentStage = "MATCHED"; // UI hiển thị nút Đóng tiền 70%
                    break;
                case CONFIRMED:
                    currentStage = "IN_CLASS"; // UI hiển thị thông tin lớp học, link meet
                    break;
            }
        }
        else {
            // Không có Booking nào active (Vd: Chưa mua, hoặc đã hủy)
            UserWallet wallet = userWalletRepository.findByUserId(userId).orElse(null);
            if (wallet != null && wallet.getAvailableCredit() != null && wallet.getAvailableCredit().intValue() > 0) {
                currentStage = "READY_TO_BOOK";
            }
        }

        // =================================================================
        // 3. TRẢ VỀ FRONTEND
        // =================================================================
        return JourneyStatusResponse.builder()
                .hasPackage(activeJourney != null || activeBooking.isPresent())
                .currentStage(currentStage)
                .currentTags(currentTags)
                .pathwayId(currentPathwayId)
                .pathwayName(pathwayName)
                .targetSessionIndex(targetSessionIndex)
                .totalSessions(totalSessions)
                .daysWaiting(daysWaiting)
                .selectedSlots(selectedSlots)
                .matchedClassId(matchedClassId)
                .className(className)
                .totalPrice(totalPrice)
                .discountAmount(discountAmount)
                .depositAmount(depositAmount)
                .finalAmount(finalAmount)
                .Rated(isRated)
                .build();
    }
}