// src/main/java/org/example/goalinproject/crm/controller/CrmWebSocketController.java
package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.crm.dto.request.MoveCardRequest;
import org.example.goalinproject.crm.service.CrmQueueWorker;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload; // 🔥 Import quan trọng
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class CrmWebSocketController {

    private final CrmQueueWorker queueWorker;

    @MessageMapping("/move-card/{cardId}")
    public void handleMoveCard(
            @DestinationVariable Long cardId,
            @Payload MoveCardRequest request,
            SimpMessageHeaderAccessor headerAccessor) { // 🔥 Gọi túi đồ ra

        // 🔥 Thò tay vào túi lấy User ID
        Long currentUserId = null;
        if (headerAccessor.getSessionAttributes() != null) {
            currentUserId = (Long) headerAccessor.getSessionAttributes().get("USER_ID");
        }

        // Chặn luôn nếu ống này không có ID (Do nãy gửi token sai hoặc thiếu)
        if (currentUserId == null) {
            System.err.println("❌ [WebSocket] Lỗi: Cố tình kéo thẻ nhưng không tìm thấy Token/User ID hợp lệ!");
            return;
        }

        System.out.println("📥 [WebSocket] Nhận lệnh kéo thẻ: " + cardId + " sang cột: " + request.getTargetStageCode() + " từ User ID: " + currentUserId);

        queueWorker.enqueueMoveCommand(cardId, request.getTargetStageCode(), currentUserId);
    }
}