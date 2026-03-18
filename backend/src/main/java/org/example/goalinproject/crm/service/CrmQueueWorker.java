// src/main/java/org/example/goalinproject/crm/service/CrmQueueWorker.java
package org.example.goalinproject.crm.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.crm.enums.LeadStage;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
@RequiredArgsConstructor
public class CrmQueueWorker {

    private final CrmLeadRepository leadRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final CrmActivityAsyncService asyncService;
    private final BlockingQueue<MoveCommand> queue = new LinkedBlockingQueue<>();

    record MoveCommand(Long cardId, String targetStage, Long userId) {}

    public void enqueueMoveCommand(Long cardId, String targetStage, Long userId) {
        queue.offer(new MoveCommand(cardId, targetStage, userId));
    }

    @PostConstruct
    public void startWorker() {
        new Thread(() -> {
            System.out.println("👷 [Worker] Công nhân CRM Queue đã thức dậy và sẵn sàng nhận việc!");
            while (true) {
                try {
                    MoveCommand cmd = queue.take();
                    try {
                        processMove(cmd);
                    } catch (Exception e) {
                        System.err.println("❌ [Worker] Lỗi nghiêm trọng khi xử lý thẻ #" + cmd.cardId());
                        e.printStackTrace(); // 🔥 Ép nó in ra dòng lỗi màu đỏ!
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "CRM-Queue-Worker").start();
    }

    @Transactional
    public void processMove(MoveCommand cmd) {
        System.out.println("⚙️ [Worker] Đang xử lý kéo thẻ #" + cmd.cardId());

        if (cmd.targetStage() == null) {
            System.err.println("❌ [Worker] Thất bại: Cột đích bị NULL.");
            return;
        }

        String safeStage = cmd.targetStage().trim().toUpperCase();

        CrmLead lead = leadRepository.findById(cmd.cardId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thẻ trong Database"));

        String oldStage = lead.getCurrentStage().name();
        if (oldStage.equals(safeStage)) {
            System.out.println("⚠️ [Worker] Thẻ đã ở cột " + safeStage + " rồi, hủy lệnh.");
            return;
        }

        // Cập nhật dữ liệu mới
        lead.setCurrentStage(LeadStage.valueOf(safeStage));
        lead.setUpdatedBy(cmd.userId());

        // 🔥 ĐÃ XÓA DÒNG setVersion() Ở ĐÂY. Để cho Hibernate tự động tăng version!

        // Lưu xuống DB (Lúc này Hibernate sẽ update thành công)
        CrmLead savedLead = leadRepository.save(lead);
        System.out.println("✅ [Worker] Đã lưu thẻ #" + savedLead.getId() + " vào PostgreSQL thành công.");

        // Ghi Log ngầm
        asyncService.logStageChangeAsync(savedLead.getId(), oldStage, safeStage, cmd.userId());

        // Bắn sóng WebSocket cho Frontend
        messagingTemplate.convertAndSend("/topic/board", Map.of(
                "type", "CARD_MOVED",
                "cardId", savedLead.getId(),
                "newStage", savedLead.getCurrentStage().name(),
                "version", savedLead.getVersion() // Trả version mới nhất cho FE nếu cần
        ));
        System.out.println("📡 [Worker] Đã phát sóng WebSocket cho các máy khác!");
    }
}