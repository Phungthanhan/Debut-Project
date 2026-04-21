package org.example.goalinproject.coaching_group;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CoachingGroupMatchingFlowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean
    private NotificationFacadeService notificationFacadeService;

    private static final String CRON_SECRET = "MY_SUPER_SECRET_CRON_KEY_2026";
    private static Long draftClassId;
    private static final String VALID_START_TIME = "2026-04-10T18:00:00"; // Định dạng ISO cho LocalDateTime

    // ==========================================
    // NHÓM 1: BẢO MẬT & CRON JOBS (4 TC)
    // ==========================================

    @Test @Order(1)
    public void test1_CronWrongSecret_ShouldBe400() throws Exception {
        System.out.println("--- TC1: Hacker gọi CronJob sai Secret ---");
        mockMvc.perform(post("/jobs/match-classes").header("X-Cron-Secret", "WRONG_KEY"))
                .andExpect(status().isBadRequest()); // Code 1001 Unauthorized Cron Call
    }

    @Test @Order(2)
    public void test2_CronMissingHeader_ShouldBe400() throws Exception {
        System.out.println("--- TC2: Gọi CronJob thiếu hẳn Header ---");
        mockMvc.perform(post("/jobs/match-classes"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(3)
    public void test3_TriggerAiMatcher_Success() throws Exception {
        System.out.println("--- TC3: Kích hoạt AI Ghép lớp chuẩn ---");
        MvcResult result = mockMvc.perform(post("/jobs/match-classes").header("X-Cron-Secret", CRON_SECRET))
                .andExpect(status().isOk()).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(1000, json.get("code").asInt());
    }

    @Test @Order(4)
    public void test4_TriggerFallback_Success() throws Exception {
        System.out.println("--- TC4: Kích hoạt Thuật toán Vét máng ---");
        mockMvc.perform(post("/jobs/fallback-logic").header("X-Cron-Secret", CRON_SECRET))
                .andExpect(status().isOk());
    }

    // ==========================================
    // NHÓM 2: ADMIN VIEW & QUYỀN HẠN (4 TC)
    // ==========================================

    @Test @Order(5)
    @WithMockUser(authorities = {"INVALID_PERM"})
    public void test5_GetClasses_WrongPermission_ShouldBe403() throws Exception {
        System.out.println("--- TC5: User sai quyền cố tình xem danh sách lớp ---");
        mockMvc.perform(get("/admin/coaching-group/classes"))
                .andExpect(status().isForbidden());
    }

    @Test @Order(6)
    @WithMockUser(authorities = {"COACHING_CLASS_VIEW"})
    public void test6_AdminGetClasses_And_PickDraftId() throws Exception {
        System.out.println("--- TC6: Admin lấy danh sách và bới ID lớp DRAFT ---");
        MvcResult result = mockMvc.perform(get("/admin/coaching-group/classes"))
                .andExpect(status().isOk()).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());

        for (JsonNode c : json.get("result")) {
            if ("DRAFT".equals(c.get("status").asText())) {
                draftClassId = c.get("id").asLong();
                break;
            }
        }
        assertNotNull(draftClassId, "❌ BÁC ƠI: DB không có lớp DRAFT nào. Hãy chạy Seed 50 học viên!");
        System.out.println("✅ Tìm thấy ID lớp nháp để duyệt: " + draftClassId);
    }

    @Test @Order(7)
    @WithMockUser(authorities = {"COACHING_CLASS_APPROVE"})
    public void test7_Approve_MissingBody_ShouldBe400() throws Exception {
        System.out.println("--- TC7: Duyệt lớp nhưng quên gửi CoachId/TimeSlot ---");
        mockMvc.perform(put("/admin/coaching-group/classes/" + draftClassId + "/approve-draft")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(8)
    @WithMockUser(authorities = {"COACHING_CLASS_APPROVE"})
    public void test8_Approve_InvalidDateFormat_ShouldBe400() throws Exception {
        System.out.println("--- TC8: Gửi Date sai định dạng (T2 18h) ---");
        Map<String, Object> body = new HashMap<>();
        body.put("coachId", 1L);
        body.put("timeSlot", "T2 18:00"); // Định dạng sai, máy không hiểu
        mockMvc.perform(put("/admin/coaching-group/classes/" + draftClassId + "/approve-draft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest()); // Sẽ dính lỗi JSON Parse như bác thấy ở log
    }

    // ==========================================
    // NHÓM 3: LOGIC NGHIỆP VỤ DUYỆT LỚP (4 TC)
    // ==========================================

    @Test @Order(9)
    @WithMockUser(authorities = {"COACHING_CLASS_APPROVE"})
    public void test9_ApproveDraft_Success() throws Exception {
        System.out.println("--- TC9: Duyệt lớp DRAFT chuẩn chỉ ---");
        Map<String, Object> body = new HashMap<>();
        body.put("coachId", 1000L); // Nguyễn Văn Mentor [cite: 813]
        body.put("timeSlot", VALID_START_TIME);

        MvcResult result = mockMvc.perform(put("/admin/coaching-group/classes/" + draftClassId + "/approve-draft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk()).andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(1000, json.get("code").asInt(), "Duyệt thất bại: " + json.get("message").asText());
    }

    @Test @Order(10)
    @WithMockUser(authorities = {"COACHING_CLASS_VIEW"})
    public void test10_VerifyStatus_Is_OPEN() throws Exception {
        System.out.println("--- TC10: Kiểm tra status DB đã lên OPEN chưa ---");
        MvcResult result = mockMvc.perform(get("/admin/coaching-group/classes")).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());

        boolean isNowOpen = false;
        for (JsonNode c : json.get("result")) {
            if (c.get("id").asLong() == draftClassId && "OPEN".equals(c.get("status").asText())) {
                isNowOpen = true; break;
            }
        }
        assertTrue(isNowOpen, "❌ LỖI LOGIC: Duyệt xong mà status vẫn là " + json.toString());
    }

    @Test @Order(11)
    @WithMockUser(authorities = {"COACHING_CLASS_APPROVE"})
    public void test11_ApproveAgain_ShouldFail() throws Exception {
        System.out.println("--- TC11: Cố tình duyệt lại lớp đã OPEN ---");
        Map<String, Object> body = new HashMap<>();
        body.put("coachId", 1000L);
        body.put("timeSlot", VALID_START_TIME);

        // Gọi lại chính xác cái ID vừa được OPEN ở TC9
        mockMvc.perform(put("/admin/coaching-group/classes/" + draftClassId + "/approve-draft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andDo(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    // Nếu bác có check logic trong Service: Lớp OPEN rồi thì không cho approve tiếp
                    assertNotEquals(1000, json.get("code").asInt(), "Hệ thống phải chặn việc duyệt lại lớp đã OPEN!");
                });
    }

    @Test @Order(12)
    @WithMockUser(authorities = {"COACHING_CLASS_APPROVE"})
    public void test12_Approve_NonExistentClass_ShouldBe404() throws Exception {
        System.out.println("--- TC12: Duyệt một ID lớp không tồn tại ---");
        Map<String, Object> body = new HashMap<>();
        body.put("coachId", 1L);
        body.put("timeSlot", VALID_START_TIME);
        mockMvc.perform(put("/admin/coaching-group/classes/999999/approve-draft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is4xxClientError());
    }

    // ==========================================
    // NHÓM 4: HỆ THỐNG PHỤ TRỢ (3 TC)
    // ==========================================

    @Test @Order(13)
    @WithMockUser(authorities = {"COACHING_CLASS_VIEW"})
    public void test13_GetClassLogs_Success() throws Exception {
        System.out.println("--- TC13: Xem Audit Log của lớp vừa duyệt ---");
        mockMvc.perform(get("/admin/coaching-group/classes/" + draftClassId + "/logs"))
                .andExpect(status().isOk());
    }

    @Test @Order(14)
    public void test14_DeadlineCheckJob_Success() throws Exception {
        System.out.println("--- TC14: Kiểm tra Job quét học sinh nợ tiền ---");
        mockMvc.perform(post("/jobs/deadline-check").header("X-Cron-Secret", CRON_SECRET))
                .andExpect(status().isOk());
    }

    @Test @Order(15)
    @WithMockUser(authorities = {"COACHING_STATISTICS_VIEW"})
    public void test15_GetDashboardStatistics() throws Exception {
        System.out.println("--- TC15: Kiểm tra API Thống kê Dashboard ---");
        mockMvc.perform(get("/admin/coaching-group/statistics"))
                .andExpect(status().isOk());
    }
    @Test @Order(16)
    @WithMockUser(authorities = {"COACHING_CLASS_MANAGE"})
    public void test16_Approve_ClassAlreadyCompleted_ShouldFail() throws Exception {
        System.out.println("--- TC16: Duyệt một lớp đã COMPLETED ---");
        // Giả lập ID 1009 là lớp đã Completed trong log của bác
        mockMvc.perform(put("/admin/coaching-group/classes/1009/approve-draft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"coachId\":1, \"timeSlot\":\"2026-04-10T18:00:00\"}"))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt());
                });
    }

    @Test @Order(17)
    @WithMockUser(authorities = {"COACHING_CLASS_VIEW"})
    public void test17_GetClassLogs_InvalidId_ShouldBe404() throws Exception {
        System.out.println("--- TC17: Xem log của lớp không tồn tại ---");
        mockMvc.perform(get("/admin/coaching-group/classes/999999/logs"))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(18)
    public void test18_MatchClasses_EmptyPool_Success() throws Exception {
        System.out.println("--- TC18: Chạy AI khi bể chờ trống (Không lỗi, chỉ trả về 0) ---");
        // Test này đảm bảo AI không văng Exception nếu không có ai để ghép
        mockMvc.perform(post("/jobs/match-classes").header("X-Cron-Secret", "MY_SUPER_SECRET_CRON_KEY_2026"))
                .andExpect(status().isOk());
    }

    @Test @Order(19)
    @WithMockUser(authorities = {"COACHING_CLASS_MANAGE"})
    public void test19_UpdateClassSchedule_Success() throws Exception {
        System.out.println("--- TC19: Admin cập nhật lịch học cho lớp đã OPEN ---");
        // Giả lập cập nhật cho lớp vừa được mở ở TC9
        String payload = "{\"newStartTime\": \"2026-05-01T10:00:00\"}";
        mockMvc.perform(patch("/admin/coaching-group/classes/" + draftClassId + "/schedule")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk());
    }

    @Test @Order(20)
    @WithMockUser(authorities = {"COACHING_CLASS_VIEW"})
    public void test20_ExportClassList_Excel() throws Exception {
        System.out.println("--- TC20: Xuất danh sách lớp ra Excel ---");
        mockMvc.perform(get("/admin/coaching-group/classes/export"))
                .andExpect(status().isOk())
                .andExpect(result -> assertNotNull(result.getResponse().getContentType()));
    }
}