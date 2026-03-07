package org.example.goalinproject.coachinggroup.dto.response;

import lombok.Data;
import org.example.goalinproject.coachinggroup.dto.request.ConfigItemDTO;
import org.example.goalinproject.coachinggroup.dto.request.SlotDTO;

import java.util.List;

@Data
public class CoachingConfigResponse {
    private List<ConfigItemDTO> topics;
    private List<ConfigItemDTO> levels;
    private List<ConfigItemDTO> priorities;
    private List<SlotDTO> availabilitySlots;
}
