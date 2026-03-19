package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeadlineCheckJobResponse {
    @JsonProperty("users_kicked")
    private Integer usersKicked;

    @JsonProperty("waitlist_promoted")
    private Integer waitlistPromoted;
}
