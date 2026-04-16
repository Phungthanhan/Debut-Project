package org.example.goalinproject.class_service_management.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.response.InstructorProfileDTO;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.repository.InstructorInternalRatingRepository;
import org.example.goalinproject.repository.InstructorProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SmartBookingService {

    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorInternalRatingRepository ratingRepository;

    private static final Logger logger = LoggerFactory.getLogger(SmartBookingService.class);

    public InstructorProfileDTO suggestBestInstructor(LocalDateTime start, LocalDateTime end) {
        // 🔥 LOGIC FIX: FRONTEND ĐÃ GỬI UTC - DATABASE LƯU UTC
        // => KHÔNG CẦN CONVERT NỮA. DÙNG TRỰC TIẾP.

        logger.info("=================================================");
        logger.info("🔍 SMART BOOKING REQUEST (Direct UTC Mode)");
        logger.info("👉 Input (UTC form Frontend): {} - {}", start, end);

        // Gọi Repository (Tìm ID giảng viên tốt nhất)
        List<Long> candidateIds = instructorProfileRepository.findBestCandidateIds(start, end);

        if (candidateIds.isEmpty()) {
            logger.warn("❌ KẾT QUẢ: Không tìm thấy giảng viên nào rảnh vào khung giờ UTC {} - {}", start, end);
            return null;
        }

        // Lấy ID đầu tiên
        Long bestId = candidateIds.get(0);
        logger.info("✅ TÌM THẤY ID ỨNG VIÊN: {}", bestId);

        // Load lại Entity chuẩn
        InstructorProfile bestOne = instructorProfileRepository.findById(bestId)
                .orElseThrow(() -> new RuntimeException("Lỗi dữ liệu: Tìm thấy ID " + bestId + " nhưng không load được Profile"));

        logger.info("👤 Giảng viên được chọn: {}", bestOne.getFullName());

        Integer totalScore = ratingRepository.getTotalScore(bestOne.getId());
        if (totalScore == null) totalScore = 0;

        return InstructorProfileDTO.builder()
                .id(bestOne.getId())
                .userId(bestOne.getUser() != null ? bestOne.getUser().getId() : null)
                .fullName(bestOne.getFullName())
                .email(bestOne.getUser() != null ? bestOne.getUser().getEmail() : "")
                .avatar(bestOne.getAvatar())
                .rankingScore(totalScore)
                .build();
    }
}