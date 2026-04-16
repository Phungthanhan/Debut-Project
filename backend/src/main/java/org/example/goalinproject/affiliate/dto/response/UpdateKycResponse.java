package org.example.goalinproject.affiliate.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateKycResponse {
    private String kycStatus;
}