package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class StudentInClassResponse {
    private Long studentId;
    private String studentName;
    private String targetType;
    private String discType;
    private Long classId;
    private Long bookingId;

    private LocalDateTime createdAt;
    private String timeSlot;
    private Boolean isInOtherDraft;
    private Boolean isAlreadyMatched;

    private String bookingStatus;

    // 🔥 2 TRƯỜNG MỚI ĐỂ HIỂN THỊ TIỀN NONG CHO ADMIN
    private BigDecimal depositAmount; // Tiền cọc (Thường là 30%)
    private BigDecimal totalPackagePrice; // Tổng tiền cả gói lộ trình
    private boolean isRated;
    private Long pathwayId;
    private String pathwayName;
}
