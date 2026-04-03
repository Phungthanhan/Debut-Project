package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class ManualEnrollRequest {
    private List<Long> leadIds; // Danh sách ID khách hàng cần ép chạy
}
