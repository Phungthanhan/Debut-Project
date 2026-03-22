// src/main/java/org/example/goalinproject/crm/service/CrmKanbanService.java
package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.response.KanbanResponseDto;

public interface CrmKanbanService {
    KanbanResponseDto getInitialBoard(Long assigneeId);
    KanbanResponseDto.KanbanCardDto moveCard(Long cardId, String targetStageCode, Integer currentVersion, Long userId);
}