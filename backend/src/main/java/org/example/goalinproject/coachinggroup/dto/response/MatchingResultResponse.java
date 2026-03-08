package org.example.goalinproject.coachinggroup.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MatchingResultResponse {
    private int totalGroupsCreated;
    private int totalStudentsMatched;
    private String message;
}
