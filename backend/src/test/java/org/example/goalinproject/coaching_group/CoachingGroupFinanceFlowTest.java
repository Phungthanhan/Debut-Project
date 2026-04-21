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
public class CoachingGroupFinanceFlowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean
    private NotificationFacadeService notificationFacadeService;

    private static Long targetWithdrawId;
    private static final Long TEST_USER_ID = 1000L;

    // ==========================================
    // NHÓM 1: BẢO MẬT & PHÂN QUYỀN (4 TC)
    // ==========================================

    @Test @Order(1)
    public void test1_GetWithdrawals_NoToken_ShouldBe401() throws Exception {
        System.out.println("--- TC1: Khách vãng lai xem danh sách rút tiền ---");
        mockMvc.perform(get("/admin/wallet/withdrawals"))
                .andExpect(status().isUnauthorized());
    }

    @Test @Order(2)
    @WithMockUser(authorities = {"WRONG_PERMISSION"})
    public void test2_GetWithdrawals_WrongPermission_ShouldBe403() throws Exception {
        System.out.println("--- TC2: Nhân viên sai quyền xem danh sách rút tiền ---");
        mockMvc.perform(get("/admin/wallet/withdrawals"))
                .andExpect(status().isForbidden());
    }

    @Test @Order(3)
    @WithMockUser(authorities = {"COACHING_FINANCE_VIEW"})
    public void test3_GetWithdrawals_Success_And_PickID() throws Exception {
        System.out.println("--- TC3: Kế toán lấy danh sách và tìm lệnh PENDING ---");
        MvcResult result = mockMvc.perform(get("/admin/wallet/withdrawals"))
                .andExpect(status().isOk()).andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());

        // Bới ra một lệnh PENDING để test duyệt
        for (JsonNode req : json.get("result")) {
            if ("PENDING".equals(req.get("status").asText())) {
                targetWithdrawId = req.get("id").asLong();
                break;
            }
        }
        System.out.println("✅ ID lệnh rút tiền để test: " + targetWithdrawId);
    }

    @Test @Order(4)
    @WithMockUser(authorities = {"COACHING_FINANCE_VIEW"})
    public void test4_GetLogs_Success() throws Exception {
        System.out.println("--- TC4: Kiểm tra xem Audit Logs ví ---");
        mockMvc.perform(get("/admin/wallet/logs?page=0&size=10"))
                .andExpect(status().isOk());
    }

    // ==========================================
    // NHÓM 2: NGHIỆP VỤ DUYỆT LỆNH - MAKER (4 TC)
    // ==========================================

    @Test @Order(5)
    @WithMockUser(authorities = {"COACHING_FINANCE_MANAGE"})
    public void test5_MakerApprove_MissingBody_ShouldBe400() throws Exception {
        System.out.println("--- TC5: Maker duyệt nhưng thiếu Body (Note/TransId) ---");
        if (targetWithdrawId == null) return;
        mockMvc.perform(put("/admin/wallet/withdrawals/" + targetWithdrawId + "/approve")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(6)
    @WithMockUser(authorities = {"COACHING_FINANCE_MANAGE"})
    public void test6_MakerApprove_InvalidId_ShouldBe404() throws Exception {
        System.out.println("--- TC6: Maker duyệt một ID ảo ---");
        Map<String, String> body = new HashMap<>();
        body.put("note", "Test");
        mockMvc.perform(put("/admin/wallet/withdrawals/999999/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(7)
    @WithMockUser(authorities = {"COACHING_FINANCE_MANAGE"})
    public void test7_MakerApprove_Success() throws Exception {
        System.out.println("--- TC7: Maker (Kế toán) duyệt lệnh thành công ---");
        if (targetWithdrawId == null) return;

        Map<String, String> body = new HashMap<>();
        body.put("note", "Đã chuyển khoản qua App MB");
        body.put("bankTransactionId", "FT230405123456");

        MvcResult result = mockMvc.perform(put("/admin/wallet/withdrawals/" + targetWithdrawId + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk()).andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(1000, json.get("code").asInt());
    }

    @Test @Order(8)
    @WithMockUser(authorities = {"COACHING_FINANCE_MANAGE"})
    public void test8_ApproveAlreadyProcessed_ShouldFail() throws Exception {
        System.out.println("--- TC8: Cố tình duyệt lại lệnh đã duyệt ---");
        if (targetWithdrawId == null) return;

        Map<String, String> body = new HashMap<>();
        body.put("note", "Duyệt lại lần nữa");

        mockMvc.perform(put("/admin/wallet/withdrawals/" + targetWithdrawId + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andDo(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Hệ thống phải chặn việc duyệt lại!");
                });
    }

    // ==========================================
    // NHÓM 3: LỆNH LỚN & CHECKER (4 TC)
    // ==========================================

    @Test @Order(9)
    @WithMockUser(authorities = {"COACHING_FINANCE_MANAGE"}) // Chỉ có quyền Maker
    public void test9_MakerTryManagerApprove_ShouldBe403() throws Exception {
        System.out.println("--- TC9: Kế toán quèn cố tình gọi API của Sếp ---");
        mockMvc.perform(put("/admin/wallet/withdrawals/1/manager-approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test @Order(10)
    @WithMockUser(authorities = {"COACHING_FINANCE_APPROVE_HIGH_VALUE", "COACHING_FINANCE_VIEW"}) // THÊM VIEW Ở ĐÂY
    public void test10_CheckerReject_Success() throws Exception {
        System.out.println("--- TC10: Sếp từ chối lệnh rút tiền ---");
        MvcResult listRes = mockMvc.perform(get("/admin/wallet/withdrawals")).andReturn();
        JsonNode listJson = objectMapper.readTree(listRes.getResponse().getContentAsString());

        Long rejectId = null;
        JsonNode resultNode = listJson.get("result");
        if (resultNode != null && resultNode.isArray()) {
            for (JsonNode req : resultNode) {
                if ("PENDING".equals(req.get("status").asText())) {
                    rejectId = req.get("id").asLong(); break;
                }
            }
        }

        if (rejectId == null) return;

        Map<String, String> body = new HashMap<>();
        body.put("reason", "Thông tin ngân hàng sai lệch");

        mockMvc.perform(put("/admin/wallet/withdrawals/" + rejectId + "/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }

    @Test @Order(11)
    @WithMockUser(authorities = {"COACHING_FINANCE_VIEW"})
    public void test11_GetUserHistory_CheckBalance() throws Exception {
        System.out.println("--- TC11: Kiểm tra số dư của User ---");
        mockMvc.perform(get("/admin/wallet/users/" + TEST_USER_ID + "/history"))
                .andExpect(status().isOk())
                .andDo(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    // SỬA availableCredit THÀNH currentBalance
                    assertNotNull(json.get("result").get("currentBalance"), "Trường currentBalance bị null!");
                });
    }

    @Test @Order(12)
    @WithMockUser(authorities = {"COACHING_FINANCE_APPROVE_HIGH_VALUE"})
    public void test12_ManagerApprove_Success() throws Exception {
        System.out.println("--- TC12: Sếp duyệt lệnh giá trị cao (Checker) ---");
        // Cần 1 ID lệnh PENDING
        if (targetWithdrawId == null) return;

        Map<String, String> body = new HashMap<>();
        body.put("note", "Sếp tổng đã duyệt chi");

        mockMvc.perform(put("/admin/wallet/withdrawals/" + targetWithdrawId + "/manager-approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }

    // ==========================================
    // NHÓM 4: XUẤT FILE & DỮ LIỆU (3 TC)
    // ==========================================

    @Test @Order(13)
    @WithMockUser(authorities = {"COACHING_FINANCE_VIEW"})
    public void test13_ExportExcel_Success() throws Exception {
        System.out.println("--- TC13: Xuất file báo cáo tài chính Excel ---");
        mockMvc.perform(get("/admin/wallet/withdrawals/export")
                        .param("start", "2026-01-01T00:00:00")
                        .param("end", "2026-12-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    assertEquals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                            result.getResponse().getContentType());
                });
    }

    @Test @Order(14)
    @WithMockUser(authorities = {"COACHING_FINANCE_VIEW"})
    public void test14_ExportExcel_InvalidRange_ShouldFail() throws Exception {
        System.out.println("--- TC14: Xuất file với ngày bắt đầu > ngày kết thúc ---");
        mockMvc.perform(get("/admin/wallet/withdrawals/export")
                        .param("start", "2026-12-31T00:00:00")
                        .param("end", "2026-01-01T00:00:00"))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(15)
    @WithMockUser(authorities = {"COACHING_FINANCE_VIEW"})
    public void test15_SearchLogs_WithKeyword() throws Exception {
        System.out.println("--- TC15: Tìm kiếm lịch sử ví theo từ khóa ---");
        mockMvc.perform(get("/admin/wallet/logs")
                        .param("keyword", "rút tiền")
                        .param("action", "WITHDRAW"))
                .andExpect(status().isOk());
    }
}