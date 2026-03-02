package org.example.goalinproject.disc.test.dto.ai;

import lombok.Data;
import java.util.Map;

@Data
public class ProfessionalReportContent {
    private String executiveSummary;
    // ĐỔI TOÀN BỘ String -> Object
    private Map<String, Object> surveyContextAnalysis;      // coreProblem, expertPerspective
    private Map<String, Object> behavioralProfile;          // workStyle, intrinsicMotivation
    private Map<String, Object> leadershipAndCommunication; // leadershipStyle, influenceAndSales, officeCommunication
    private Map<String, Object> hollandCareerMatrix;        // hollandAnalysis, idealCulture, topRoles
    private Map<String, Object> blindSpotsAndRisks;         // careerBlindSpots, stressTriggers
    private Map<String, Object> actionableRoadmap;          // shortTerm30Days, longTermGrowth
}