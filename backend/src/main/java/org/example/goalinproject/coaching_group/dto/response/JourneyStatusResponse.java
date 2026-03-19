package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class JourneyStatusResponse {
    private boolean hasPackage;
    private int availableCredits;
    private int totalSessions;
    private int currentSessionIndex;
    private String currentStage;
    private List<String> currentTags;

    // THÊM MỚI TỪ ĐÂY
    private String blueprintName;
    private Long matchedClassId;

    private BigDecimal totalPrice;     // Tổng học phí
    private BigDecimal depositAmount;  // Đã cọc 30%
    private BigDecimal finalAmount;    // Cần đóng nốt 70%

    private List<String> selectedSlots;
    private Integer daysWaiting;
}