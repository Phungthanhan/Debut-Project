package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscInviteInfoResponse {
    private boolean isValid;
    private DiscTemplateResponse template; // Tái sử dụng DTO bài test
    private String inviterName;
    private String companyName;
}
