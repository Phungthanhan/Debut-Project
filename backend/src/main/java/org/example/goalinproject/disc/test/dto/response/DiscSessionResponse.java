package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class DiscSessionResponse {
    private Long sessionId; // DB dùng BIGSERIAL nên ID là Long
    private String status;
    private LocalDateTime startedAt;

    // Thêm trường này theo yêu cầu mới
    private LocalDateTime lastUpdatedAt;

    // (Gợi ý thêm) Trả về luôn dữ liệu nháp để Frontend fill lại đáp án cũ
    // Nếu bạn muốn API này chỉ trả metadata thì bỏ dòng này đi
    private Object draftData;
}
