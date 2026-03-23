package org.example.goalinproject.crm.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateWorkflowRequestDto {

    @NotBlank(message = "Vui lòng nhập tên kịch bản")
    private String ruleName;

    @NotNull(message = "Thiếu thông tin điều kiện (Trigger)")
    @Valid
    private TriggerDto trigger;

    @NotNull(message = "Thiếu thông tin hành động (Action)")
    @Valid
    private ActionDto action;

    @Data
    public static class TriggerDto {
        @NotBlank(message = "Loại trigger không được trống")
        private String type;

        @NotBlank(message = "Điều kiện trigger không được trống")
        private String condition;
    }

    @Data
    public static class ActionDto {
        @NotBlank(message = "Loại hành động không được trống")
        private String type;

        private Long templateId; // Có thể null nếu action là NOTIFY_MANAGER

        @NotNull(message = "Vui lòng nhập thời gian trễ")
        private Integer delayMinutes;
    }
}