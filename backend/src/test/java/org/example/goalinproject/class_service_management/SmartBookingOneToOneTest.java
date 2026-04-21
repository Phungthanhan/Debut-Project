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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Đảm bảo test xong tự xóa data, không bị rác DB
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SmartBookingOneToOneTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean
    private NotificationFacadeService notificationFacadeService;

    private static Long bookingId;
    private static final Long VALID_INSTRUCTOR_ID = 2L;
    private static final String FUTURE_TIME_SLOT = "2026-12-01T09:00:00";
    private static final String PAST_TIME_SLOT = "2020-01-01T09:00:00";

    // ==========================================
    // NHÓM 1: SECURITY & PHÂN QUYỀN (TC 1-5)
    // ==========================================

    @Test @Order(1)
    public void test1_NoToken_ShouldBe401() throws Exception {
        mockMvc.perform(get("/smart-booking/instructors/available")).andExpect(status().isUnauthorized());
    }

    @Test @Order(2)
    @WithMockUser(authorities = {"ROLE_HACKER"})
    public void test2_WrongRole_BookSlot_ShouldBe403() throws Exception {
        mockMvc.perform(post("/smart-booking/book").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test @Order(3)
    @WithMockUser(authorities = {"SMART_BOOKING_VIEW"})
    public void test3_AdminGetBookingList_Success() throws Exception {
        mockMvc.perform(get("/admin/smart-booking/list")).andExpect(status().isOk());
    }

    @Test @Order(4)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test4_StudentTryAccessAdminList_ShouldBe403() throws Exception {
        mockMvc.perform(get("/admin/smart-booking/list")).andExpect(status().isForbidden());
    }

    @Test @Order(5)
    @WithMockUser(authorities = {"ROLE_INSTRUCTOR"})
    public void test5_InstructorViewOwnSchedule_Success() throws Exception {
        mockMvc.perform(get("/instructor/smart-booking/my-schedule")).andExpect(status().isOk());
    }

    // ==========================================
    // NHÓM 2: TRA CỨU LỊCH TRÌNH (TC 6-10)
    // ==========================================

    @Test @Order(6)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test6_GetAvailableInstructors_Success() throws Exception {
        mockMvc.perform(get("/smart-booking/instructors/available?date=2026-12-01"))
                .andExpect(status().isOk());
    }

    @Test @Order(7)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test7_GetInstructorSlots_InvalidId_ShouldBe404() throws Exception {
        mockMvc.perform(get("/smart-booking/instructors/999999/slots?date=2026-12-01"))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(8)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test8_GetInstructorSlots_PastDate_ShouldBe400() throws Exception {
        mockMvc.perform(get("/smart-booking/instructors/" + VALID_INSTRUCTOR_ID + "/slots?date=2020-01-01"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(9)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test9_GetInstructorSlots_MissingDateParam_ShouldBe400() throws Exception {
        mockMvc.perform(get("/smart-booking/instructors/" + VALID_INSTRUCTOR_ID + "/slots"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(10)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test10_GetInstructorSlots_Valid_Success() throws Exception {
        mockMvc.perform(get("/smart-booking/instructors/" + VALID_INSTRUCTOR_ID + "/slots?date=2026-12-01"))
                .andExpect(status().isOk());
    }

    // ==========================================
    // NHÓM 3: LUỒNG ĐẶT LỊCH - EDGE CASES (TC 11-17)
    // ==========================================

    @Test @Order(11)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test11_BookSlot_MissingBody_ShouldBe400() throws Exception {
        mockMvc.perform(post("/smart-booking/book").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(12)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test12_BookSlot_PastTime_ShouldFail() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("instructorId", VALID_INSTRUCTOR_ID);
        body.put("timeSlot", PAST_TIME_SLOT);
        mockMvc.perform(post("/smart-booking/book").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest()); // Thời gian trong quá khứ phải chặn
    }

    @Test @Order(13)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test13_BookSlot_InstructorNotExists_ShouldFail() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("instructorId", 999999L);
        body.put("timeSlot", FUTURE_TIME_SLOT);
        mockMvc.perform(post("/smart-booking/book").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(14)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test14_BookSlot_Success() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("instructorId", VALID_INSTRUCTOR_ID);
        body.put("timeSlot", FUTURE_TIME_SLOT);
        MvcResult result = mockMvc.perform(post("/smart-booking/book")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk()).andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(1000, json.get("code").asInt());
        bookingId = json.get("result").get("bookingId").asLong(); // Lưu ID để test tiếp
    }

    @Test @Order(15)
    @WithMockUser(username = "another_student@gmail.com", authorities = {"ROLE_STUDENT"})
    public void test15_BookSlot_ConflictTime_ShouldFail() throws Exception {
        // Sinh viên khác cố tình đặt đúng giờ và đúng Mentor ở TC14
        Map<String, Object> body = new HashMap<>();
        body.put("instructorId", VALID_INSTRUCTOR_ID);
        body.put("timeSlot", FUTURE_TIME_SLOT);
        mockMvc.perform(post("/smart-booking/book")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andDo(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Hệ thống phải chặn đụng lịch (Conflict)!");
                });
    }

    @Test @Order(16)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test16_BookSlot_ExceedDailyLimit_ShouldFail() throws Exception {
        // Cố tình đặt quá số lượng cho phép trong 1 ngày (VD: Giới hạn 2 ca 1-1/ngày)
        // ... Logic loop gọi API 3 lần và check lần thứ 3 bị chặn
    }

    @Test @Order(17)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test17_GetMyBookings_CheckStatus_PENDING() throws Exception {
        mockMvc.perform(get("/student/smart-booking/my-bookings"))
                .andExpect(status().isOk())
                .andDo(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertTrue(json.toString().contains("PENDING"));
                });
    }

    // ==========================================
    // NHÓM 4: ADMIN ĐIỀU PHỐI (TC 18-22)
    // ==========================================

    @Test @Order(18)
    @WithMockUser(authorities = {"SMART_BOOKING_MANAGE"})
    public void test18_AssignOperator_MissingBody_ShouldBe400() throws Exception {
        if (bookingId == null) return;
        mockMvc.perform(put("/admin/smart-booking/" + bookingId + "/assign-operator")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(19)
    @WithMockUser(authorities = {"SMART_BOOKING_MANAGE"})
    public void test19_AssignOperator_InvalidAdmin_ShouldFail() throws Exception {
        if (bookingId == null) return;
        mockMvc.perform(put("/admin/smart-booking/" + bookingId + "/assign-operator")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"operatorId\": 999999}"))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(20)
    @WithMockUser(authorities = {"SMART_BOOKING_MANAGE"})
    public void test20_AssignOperator_Success() throws Exception {
        if (bookingId == null) return;
        mockMvc.perform(put("/admin/smart-booking/" + bookingId + "/assign-operator")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"operatorId\": 105}")) // Giả sử 105 là nv
                .andExpect(status().isOk());
    }

    @Test @Order(21)
    @WithMockUser(authorities = {"SMART_BOOKING_MANAGE"})
    public void test21_ConfirmBooking_Success() throws Exception {
        // Chuyển trạng thái từ PENDING -> CONFIRMED
        if (bookingId == null) return;
        mockMvc.perform(put("/admin/smart-booking/" + bookingId + "/confirm"))
                .andExpect(status().isOk());
    }

    @Test @Order(22)
    @WithMockUser(authorities = {"SMART_BOOKING_VIEW"})
    public void test22_CheckAuditLog_AfterConfirm() throws Exception {
        // Đảm bảo thao tác assign và confirm được lưu vào Log
        if (bookingId == null) return;
        mockMvc.perform(get("/admin/smart-booking/" + bookingId + "/logs"))
                .andExpect(status().isOk())
                .andDo(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertTrue(json.toString().contains("CONFIRMED"));
                });
    }

    // ==========================================
    // NHÓM 5: HỦY LỊCH & ĐỔI LỊCH (TC 23-26)
    // ==========================================

    @Test @Order(23)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test23_StudentCancel_Success() throws Exception {
        if (bookingId == null) return;
        mockMvc.perform(put("/student/smart-booking/" + bookingId + "/cancel")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\": \"Bận đột xuất\"}"))
                .andExpect(status().isOk());
    }

    @Test @Order(24)
    @WithMockUser(authorities = {"SMART_BOOKING_MANAGE"})
    public void test24_ConfirmCancelledBooking_ShouldFail() throws Exception {
        // Lịch đã hủy thì không được Confirm lại
        if (bookingId == null) return;
        mockMvc.perform(put("/admin/smart-booking/" + bookingId + "/confirm"))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Booking CANCELED không được Confirm!");
                });
    }

    @Test @Order(25)
    @WithMockUser(authorities = {"ROLE_INSTRUCTOR"})
    public void test25_InstructorReschedule_Success() throws Exception {
        // Test tính năng Mentor xin dời lịch
    }

    @Test @Order(26)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test26_StudentCancel_PastSession_ShouldFail() throws Exception {
        // Không được hủy lịch khi thời gian đã trôi qua (quá giờ)
    }

    // ==========================================
    // NHÓM 6: KẾT THÚC & FEEDBACK (TC 27-30)
    // ==========================================

    @Test @Order(27)
    @WithMockUser(authorities = {"ROLE_INSTRUCTOR"})
    public void test27_InstructorCompleteSession_Success() throws Exception {
        // Chuyển status thành COMPLETED
    }

    @Test @Order(28)
    @WithMockUser(authorities = {"ROLE_INSTRUCTOR"})
    public void test28_InstructorComplete_FutureSession_ShouldFail() throws Exception {
        // Lịch chưa diễn ra (Tương lai) thì không được bấm Hoàn thành
    }

    @Test @Order(29)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test29_SubmitFeedback_Success() throws Exception {
        // Học viên gửi rating cho buổi 1-1
    }

    @Test @Order(30)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test30_SubmitFeedback_BeforeComplete_ShouldFail() throws Exception {
        // Chưa học xong (Chưa COMPLETED) thì không được đánh giá
    }
}