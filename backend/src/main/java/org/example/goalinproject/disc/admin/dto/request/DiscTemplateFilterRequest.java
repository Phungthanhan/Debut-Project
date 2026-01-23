package org.example.goalinproject.disc.admin.dto.request;

import lombok.Data;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTestStatus;

@Data
public class DiscTemplateFilterRequest {
    private String keyword;        // Tìm theo tên hoặc mã
    private AccessLevel accessLevel; // OPEN, INTERNAL, PRIVATE_LINK
    private DiscTestStatus status;     // (Optional) Lọc trạng thái DRAFT/PUBLISHED
}
