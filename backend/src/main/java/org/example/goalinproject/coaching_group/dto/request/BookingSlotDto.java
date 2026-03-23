package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class BookingSlotDto {
    @JsonProperty("dayOfWeek")
    private String dayOfWeek;

    @JsonProperty("timeSlot")
    private String timeSlot;
}
