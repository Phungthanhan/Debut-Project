package org.example.goalinproject.customer_relationship_management.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiveStreamNotification {
    private String title;       // Ví dụ: "Tương tác mới"
    private String message;     // Ví dụ: "Khách hàng Nguyễn Văn A vừa mở Email báo giá!"
    private String type;        // Ví dụ: "EMAIL_OPEN", "SEGMENT_JOIN" (để FE chọn icon màu sắc tương ứng)
    private String time;
}
