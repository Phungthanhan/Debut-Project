package org.example.goalinproject.operating.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ScheduleDetailResponse {
    private Long id;
    private String type; // CLASS hoặc COACHING

    @JsonProperty("class_name")
    private String className; // Tên lớp hoặc Tên phiên coaching

    @JsonProperty("meeting_link")
    private String meetingLink;

    @JsonProperty("recording_url")
    private String recordingUrl;

    private List<Object> documents; // List các file tài liệu (Parse từ JSON recap)

    private TeacherInfo teacher;

    @JsonProperty("total_students")
    private Integer totalStudents;

    @JsonProperty("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") // Format cho dễ đọc
    private LocalDateTime startTime;

    @JsonProperty("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    // Thêm trường này để Frontend biết mà ẩn/hiện
    @JsonProperty("is_custom_meeting_link")
    private Boolean isCustomMeetingLink;

    @Data
    @Builder
    public static class TeacherInfo {
        private String name;
        private String phone;
        private String avatar;
    }
}
