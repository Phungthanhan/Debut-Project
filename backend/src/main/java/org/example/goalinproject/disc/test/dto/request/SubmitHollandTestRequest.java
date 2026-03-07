package org.example.goalinproject.disc.test.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class SubmitHollandTestRequest {
    @NotEmpty(message = "Danh sách câu trả lời không được rỗng")
    private List<@Valid HollandAnswerDto> answers;
}
