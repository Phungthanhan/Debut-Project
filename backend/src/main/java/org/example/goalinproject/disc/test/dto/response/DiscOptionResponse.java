package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscOptionResponse {
    private Long id;
    private String content;
    // Không trả về discFactor hay weight để bảo mật logic tính điểm
}
