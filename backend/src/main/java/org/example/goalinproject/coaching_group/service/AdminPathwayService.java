package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.CreatePathwayRequest;
import org.example.goalinproject.coaching_group.dto.response.PathwayDetailResponse;

import java.util.List;

public interface AdminPathwayService {
    PathwayDetailResponse createPathway(CreatePathwayRequest request, Long adminId);
    List<PathwayDetailResponse> getAllPathways();
    PathwayDetailResponse getPathwayById(Long id);
    PathwayDetailResponse updatePathway(Long id, CreatePathwayRequest request, Long adminId);
    Boolean togglePathwayStatus(Long id, Long adminId);
}
