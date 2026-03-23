package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.RegisterAvailabilityRequest;
import org.example.goalinproject.coaching_group.dto.response.CoachAvailabilityResponse;
import java.util.List;

public interface CoachDashboardService {
    List<CoachAvailabilityResponse> getAvailabilities(Long instructorId);
    Boolean registerAvailabilities(Long instructorId, RegisterAvailabilityRequest request);
}
