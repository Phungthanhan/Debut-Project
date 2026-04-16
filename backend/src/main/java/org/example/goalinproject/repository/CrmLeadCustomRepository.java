package org.example.goalinproject.repository;

import org.example.goalinproject.customer_relationship_management.dto.request.LeadSearchRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface CrmLeadCustomRepository {

    // 1. Tìm kiếm động có phân trang
    Page<LeadListResponse> searchLeadsDynamic(LeadSearchRequest request, Pageable pageable);

    // 2. Đếm số lượng Lead theo Cột + Filter
    long countLeadsByStageIdAndFilter(Long stageId, LeadSearchRequest request);

    // 3. Tính tổng tiền dự kiến theo Cột + Filter
    BigDecimal sumExpectedRevenueByStageIdAndFilter(Long stageId, LeadSearchRequest request);
}
