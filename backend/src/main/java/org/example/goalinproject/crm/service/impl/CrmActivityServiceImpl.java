package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.crm.dto.request.LogActivityRequestDto;
import org.example.goalinproject.crm.service.CrmActivityService;
import org.example.goalinproject.entity.CrmActivity;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.repository.CrmActivityRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmActivityServiceImpl implements CrmActivityService {

    private final CrmActivityRepository activityRepository;
    private final CrmLeadRepository leadRepository;

    @Override
    @Transactional
    public Map<String, Object> logActivity(Long leadId, LogActivityRequestDto request, Long saleId) {

        // 1. Tìm Lead trong Database, nếu không có thì đá văng lỗi 404
        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng tiềm năng với ID: " + leadId));

        // 2. Tạo bản ghi lịch sử tương tác (Timeline)
        CrmActivity activity = CrmActivity.builder()
                .lead(lead)
                .activityType(request.getType()) // VD: CALL, MEETING
                .outcome(request.getOutcome())   // VD: INTERESTED, NOT_ANSWER
                .content(request.getNote())      // Ghi chú của Sale
                .createdBy(saleId)
                .build();

        activity = activityRepository.save(activity);

        // 3. Logic cộng điểm tự động
        // Nếu Sale gọi điện và báo là khách quan tâm, hệ thống tự động cộng 10 điểm
        int currentScore = lead.getTotalScore() != null ? lead.getTotalScore() : 0;
        if ("INTERESTED".equalsIgnoreCase(request.getOutcome())) {
            currentScore += 10;
            lead.setTotalScore(currentScore);

            // Log thêm 1 dòng hệ thống tự cộng điểm cho rõ ràng
            CrmActivity systemLog = CrmActivity.builder()
                    .lead(lead)
                    .activityType("SYSTEM_ACTION")
                    .content("Hệ thống tự động cộng 10 điểm do tương tác tích cực.")
                    .build();
            activityRepository.save(systemLog);
        }

        // 4. Trí tuệ nhân tạo (AI) Reset SLA
        // Nếu Sale có hẹn ngày gọi lại -> Hạn chót (SLA) chính là ngày đó
        // Nếu không hẹn cụ thể -> Cho Sale thêm 24h để xử lý tiếp, quá 24h thẻ sẽ đỏ rực lên
        if (request.getNextFollowup() != null) {
            lead.setSlaDeadline(request.getNextFollowup());
        } else {
            lead.setSlaDeadline(LocalDateTime.now().plusHours(24));
        }

        // Lưu lại cập nhật của Lead vào Database
        leadRepository.save(lead);

        // 5. Trả về kết quả cho Frontend (Vue.js) để cập nhật UI ngay lập tức
        Map<String, Object> response = new HashMap<>();
        response.put("timeline_id", activity.getId());
        response.put("new_score", currentScore);

        return response;
    }
}