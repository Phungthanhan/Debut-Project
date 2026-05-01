import request from "@/shared/services/request";
import axios from "axios";
import { ElMessage } from "element-plus";

// 1. Proposal (Đề xuất)
export interface WorkshopProposal {
  id: number;
  topic: string;
  description: string;
  thumbnailUrl?: string;
  outline?: string; // contentDetail
  materialsUrl?: string;
  status: "DRAFT" | "PENDING" | "APPROVED" | "REJECTED" | "CANCELLED";
  instructorId?: number | any;
  approvedClassId?: number;
  createdAt?: string;
  rejectionReason?: string;
  feedbackFormId?: number;
  feedbackForm?: { id: number; name: string };
  startDate?: string;
  endDate?: string;
  meetingUrl?: string;
  duration?: number;
  isInstructorConfirmed?: boolean;
  instructorName?: string;
  feedbackFormName?: string;
  confirmedBy?: string;
  instructorConfirmed?: boolean;
}

// 2. Class Entity (Lớp học/Workshop thực tế)
export interface WorkshopClass {
  id: number;
  title: string;
  description?: string;
  thumbnail?: string;
  price?: number;
  startDate?: string;
  endDate?: string;
  meetingUrl?: string;
  status: "draft" | "open" | "cancelled" | "closed" | "rejected";
  workshopRules?: WorkshopRules; // JSON Rules
  workshopProposal?: WorkshopProposal;
  confirmedBy?: string;
  operatorId?: number;
  operatorStatus?: string;
  googleEventId?: string;
  instructorId?: number | null; 
  instructorName?: string;
  instructorEmail?: string;
  operatorName?: string;
  operatorEmail?: string;
  feedbackFormId?: number;
  isAdminCreated?: boolean;
  rejectionReason?: string;
  zaloGroupLink?: string;
  maxParticipants?: number;
  targetStudentGrades?: number[]; 
  conversionCtaLink?: string;
}

// 3. Rules (Quy tắc vận hành)
export interface WorkshopRules {
  zaloGroupLink?: string;
  maxParticipants?: number;
  targetStudentGrades?: number[]; 
  conversionCtaLink?: string;
}

// 4. Request DTOs
export interface ProposalRequest {
  topic: string;
  description: string;
  thumbnailUrl?: string;
  materialsUrl?: string;
  contentDetail?: string;
  feedbackFormId?: number | null;
  // 🛠️ Đã loại bỏ startDate, endDate ở đây vì Giảng viên không nhập
}

export interface ContentUpdateRequest {
  contentDetail?: string;
  thumbnailUrl?: string;
  materialsUrl?: string;
  feedbackFormId?: number | null;
}

export interface ClassInfoUpdateRequest {
  startDate?: string; 
  endDate?: string;
  price?: number;
  meetingUrl?: string; 
  operatorId?: number | null;
  googleEventId?: string;
}

// ==========================================
// SERVICE CLASS
// ==========================================

class WorkshopService {
  // ------------------------------------------
  // KHU VỰC 1: INSTRUCTOR / USER
  // ------------------------------------------

  // 1. Tạo bản nháp Đề xuất
  async createProposal(data: ProposalRequest): Promise<any> {
    return request.post("/workshops/request", data);
  }

  async getAllInstructors(): Promise<any> {
    return request.get("/admin/instructors"); // Đường dẫn API Backend
  }

  // 2. Sửa bản nháp Đề xuất
  async updateProposal(id: number, data: ProposalRequest): Promise<any> {
    return request.put(`/workshops/request/${id}`, data);
  }

  // 3. Xóa Proposal
  async deleteProposal(id: number): Promise<any> {
    return request.delete(`/workshops/${id}`);
  }

  // 4. Cập nhật nội dung (Khi đã được duyệt / Sửa giáo trình)
  async updateContent(id: number, data: ContentUpdateRequest): Promise<any> {
    return request.put(`/workshops/${id}/content`, data);
  }

  // 5. Xem danh sách đề xuất của tôi
  async getMyProposals(): Promise<any> {
    return request.get("/workshops/my-proposals");
  }

  // 6. Gửi duyệt đề xuất (Chuyển Draft -> Pending)
  async submitProposal(id: number): Promise<any> {
    return request.post(`/workshops/${id}/submit`);
  }

  // 🛠️ 7. XÁC NHẬN LỊCH DẠY (CHỨC NĂNG MỚI)
  async confirmSchedule(id: number): Promise<any> {
    return request.post(`/workshops/proposals/${id}/confirm-schedule`); 
  }
async rejectSchedule(id: number, reason: string): Promise<any> {
    // Sửa { reason } thành null, { params: { reason } }
    return request.post(`/workshops/proposals/${id}/reject-schedule`, null, { params: { reason } });
  }

  // ------------------------------------------
  // KHU VỰC 2: ADMIN - QUẢN LÝ ĐỀ XUẤT
  // ------------------------------------------

  // 8. Danh sách tất cả đề xuất (Chờ duyệt, Đã duyệt...)
  async getAllProposals(): Promise<any> {
    return request.get("/admin/workshop-proposals");
  }

