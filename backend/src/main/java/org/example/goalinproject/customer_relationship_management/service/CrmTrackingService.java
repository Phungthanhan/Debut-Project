package org.example.goalinproject.customer_relationship_management.service;

import java.util.Map;

public interface CrmTrackingService {
    byte[] recordEmailOpen(Long interactionId, String userAgent, String ipAddress);
    void recordEmailClick(Long interactionId, String targetUrl, String userAgent, String ipAddress);
    void processZaloWebhook(Map<String, Object> payload);
    void processEmailWebhook(Map<String, Object> payload);
}
