package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.response.SalesDashboardResponse;

public interface CrmSalesDashboardService {
    SalesDashboardResponse getDashboardData(Long saleId);
}
