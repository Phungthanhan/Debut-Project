package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AffiliateCourseListResponse {
    private Long id;
    private String title;
    private String progress; // Trả về dạng chuỗi "50%"
}
