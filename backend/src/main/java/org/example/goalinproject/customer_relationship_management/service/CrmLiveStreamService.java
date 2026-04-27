package org.example.goalinproject.customer_relationship_management.service;

public interface CrmLiveStreamService {
    void broadcastInteraction(String title, String message, String type);
}
