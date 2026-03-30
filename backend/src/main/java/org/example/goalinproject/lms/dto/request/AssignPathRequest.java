package org.example.goalinproject.lms.dto.request;

import lombok.Data;

@Data
public class AssignPathRequest {
    private Long userId; // ID của CTV
    private Long pathId; // ID lộ trình muốn gán
}