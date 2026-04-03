package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.response.LeadEnrollmentResponse;

import java.util.List;

public interface CrmEnrollmentService {
    String manualEnroll(Long campaignId, List<Long> leadIds);
    void cancelEnrollment(Long enrollmentId);
    List<LeadEnrollmentResponse> getLeadEnrollments(Long leadId);
    void retryEnrollment(Long enrollmentId);
    int retryAllFailedInCampaign(Long campaignId);
}
