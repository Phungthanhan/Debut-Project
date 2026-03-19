package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.CreatePathwayRequest;
import org.example.goalinproject.coaching_group.dto.response.PathwayDetailResponse;

import java.util.List;

public interface AdminPathwayService {
    PathwayDetailResponse createPathway(CreatePathwayRequest request);
    List<PathwayDetailResponse> getAllPathways();
    PathwayDetailResponse getPathwayById(Long id);
}
