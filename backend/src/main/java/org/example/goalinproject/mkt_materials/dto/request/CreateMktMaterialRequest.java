package org.example.goalinproject.mkt_materials.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.goalinproject.mkt_materials.enums.MaterialType;

@Data
public class CreateMktMaterialRequest {
    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;

    private String description;
    private String contentText;

    @NotNull(message = "Loại tài liệu không được để trống")
    private MaterialType type;
}