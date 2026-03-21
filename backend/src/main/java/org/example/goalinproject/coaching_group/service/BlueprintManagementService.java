package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.CreateBlueprintRequest;
import org.example.goalinproject.coaching_group.dto.response.BlueprintResponse;

import java.util.List;

public interface BlueprintManagementService {
    BlueprintResponse createBlueprint(CreateBlueprintRequest request, Long adminId);
    List<BlueprintResponse> getAllBlueprints();
    BlueprintResponse updateBlueprint(Long id, CreateBlueprintRequest request, Long adminId);
    Boolean toggleBlueprintStatus(Long id, Long adminId);
}
