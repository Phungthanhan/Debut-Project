package org.example.goalinproject.coachinggroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ApproveClassRequest {
    @JsonProperty("ai_matching_group_id")
    private Long aiMatchingGroupId; // ID của lớp đang ở trạng thái PLANNING

    @JsonProperty("coach_id")
    private Long coachId;

    @JsonProperty("class_name")
    private String className;

    @JsonProperty("schedule_pattern")
    private String schedulePattern; // VD: "Tối Thứ 2 (20:00 - 21:30)"

    @JsonProperty("member_ids")
    private List<Long> memberIds; // Danh sách ID học viên được chọn chính thức

    @JsonProperty("schedule_details")
    private List<SessionDetail> scheduleDetails;

    @Data
    public static class SessionDetail {
        @JsonProperty("start_time")
        private LocalDateTime startTime;

        @JsonProperty("end_time")
        private LocalDateTime endTime;
    }
}
