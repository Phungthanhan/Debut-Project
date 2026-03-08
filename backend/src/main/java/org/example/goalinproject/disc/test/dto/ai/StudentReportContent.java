package org.example.goalinproject.disc.test.dto.ai;

import lombok.Data;
import java.util.Map;

@Data
public class StudentReportContent {
    private String executiveSummary;
    // ĐỔI TOÀN BỘ String -> Object
    private Map<String, Object> surveyContextAnalysis;  // coreProblem, expertPerspective
    private Map<String, Object> academicAndLearning;    // learningStyle, examPressure, strengthsInSchool
    private Map<String, Object> socialAndCommunication; // peerInteraction, conflictResolution
    private Map<String, Object> hollandCareerMatrix;    // hollandAnalysis, topMajors, idealEnvironment
    private Map<String, Object> parentalGuide;          // howToUnderstand, howToMotivate
    private Map<String, Object> actionableRoadmap;      // skillsToTrain, suggestedActivities
}