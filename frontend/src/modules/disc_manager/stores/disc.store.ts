import { defineStore } from 'pinia';
import DiscService, { type DiscTemplate } from '../services/disc.service';
import AdminDiscService, { type AdminReportItem } from '../services/disc.service';
import { ElMessage } from 'element-plus';
import { cloneDeep } from 'lodash'; // Cần cài: npm i lodash @types/lodash

export const useDiscStore = defineStore('disc', {
  // 1. STATE: Nơi chứa dữ liệu
  state: () => ({
    // Dữ liệu danh sách (cho màn hình List)
    templates: [] as DiscTemplate[],
    totalTemplates: 0,
    
    // Dữ liệu chi tiết (QUAN TRỌNG: Cho màn hình Edit có nhiều Tabs)
    currentTemplate: null as DiscTemplate | null,
    pendingReports: [] as AdminReportItem[],
    totalReports: 0, // Tổng số bản ghi để phân trang
    reportFilter: {
      page: 1,
      size: 10,
      status: 'PENDING_REVIEW' // Mặc định chỉ lấy bài chờ duyệt
    },

    editingReport: null as any | null, // AdminReportDetail
    originalContent: null as any | null, // Bản AI gốc để compare
    editedContent: null as any | null,   // Bản đang sửa (v-model)
    
    // Trạng thái loading
    loading: false,
    submitting: false, // Dùng cho nút Lưu
  }),

  // 2. GETTERS: Giống computed properties
  getters: {
    // Ví dụ: Kiểm tra xem bài test hiện tại có phải Draft không
    isDraft: (state) => state.currentTemplate?.status === 'DRAFT',
    pendingCount: (state) => state.pendingReports.length,
  },

  // 3. ACTIONS: Logic nghiệp vụ & Gọi API
  actions: {
    async fetchTemplates(params: any) {
      this.loading = true;
      try {
        const res = await DiscService.getTemplates(params);
        if (res.code === 1000) {
          const resultData = res.result as any;
          
          if (resultData && resultData.content) {
             this.templates = resultData.content;
             
             // [FIX TỔNG SỐ BẢN GHI]: Lưới lọc nhiều tầng giống trang Queue
             if (resultData.page && resultData.page.totalElements !== undefined) {
                 this.totalTemplates = resultData.page.totalElements;
             } 
             else if (resultData.totalElements !== undefined) {
                 this.totalTemplates = resultData.totalElements;
             } 
             else {
                 this.totalTemplates = resultData.content.length || 0;
             }
             
          } else if (Array.isArray(resultData)) {
             this.templates = resultData;
             this.totalTemplates = resultData.length;
          } else {
             this.templates = [];
             this.totalTemplates = 0;
          }
        }
      } catch (error) {
        console.error(error);
      } finally {
        this.loading = false;
      }
    },
    

    // B. Lấy chi tiết 1 bài test (Gọi khi vào màn hình Edit)
    async fetchTemplateDetail(id: number) {
      this.loading = true;
      this.currentTemplate = null; // Reset trước khi lấy mới
      try {
        // Giả sử service có hàm getDetail (bạn cần thêm vào service)
        const res = await DiscService.getTemplateDetail(id); 
        if (res.code === 1000) {
          this.currentTemplate = res.result;
        }
      } catch (error) {
        ElMessage.error('Không thể tải thông tin bài test');
      } finally {
        this.loading = false;
      }
    },

    async fetchPendingReports(params?: { 
        page?: number; 
        size?: number; 
        status?: string;
        keyword?: string;   // <-- THÊM
        fromDate?: string;  // <-- THÊM
        toDate?: string;    // <-- THÊM
    }) {
      this.loading = true;
      
      // Merge tham số mới vào filter hiện tại
      if (params) {
        this.reportFilter = { ...this.reportFilter, ...params };
      }

      try {
        // Gọi API với đầy đủ tham số
        const apiParams = {
          page: this.reportFilter.page - 1, // Backend page bắt đầu từ 0
          size: this.reportFilter.size,
          status: this.reportFilter.status,
          keyword: this.reportFilter.keyword,     // <-- TRUYỀN XUỐNG API
          fromDate: this.reportFilter.fromDate,   // <-- TRUYỀN XUỐNG API
          toDate: this.reportFilter.toDate        // <-- TRUYỀN XUỐNG API
        };

        const res = await AdminDiscService.getPendingReports(apiParams);
        
        if (res.code === 1000) {
          const resultData = res.result as any;
          
          if (resultData && resultData.content) {
             this.pendingReports = resultData.content;
             
             // [ĐÃ FIX CHUẨN]: Lấy totalElements từ trong object "page"
             if (resultData.page && resultData.page.totalElements !== undefined) {
                 this.totalReports = resultData.page.totalElements;
             } 
             // Dự phòng cho các trường hợp cấu hình JSON khác
             else if (resultData.totalElements !== undefined) {
                 this.totalReports = resultData.totalElements;
             } 
             else {
                 this.totalReports = resultData.content.length || 0;
             }
             
          } else if (Array.isArray(resultData)) {
             this.pendingReports = resultData;
             this.totalReports = resultData.length;
          } else {
             this.pendingReports = [];
             this.totalReports = 0;
          }
        }
      } catch (error) {
        console.error(error);
        ElMessage.error('Lỗi tải danh sách báo cáo.');
      } finally {
        this.loading = false;
      }
    },
    async fetchReportForEdit(id: number) {
      this.loading = true;
      this.editingReport = null;
      try {
        const res = await AdminDiscService.getReportDetail(id);
        if (res.code === 1000) {
          this.editingReport = res.result;
          this.originalContent = res.result.ai_generated_content || {};
          
          // Nếu chưa có bản sửa (lần đầu vào), copy từ bản AI sang để sửa cho nhanh
          if (!res.result.human_edited_content || Object.keys(res.result.human_edited_content).length === 0) {
             this.editedContent = cloneDeep(this.originalContent);
          } else {
             this.editedContent = res.result.human_edited_content;
          }
        }
      } catch (error) {
        ElMessage.error('Không thể tải chi tiết báo cáo.');
      } finally {
        this.loading = false;
      }
    },
    // [MỚI] Lưu báo cáo (Draft hoặc Publish)
    async saveReport(status: 'SAVE_DRAFT' | 'PUBLISH') {
      if (!this.editingReport) return;
      
      this.submitting = true;
      try {
        console.log("Data hiện tại:", this.editingReport);

        const rId = this.editingReport.report_id || this.editingReport.id || this.editingReport.reportId;

        if (!rId) {
            throw new Error("Không tìm thấy Report ID (ID bị undefined)");
        }

        const payload = {
            human_edited_content: this.editedContent,
            action: status
        };
        // Log ra kiểm tra trước khi gửi
        console.log("Payload gửi đi:", payload);
        const res = await AdminDiscService.updateReport(rId, payload);
        
        if (res.code === 1000) {
            ElMessage.success(status === 'PUBLISH' ? 'Đã duyệt và công khai báo cáo!' : 'Đã lưu bản nháp.');
            // Update lại state local
            this.editingReport.status = status;
        }
      } catch (error) {
        ElMessage.error('Lưu thất bại.');
      } finally {
        this.submitting = false;
      }
    },
    // [MỚI] Regenerate
    async regenerateAI(id: number) {
        this.loading = true;
        try {
            const res = await AdminDiscService.regenerateReport(id);
            if (res.code === 1000) {
                ElMessage.success('Đang yêu cầu AI viết lại. Vui lòng đợi...');
                // Sau khi regenerate, nên reload lại trang sau vài giây hoặc polling
                setTimeout(() => { this.fetchReportForEdit(id) }, 5000); 
            }
        } catch (e) {
            ElMessage.error('Lỗi gọi AI.');
        } finally {
            this.loading = false;
        }
    },
    // [MỚI] Action xin khóa
    async acquireReportLock(reportId: number) {
      try {
        // Gọi Service
        const res = await AdminDiscService.acquireLock(reportId);
        
        // Nếu thành công (Code 1000), trả về true để Component chuyển trang
        if (res.code === 1000) {
            return true;
        }
        return false;
      } catch (error: any) {
        // Ném lỗi ra để Component (QueuePage) bắt và hiện thông báo "Đang bị khóa bởi..."
        throw error;
      }
    },

    // [MỚI] Action nhả khóa (Dùng ở onUnmounted của trang Edit)
    async releaseReportLock(reportId: number) {
      try {
        await AdminDiscService.releaseLock(reportId);
      } catch (error) {
        console.error("Lỗi khi nhả khóa:", error);
      }
    },

    // C. Reset Store (Khi thoát khỏi module)
    resetState() {
      this.currentTemplate = null;
      this.templates = [];
      this.pendingReports = [];
    }
  }
});