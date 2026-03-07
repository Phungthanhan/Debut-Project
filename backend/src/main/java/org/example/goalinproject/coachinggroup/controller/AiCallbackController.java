package org.example.goalinproject.coachinggroup.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coachinggroup.dto.ai.AiGroupSuggestion;
import org.example.goalinproject.coachinggroup.service.GroupCoachingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/internal/ai")
@RequiredArgsConstructor
public class AiCallbackController {

    private final GroupCoachingService groupCoachingService;

    @PostMapping("/callback")
    public ResponseEntity<String> handleExternalAiCallback(@RequestBody List<AiGroupSuggestion> suggestions) {
        // Khi AI bên ngoài làm xong, nó "đập" dữ liệu vào đây
        groupCoachingService.processAiCallbackResult(suggestions);
        return ResponseEntity.ok("ACK");
    }
}
