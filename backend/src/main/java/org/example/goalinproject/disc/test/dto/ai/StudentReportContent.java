package org.example.goalinproject.disc.test.dto.ai;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class StudentReportContent extends BaseReportContent {
    // 1. Hồ sơ cá nhân học tập
    // Key: "Phong cách tiếp thu chính", Value: "Học qua hình ảnh..."
    private Map<String, String> academicProfile;

    // 2. Năng lực tự nhiên
    private Map<String, String> naturalCompetence;

    // 3. Động lực & cảm xúc học đường
    private Map<String, String> motivationAndEmotion;

    // 4. Phong cách giao tiếp
    private Map<String, String> communicationStyle;

    // 5. Môi trường phát triển
    private Map<String, String> growthEnvironment;

    // 6. Định hướng nghề nghiệp
    private Map<String, String> careerOrientation;

    // 7. Lộ trình cá nhân hóa
    private Map<String, String> personalRoadmap;
}