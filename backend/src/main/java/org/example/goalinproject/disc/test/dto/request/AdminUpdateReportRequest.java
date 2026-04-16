package org.example.goalinproject.disc.test.dto.request;

import lombok.Data;
import org.example.goalinproject.disc.enums.ReportStatus;
import java.util.Map;

@Data
public class AdminUpdateReportRequest {
    // Nội dung chuyên gia đã sửa
    private Map<String, Object> humanEditedContent;

    // Trạng thái mới (VD: PUBLISHED hoặc FAILED)
    private ReportStatus status;
}
