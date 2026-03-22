// src/main/java/org/example/goalinproject/crm/controller/CrmKanbanController.java
package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser; // 🔥 Import Annotation của bạn
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.MoveCardRequest;
import org.example.goalinproject.crm.service.CrmKanbanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/kanban")
@RequiredArgsConstructor
public class CrmKanbanController {

    private final CrmKanbanService kanbanService;

    @GetMapping("/board")
    public ResponseEntity<?> getKanbanBoard(
            @CurrentUser Long currentUserId, // 🔥 Lấy ID người đang đăng nhập
            @RequestParam(required = false) Long assigneeId) {

        // Nếu sếp truyền assigneeId thì xem board của nhân viên đó.
        // Nếu Sale tự xem, assigneeId = null -> tự lấy currentUserId của chính họ.
        Long targetId = (assigneeId != null) ? assigneeId : currentUserId;

        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Successfully fetched board")
                .result(kanbanService.getInitialBoard(targetId))
                .build());
    }

    @PutMapping("/cards/{cardId}/move")
    public ResponseEntity<?> moveCard(
            @PathVariable Long cardId,
            @RequestBody MoveCardRequest request,
            @CurrentUser Long currentUserId) { // 🔥 XÓA MOCK DATA 1L, DÙNG ANNOTATION

        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Moved successfully")
                .result(kanbanService.moveCard(
                        cardId,
                        request.getTargetStageCode(),
                        request.getVersion(),
                        currentUserId))
                .build());
    }
}