// backend/src/main/java/org/example/goalinproject/mkt_materials/dto/request/CreateMktMaterialRequest.java
package org.example.goalinproject.mkt_materials.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.example.goalinproject.mkt_materials.enums.MaterialType; // Đảm bảo import Enum này

@Data
public class CreateMktMaterialRequest {

    @NotBlank(message = "Tên tài nguyên không được để trống")
    @Size(max = 255, message = "Tên tài nguyên không được vượt quá 255 ký tự")
    private String title;

    @Size(max = 1000, message = "Mô tả không được vượt quá 1000 ký tự")
    private String description;

    // Đã đổi từ String sang MaterialType và dùng @NotNull
    @NotNull(message = "Định dạng tài nguyên không được để trống")
    private MaterialType type;

    private String contentText;
}