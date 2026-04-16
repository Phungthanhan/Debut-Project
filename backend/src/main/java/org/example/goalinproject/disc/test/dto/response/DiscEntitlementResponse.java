package org.example.goalinproject.disc.test.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscEntitlementResponse {
    @JsonProperty("access_level")
    private String accessLevel; // "BASIC" hoặc "FULL"

    @JsonProperty("is_locked")
    private boolean locked; // true = Chưa mua (hiện khóa), false = Đã mua
}
