package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignChartDto {
    private String date;      // Định dạng "YYYY-MM-DD"
    private int delivered;    // Số tin gửi thành công
    private int opens;        // Số lượt mở
    private int clicks;       // Số lượt click link
    private int failed;       // Số lượt gửi lỗi (Bounced/Spam)
}
