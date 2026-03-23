package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;

@Data
public class OptionDto {
    private String id; // Mã đáp án (VD: "opt_1", "A") để map với Tag
    private String content;
    private Long assignTagId; // ID Thẻ sẽ gán nếu chọn đáp án này
}
