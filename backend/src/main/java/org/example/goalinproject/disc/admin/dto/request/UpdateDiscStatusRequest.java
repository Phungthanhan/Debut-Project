package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.goalinproject.disc.enums.DiscTestStatus;

@Data
public class UpdateDiscStatusRequest {

    // @NotNull để đảm bảo user phải gửi field status lên
    // Spring sẽ tự động validate xem chuỗi gửi lên có khớp với Enum không (VD: "PUBLISHED" -> DiscTestStatus.PUBLISHED)
    @NotNull(message = "Trạng thái (status) là bắt buộc")
    private DiscTestStatus status;
}
