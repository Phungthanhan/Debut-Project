package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.response.CoachingPackageResponse;

import java.util.List;

public interface CoachingPackageService {
    List<CoachingPackageResponse> getActivePackages();
}
