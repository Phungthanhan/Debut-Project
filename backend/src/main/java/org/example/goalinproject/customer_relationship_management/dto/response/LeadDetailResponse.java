package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class LeadDetailResponse {
    private Long id;
    private Long studentId;
    private Long stageId;
    private BigDecimal expectedRevenue;
    private LocalDateTime expectedClosingDate;
    private Long assignedTo;
    private String assigneeEmail;
    private String studentName;
    private String phone;
    // Dữ liệu sẽ được Service điền thêm bằng cách gọi repository khác (do không dùng Relation)
    private List<TagInfoDto> tags;
    private Boolean isSubscribedEmail;
    private String interestedService; // Thay cho serviceId

    // Tạo một class nhỏ (Inner class) để đựng thông tin Tag
    @Data
    @Builder
    public static class TagInfoDto {
        private Long id;
        private String name;
        private String color;
    }
}
