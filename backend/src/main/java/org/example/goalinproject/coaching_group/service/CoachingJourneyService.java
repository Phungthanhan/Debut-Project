package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.DiscResultRequest;
import org.example.goalinproject.coaching_group.dto.request.TargetTypeRequest;
import org.example.goalinproject.coaching_group.dto.response.DiscResultResponse;
import org.example.goalinproject.coaching_group.dto.response.JourneyStatusResponse;
import org.example.goalinproject.coaching_group.dto.response.TargetTypeResponse;

public interface CoachingJourneyService {
    TargetTypeResponse updateTargetType(Long userId, TargetTypeRequest request);
    DiscResultResponse saveDiscResult(Long userId, DiscResultRequest request);
    JourneyStatusResponse getJourneyStatus(Long userId);
}
