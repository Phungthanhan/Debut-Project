package org.example.goalinproject.disc.test.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Map;

@Data
public class SubmitSurveyRequest {

    // Dùng Map<String, Object> để hứng được mọi loại value (String cho TEXT, mảng List cho MULTIPLE_CHOICE)
    @NotNull(message = "Câu trả lời không được để trống")
    private Map<String, Object> answers;
}