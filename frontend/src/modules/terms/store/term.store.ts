import { defineStore } from "pinia";
import { TermService } from "@/modules/terms/service/term.service";

export const useTermStore = defineStore("term", {
  state: () => ({
    adminTerms: [] as any[],
    loading: false,
  }),
  
  actions: {
    async fetchAdminTerms(type: string) {
      this.loading = true;
      try {
        const res: any = await TermService.getAdminTerms(type);
        if (res.code === 1000 || res.code === 200) {
          this.adminTerms = res.result || [];
        }
      } catch (error) {
        console.error("Lỗi khi tải danh sách điều khoản:", error);
        throw error;
      } finally {
        this.loading = false;
      }
    },
    
    // Hàm này gọi trực tiếp Service để Component không cần gọi request
    async createNewTerm(payload: any) {
      const res: any = await TermService.createTerm(payload);
      return res;
    },
    
    async activateTerm(termId: number) {
      try {
        const res: any = await TermService.activateTerm(termId);
        return res;
      } catch (error) {
        console.error("Lỗi khi kích hoạt điều khoản:", error);
        throw error;
      }
    }
  },
});