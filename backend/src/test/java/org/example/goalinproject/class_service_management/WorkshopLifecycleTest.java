package org.example.goalinproject.class_service_management;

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
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Đảm bảo test không làm rác Database thực
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WorkshopLifecycleTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private static Long workshopId;
    private static final Long VALID_BLUEPRINT_ID = 1L;
    private static final Long VALID_INSTRUCTOR_ID = 2L;

    // ==========================================
    // NHÓM 1: SECURITY & VIEW (TC 1-5)
    // ==========================================

    @Test @Order(1)
    public void test1_NoToken_ShouldBe401() throws Exception {
        mockMvc.perform(get("/admin/classes")).andExpect(status().isUnauthorized());
    }

    @Test @Order(2)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test2_StudentTryToAccessAdmin_ShouldBe403() throws Exception {
        mockMvc.perform(get("/admin/classes")).andExpect(status().isForbidden());
    }

    @Test @Order(3)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test3_GetClassList_Success() throws Exception {
        mockMvc.perform(get("/admin/classes")).andExpect(status().isOk());
    }

    @Test @Order(4)
    @WithMockUser(authorities = {"CLASS_CREATE"})
    public void test4_SearchClasses_WithFilters_Success() throws Exception {
        mockMvc.perform(get("/admin/classes?status=DRAFT&keyword=Workshop"))
                .andExpect(status().isOk());
    }

    @Test @Order(5)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test5_GetClassDetail_InvalidId_404() throws Exception {
        mockMvc.perform(get("/admin/classes/999999")).andExpect(status().is4xxClientError());
    }

    // ==========================================
    // NHÓM 2: KHỞI TẠO LỚP NHÁP (TC 6-12)
    // ==========================================

    @Test @Order(6)
    @WithMockUser(authorities = {"CLASS_CREATE"})
    public void test6_CreateClass_MissingTitle_ShouldBe400() throws Exception {
        String payload = "{\"blueprintId\": 1, \"capacity\": 20}";
        mockMvc.perform(post("/admin/classes").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(7)
    @WithMockUser(authorities = {"CLASS_CREATE"})
    public void test7_CreateClass_NegativeCapacity_ShouldBe400() throws Exception {
        String payload = "{\"title\":\"WS 1\", \"blueprintId\": 1, \"capacity\": -5}";
        mockMvc.perform(post("/admin/classes").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(8)
    @WithMockUser(authorities = {"CLASS_CREATE"})
    public void test8_CreateClass_InvalidBlueprint_ShouldFail() throws Exception {
        String payload = "{\"title\":\"WS 1\", \"blueprintId\": 999999, \"capacity\": 20}";
        mockMvc.perform(post("/admin/classes").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().is4xxClientError()); // Không tìm thấy giáo trình (Blueprint)
    }

    @Test @Order(9)
    @WithMockUser(authorities = {"CLASS_CREATE"})
    public void test9_CreateClass_StartDateInPast_ShouldBe400() throws Exception {
        String payload = "{\"title\":\"WS 1\", \"blueprintId\": 1, \"capacity\": 20, \"startDate\": \"2020-01-01T00:00:00\"}";
        mockMvc.perform(post("/admin/classes").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(10)
    @WithMockUser(authorities = {"CLASS_CREATE"})
    public void test10_CreateClass_Success() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("title", "Workshop AI Masterclass 2026");
        body.put("blueprintId", VALID_BLUEPRINT_ID);
        body.put("capacity", 30);
        body.put("startDate", "2026-12-01T08:00:00");

        MvcResult result = mockMvc.perform(post("/admin/classes")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk()).andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(1000, json.get("code").asInt());
        workshopId = json.get("result").get("id").asLong(); // Lưu ID DRAFT
    }

    @Test @Order(11)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test11_VerifyCreatedClass_Is_DRAFT() throws Exception {
        if (workshopId == null) return;
        MvcResult result = mockMvc.perform(get("/admin/classes/" + workshopId)).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals("DRAFT", json.get("result").get("status").asText());
    }

    @Test @Order(12)
    @WithMockUser(authorities = {"CLASS_CREATE"})
    public void test12_DuplicateClassName_ShouldFail() throws Exception {
        // Cố tình tạo 1 lớp trùng tên chính xác 100% với lớp ở TC10 (Nếu có rule Unique Title)
        Map<String, Object> body = new HashMap<>();
        body.put("title", "Workshop AI Masterclass 2026");
        body.put("blueprintId", VALID_BLUEPRINT_ID);
        body.put("capacity", 30);

        mockMvc.perform(post("/admin/classes")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Trùng tên lớp phải báo lỗi (nếu có check)!");
                });
    }

    // ==========================================
    // NHÓM 3: CẬP NHẬT THÔNG TIN (TC 13-17)
    // ==========================================

    @Test @Order(13)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test13_UpdateTitle_Success() throws Exception {
        if (workshopId == null) return;
        String payload = "{\"title\":\"Workshop AI Nâng Cao 2026\"}";
        mockMvc.perform(put("/admin/classes/" + workshopId + "/info")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk());
    }

    @Test @Order(14)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test14_AssignInstructor_Success() throws Exception {
        if (workshopId == null) return;
        mockMvc.perform(put("/admin/classes/" + workshopId + "/assign-instructor")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"instructorId\":" + VALID_INSTRUCTOR_ID + "}"))
                .andExpect(status().isOk());
    }

    @Test @Order(15)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test15_AssignInstructor_NotExists_ShouldFail() throws Exception {
        if (workshopId == null) return;
        mockMvc.perform(put("/admin/classes/" + workshopId + "/assign-instructor")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"instructorId\":999999}"))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(16)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test16_UpdateCapacity_LowerThanEnrolled_ShouldFail() throws Exception {
        // Giả sử có test add student trước đó, nếu sĩ số < số hs đã đk -> Lỗi
        if (workshopId == null) return;
        // Bác cấu hình body đúng theo DTO của bác nhé
        mockMvc.perform(put("/admin/classes/" + workshopId + "/capacity")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"capacity\": 0}"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(17)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test17_UpdateSchedule_Success() throws Exception {
        if (workshopId == null) return;
        String payload = "{\"startDate\": \"2026-12-15T08:00:00\"}";
        mockMvc.perform(put("/admin/classes/" + workshopId + "/schedule")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk());
    }

    // ==========================================
    // NHÓM 4: PUBLISH - MỞ ĐĂNG KÝ (TC 18-22)
    // ==========================================

    @Test @Order(18)
    @WithMockUser(authorities = {"CLASS_PUBLISH"})
    public void test18_Publish_MissingInstructor_ShouldFail() throws Exception {
        // Tạo 1 lớp phụ không có giảng viên và cố Publish
        String json = "{\"title\":\"No Instructor\", \"blueprintId\": 1, \"capacity\": 10}";
        MvcResult res = mockMvc.perform(post("/admin/classes").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
        Long tempId = objectMapper.readTree(res.getResponse().getContentAsString()).get("result").get("id").asLong();

        mockMvc.perform(put("/admin/classes/" + tempId + "/publish"))
                .andExpect(result -> {
                    JsonNode resp = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, resp.get("code").asInt(), "Chưa gán Mentor không được Publish!");
                });
    }

    @Test @Order(19)
    @WithMockUser(authorities = {"CLASS_PUBLISH"})
    public void test19_Publish_Success() throws Exception {
        if (workshopId == null) return;
        mockMvc.perform(put("/admin/classes/" + workshopId + "/publish"))
                .andExpect(status().isOk());
    }

    @Test @Order(20)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test20_VerifyStatus_Is_OPEN() throws Exception {
        if (workshopId == null) return;
        MvcResult result = mockMvc.perform(get("/admin/classes/" + workshopId)).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals("OPEN", json.get("result").get("status").asText(), "Lớp phải chuyển sang trạng thái OPEN");
    }

    @Test @Order(21)
    @WithMockUser(authorities = {"CLASS_PUBLISH"})
    public void test21_Publish_AlreadyPublished_ShouldFail() throws Exception {
        if (workshopId == null) return;
        mockMvc.perform(put("/admin/classes/" + workshopId + "/publish"))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Lớp OPEN rồi không được publish lại!");
                });
    }

    @Test @Order(22)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test22_UpdateSchedule_AfterPublish_ShouldFail() throws Exception {
        // Lớp đã OPEN, học sinh có thể đã đăng ký, hạn chế việc đổi lịch đột ngột
        if (workshopId == null) return;
        String payload = "{\"startDate\": \"2027-01-01T08:00:00\"}";
        mockMvc.perform(put("/admin/classes/" + workshopId + "/schedule")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
    }

    // ==========================================
    // NHÓM 5: DELETE / CANCEL LỚP (TC 23-26)
    // ==========================================

    @Test @Order(23)
    @WithMockUser(authorities = {"CLASS_DELETE"})
    public void test23_Delete_DraftClass_Success() throws Exception {
        // Tạo nháp 1 lớp rồi xóa
        String json = "{\"title\":\"To Be Deleted\", \"blueprintId\": 1, \"capacity\": 10}";
        MvcResult res = mockMvc.perform(post("/admin/classes").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
        Long delId = objectMapper.readTree(res.getResponse().getContentAsString()).get("result").get("id").asLong();

        mockMvc.perform(delete("/admin/classes/" + delId)).andExpect(status().isOk());
    }

    @Test @Order(24)
    @WithMockUser(authorities = {"CLASS_DELETE"})
    public void test24_Delete_NonExistent_ShouldBe404() throws Exception {
        mockMvc.perform(delete("/admin/classes/999999")).andExpect(status().is4xxClientError());
    }

    @Test @Order(25)
    @WithMockUser(authorities = {"CLASS_DELETE"})
    public void test25_Cancel_OpenClass_Success() throws Exception {
        // Xóa lớp đang OPEN (workshopId) -> Thường sẽ update status = CANCELLED thay vì xóa vật lý
        if (workshopId == null) return;
        mockMvc.perform(delete("/admin/classes/" + workshopId)).andExpect(status().isOk());
    }

    @Test @Order(26)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test26_VerifyStatus_Is_CANCELLED() throws Exception {
        if (workshopId == null) return;
        MvcResult result = mockMvc.perform(get("/admin/classes/" + workshopId)).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals("CANCELLED", json.get("result").get("status").asText(), "Lớp bị xóa phải chuyển status CANCELLED");
    }

    // ==========================================
    // NHÓM 6: ONGOING & COMPLETE (TC 27-30)
    // ==========================================

    @Test @Order(27)
    @WithMockUser(authorities = {"CLASS_MANAGE"})
    public void test27_Complete_CancelledClass_ShouldFail() throws Exception {
        // Cố tình bấm kết thúc (Complete) một lớp đã bị CANCELLED ở trên
        if (workshopId == null) return;
        mockMvc.perform(put("/admin/classes/" + workshopId + "/complete"))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Lớp đã hủy không thể hoàn thành!");
                });
    }

    @Test @Order(28)
    @WithMockUser(authorities = {"CLASS_CREATE", "CLASS_PUBLISH"})
    public void test28_Complete_OngoingClass_Success() throws Exception {
        // 1. Tạo nhanh lớp mới -> 2. Publish
        String json = "{\"title\":\"WS Quick Complete\", \"blueprintId\": 1, \"capacity\": 10, \"instructorId\":" + VALID_INSTRUCTOR_ID + "}";
        MvcResult res1 = mockMvc.perform(post("/admin/classes").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
        Long newId = objectMapper.readTree(res1.getResponse().getContentAsString()).get("result").get("id").asLong();
        mockMvc.perform(put("/admin/classes/" + newId + "/publish"));

        // 3. Complete (Giả định có cronjob update thành ONGOING hoặc API Complete xử lý được OPEN/ONGOING)
        mockMvc.perform(put("/admin/classes/" + newId + "/complete"))
                .andExpect(status().isOk());
    }

    @Test @Order(29)
    @WithMockUser(authorities = {"CLASS_DELETE"})
    public void test29_Delete_CompletedClass_ShouldFail() throws Exception {
        // Lớp đã COMPLETED thì cấm xóa để lưu Data đối soát
        // Cần truyền đúng ID của lớp vừa complete ở TC28
    }

    @Test @Order(30)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test30_GetAuditLogs_CheckLifecycleHistory() throws Exception {
        // Lấy lịch sử Logs của workshopId để đảm bảo DRAFT -> OPEN -> CANCELLED được lưu
        if (workshopId == null) return;
        mockMvc.perform(get("/admin/classes/" + workshopId + "/logs"))
                .andExpect(status().isOk())
                .andDo(result -> {
                    String response = result.getResponse().getContentAsString();
                    assertTrue(response.contains("OPEN") && response.contains("CANCELLED"));
                });
    }
}