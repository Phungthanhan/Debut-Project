package org.example.goalinproject.coachinggroup.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coachinggroup.dto.ai.AiGroupSuggestion;
import org.example.goalinproject.coachinggroup.service.GroupCoachingAiService;
import org.example.goalinproject.coachinggroup.service.GroupCoachingService;
import org.example.goalinproject.disc.test.service.GeminiService; // Tái sử dụng service có sẵn của sếp
import org.example.goalinproject.entity.GroupCoachingRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupCoachingAiServiceImpl implements GroupCoachingAiService {

    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;
    @Autowired
    @Lazy
    private GroupCoachingService groupCoachingService;

    @Override
    @Async("taskExecutor") // 🔥 Chạy ngầm trong một Thread riêng
    public void analyzeAndGroupStudentsAsync(List<GroupCoachingRequest> students, int minSize, int maxSize, String taskId) {
        log.info(">>> AI bắt đầu chạy ngầm cho Task ID: {}", taskId);

        try {
            // 1. Tạo Prompt
            String prompt = buildMatchingPrompt(students, minSize, maxSize);

            // 2. Gọi Gemini (Vẫn là hàm cũ của sếp)
            String jsonResponse = geminiService.callGemini(prompt);

            // 3. Giả lập việc gọi Callback (Vì Gemini không tự gọi Webhook, mình sẽ tự điều hướng kết quả)
            // Trong thực tế, sếp có thể gửi kết quả này sang một con Worker khác hoặc xử lý tại đây
            log.info(">>> AI đã xử lý xong Task {}. Đang đẩy kết quả về Callback...", taskId);

            // Map JSON về Object
            List<AiGroupSuggestion> suggestions = objectMapper.readValue(
                    jsonResponse, new TypeReference<List<AiGroupSuggestion>>() {}
            );

            // 4. Gọi hàm xử lý kết quả (Đây chính là logic Webhook sẽ gọi vào)
            groupCoachingService.processAiCallbackResult(suggestions);

        } catch (Exception e) {
            log.error(">>> Lỗi AI Processing Task {}: ", taskId, e);
        }
    }

    @Override
    public List<AiGroupSuggestion> analyzeAndGroupStudents(List<GroupCoachingRequest> students, int minSize, int maxSize) {
        log.info(">>> AI bắt đầu phân tích gom nhóm cho {} học viên...", students.size());

        try {
            // 1. Tạo Prompt
            String prompt = buildMatchingPrompt(students, minSize, maxSize);

            // 2. Gọi Gemini (Dùng lại hàm callGemini sếp đã có)
            String jsonResponse = geminiService.callGemini(prompt);
            log.info("Gemini đã trả về kết quả gom nhóm.");

            // 3. Parse JSON thành List<AiGroupSuggestion>
            return objectMapper.readValue(jsonResponse, new TypeReference<List<AiGroupSuggestion>>() {});

        } catch (Exception e) {
            log.error(">>> Lỗi khi gọi AI Matching: ", e);
            // Fallback: Nếu AI lỗi, trả về danh sách rỗng để Logic chính tự xử lý (Gom tất cả vào 1 nhóm hoặc bỏ qua)
            return new ArrayList<>();
        }
    }

    private String buildMatchingPrompt(List<GroupCoachingRequest> students, int minSize, int maxSize) {
        StringBuilder dataBuilder = new StringBuilder();
        for (GroupCoachingRequest req : students) {
            // Chỉ gửi ID và Pain Points để tiết kiệm Token và bảo mật
            dataBuilder.append(String.format("- Student_ID: %d | Pain_Point: \"%s\"\n",
                    req.getId(),
                    req.getPainPoints() != null ? req.getPainPoints() : "Không rõ"));
        }

        return String.format("""
            Bạn là một Chuyên gia Đào tạo và Tâm lý học giáo dục.
            Nhiệm vụ: Hãy phân tích "Pain Point" (Nỗi đau/Vấn đề) của danh sách học viên dưới đây và chia họ thành các nhóm nhỏ để học tập hiệu quả nhất.
            
            --- NGUYÊN TẮC GOM NHÓM ---
            1. Kích thước nhóm: Tối thiểu %d người, Tối đa %d người.
            2. Tiêu chí: Những người trong cùng một nhóm phải có vấn đề (Pain Point) tương đồng nhau hoặc bổ trợ cho nhau.
            3. Đặt tên nhóm: Hãy đặt một cái tên sáng tạo cho nhóm dựa trên vấn đề chung của họ (Ví dụ: "Biệt đội vượt qua nỗi sợ Sales").
            
            --- DỮ LIỆU ĐẦU VÀO ---
            %s
            
            --- YÊU CẦU ĐẦU RA ---
            Trả về DUY NHẤT một chuỗi JSON (Mảng đối tượng), không giải thích thêm, theo định dạng sau:
            [
              {
                "groupName": "Tên nhóm...",
                "matchingReason": "Giải thích ngắn gọn tại sao gom những người này...",
                "studentIds": [101, 102, 105]
              }
            ]
            """, minSize, maxSize, dataBuilder.toString());
    }
}
