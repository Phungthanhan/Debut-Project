package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.AffiliateVerifyAddRequest;

public interface CrmAffiliateLeadService {
    void requestOtpForStudent(String studentIdentifier);
    Long verifyOtpAndCreateLead(AffiliateVerifyAddRequest request, Long affiliateId);
}
