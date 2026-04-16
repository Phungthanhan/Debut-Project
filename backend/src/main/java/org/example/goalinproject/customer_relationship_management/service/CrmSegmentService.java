package org.example.goalinproject.customer_relationship_management.service;

import jakarta.servlet.http.HttpServletResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmSegmentRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmSegmentResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadPreviewDto;

import java.util.List;
import java.util.Map;

public interface CrmSegmentService {
    List<CrmSegmentResponse> getAllSegments();
    CrmSegmentResponse getSegmentById(Long id);
    CrmSegmentResponse createSegment(CrmSegmentRequest request);
    CrmSegmentResponse updateSegment(Long id, CrmSegmentRequest request);
    void deleteSegment(Long id);

    // 🌟 API PREVIEW QUAN TRỌNG
    List<LeadPreviewDto> previewSegmentLeads(Map<String, Object> filtersJson);
    List<Long> getLeadIdsBySegment(Long segmentId);
    void exportSegmentToExcel(Long segmentId, HttpServletResponse response);
}
