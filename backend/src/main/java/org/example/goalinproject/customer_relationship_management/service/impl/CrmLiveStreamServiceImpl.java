package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.dto.response.LiveStreamNotification;
import org.example.goalinproject.customer_relationship_management.service.CrmLiveStreamService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class CrmLiveStreamServiceImpl implements CrmLiveStreamService {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void broadcastInteraction(String title, String message, String type) {
        LiveStreamNotification noti = LiveStreamNotification.builder()
                .title(title)
                .message(message)
                .type(type)
                .time(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                .build();

        messagingTemplate.convertAndSend("/topic/crm-live-stream", noti);
    }
}