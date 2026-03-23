package org.example.goalinproject.crm.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class CreateTemplateRequestDto {

    @NotBlank(message = "Tên mẫu không được để trống")
    private String name;

    @NotBlank(message = "Loại mẫu (EMAIL/SMS) không được để trống")
    private String type;

    @NotBlank(message = "Nội dung không được để trống")
    private String content;

    // Frontend sẽ gửi lên mảng các biến: ["student_name", "class_name"]
    private List<String> variables;
}