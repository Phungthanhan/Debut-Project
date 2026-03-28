package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class CapacityUpdateRequest {
    // Số lượng khách hàng tối đa mà Sale này có thể chăm sóc cùng lúc
    private Integer maxLeadsCapacity;
}
