package org.example.goalinproject.disc.test.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSessionRequest {

    @NotNull(message = "Template ID không được để trống")
    @JsonProperty("template_id")
    private Long templateId; // Đặt tên snake_case để khớp với JSON mẫu của bạn, hoặc dùng @JsonProperty("template_id")

    @JsonProperty("invite_token")
    private String inviteToken; // [MỚI] Token mời (nếu có)
}
