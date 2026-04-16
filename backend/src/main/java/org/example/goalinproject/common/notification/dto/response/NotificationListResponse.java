package org.example.goalinproject.common.notification.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class NotificationListResponse {
    @JsonProperty("total_items")
    private long totalItems;

    @JsonProperty("unread_count")
    private long unreadCount;

    private List<NotificationResponse> items;
}