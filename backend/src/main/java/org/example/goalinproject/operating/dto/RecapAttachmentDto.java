package org.example.goalinproject.operating.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecapAttachmentDto {
    private String name; // Tên hiển thị (VD: Slide bài giảng.pdf)
    private String url;  // Link tải (VD: https://drive...)
}
