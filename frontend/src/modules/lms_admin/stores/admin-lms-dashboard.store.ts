import { defineStore } from 'pinia';
import { ref } from 'vue';
import { lmsAdminService } from '../services/lms-admin.service'; // Trỏ đúng tên service bạn đang dùng
import { useAppStore } from '@/stores/app.store';
import type { AdminLmsDashboardStatsResponse } from '../types/admin-lms-dashboard.type';

export const useAdminLmsDashboardStore = defineStore('adminLmsDashboard', () => {
  const appStore = useAppStore();
  
  // State quản lý dữ liệu thống kê
  const stats = ref<AdminLmsDashboardStatsResponse | null>(null);
  const isLoading = ref(false);

  // Action gọi API (Sử dụng hàm getAdminDashboardStats bạn vừa tạo trong service)
  const fetchStats = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAdminService.getAdminDashboardStats();
      
      // Bóc tách lớp vỏ API Response
      let realData = null;
      if (res && res.result) realData = res.result;
      else if (res?.data && res.data.result) realData = res.data.result;
      else realData = res;

      stats.value = realData;
      return realData;
    } catch (error) {
      console.error('Lỗi lấy thống kê Admin LMS Dashboard:', error);
      appStore.notifyError('Lỗi tải dữ liệu tổng quan!');
      return null;
    } finally {
      isLoading.value = false;
    }
  };

  return {
    stats,
    isLoading,
    fetchStats
  };
});