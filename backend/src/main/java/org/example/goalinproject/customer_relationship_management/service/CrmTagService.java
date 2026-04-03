package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.CrmTagRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmTagResponse;
import java.util.List;

public interface CrmTagService {
    // Dành cho Sếp (Lấy tất cả)
    List<CrmTagResponse> getAllTagsForManager();

    // Dành cho Sale (Chỉ lấy tag đang bật)
    List<CrmTagResponse> getActiveTagsForSale();

    Long createTag(CrmTagRequest request);
    void updateTag(Long id, CrmTagRequest request);
    void toggleTagStatus(Long id); // Bật/Tắt (Deactivate) thay vì xóa cứng
}
