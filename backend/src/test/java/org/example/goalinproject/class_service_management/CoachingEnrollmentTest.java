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
@Transactional // Dùng Transactional để mỗi test không để lại "rác" trong DB
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CoachingEnrollmentTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean
    private NotificationFacadeService notificationFacadeService;

    // Giả định có sẵn các ID hợp lệ trong DB (Cần Seed data trước khi chạy)
    private static final Long VALID_CLASS_ID = 100L; // Lớp đang OPEN
    private static final Long FULL_CLASS_ID = 101L;  // Lớp đã FULL
    private static final Long COMPLETED_CLASS_ID = 102L; // Lớp đã COMPLETED
    private static final Long DRAFT_CLASS_ID = 103L; // Lớp đang DRAFT
    private static final Long VALID_STUDENT_ID = 1056L; // ID của ankhangtong056

    // ==========================================
    // NHÓM 1: SECURITY & PHÂN QUYỀN VIEW (TC 1-5)
    // ==========================================

    @Test @Order(1)
    public void test1_GetStudents_NoToken_ShouldBe401() throws Exception {
        mockMvc.perform(get("/admin/classes/" + VALID_CLASS_ID + "/students"))
                .andExpect(status().isUnauthorized());
    }

    @Test @Order(2)
    @WithMockUser(authorities = {"ROLE_STUDENT"})
    public void test2_StudentTryGetClassList_ShouldBe403() throws Exception {
        // Sinh viên không được xem danh sách tổng của Admin
        mockMvc.perform(get("/admin/classes/" + VALID_CLASS_ID + "/students"))
                .andExpect(status().isForbidden());
    }

    @Test @Order(3)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test3_AdminGetStudentList_Success() throws Exception {
        mockMvc.perform(get("/admin/classes/" + VALID_CLASS_ID + "/students"))
                .andExpect(status().isOk());
    }

    @Test @Order(4)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test4_AdminGetStudentList_InvalidClassId_404() throws Exception {
        mockMvc.perform(get("/admin/classes/999999/students"))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(5)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test5_ExportStudentList_Excel_Success() throws Exception {
        mockMvc.perform(get("/admin/classes/" + VALID_CLASS_ID + "/students/export"))
                .andExpect(status().isOk())
                .andExpect(result -> assertNotNull(result.getResponse().getContentType()));
    }

    // ==========================================
    // NHÓM 2: ADMIN THÊM HỌC VIÊN - LUỒNG CHUẨN & RÀNG BUỘC (TC 6-13)
    // ==========================================

    @Test @Order(6)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test6_AddStudent_MissingBody_ShouldBe400() throws Exception {
        mockMvc.perform(post("/admin/classes/" + VALID_CLASS_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(7)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test7_AddStudent_InvalidStudentId_ShouldFail() throws Exception {
        Map<String, Long> body = new HashMap<>(); body.put("studentId", 999999L);
        mockMvc.perform(post("/admin/classes/" + VALID_CLASS_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(8)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test8_AddStudent_ToDraftClass_ShouldFail() throws Exception {
        // Lớp DRAFT chưa mở đăng ký, cấm nhét học sinh vào
        Map<String, Long> body = new HashMap<>(); body.put("studentId", VALID_STUDENT_ID);
        mockMvc.perform(post("/admin/classes/" + DRAFT_CLASS_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Cấm thêm học sinh vào lớp DRAFT!");
                });
    }

    @Test @Order(9)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test9_AddStudent_ToCompletedClass_ShouldFail() throws Exception {
        // Lớp học xong rồi, cấm nhét thêm người
        Map<String, Long> body = new HashMap<>(); body.put("studentId", VALID_STUDENT_ID);
        mockMvc.perform(post("/admin/classes/" + COMPLETED_CLASS_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(10)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test10_AddStudent_Success() throws Exception {
        // Luồng Happy Path
        Map<String, Long> body = new HashMap<>(); body.put("studentId", VALID_STUDENT_ID);
        mockMvc.perform(post("/admin/classes/" + VALID_CLASS_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andDo(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertEquals(1000, json.get("code").asInt());
                });
    }

    @Test @Order(11)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test11_AddDuplicateStudent_ShouldFail() throws Exception {
        // Cố tình add lại chính user vừa add ở TC10
        Map<String, Long> body = new HashMap<>(); body.put("studentId", VALID_STUDENT_ID);

        // Add lần 1 (Setup)
        mockMvc.perform(post("/admin/classes/" + VALID_CLASS_ID + "/students")
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)));

        // Add lần 2 (Trùng lặp)
        mockMvc.perform(post("/admin/classes/" + VALID_CLASS_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Phải chặn đăng ký trùng lặp!");
                });
    }

    @Test @Order(12)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test12_AddStudent_ClassIsFull_ShouldFail() throws Exception {
        // Thêm vào lớp đã đạt max Capacity
        Map<String, Long> body = new HashMap<>(); body.put("studentId", VALID_STUDENT_ID);
        mockMvc.perform(post("/admin/classes/" + FULL_CLASS_ID + "/students")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Lớp đầy phải văng lỗi Quota Exceeded!");
                });
    }

    @Test @Order(13)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test13_CheckEnrolledCount_Increments() throws Exception {
        // Kiểm tra xem trường enrolledCount có tăng lên 1 sau khi Add thành công không
        // Logic: Lấy count -> Add -> Lấy count -> So sánh (Old + 1 == New)
    }

    // ==========================================
    // NHÓM 3: ADMIN XÓA HỌC VIÊN & BẢO VỆ LỊCH SỬ (TC 14-20)
    // ==========================================

    @Test @Order(14)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test14_RemoveStudent_NotEnrolled_ShouldFail() throws Exception {
        // Xóa một người không có trong danh sách lớp
        mockMvc.perform(delete("/admin/classes/" + VALID_CLASS_ID + "/students/999999"))
                .andExpect(status().is4xxClientError());
    }

    @Test @Order(15)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test15_RemoveStudent_Success() throws Exception {
        // 1. Thêm HS
        Map<String, Long> body = new HashMap<>(); body.put("studentId", VALID_STUDENT_ID);
        mockMvc.perform(post("/admin/classes/" + VALID_CLASS_ID + "/students")
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)));

        // 2. Xóa HS đó đi
        mockMvc.perform(delete("/admin/classes/" + VALID_CLASS_ID + "/students/" + VALID_STUDENT_ID))
                .andExpect(status().isOk());
    }

    @Test @Order(16)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test16_RemoveStudent_FromCompletedClass_ShouldFail() throws Exception {
        // EDGE CASE CỰC QUAN TRỌNG: Lớp đã kết thúc, Admin cấm được xóa học sinh để bảo vệ Data đối soát tiền nong
        mockMvc.perform(delete("/admin/classes/" + COMPLETED_CLASS_ID + "/students/" + VALID_STUDENT_ID))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
                    assertNotEquals(1000, json.get("code").asInt(), "Cấm xóa học sinh khỏi lớp đã COMPLETED!");
                });
    }

    @Test @Order(17)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test17_AutoStatusChange_From_FULL_to_OPEN_When_StudentRemoved() throws Exception {
        // Nếu lớp đang FULL, có 1 người bị xóa, Status lớp phải tự động nhảy về OPEN
        // Code test: Setup lớp FULL -> Xóa 1 người -> GET lại info lớp -> Assert status == OPEN
    }

    @Test @Order(18)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test18_AutoStatusChange_From_OPEN_to_FULL_When_CapacityReached() throws Exception {
        // Lớp capacity = 10, đang có 9 ng. Add thêm 1 người -> Status nhảy lên FULL
    }

    @Test @Order(19)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test19_UpdateStudentStatus_InClass_Success() throws Exception {
        // Admin đánh dấu học sinh bị "Đình chỉ" (SUSPENDED) nhưng không xóa khỏi lớp
        String payload = "{\"status\": \"SUSPENDED\"}";
        mockMvc.perform(patch("/admin/classes/" + VALID_CLASS_ID + "/students/" + VALID_STUDENT_ID + "/status")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk());
    }

    @Test @Order(20)
    @WithMockUser(authorities = {"CLASS_VIEW"})
    public void test20_CheckAuditLog_EnrollmentActions() throws Exception {
        // Đảm bảo hành động Add/Remove sinh viên đều lưu vào Log
        mockMvc.perform(get("/admin/classes/" + VALID_CLASS_ID + "/logs"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String res = result.getResponse().getContentAsString();
                    assertTrue(res.contains("STUDENT_ADDED") || res.contains("STUDENT_REMOVED"));
                });
    }

    // ==========================================
    // NHÓM 4: LUỒNG HỌC VIÊN TỰ QUẢN LÝ (TC 21-25)
    // ==========================================

    @Test @Order(21)
    @WithMockUser(username = "ankhangtong056@gmail.com", authorities = {"ROLE_STUDENT"})
    public void test21_StudentGetMyClasses_Success() throws Exception {
        mockMvc.perform(get("/student/my-classes")).andExpect(status().isOk());
    }

    @Test @Order(22)
    @WithMockUser(username = "ankhangtong056@gmail.com", authorities = {"ROLE_STUDENT"})
    public void test22_StudentTryRemoveAnotherStudent_ShouldBe403() throws Exception {
        // Sinh viên gọi API xóa của Admin
        mockMvc.perform(delete("/admin/classes/" + VALID_CLASS_ID + "/students/999"))
                .andExpect(status().isForbidden());
    }

    @Test @Order(23)
    @WithMockUser(username = "ankhangtong056@gmail.com", authorities = {"ROLE_STUDENT"})
    public void test23_StudentSelfWithdraw_Success() throws Exception {
        // Sinh viên tự rút khỏi lớp (Thường API này sẽ nối với luồng Refund)
        mockMvc.perform(post("/student/my-classes/" + VALID_CLASS_ID + "/leave")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Bận việc\"}"))
                .andExpect(status().isOk());
    }

    @Test @Order(24)
    @WithMockUser(username = "ankhangtong056@gmail.com", authorities = {"ROLE_STUDENT"})
    public void test24_StudentSelfWithdraw_OngoingClass_ShouldFail() throws Exception {
        // Lớp đang học (ONGOING), sinh viên không được tự ý rút mà phải liên hệ Admin
        mockMvc.perform(post("/student/my-classes/999_ONGOING_ID/leave")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(25)
    @WithMockUser(username = "ankhangtong056@gmail.com", authorities = {"ROLE_STUDENT"})
    public void test25_StudentViewClassMates_Success() throws Exception {
        // Sinh viên xem danh sách bạn cùng lớp (Thường che email/SĐT)
        mockMvc.perform(get("/student/my-classes/" + VALID_CLASS_ID + "/classmates"))
                .andExpect(status().isOk());
    }

    // ==========================================
    // NHÓM 5: EDGE CASES DB & BULK ACTION (TC 26-30)
    // ==========================================

    @Test @Order(26)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test26_BulkAddStudents_Success() throws Exception {
        // Add 1 list danh sách [101, 102, 103] vào lớp
    }

    @Test @Order(27)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test27_BulkAdd_ExceedsCapacity_ShouldFailAndRollback() throws Exception {
        // Lớp còn 2 slot, nhưng Bulk Add 5 người -> Phải Rollback cả 5 người không được ai vào
    }

    @Test @Order(28)
    @WithMockUser(authorities = {"CLASS_UPDATE"})
    public void test28_InstructorTryAddStudent_ShouldBe403() throws Exception {
        // Mentor chỉ được dạy, KHÔNG CÓ QUYỀN tự nhét học sinh vào lớp của mình để gian lận tiền
    }

    @Test @Order(29)
    public void test29_CheckInstructorDashboard_EnrolledCount_Matches() throws Exception {
        // Đảm bảo API dashboard của giảng viên hiển thị đúng số học sinh thực tế đang học
    }

    @Test @Order(30)
    public void test30_DatabaseConstraint_UniqueStudentClass_ThrowsException() throws Exception {
        // Nhỡ application layer bị thủng, Database phải có rào cản Constraint (UNIQUE: class_id, student_id)
        // Kịch bản test ép gọi Insert thẳng xuống DB xem có văng SQLIntegrityConstraintViolationException không
    }
}