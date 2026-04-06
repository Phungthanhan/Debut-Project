package org.example.goalinproject.class_service_management.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateClassRequest {
    private String title;
    private Long serviceId;
    private BigDecimal price;
    private Integer targetStudentCount;
    private Long instructorId;
    private String description;
    @NotNull(message = "Hạn đăng ký không được để trống")
    @Future(message = "Hạn đăng ký phải ở tương lai") // Tùy chọn: chặn nhập ngày quá khứ
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
    private LocalDateTime registrationDeadline;
    private Boolean requiresPaymentBeforeConfirm;
    private String thumbnail;
    private Long operatorId;
    private Long feedbackFormId;
    private String OperatorStatus;
    private String meetLink;
}