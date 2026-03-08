package org.example.goalinproject.coachinggroup.service;

import org.example.goalinproject.coachinggroup.dto.ai.AiGroupSuggestion;
import org.example.goalinproject.entity.GroupCoachingRequest;
import java.util.List;

public interface GroupCoachingAiService {
    List<AiGroupSuggestion> analyzeAndGroupStudents(List<GroupCoachingRequest> students, int minSize, int maxSize);

    void analyzeAndGroupStudentsAsync(List<GroupCoachingRequest> students, int minSize, int maxSize, String taskId);
}
