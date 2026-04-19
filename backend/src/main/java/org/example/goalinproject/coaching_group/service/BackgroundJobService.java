package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.response.DeadlineCheckJobResponse;
import org.example.goalinproject.coaching_group.dto.response.FallbackJobResponse;
import org.example.goalinproject.coaching_group.dto.response.MatchClassJobResponse;

public interface BackgroundJobService {
    MatchClassJobResponse matchClasses();
    FallbackJobResponse applyFallbackLogic();
    DeadlineCheckJobResponse checkDeadlines();
    void executeClassSplitting();
}
