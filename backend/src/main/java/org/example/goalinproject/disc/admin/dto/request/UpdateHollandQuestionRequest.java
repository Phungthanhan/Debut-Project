package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateHollandQuestionRequest {

    // Không dùng @NotBlank để hỗ trợ partial update (Chỉ update các trường được gửi lên)
    private String content;

    @Pattern(regexp = "^[RIASEC]$", message = "riasecCategory chỉ được là R, I, A, S, E, hoặc C")
    private String riasecCategory;

    private Boolean isActive;
}
