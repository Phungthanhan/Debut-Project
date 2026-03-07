import { defineStore } from 'pinia';
import AdminCoachingService, { type AdminRequestItem, type TriggerMatchingRequest, type ApproveClassRequest, type MatchingSuggestion } from '../services/admin-coaching.service';

export const useAdminCoachingStore = defineStore('admin-coaching', {
  state: () => ({
    requests: [] as AdminRequestItem[],
    loading: false,
    filter: {
      status: '', // Mặc định lấy tất cả hoặc để 'DEPOSITED_WAITING'
      topic: ''
    },
    suggestions: [] as MatchingSuggestion[], // Lưu danh sách gợi ý
  }),

  actions: {
    async fetchRequests() {
      this.loading = true;
      try {
        // Loại bỏ các param rỗng
        const params: any = {};
        if (this.filter.status) params.status = this.filter.status;
        if (this.filter.topic) params.topic = this.filter.topic;

        const res = await AdminCoachingService.getWaitingRequests(params);
        // Vì Controller trả về List trực tiếp (ResponseEntity<List>) không bọc ApiResponse
        // Nếu sếp bọc ApiResponse thì sửa thành res.result
        this.requests = res as any; 
      } catch (error) {
        console.error('Lỗi tải danh sách chờ:', error);
      } finally {
        this.loading = false;
      }
    },
    async triggerAiMatching(payload: TriggerMatchingRequest) {
      this.loading = true;
      try {
        const res = await AdminCoachingService.triggerMatching(payload);
        // Backend sếp trả về trực tiếp Object MatchingResultResponse (do dùng ResponseEntity.ok(result))
        // Nếu sếp bọc ApiResponse thì sửa thành res.result
        return res; 
      } catch (error: any) {
        console.error('Lỗi AI Matching:', error);
        throw error;
      } finally {
        this.loading = false;
      }
    },
    async fetchSuggestions() {
      this.loading = true;
      try {
        const res = await AdminCoachingService.getSuggestions();
        // Backend trả về mảng trực tiếp hoặc bọc trong result tùy cấu hình
        // Sếp kiểm tra log response để map cho đúng nhé
        this.suggestions = res as any || [];
      } catch (error) {
        console.error('Lỗi lấy gợi ý:', error);
      } finally {
        this.loading = false;
      }
    },

    async approveSuggestion(payload: ApproveClassRequest) {
      try {
        await AdminCoachingService.approveClass(payload);
        // Sau khi duyệt xong thì reload lại danh sách
        await this.fetchSuggestions();
        return true;
      } catch (error) {
        return false;
      }
    },
    
    async rejectSuggestion(classId: number, reason: string) {
        try {
            await AdminCoachingService.rejectSuggestion(classId, reason);
            await this.fetchSuggestions();
            return true;
        } catch (error) {
            return false;
        }
    }
  }
});