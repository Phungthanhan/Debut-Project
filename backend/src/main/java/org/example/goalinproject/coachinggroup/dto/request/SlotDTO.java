package org.example.goalinproject.coachinggroup.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SlotDTO {
    private String code;  // VD: MON_MORNING
    private String label; // VD: Sáng Thứ 2
    private String hint;  // VD: Khoảng 08:30 - 11:30
}
