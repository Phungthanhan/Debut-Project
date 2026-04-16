package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MoveStudentRequest {
    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("from_pool_id")
    private Long fromPoolId; // Bản chất chính là ID của ClassBooking (Bể chờ của cá nhân này)

    @JsonProperty("to_class_id")
    private Long toClassId;  // ID của Lớp học thực tế (ClassEntity)

    private String note;     // Ghi chú của CSKH
}
