import { defineStore } from 'pinia';
import request from '@/shared/services/request';

export const useClassStore = defineStore('classStore', {
  state: () => ({
    instructors: [] as any[],
    services: [] as any[],
    currentUser: null as any,
    
    // Cờ kiểm tra để không gọi API lại nhiều lần
    isInstructorsLoaded: false,
    isServicesLoaded: false,
  }),

  actions: {
    // 1. Lấy danh sách Giảng viên
    async fetchInstructors(force = false) {
      if (this.isInstructorsLoaded && !force) return; 

      try {
        const res: any = await request.get("/admin/classes/instructors-list");
        if (res.code === 1000 || res.code === 200) {
          this.instructors = res.result || [];
          this.isInstructorsLoaded = true;
        }
      } catch (e) {
        console.error("Lỗi tải DS Giảng viên", e);
      }
    },

    // 2. Lấy danh sách Dịch vụ
    async fetchServices(force = false) {
      if (this.isServicesLoaded && !force) return;

      try {
        // 🔥 BƯỚC 1: Xóa cái params đi, gọi API chay như cũ để chặn đứng lỗi 400
        const res: any = await request.get('/admin/classes/services');
        
        if (res.code === 1000 || res.code === 200) {
          const allServices = res.result || [];
          
          // 🔥 BƯỚC 2: Frontend tự lọc! Chỉ giữ lại những gói có classTypeId = 1 hoặc code là 'CLASS'
          this.services = allServices.filter((s: any) => 
            s.classTypeId === 1 || (s.classType && s.classType.code === 'CLASS')
          );
          
          this.isServicesLoaded = true;
        }
      } catch (e) {
        console.error("Lỗi tải DS Dịch vụ", e);
      }
    },

    // 3. Lấy thông tin User đang đăng nhập
    async fetchCurrentUser() {
      if (this.currentUser) return this.currentUser;

      try {
        const res: any = await request.get("/users/me");
        if (res.result) {
          this.currentUser = res.result;
        }
        return this.currentUser;
      } catch (e) {
        console.warn("Chưa đăng nhập");
        return null;
      }
    },
    
    // Hàm gọi chung để init dữ liệu khi vào trang
    async initData() {
        await Promise.all([
            this.fetchInstructors(),
            this.fetchServices(),
            this.fetchCurrentUser()
        ]);
    }
  },
  
  getters: {
      currentUserId: (state) => state.currentUser?.id
  }
});