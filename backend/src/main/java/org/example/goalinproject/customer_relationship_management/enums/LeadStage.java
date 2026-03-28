package org.example.goalinproject.customer_relationship_management.enums;

import lombok.Getter;

@Getter
public enum LeadStage {
    NEW("Mới tạo"),
    CONTACTING("Đang tư vấn"),
    CONSIDERING("Đang cân nhắc"),
    WON("Chốt thành công"),
    LOST("Thất bại");

    private final String displayName;

    LeadStage(String displayName) {
        this.displayName = displayName;
    }
}
