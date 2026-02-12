package org.example.goalinproject.disc.test.dto.ai;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProfessionalReportContent extends BaseReportContent {
    // 1. Hồ sơ hành vi nghề nghiệp
    private Map<String, String> professionalBehavior;

    // 2. Thế mạnh chuyên môn
    private Map<String, String> professionalStrengths;

    // 3. Điểm mù sự nghiệp
    private Map<String, String> careerBlindSpots;

    // 4. Phong cách lãnh đạo
    private Map<String, String> leadershipStyle;

    // 5. Giao tiếp công sở
    private Map<String, String> officeCommunication;

    // 6. Định vị trong tổ chức
    private Map<String, String> organizationalPositioning;

    // 7. Tái định hướng sự nghiệp
    private Map<String, String> careerReorientation;
}
