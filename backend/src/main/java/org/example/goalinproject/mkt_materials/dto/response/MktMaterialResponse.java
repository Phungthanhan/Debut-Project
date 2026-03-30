package org.example.goalinproject.mkt_materials.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.mkt_materials.enums.MaterialStatus;
import org.example.goalinproject.mkt_materials.enums.MaterialType;

import java.time.LocalDateTime;

@Data
@Builder
public class MktMaterialResponse {
    private Long id;
    private String title;
    private String description;
    private String contentText;
    private String fileUrl;
    private MaterialType type;
    private MaterialStatus status;
    private LocalDateTime createdAt;
}