package org.example.goalinproject.common.notification.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class BatchMarkReadRequest {

    @JsonProperty("notification_ids")
    private List<Long> notificationIds;

    @JsonProperty("mark_all")
    private boolean markAll = false; // Mặc định là false
}
