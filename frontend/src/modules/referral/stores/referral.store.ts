import { defineStore } from 'pinia';
import { ref } from 'vue';
import { referralService } from '../services/referral.service';
import type { ReferralDashboardData, ReferralCodeMgmt } from '../models/referral.model';

export const useReferralStore = defineStore('referral', () => {
  // --- State ---
  const dashboardData = ref<ReferralDashboardData | null>(null);
  const referralCodes = ref<ReferralCodeMgmt[]>([]);
  const isLoading = ref(false);
  const error = ref<string | null>(null);

  // --- Actions ---

  // 1. Lấy dữ liệu Dashboard (KPI cá nhân)
  const fetchDashboard = async () => {
    isLoading.value = true;
    error.value = null;
    try {
      const res: any = await referralService.getDashboard();
      dashboardData.value = res.result || res.data?.result || res;
    } catch (err: any) {
      console.error("Error fetching dashboard:", err);
      error.value = err.message || "Lỗi tải dữ liệu dashboard";
    } finally {
      isLoading.value = false;
    }
  };

  // 2. Lấy danh sách tất cả mã giới thiệu (Admin quản lý)
  const fetchAllReferrals = async () => {
    isLoading.value = true;
    error.value = null;
    try {
      const res: any = await referralService.getAllReferrals();
      referralCodes.value = res.result || res.data?.result || res;
    } catch (err: any) {
      console.error("Error fetching referrals list:", err);
      error.value = err.message || "Lỗi tải danh sách mã giới thiệu";
    } finally {
      isLoading.value = false;
    }
  };

  // 3. Bật/Tắt mã giới thiệu (Admin)
  const toggleReferralStatus = async (id: number) => {
    try {
      await referralService.toggleReferral(id);
      const item = referralCodes.value.find(item => item.id === id);
      if (item) {
        item.isActive = !item.isActive;
      }
    } catch (err: any) {
      console.error("Error toggling referral status:", err);
      throw err; 
    }
  };

  return {
    dashboardData,
    referralCodes,
    isLoading,
    error,
    fetchDashboard,
    fetchAllReferrals,
    toggleReferralStatus
  };
});