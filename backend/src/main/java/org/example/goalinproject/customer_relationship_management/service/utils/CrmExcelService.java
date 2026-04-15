package org.example.goalinproject.customer_relationship_management.service.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CrmExcelService {

    // 1. TẠO FILE EXCEL MẪU (TEMPLATE) CHO SALE TẢI VỀ NHẬP LIỆU
    public byte[] generateTemplateExcel() throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Import Template");

            // Tạo style cho Header
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.LAVENDER.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            // Dòng Header
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Họ và Tên (*)", "Số điện thoại (*)", "Email", "Trường/Nơi công tác", "Nhu cầu (Dịch vụ)", "Ghi chú"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 6000); // Rộng 6000 đơn vị
            }

            // Dòng hướng dẫn (Dữ liệu mẫu)
            Row sampleRow = sheet.createRow(1);
            sampleRow.createCell(0).setCellValue("Nguyễn Văn A");
            sampleRow.createCell(1).setCellValue("0987654321");
            sampleRow.createCell(2).setCellValue("nva@gmail.com");
            sampleRow.createCell(3).setCellValue("ĐH Bách Khoa");
            sampleRow.createCell(4).setCellValue("Khóa Giao tiếp");
            sampleRow.createCell(5).setCellValue("Khách gọi cuối tuần");

            workbook.write(out);
            return out.toByteArray();
        }
    }

    // 2. XUẤT DỮ LIỆU EXCEL (EXPORT) ĐỂ LÀM BÁO CÁO
    public byte[] exportLeadsToExcel(List<LeadListResponse> leads) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Leads Report");

            // Style Header
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            String[] columns = {"ID", "Tên Khách Hàng", "Số Điện Thoại", "Nguồn (UTM)", "Dự Thu (VNĐ)", "Ngày Tạo"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 5000);
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            int rowIdx = 1;
            for (LeadListResponse lead : leads) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(lead.getId());
                row.createCell(1).setCellValue(lead.getStudentName() != null ? lead.getStudentName() : "");
                row.createCell(2).setCellValue(lead.getPhone() != null ? lead.getPhone() : "");
                row.createCell(3).setCellValue(lead.getUtmSource() != null ? lead.getUtmSource() : "");
                row.createCell(4).setCellValue(lead.getExpectedRevenue() != null ? lead.getExpectedRevenue().doubleValue() : 0);
                row.createCell(5).setCellValue(lead.getCreatedAt() != null ? lead.getCreatedAt().format(formatter) : "");
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}