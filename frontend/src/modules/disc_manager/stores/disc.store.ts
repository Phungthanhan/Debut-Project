import { defineStore } from 'pinia';
import DiscService, { type DiscTemplate } from '../services/disc.service';
import { ElMessage } from 'element-plus';

export const useDiscStore = defineStore('disc', {
  // 1. STATE: Nơi chứa dữ liệu
  state: () => ({
    // Dữ liệu danh sách (cho màn hình List)
    templates: [] as DiscTemplate[],
    totalTemplates: 0,
    
    // Dữ liệu chi tiết (QUAN TRỌNG: Cho màn hình Edit có nhiều Tabs)
    currentTemplate: null as DiscTemplate | null,
    
    // Trạng thái loading
    loading: false,
    submitting: false, // Dùng cho nút Lưu
  }),

  // 2. GETTERS: Giống computed properties
  getters: {
    // Ví dụ: Kiểm tra xem bài test hiện tại có phải Draft không
    isDraft: (state) => state.currentTemplate?.status === 'draft',
  },

  // 3. ACTIONS: Logic nghiệp vụ & Gọi API
  actions: {
    // A. Lấy danh sách (Gọi từ màn hình List)
    async fetchTemplates(params: any) {
      this.loading = true;
      try {
        const res = await DiscService.getTemplates(params);
        if (res.code === 1000) {
          this.templates = res.result.content;
          this.totalTemplates = res.result.totalElements;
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

    // C. Reset Store (Khi thoát khỏi module)
    resetState() {
      this.currentTemplate = null;
      this.templates = [];
    }
  }
});