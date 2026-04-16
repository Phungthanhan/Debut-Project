package org.example.goalinproject.disc.test.dto.ai;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
public class UndergraduateReportContent {
    private String executiveSummary;
    private SurveyContextAnalysis surveyContextAnalysis;
    private AcademicAndMajorFit academicAndMajorFit;
    private CareerReadiness careerReadiness;
    private SocialAndTeamwork socialAndTeamwork;
    private PersonalDevelopment personalDevelopment;
    private ActionableRoadmap actionableRoadmap;
    private Map<String, String> hollandCareerMatrix;

    @Data
    @NoArgsConstructor
    public static class SurveyContextAnalysis {
        private String coreProblem;
        private String expertPerspective;
    }

    @Data
    @NoArgsConstructor
    public static class AcademicAndMajorFit {
        private String learningStyle; // Phong cách tự học đại học
        private String majorCompatibility; // Độ hợp với ngành đang học
        private String examAndThesisStrategy; // Chiến lược thi cử & làm đồ án
    }

    @Data
    @NoArgsConstructor
    public static class CareerReadiness {
        private String internshipFocus; // Nên chọn thực tập vị trí nào
        private String idealWorkEnvironment; // Môi trường doanh nghiệp phù hợp
        private String interviewStrengths; // Điểm mạnh khi đi phỏng vấn
    }

    @Data
    @NoArgsConstructor
    public static class SocialAndTeamwork {
        private String roleInTeam; // Vai trò tự nhiên khi làm bài tập nhóm
        private String networkingStyle; // Cách mở rộng quan hệ (Networking)
        private String conflictResolution; // Xử lý mâu thuẫn nhóm
    }

    @Data
    @NoArgsConstructor
    public static class PersonalDevelopment {
        private String softSkillsToImprove; // Kỹ năng mềm cần cải thiện
        private String selfLeadership; // Khả năng tự lãnh đạo bản thân
    }

    @Data
    @NoArgsConstructor
    public static class ActionableRoadmap {
        private String year1_2_Focus; // Trọng tâm cho năm 1-2 (hoặc giai đoạn hiện tại)
        private String year3_4_Focus; // Trọng tâm cho năm 3-4 (hoặc chuẩn bị ra trường)
    }
}