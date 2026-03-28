package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class ImportConfirmRequest {
    private Long pipelineId;
    private String utmSource;

    // Danh sách khách chọn Tạo Mới (Từ validRows hoặc admin ép tạo mới)
    private List<LeadExcelRowDto> leadsToCreate;

    // Danh sách khách chọn Ghi Đè (Gửi kèm ID của khách cũ)
    private List<OverwriteLeadDto> leadsToOverwrite;

    @Data
    public static class OverwriteLeadDto {
        private Long existingLeadId;
        private LeadExcelRowDto newData;
    }
}
