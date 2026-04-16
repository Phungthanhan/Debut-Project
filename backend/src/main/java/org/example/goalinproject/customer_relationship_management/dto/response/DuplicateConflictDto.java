package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadExcelRowDto;

@Data
@Builder
public class DuplicateConflictDto {
    private int rowIndex;      // Dòng số mấy trong Excel
    private String phone;      // SĐT bị trùng

    // DỮ LIỆU ĐANG CÓ TRONG HỆ THỐNG
    private Long existingLeadId;
    private String existingName;
    private Long existingSaleId; // Đang do ai chăm sóc?

    // DỮ LIỆU EXCEL MUỐN NẠP VÀO
    private LeadExcelRowDto excelData;
}
