package org.example.goalinproject.crm.service;

import java.util.List;
import java.util.Map;

public interface CrmReportService {
    // 1. Báo cáo tỷ lệ chuyển đổi của Giảng viên
    List<Map<String, Object>> getInstructorConversionReport();

    // 2. Báo cáo hiệu suất làm việc của đội Sale
    List<Map<String, Object>> getSalePerformanceReport();

    // 3. Báo cáo ROI (Doanh thu) theo Nhãn nhu cầu (Tag)
    List<Map<String, Object>> getTagRoiReport();
}