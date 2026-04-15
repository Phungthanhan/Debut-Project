package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ManualDistributeRequest {
    // Danh sách ID khách hàng (Ví dụ: 50 khách được chọn ở Ao chung)
    private List<Long> leadIds;

    // Bản đồ phân bổ: Key là ID của Sale, Value là số lượng khách Sale đó sẽ nhận
    // (Được truyền từ các thanh Slider kéo trên Frontend)
    private Map<Long, Integer> distribution;
}
