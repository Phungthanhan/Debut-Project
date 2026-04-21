package org.example.goalinproject.enrollment.dto.request;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.entity.FeedbackFormQuestion;
import java.util.List;

@Data
@Builder
public class FeedbackDataResponse {
    private List<FeedbackFormQuestion> questions;
    private List<MentorInfo> mentorsToRate;
    private String targetType;
    @Data
    @Builder
    public static class MentorInfo {
        private Long id;
        private String fullName;
        private String avatar;
    }
}
