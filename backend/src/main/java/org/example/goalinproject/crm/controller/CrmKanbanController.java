// src/main/java/org/example/goalinproject/crm/controller/CrmKanbanController.java
package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.MoveCardRequest;
import org.example.goalinproject.crm.service.CrmKanbanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
// 🔥 CHỈ ĐỂ NHƯ THẾ NÀY, BỎ /api/v1 ĐI
@RequestMapping("/crm/kanban")
@RequiredArgsConstructor
public class CrmKanbanController {

    private final CrmKanbanService kanbanService;

    @GetMapping("/board")
    public ResponseEntity<?> getKanbanBoard(@RequestParam(required = false) Long assigneeId) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Successfully fetched board")
                .result(kanbanService.getInitialBoard(assigneeId))
                .build());
    }

    @PutMapping("/cards/{cardId}/move")
    public ResponseEntity<?> moveCard(
            @PathVariable Long cardId,
            @RequestBody MoveCardRequest request) {
        Long currentUserId = 1L; // Mock Sale ID
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Moved successfully")
                .result(kanbanService.moveCard(cardId, request.getTargetStageCode(), request.getVersion(), currentUserId))
                .build());
    }
}