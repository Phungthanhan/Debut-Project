package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class BookClassRequest {
    @JsonProperty("availableSlots")
    private List<BookingSlotDto> availableSlots;
}