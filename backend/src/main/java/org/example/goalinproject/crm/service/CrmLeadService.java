package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.request.ConvertLeadRequestDto;
import org.example.goalinproject.crm.dto.request.QuickCaptureRequestDto;
import org.example.goalinproject.crm.dto.response.QuickCaptureResponseDto;

import java.util.Map;

public interface CrmLeadService {
    QuickCaptureResponseDto createQuickLead(QuickCaptureRequestDto request, Long instructorId);
    Map<String, Object> recalculateScore(Long leadId);
    Map<String, Object> convertLead(Long leadId, ConvertLeadRequestDto request, Long saleId);
    java.util.List<org.example.goalinproject.crm.dto.response.SaleStaffResponseDto> getSalesStaffList();
    Map<String, Object> assignLeadManually(Long leadId, org.example.goalinproject.crm.dto.request.AssignLeadRequestDto request, Long assignerId);
    java.util.List<org.example.goalinproject.crm.dto.response.LeadResponseDto> getAllLeads();
}