  // 9. Admin tạo thẳng Workshop mới
  async createWorkshopByAdmin(data: any): Promise<any> {
    return request.post("/admin/workshops", data);
  }

  // 10. Admin xóa Workshop
  async deleteWorkshopByAdmin(id: number): Promise<any> {
    return request.delete(`/admin/workshops/${id}`);
  }

  // 11. Chi tiết đề xuất
  async getProposalDetail(id: number): Promise<any> {
    return request.get(`/admin/workshop-proposals/${id}`);
  }

  // 12. Phê duyệt đề xuất
  async approveProposal(id: number): Promise<any> {
    return request.post(`/admin/workshop-proposals/${id}/approve`);
  }

  // 13. Từ chối đề xuất
  async rejectProposal(id: number, reason?: string): Promise<any> {
    // Đẩy reason lên URL
    return request.post(`/admin/workshop-proposals/${id}/reject`, null, { params: { reason } });
  }

  // ------------------------------------------
  // KHU VỰC 3: ADMIN - SETUP & VẬN HÀNH WORKSHOP
  // ------------------------------------------

  // 14. Danh sách Workshop (Classes thực tế)
  async getAllWorkshops(): Promise<any> {
    return request.get("/admin/workshops");
  }

  // 15. Chi tiết Workshop
  async getWorkshopDetail(id: number): Promise<any> {
    return request.get(`/admin/workshops/${id}`);
  }

  // 16. Cập nhật thông tin triển khai (Giá, Ngày giờ do Admin set)
  async updateWorkshopInfo(
    id: number,
    data: ClassInfoUpdateRequest,
  ): Promise<any> {
    return request.put(`/admin/workshops/${id}`, data);
  }

  // 17. Cấu hình Rules (Zalo, Max students...)
  async updateRules(id: number, data: WorkshopRules): Promise<any> {
    return request.patch(`/admin/workshops/${id}/rules`, data);
  }

  // 18. Mở đăng ký (Publish)
  async publishWorkshop(id: number): Promise<any> {
    return request.post(`/admin/workshops/${id}/publish`);
  }

  // 19. Hủy Workshop
  async cancelWorkshop(id: number, reason: string): Promise<any> {
    // Đẩy reason lên URL
    return request.post(`/admin/workshops/${id}/cancel`, null, { params: { reason } });
  }
  async searchInstructors(keyword: string): Promise<any> {
  return request.get("/admin/instructors/search", { params: { keyword } });
}

// 21. Tìm kiếm trợ giảng theo từ khóa (Dựa trên isSystemRole)
async searchOperators(keyword: string): Promise<any> {
  return request.get("/admin/operators/search", { params: { keyword } });
}

  // ------------------------------------------
  // KHU VỰC 4: TIỆN ÍCH CHUNG
  // ------------------------------------------

  // Lấy danh sách Feedback Forms đang active
  async getActiveFeedbackForms(): Promise<any> {
    return request.get("/admin/feedback-forms");
  }
// Trợ giảng chấp nhận Workshop
  async acceptOperator(id: number): Promise<any> {
    return request.post(`/workshops/${id}/operator/accept`);
  }

  // Trợ giảng từ chối Workshop
  async declineOperator(id: number): Promise<any> {
    return request.post(`/workshops/${id}/operator/decline`);
  }

  // Upload Ảnh
  async uploadImage(file: File): Promise<any> {
    const formData = new FormData();
    formData.append("file", file);

    // Lấy token
    const token =
      localStorage.getItem("accessToken") || localStorage.getItem("token");
    const BACKEND_URL = "http://localhost:8080/api/v1";

    return axios.post(`${BACKEND_URL}/files/upload`, formData, {
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "multipart/form-data",
      },
    });
  }

  // Xuất danh sách đăng ký ra CSV
  async exportRegistrations(id: number): Promise<void> {
    try {
      const token =
        localStorage.getItem("accessToken") || localStorage.getItem("token");
      if (!token) {
        ElMessage.error("Bạn chưa đăng nhập hoặc phiên đăng nhập hết hạn.");
        return;
      }

      const BACKEND_URL = "http://localhost:8080/api/v1";

      const response = await axios.get(
        `${BACKEND_URL}/admin/workshops/${id}/registrations/export`,
        {
          responseType: "blob",
          headers: { Authorization: `Bearer ${token}` },
        },
      );

      const blobData = (response as any).data
        ? (response as any).data
        : response;

      if (!blobData || blobData.size < 100) {
        console.warn("File tải về quá nhỏ, có thể là file lỗi.");
      }

      const url = window.URL.createObjectURL(new Blob([blobData]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", `danh_sach_hoc_vien_workshop_${id}.csv`);
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
    } catch (error: any) {
      console.error("Export failed", error);
      if (error.response && error.response.status === 401) {
        ElMessage.error("Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại.");
      } else {
        ElMessage.error("Lỗi khi tải file. Vui lòng kiểm tra lại Server.");
      }
    }
  }
}

export default new WorkshopService();
