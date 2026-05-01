package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class JourneyStatusResponse {
    private boolean hasPackage;
    private String currentStage;
    private List<String> currentTags;
    private Long pathwayId;

    // THÔNG TIN HÀNH TRÌNH
    private String pathwayName;
    private Integer targetSessionIndex;
    private Integer totalSessions;
    private Integer daysWaiting;
    private List<String> selectedSlots;

    // THÔNG TIN LỚP & TÀI CHÍNH
    private Long matchedClassId;
    private String className;
    private BigDecimal totalPrice;
    private BigDecimal discountAmount;   // 🔥 FIX LỖI: Thêm trường này để FE render "Đã trừ Khuyến mãi"
    private BigDecimal depositAmount;
    private BigDecimal finalAmount;
    private boolean Rated;
}