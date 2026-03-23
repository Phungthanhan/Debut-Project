// src/main/java/org/example/goalinproject/crm/controller/CrmNotificationController.java
package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.crm.service.CrmSseService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/crm/notifications")
@RequiredArgsConstructor
public class CrmNotificationController {

    private final CrmSseService sseService;

    // API-CRM-007: Mở luồng kết nối SSE
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@CurrentUser Long currentUserId) { // 🔥 Xóa Mock 1L, gắn thẳng vào param
        return sseService.subscribe(currentUserId);
    }
}