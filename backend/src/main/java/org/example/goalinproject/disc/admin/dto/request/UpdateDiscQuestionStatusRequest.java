package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.goalinproject.disc.enums.DiscQuestionStatus;

@Data
public class UpdateDiscQuestionStatusRequest {

    @NotNull(message = "Trạng thái là bắt buộc")
    private DiscQuestionStatus status;
}
