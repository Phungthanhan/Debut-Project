package org.example.goalinproject.disc.admin.dto.request;

import lombok.Data;
import java.util.Map;

@Data
public class UpdateDiscScoringRuleRequest {

    // [MỚI] Cho phép sửa tên
    private String name;

    // [MỚI] Cho phép sửa mô tả
    private String description;

    private Map<String, Object> ruleConfig;

    private Boolean isActive;

    // [BỎ] Không cho phép sửa version của bản ghi cũ.
    // private Integer version;
}