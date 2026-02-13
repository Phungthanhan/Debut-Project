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
  status: "PENDING" | "APPROVED" | "REJECTED";
  instructorId?: number | any;
  approvedClassId?: number;
  createdAt?: string;
  rejectionReason?: string;
  feedbackFormId?: number;
  feedbackForm?: { id: number; name: string };
}

// 2. Class Entity (Lớp học/Workshop)
export interface WorkshopClass {
  id: number;
  title: string;
  description?: string;
  thumbnail?: string;
  price?: number;
  startDate?: string;
  status: "draft" | "open" | "cancelled" | "closed";
  workshopRules?: WorkshopRules; // JSON Rules
  workshopProposal?: WorkshopProposal;
}

// 3. Rules (Quy tắc vận hành)
export interface WorkshopRules {
  zaloGroupLink?: string;
  maxParticipants?: number;
  targetStudentGrades?: number[]; // [10, 11, 12]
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
}

export interface ContentUpdateRequest {
  contentDetail?: string;
  thumbnailUrl?: string;
  materialsUrl?: string;
  feedbackFormId?: number | null;
}

export interface ClassInfoUpdateRequest {
  startDate?: string; // ISO String
  price?: number;
  // location?: string;
}

// --- SERVICE CLASS ---

class WorkshopService {
  // ==========================================
  // KHU VỰC 1: INSTRUCTOR / USER
  // ==========================================

  // 1. Gửi yêu cầu mở Workshop
  async createProposal(data: ProposalRequest): Promise<any> {
    return request.post("/workshops/request", data);
  }
 async updateProposal(id: number, data: ProposalRequest): Promise<any> {
    // Đường dẫn này giờ đã khớp với @PutMapping("/request/{id}") ở Backend
    return request.put(`/workshops/request/${id}`, data); 
}

  // [BỔ SUNG] 1.2 Xóa Proposal
  async deleteProposal(id: number): Promise<any> {
    return request.delete(`/workshops/${id}`);
  }
  // 2. Cập nhật nội dung (Thumbnail, Giáo trình)
  async updateContent(id: number, data: ContentUpdateRequest): Promise<any> {
    return request.put(`/workshops/${id}/content`, data);
  }

  // 3. Xem danh sách đề xuất của tôi
  async getMyProposals(): Promise<any> {
    return request.get("/workshops/my-proposals");
  }

  // ==========================================
  // KHU VỰC 2: ADMIN - QUẢN LÝ ĐỀ XUẤT
  // ==========================================

  // 4. Danh sách tất cả đề xuất
  async getAllProposals(): Promise<any> {
    return request.get("/admin/workshop-proposals");
  }

  // 5. Chi tiết đề xuất
  async getProposalDetail(id: number): Promise<any> {
    return request.get(`/admin/workshop-proposals/${id}`);
  }

  // 6. Phê duyệt đề xuất
  async approveProposal(id: number): Promise<any> {
    return request.post(`/admin/workshop-proposals/${id}/approve`);
  }

  // 7. Từ chối đề xuất
  async rejectProposal(id: number, reason?: string): Promise<any> {
    // Gửi reason trong body request
    return request.post(`/admin/workshop-proposals/${id}/reject`, { reason });
  }

  // ==========================================
  // KHU VỰC 3: ADMIN - SETUP & VẬN HÀNH WORKSHOP
  // ==========================================

  // 8. Danh sách Workshop (Classes)
  async getAllWorkshops(): Promise<any> {
    return request.get("/admin/workshops");
  }

  // 9. Chi tiết Workshop
  async getWorkshopDetail(id: number): Promise<any> {
    return request.get(`/admin/workshops/${id}`);
  }

  // 10. Cập nhật thông tin triển khai (Giá, Ngày giờ)
  async updateWorkshopInfo(
    id: number,
    data: ClassInfoUpdateRequest,
  ): Promise<any> {
    return request.put(`/admin/workshops/${id}`, data);
  }

  // 11. Cấu hình Rules (Zalo, Max students...)
  async updateRules(id: number, data: WorkshopRules): Promise<any> {
    return request.patch(`/admin/workshops/${id}/rules`, data);
  }

  // 12. Mở đăng ký (Publish)
  async publishWorkshop(id: number): Promise<any> {
    return request.post(`/admin/workshops/${id}/publish`);
  }

  // 13. Hủy Workshop
  async cancelWorkshop(id: number, reason: string): Promise<any> {
    return request.post(`/admin/workshops/${id}/cancel`, { reason });
  }

  // 14. Xuất danh sách đăng ký (Download File)
  async exportRegistrations(id: number): Promise<void> {
    try {
      // 1. Lấy Token từ LocalStorage (Tùy dự án bạn lưu key tên là gì, thường là 'accessToken' hoặc 'token')
      // Bạn hãy kiểm tra Application > LocalStorage trên trình duyệt để xem key chính xác
      const token =
        localStorage.getItem("accessToken") || localStorage.getItem("token");

      if (!token) {
        ElMessage.error("Bạn chưa đăng nhập hoặc phiên đăng nhập hết hạn.");
        return;
      }

      const BACKEND_URL = "http://localhost:8080/api/v1";

      // 2. Gọi Axios có kèm Header Authorization
      const response = await axios.get(
        `${BACKEND_URL}/admin/workshops/${id}/registrations/export`,
        {
          responseType: "blob",
          headers: {
            Authorization: `Bearer ${token}`, // 👈 QUAN TRỌNG: Thêm dòng này để hết lỗi 401
          },
        },
      );

      // 3. Xử lý Blob như cũ
      const blobData = (response as any).data
        ? (response as any).data
        : response;

      // Kiểm tra nếu file bị lỗi (kích thước quá nhỏ hoặc không phải blob)
      if (!blobData || blobData.size < 100) {
        // Đôi khi backend trả về JSON lỗi nhưng axios lại ép kiểu blob
        // Logic này để đề phòng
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
  async getActiveFeedbackForms(): Promise<any> {
    // Ví dụ: return request.get('/feedback-forms/active');
    return request.get("/admin/feedback-forms");
  }
  async submitProposal(id: number): Promise<any> {
    return request.post(`/workshops/${id}/submit`);
  }
  async uploadImage(file: File): Promise<any> {
    const formData = new FormData();
    formData.append("file", file);
    const token =
      localStorage.getItem("accessToken") || localStorage.getItem("token");
    return axios.post("http://localhost:8080/api/v1/files/upload", formData, {
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "multipart/form-data", // Bắt buộc dòng này
      },
    });
  }
}

export default new WorkshopService();
