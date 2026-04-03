import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmBlacklistService, type CrmBlacklistResponse } from '../services/crm-blacklist.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmBlacklistStore = defineStore('crmBlacklist', () => {
  const appStore = useAppStore();
  
  const blacklist = ref<CrmBlacklistResponse[]>([]);
  const isLoading = ref(false);
  const isImporting = ref(false);

  // 🌟 Hàm tiện ích bóc vỏ: Hỗ trợ cả Mảng (Array), Chuỗi (String) và Object (ApiResponse)
  const extractData = (res: any, fallbackValue: any) => {
    if (!res) return fallbackValue;
    if (Array.isArray(res)) return res; 
    if (typeof res === 'string') return res; 
    return res.data || res.result || fallbackValue; 
  };

  const fetchBlacklist = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmBlacklistService.getBlacklist();
      // 🌟 Áp dụng bóc vỏ cho mảng
      blacklist.value = extractData(res, []);
    } catch (error) {
      appStore.notifyError("Không thể tải Danh sách đen.");
    } finally {
      isLoading.value = false;
    }
  };

  const importAction = async (emails: string[], reason: string) => {
    isImporting.value = true;
    try {
      const res: any = await crmBlacklistService.importBlacklist(emails, reason);
      // 🌟 Áp dụng bóc vỏ để lấy câu thông báo thành công từ Backend
      const successMsg = extractData(res, "Đã import vào Danh sách đen thành công!");
      appStore.notifySuccess(successMsg);
      
      await fetchBlacklist();
      return true;
    } catch (error: any) {
      // Bóc vỏ thông báo lỗi từ Exception của Spring Boot
      const errorMsg = error.response?.data?.message || "Lỗi khi import Danh sách đen.";
      appStore.notifyError(errorMsg);
      return false;
    } finally {
      isImporting.value = false;
    }
  };

  const removeAction = async (id: number) => {
    try {
      const res: any = await crmBlacklistService.removeBlacklist(id);
      // 🌟 Áp dụng bóc vỏ
      const successMsg = extractData(res, "Đã gỡ liên hệ khỏi Danh sách đen.");
      appStore.notifySuccess(successMsg);
      
      await fetchBlacklist();
    } catch (error: any) {
      const errorMsg = error.response?.data?.message || "Không thể xóa liên hệ này.";
      appStore.notifyError(errorMsg);
    }
  };

  return {
    blacklist, isLoading, isImporting,
    fetchBlacklist, importAction, removeAction
  };
});