package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class RegisterAvailabilityRequest {
    private List<AvailabilitySlotDto> slots;
}
