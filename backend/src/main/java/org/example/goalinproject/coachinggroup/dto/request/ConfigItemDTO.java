package org.example.goalinproject.coachinggroup.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConfigItemDTO {
    private Object id;       // Topic ID hoặc Level Code
    private String name;     // Tên hiển thị
    private String extraInfo;// Icon hoặc mô tả

    // 🔥 [MỚI] Thêm trường này để quy định tiền cọc
    private BigDecimal depositAmount;

    // Constructor tiện lợi cho Topic (Có tiền cọc)
    public ConfigItemDTO(Long id, String name, String iconUrl, BigDecimal depositAmount) {
        this.id = id;
        this.name = name;
        this.extraInfo = iconUrl;
        this.depositAmount = depositAmount;
    }

    // Constructor tiện lợi cho Level/Priority (Không có tiền cọc)
    public ConfigItemDTO(String code, String label) {
        this.id = code;
        this.name = label;
        this.depositAmount = null; // Mặc định null
    }
}