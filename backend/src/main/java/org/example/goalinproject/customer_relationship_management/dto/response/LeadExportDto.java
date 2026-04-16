package org.example.goalinproject.customer_relationship_management.dto.response;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class LeadExportDto {

    @ExcelProperty("ID Khách")
    @ColumnWidth(12)
    private Long id;

    @ExcelProperty("Họ và Tên")
    @ColumnWidth(25)
    private String fullName;

    @ExcelProperty("Số điện thoại")
    @ColumnWidth(20)
    private String phone;

    @ExcelProperty("Email")
    @ColumnWidth(30)
    private String email;

    @ExcelProperty("Nguồn (UTM)")
    @ColumnWidth(20)
    private String utmSource;

    @ExcelProperty("Doanh thu dự kiến")
    @ColumnWidth(20)
    private BigDecimal expectedRevenue;

    @ExcelProperty("Sale phụ trách (ID)")
    @ColumnWidth(20)
    private String assignedTo;

    @ExcelProperty("Ngày tạo")
    @ColumnWidth(20)
    private String createdAt;
}
