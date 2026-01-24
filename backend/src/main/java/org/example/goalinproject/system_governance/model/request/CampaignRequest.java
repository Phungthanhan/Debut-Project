package org.example.goalinproject.system_governance.model.request;

import lombok.Data;

@Data
public class CampaignRequest {

    private String name;
    private String description;
    // 🔥 SỬA: Đổi hết sang String.
    // Dù Frontend gửi "2026-01-01T00:00:00" hay "2026-01-01 00:00:00" đều nhận được hết.
    private String startAt;
    private String endAt;

    private Boolean isActive;
}