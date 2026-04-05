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
        BigDecimal depositAmount = BigDecimal.ZERO;
        BigDecimal finalAmount = BigDecimal.ZERO;

        Integer daysWaiting = 0;
        List<String> selectedSlots = new ArrayList<>();
        boolean isRated = false;

        // =================================================================
        // 1. QUÉT BỂ CHỜ (Class Booking) - ĐÂY LÀ CHÂN ÁI ĐỂ TÌM TIỀN!
        // =================================================================
        List<BookingStatus> activeStatuses = Arrays.asList(
                BookingStatus.WAITING,
                BookingStatus.PROPOSED_MATCH,
                BookingStatus.MATCHED,
                BookingStatus.CONFIRMED
        );

        Optional<ClassBooking> activeBooking = classBookingRepository
                .findFirstByStudentIdAndStatusInOrderByUpdatedAtDesc(userId, activeStatuses);

        if (activeBooking.isPresent()) {
            ClassBooking booking = activeBooking.get();
            BookingStatus status = booking.getStatus();
            log.info("Booking status {}", status);
            matchedClassId = booking.getMatchedClassId();
            targetSessionIndex = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : 1;

            currentPathwayId = booking.getPathwayId();

            // 🔥 TÍNH TOÁN TIỀN NONG TỪ PATHWAY ID TRONG BOOKING
            if (booking.getPathwayId() != null) {
                CoachingPathway pathway = coachingPathwayRepository.findById(booking.getPathwayId()).orElse(null);
                if (pathway != null) {
                    pathwayName = pathway.getName();
                    totalSessions = pathway.getTotalSessions();
                    totalPrice = pathway.getPrice();

                    // Lấy số tiền ĐÃ CỌC THỰC TẾ từ DB (Hoặc tự nhân 30% nếu lỡ DB lưu null)
                    depositAmount = booking.getDepositAmount() != null ? booking.getDepositAmount() : totalPrice.multiply(new BigDecimal("0.30"));

                    // Phần còn lại = Tổng - Cọc
                    finalAmount = totalPrice.subtract(depositAmount);
                }
            }

            // Tính số ngày đã chờ
            daysWaiting = (int) java.time.temporal.ChronoUnit.DAYS.between(booking.getCreatedAt(), LocalDateTime.now());
            if (daysWaiting < 1) daysWaiting = 1;

            // Lấy danh sách khung giờ đã đăng ký
            // Lấy danh sách khung giờ đã đăng ký
            List<BookingTimeSlot> timeSlots = bookingTimeSlotRepository.findByBookingId(booking.getId());
            for (BookingTimeSlot ts : timeSlots) {
                // Dịch thứ trong tuần (DayOfWeekEnum)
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

                // Dịch khung giờ (timeSlot)
                String timeLabel = ts.getTimeSlot(); // Gốc có thể là MORNING, AFTERNOON...
                if (timeLabel != null) {
                    switch (timeLabel.toUpperCase()) {
                        case "MORNING": timeLabel = "Sáng (08:00 - 12:00)"; break;
                        case "AFTERNOON": timeLabel = "Chiều (13:00 - 17:00)"; break;
                        case "EVENING": timeLabel = "Tối (18:00 - 22:00)"; break;
                        // Nếu vẫn còn lọt data cũ kiểu "19:00" thì nó sẽ hiển thị nguyên gốc
                    }
                }

                selectedSlots.add(dayName + " - " + timeLabel);
            }

            // Lấy tên Lớp do AI ghép (nếu đã Matched)
            if (matchedClassId != null) {
                ClassEntity matchedClass = classRepository.findById(matchedClassId).orElse(null);
                if (matchedClass != null) {
                    className = matchedClass.getTitle(); // Lôi tên lớp AI ra khoe với học sinh
                }
            }

            // SET CURRENT STAGE CHO FRONTEND BIẾT ĐƯỜNG MÀ ĐI
            switch (status) {
                case WAITING:
                    log.info("Waiting for journey status {}", status);
                    currentStage = "WAITING_POOL";
                    break;
                case PROPOSED_MATCH:
                    currentStage = "WAITING_POOL";
                    break;
                case MATCHED:
                    currentStage = "MATCHED"; // Frontend thấy chữ này sẽ nhảy sang trang Thanh Toán 70%
                    break;
                case CONFIRMED:
                    currentStage = "IN_CLASS";
                    break;
            }
        } else {
            // Không tìm thấy vé Booking nào. Kiểm tra ví xem có credit không.
            UserWallet wallet = userWalletRepository.findByUserId(userId).orElse(null);
            if (wallet != null && wallet.getAvailableCredit() != null && wallet.getAvailableCredit().intValue() > 0) {
                currentStage = "READY_TO_BOOK";
            }
        }

        // =================================================================
        // 2. KIỂM TRA HÀNH TRÌNH (Student Journey) ĐỂ XEM TIẾN ĐỘ
        // =================================================================

        // 🔥 THÊM MỚI: Lấy cả hành trình IN_PROGRESS (Đang học) VÀ COMPLETED (Đã tốt nghiệp)
        List<JourneyStatus> checkStatuses = Arrays.asList(JourneyStatus.IN_PROGRESS, JourneyStatus.COMPLETED);

        // Giả sử repository của bạn có hàm findFirstByStudentIdAndStatusIn...
        // NẾU KHÔNG CÓ HÀM NÀY, tôi viết logic lấy List rồi lấy phần tử đầu tiên để dễ chạy nhất:
        List<StudentJourney> journeys = studentJourneyRepository.findAllByStudentId(userId); // Bạn cần có hàm này

        StudentJourney activeJourney = journeys.stream()
                .filter(j -> j.getStatus() == JourneyStatus.IN_PROGRESS || j.getStatus() == JourneyStatus.COMPLETED)
                .findFirst()
                .orElse(null);

        if (activeJourney != null) {
            targetSessionIndex = activeJourney.getCurrentSessionIndex();
            totalSessions = activeJourney.getTotalPurchasedSessions();
            currentPathwayId = activeJourney.getPathwayId();

            // 🔥 SỬA LỖI Ở ĐÂY: Dùng pathwayId query sang bảng Pathway để lấy Tên
            if (currentPathwayId != null) {
                pathwayName = coachingPathwayRepository.findById(currentPathwayId)
                        .map(CoachingPathway::getName)
                        .orElse("Lộ trình Coaching chuyên sâu");
            }

            // Quyết định trạng thái trả về Frontend
            if (activeJourney.getStatus() == JourneyStatus.COMPLETED) {
                currentStage = "COMPLETED"; // 🔥 Đã tốt nghiệp
            } else {
                currentStage = "IN_CLASS"; // Đang học
            }

            // 🔥 KIỂM TRA ĐÁNH GIÁ (Chỉ khi đã có Pathway ID)
            if (currentPathwayId != null) {
                Optional<FeedbackResponse> fb = feedbackResponseRepository
                        .findByStudentIdAndClassIdAndTargetType(userId, currentPathwayId, "PATHWAY");
                isRated = fb.isPresent();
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
                .depositAmount(depositAmount)
                .finalAmount(finalAmount)
                .isRated(isRated)
                .build();
    }
}