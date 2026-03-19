package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.response.CoachingPackageResponse;
import org.example.goalinproject.coaching_group.service.CoachingPackageService;
import org.example.goalinproject.repository.CoachingPackageRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CoachingPackageServiceImpl implements CoachingPackageService {

    private final CoachingPackageRepository coachingPackageRepository;

    @Override
    public List<CoachingPackageResponse> getActivePackages() {
        // Query database và map Entity sang DTO
        return coachingPackageRepository.findByIsActiveTrue().stream()
                .map(pkg -> CoachingPackageResponse.builder()
                        .id(pkg.getId())
                        .name(pkg.getName())
                        .credits(pkg.getCreditsGranted())
                        .price(pkg.getPrice())
                        .build())
                .collect(Collectors.toList());
    }
}
