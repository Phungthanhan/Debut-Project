// src/main/java/org/example/goalinproject/crm/controller/CrmWebSocketController.java
package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.crm.dto.request.MoveCardRequest;
import org.example.goalinproject.crm.service.CrmQueueWorker;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload; // 🔥 Import quan trọng
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class CrmWebSocketController {

    private final CrmQueueWorker queueWorker;

    @MessageMapping("/move-card/{cardId}")
    public void handleMoveCard(@DestinationVariable Long cardId, @Payload MoveCardRequest request) { // 🔥 THÊM @Payload VÀO ĐÂY
        // Lắp máy thu âm: In ra console để biết Vue có gửi lên không
        System.out.println("📥 [WebSocket] Nhận lệnh kéo thẻ: " + cardId + " sang cột: " + request.getTargetStageCode());

        Long currentUserId = 1L; // Mock Sale ID
        queueWorker.enqueueMoveCommand(cardId, request.getTargetStageCode(), currentUserId);
    }
}