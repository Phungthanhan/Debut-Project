package org.example.goalinproject.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkshopRules {
    private String zaloGroupLink;

    // 2. Kiểm soát quy mô (null = không giới hạn)
    private Integer maxParticipants;

    // 3. Lọc tệp khách hàng (VD: [10, 11, 12])
    private List<Integer> targetStudentGrades;

    // 4. Link chuyển đổi cuối phễu
    private String conversionCtaLink;
}
