package org.example.goalinproject.crm.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LogActivityRequestDto {

    @NotBlank(message = "Loại tương tác không được để trống (CALL, MEETING, MESSAGE)")
    private String type;

    @NotBlank(message = "Kết quả tương tác không được để trống")
    private String outcome;

    @NotBlank(message = "Vui lòng nhập ghi chú chi tiết")
    private String note;

    private LocalDateTime nextFollowup;
}