package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class UpdateDiscQuestionRequest {

    @NotBlank(message = "Nội dung câu hỏi không được để trống")
    private String content;

    @NotNull(message = "Thứ tự câu hỏi là bắt buộc")
    private Integer orderIndex;

    private Boolean required;

    // (Optional) Nếu bạn muốn cho sửa cả mã câu hỏi thì thêm field này
    private String code;

    // [QUAN TRỌNG] Phải thêm trường này để hứng danh sách đáp án từ Frontend gửi lên
    private List<UpdateDiscOptionRequest> options;
}