package org.example.goalinproject.crm.dto.request;

import lombok.Data;

@Data
public class CrmTagRequestDto {
    private String name;  // Tên hiển thị (VD: Du Học)
    private String code;  // Mã tag (VD: #DuHoc)
    private String color; // Màu sắc (VD: #10b981)
}