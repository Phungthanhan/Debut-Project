package org.example.goalinproject.coachinggroup.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class MatchingSuggestionResponse {
    @JsonProperty("classId")
    private Long classId;          // ID lớp trong DB

    @JsonProperty("groupName")
    private String groupName;      // Tên lớp (Do AI đặt)

    @JsonProperty("serviceName")
    private String serviceName;

    @JsonProperty("defaultSessions")
    private Integer defaultSessions;

    @JsonProperty("topic")
    private String topic;

    @JsonProperty("commonSchedule")
    private String commonSchedule; // Slot giờ học (VD: MON_EVENING)

    @JsonProperty("studentCount")
    private int studentCount;

    @JsonProperty("members")
    private List<MemberSuggestion> members;

    @Data
    @Builder
    public static class MemberSuggestion {
        @JsonProperty("userId")
        private Long userId;

        @JsonProperty("name")
        private String name;       // Tên học viên

        @JsonProperty("painPoint")
        private String painPoint;  // Hiển thị để Admin thấy sự tương đồng
    }
}
