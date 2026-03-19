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

    // === REPO MỚI THÊM VÀO ===
    private final StudentJourneyRepository studentJourneyRepository;
    private final CoachingPathwayRepository coachingPathwayRepository;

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

        // 1. Lấy thông tin Thẻ (Tags)
        List<String> currentTags = tagRepository.findTagKeysByUserId(userId);

        // Khởi tạo các biến mặc định
        String currentStage = "NO_PACKAGE";
        String pathwayName = null;
        Long matchedClassId = null;
        BigDecimal totalPrice = BigDecimal.ZERO;
        Integer currentSession = 0;
        Integer totalSessions = 0;

        // 2. Tìm cái "Vé Tàu" (Hành trình đang chạy) của user
        Optional<StudentJourney> activeJourney = studentJourneyRepository.findByStudentIdAndStatus(userId, JourneyStatus.IN_PROGRESS);

        if (activeJourney.isPresent()) {
            StudentJourney journey = activeJourney.get();
            currentSession = journey.getCurrentSessionIndex();
            totalSessions = journey.getTotalPurchasedSessions();

            // Kéo thông tin Gói Lộ trình (Pathway) ra để lấy Tên và Giá tiền
            if (journey.getPathwayId() != null) {
                CoachingPathway pathway = coachingPathwayRepository.findById(journey.getPathwayId()).orElse(null);
                if (pathway != null) {
                    pathwayName = pathway.getName();
                    totalPrice = pathway.getPrice();
                }
            }

            // 3. Quét Bể chờ (Class Booking) để xem tiến độ hiện tại của Buổi học này
            // Lưu ý: Bác phải thêm trạng thái PROPOSED_MATCH vào list này nhé
            List<BookingStatus> activeStatuses = Arrays.asList(
                    BookingStatus.WAITING,
                    BookingStatus.PROPOSED_MATCH, // AI đề xuất, chờ admin chốt
                    BookingStatus.MATCHED,
                    BookingStatus.CONFIRMED
            );

            Optional<ClassBooking> activeBooking = classBookingRepository
                    .findFirstByStudentIdAndStatusInOrderByUpdatedAtDesc(userId, activeStatuses);

            if (activeBooking.isPresent()) {
                ClassBooking booking = activeBooking.get();
                BookingStatus status = booking.getStatus();
                matchedClassId = booking.getMatchedClassId();

                switch (status) {
                    case WAITING:
                        currentStage = "WAITING_POOL"; // Nằm chờ gom
                        break;
                    case PROPOSED_MATCH:
                    case MATCHED:
                        currentStage = "MATCHED"; // AI gom xong, có thể đang đợi đóng cọc hoặc đợi Admin xếp GV
                        break;
                    case CONFIRMED:
                        currentStage = "IN_CLASS"; // Sắp học
                        break;
                }
            } else {
                // Đã mua vé nhưng chưa bị ném vào Bể chờ (Có thể do lỗi hệ thống hoặc đang làm Survey nợ)
                currentStage = "PENDING_ROUTING";
            }
        } else {
            // Không có hành trình IN_PROGRESS. Kiểm tra ví xem có credit không.
            UserWallet wallet = userWalletRepository.findByUserId(userId).orElse(null);
            if (wallet != null && wallet.getAvailableCredit() != null && wallet.getAvailableCredit().intValue() > 0) {
                currentStage = "READY_TO_BOOK";
            }
        }

        // 4. Trả về kết quả
        return JourneyStatusResponse.builder()
                .hasPackage(activeJourney.isPresent())
                .currentStage(currentStage)
                .currentTags(currentTags)

                // THÔNG TIN HÀNH TRÌNH
                .blueprintName(pathwayName) // Tạm giữ nguyên tên field cũ để FE không sập, nhưng data truyền vào là PathwayName
                .currentSessionIndex(currentSession) // Thêm trường mới
                .totalSessions(totalSessions)        // Thêm trường mới

                // THÔNG TIN TÀI CHÍNH & LỚP
                .matchedClassId(matchedClassId)
                .totalPrice(totalPrice)
                // (Tôi bỏ depositAmount và finalAmount vì ở mô hình mới học sinh mua trọn gói Pathway 1 lần)

                .build();
    }
}