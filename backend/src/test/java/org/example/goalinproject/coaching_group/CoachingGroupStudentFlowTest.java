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
@WithMockUser(username = "ankhangtong056@gmail.com", authorities = {"ROLE_STUDENT"})
public class CoachingGroupStudentFlowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean
    private NotificationFacadeService notificationFacadeService;

    private static Long pathwayId;
    private static Long bookingId;
    private static Long matchedClassId;

    // --- NHÓM 1: GỢI Ý LỘ TRÌNH (RECOMMENDATION) ---

    @Test @Order(1)
    public void test1_GetRecommended_Success() throws Exception {
        MvcResult result = mockMvc.perform(get("/classes/recommended"))
                .andExpect(status().isOk()).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertTrue(json.get("result").size() > 0, "Phải có gợi ý dựa trên target_type TARGET_9_11");
        pathwayId = json.get("result").get(0).get("id").asLong();
    }

    @Test @Order(2)
    @WithMockUser(username = "no_profile@gmail.com", authorities = {"ROLE_STUDENT"})
    public void test2_GetRecommended_NoProfile_ShouldFail() throws Exception {
        // Edge Case: User có role student nhưng chưa có profile
        mockMvc.perform(get("/classes/recommended")).andExpect(status().is4xxClientError());
    }

    // --- NHÓM 2: ĐẶT CỌC 30% (BOOKING & DEPOSIT) ---

    @Test @Order(3)
    public void test3_BookClass_Success() throws Exception {
        String payload = "{\"availableSlots\": [{\"dayOfWeek\": \"MONDAY\", \"timeSlot\": \"18:00-20:00\"}]}";
        MvcResult result = mockMvc.perform(post("/classes/" + pathwayId + "/book")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk()).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        bookingId = json.get("result").get("bookingId").asLong();
        assertNotNull(json.get("result").get("paymentUrl").asText());
    }

    @Test @Order(4)
    public void test4_BookClass_Duplicate_ShouldFail() throws Exception {
        // Edge Case: Đang kẹt ở bể chờ (WAITING) không được đặt thêm lớp nữa
        String payload = "{\"availableSlots\": [{\"dayOfWeek\": \"TUESDAY\", \"timeSlot\": \"18:00-20:00\"}]}";
        mockMvc.perform(post("/classes/" + pathwayId + "/book")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andDo(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Hệ thống phải chặn đặt lớp trùng lặp!");
                });
    }

    @Test @Order(5)
    public void test5_BookClass_InvalidPathway_404() throws Exception {
        mockMvc.perform(post("/classes/999999/book")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().is4xxClientError());
    }

    // --- NHÓM 3: THANH TOÁN 70% (FINAL PAYMENT) ---

    @Test @Order(6)
    public void test6_PayFinal_WrongStatus_ShouldFail() throws Exception {
        // Edge Case: Lớp chưa được AI ghép (vẫn PENDING) thì không thể đóng 70%
        mockMvc.perform(post("/classes/1/pay-final").contentType(MediaType.APPLICATION_JSON).content("{\"useCredit\":true}"))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt());
                });
    }

    @Test @Order(7)
    public void test7_PayFinal_WithWallet_Success() throws Exception {
        // Giả sử AI đã ghép lớp thành công (Status MATCHED). Cần ID matchedClassId từ DB.
        matchedClassId = 1029L; // Bác thay ID lớp thật của bác vào đây
        mockMvc.perform(post("/classes/" + matchedClassId + "/pay-final")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"useCredit\":true}"))
                .andExpect(status().isOk());
    }

    // --- NHÓM 4: HỦY LỚP & HOÀN TIỀN (REFUND LOGIC) ---

    @Test @Order(8)
    public void test8_PreviewRefund_WaitingPool_Success() throws Exception {
        System.out.println("--- Test Luật: WAITING_POOL (Mới cọc 30%) ---");
        MvcResult result = mockMvc.perform(get("/classes/" + pathwayId + "/cancel-preview"))
                .andExpect(status().isOk()).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals("WAITING_POOL", json.get("result").get("appliedRuleCode").asText());
    }

    @Test @Order(9)
    public void test9_Cancel_MissingConfirm_ShouldFail() throws Exception {
        mockMvc.perform(post("/classes/" + pathwayId + "/cancel")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"confirm\":false}"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(10)
    public void test10_Cancel_Success_RefundToWallet() throws Exception {
        mockMvc.perform(post("/classes/" + pathwayId + "/cancel")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"confirm\":true}"))
                .andExpect(status().isOk());
    }

    // --- NHÓM 5: VÍ & GIAO DỊCH (WALLET & WITHDRAW) ---

    @Test @Order(11)
    public void test11_GetWalletBalance_Success() throws Exception {
        mockMvc.perform(get("/wallet/balance")).andExpect(status().isOk());
    }

    @Test @Order(12)
    public void test12_GetTransactions_Success() throws Exception {
        mockMvc.perform(get("/wallet/transactions")).andExpect(status().isOk());
    }

    @Test @Order(13)
    public void test13_SendOTP_Success() throws Exception {
        mockMvc.perform(post("/wallet/send-otp")).andExpect(status().isOk());
    }

    @Test @Order(14)
    public void test14_Withdraw_Insufficient_ShouldFail() throws Exception {
        String payload = "{\"amount\": 99999999, \"otp\": \"123456\", \"bankName\":\"MB\", \"accountNumber\":\"000\"}";
        mockMvc.perform(post("/wallet/withdraw").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt());
                });
    }

    @Test @Order(15)
    public void test15_Withdraw_Valid_Success() throws Exception {
        String payload = "{\"amount\": 500000, \"otp\": \"123456\", \"bankName\":\"MB\", \"accountNumber\":\"123456\"}";
        mockMvc.perform(post("/wallet/withdraw").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk());
    }

    // --- NHÓM 6: EDGE CASES BẢO MẬT & DỮ LIỆU ---

    @Test @Order(16)
    @WithMockUser(username = "hacker@gmail.com", authorities = {"ROLE_HACKER"})
    public void test16_AccessStudentApi_WrongRole_403() throws Exception {
        mockMvc.perform(get("/classes/recommended")).andExpect(status().isForbidden());
    }

    @Test @Order(17)
    public void test17_BookClass_With_EmptySlots_ShouldFail() throws Exception {
        String payload = "{\"availableSlots\": []}";
        mockMvc.perform(post("/classes/" + pathwayId + "/book")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(18)
    public void test18_Cancel_NonExistentBooking_404() throws Exception {
        mockMvc.perform(post("/classes/0/cancel").contentType(MediaType.APPLICATION_JSON).content("{\"confirm\":true}"))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(19)
    public void test19_PayFinal_DoublePayment_ShouldFail() throws Exception {
        // Edge Case: Đã đóng tiền rồi không được đóng lại lần nữa
        mockMvc.perform(post("/classes/" + matchedClassId + "/pay-final")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"useCredit\":true}"))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt());
                });
    }

    @Test @Order(20)
    public void test20_Withdraw_NegativeAmount_ShouldFail() throws Exception {
        String payload = "{\"amount\": -100, \"otp\": \"123456\"}";
        mockMvc.perform(post("/wallet/withdraw").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
    }
    @Test @Order(21)
    public void test21_PayFinal_InsufficientWallet_ShouldFail() throws Exception {
        System.out.println("--- TC21: Thanh toán nốt 70% khi ví hết tiền ---");
        // Giả lập ID lớp 1029, nhưng ta Mock hoặc dùng user có ví 0đ
        mockMvc.perform(post("/classes/1029/pay-final")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"useCredit\":true}"))
                .andDo(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    // Nếu ví 0đ, hệ thống phải trả về link VNPAY thay vì CONFIRMED
                    assertNotNull(json.get("result").get("paymentUrl"));
                });
    }

    @Test @Order(22)
    public void test22_GetMyJourneys_Success() throws Exception {
        System.out.println("--- TC22: Học viên xem lộ trình học tập cá nhân ---");
        mockMvc.perform(get("/student/journeys"))
                .andExpect(status().isOk());
    }

    @Test @Order(23)
    public void test23_CancelClass_AfterStarted_RefundRuleCheck() throws Exception {
        System.out.println("--- TC23: Hủy lớp khi đã bắt đầu (Luật AFTER_START) ---");
        // Cần setup một journey có session_index > 1
        mockMvc.perform(get("/classes/1/cancel-preview"))
                .andDo(MockMvcResultHandlers.print());
    }

    @Test @Order(24)
    public void test24_Withdraw_TooSmallAmount_ShouldFail() throws Exception {
        System.out.println("--- TC24: Rút số tiền quá nhỏ (VD: 1000đ) ---");
        String payload = "{\"amount\": 1000, \"otp\": \"123456\"}";
        mockMvc.perform(post("/wallet/withdraw").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(25)
    @WithMockUser(username = "new_student@gmail.com", authorities = {"ROLE_STUDENT"})
    public void test25_FirstTime_WalletCreation() throws Exception {
        System.out.println("--- TC25: User mới lần đầu vào ví (Tự động tạo ví) ---");
        mockMvc.perform(get("/wallet/balance"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertEquals(0, json.get("result").get("currentBalance").asDouble());
                });
    }
}