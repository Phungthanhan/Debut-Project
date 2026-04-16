package org.example.goalinproject.customer_relationship_management.service;

public interface CrmSubscriptionService {
    String generateUnsubscribeToken(Long leadId);
    boolean unsubscribePublic(Long leadId, String token);
    void toggleSubscriptionInternal(Long leadId, boolean isSubscribed);
}
