package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;

@Data
public class PathwaySessionDto {
    private Integer sessionIndex; // Buổi số 1, 2, 3...
    private Long blueprintId;     // ID của Blueprint tương ứng
}