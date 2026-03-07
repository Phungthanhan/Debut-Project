package org.example.goalinproject.coachinggroup.dto.ai;

import lombok.Data;
import java.util.List;

@Data
public class AiGroupSuggestion {
    private String groupName;      // Tên nhóm gợi ý (VD: Nhóm rèn luyện sự tự tin)
    private String matchingReason; // Lý do AI gom nhóm này (VD: Đều gặp vấn đề về tâm lý...)
    private List<Long> studentIds; // Danh sách ID học viên trong nhóm
}
