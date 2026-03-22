package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.response.SaleStaffResponseDto;
import java.util.List;

public interface CrmSaleService {
    List<SaleStaffResponseDto> getSalesStaffList();
    void toggleSaleAutoReceive(Long userId, boolean status);
}