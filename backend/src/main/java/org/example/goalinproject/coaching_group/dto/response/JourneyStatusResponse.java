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
    private Long pathwayId; // 🔥 Thêm trường này để FE biết đường gọi hàm Hủy

    // THÔNG TIN HÀNH TRÌNH (Chuẩn hóa tên biến)
    private String pathwayName;          // Frontend đang đọc biến này
    private Integer targetSessionIndex;  // Frontend đang đọc biến này (Đổi từ currentSessionIndex)
    private Integer totalSessions;
    private Integer daysWaiting;         // Số ngày đã chờ trong bể
    private List<String> selectedSlots;  // Danh sách giờ đã đăng ký

    // THÔNG TIN LỚP & TÀI CHÍNH
    private Long matchedClassId;
    private String className;            // Tên lớp AI đã ghép (Rất quan trọng cho trang Matched)
    private BigDecimal totalPrice;
    private BigDecimal depositAmount;    // Frontend cần để tính toán
    private BigDecimal finalAmount;      // 70% còn lại
    private boolean isRated;
}