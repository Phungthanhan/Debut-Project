// src/main/java/org/example/goalinproject/crm/service/CrmSseService.java
package org.example.goalinproject.crm.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CrmSseService {

    // Lưu trữ các kết nối của người dùng (Map theo userId)
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    // 1. Client gọi hàm này để đăng ký nhận thông báo
    public SseEmitter subscribe(Long userId) {
        SseEmitter emitter = new SseEmitter(60 * 60 * 1000L); // Timeout 1 tiếng
        emitters.put(userId, emitter);

        emitter.onCompletion(() -> emitters.remove(userId));
        emitter.onTimeout(() -> emitters.remove(userId));
        emitter.onError((e) -> emitters.remove(userId));

        // Gửi ngay 1 event chào mừng để xác nhận kết nối
        try {
            emitter.send(SseEmitter.event().name("INIT").data("Connected to CRM Stream"));
        } catch (IOException e) {
            emitters.remove(userId);
        }
        return emitter;
    }

    // 2. Hàm phát sóng sự kiện cho TẤT CẢ mọi người (Trừ người vừa tạo action để tránh giật UI)
    public void broadcastEvent(String eventType, Object data, Long excludeUserId) {
        emitters.forEach((userId, emitter) -> {
            if (!userId.equals(excludeUserId)) {
                try {
                    emitter.send(SseEmitter.event().name(eventType).data(data));
                } catch (IOException e) {
                    emitters.remove(userId);
                }
            }
        });
    }
}