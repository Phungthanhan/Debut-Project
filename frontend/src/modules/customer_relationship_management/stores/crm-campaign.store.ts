import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmCampaignService, type CrmCampaignResponse } from '../services/crm-campaign.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmCampaignStore = defineStore('crmCampaign', () => {
  const appStore = useAppStore();
  
  const campaigns = ref<CrmCampaignResponse[]>([]);
  const isLoading = ref(false);
  const isProcessing = ref(false); // Dùng cho Clone / Toggle

  const fetchCampaigns = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmCampaignService.getCampaigns();
      // ✅ SỬA Ở ĐÂY: Thêm trường hợp nếu res bản thân nó đã là 1 Mảng (Array)
      campaigns.value = Array.isArray(res) ? res : (res.data || res.result || []);
    } catch (error) {
      appStore.notifyError("Không thể tải danh sách Kịch bản.");
    } finally {
      isLoading.value = false;
    }
  };

  const toggleStatusAction = async (id: number, currentStatus: boolean) => {
    try {
      // 🌟 SỬA Ở ĐÂY: Truyền currentStatus vào hàm của service
      await crmCampaignService.toggleCampaign(id, currentStatus);
      appStore.notifySuccess(currentStatus ? "Đã BẬT kịch bản chạy tự động!" : "Đã TẮT kịch bản.");
      return true;
    } catch (error: any) {
      appStore.notifyError("Không thể thay đổi trạng thái lúc này.");
      return false;
    }
  };

  const cloneAction = async (id: number) => {
    isProcessing.value = true;
    try {
      await crmCampaignService.cloneCampaign(id);
      appStore.notifySuccess("Đã nhân bản Kịch bản thành công!");
      await fetchCampaigns(); // Load lại danh sách để thấy bản copy
      return true;
    } catch (error: any) {
      appStore.notifyError("Lỗi khi nhân bản kịch bản.");
      return false;
    } finally {
      isProcessing.value = false;
    }
  };

  const deleteAction = async (id: number) => {
    try {
      await crmCampaignService.deleteCampaign(id);
      appStore.notifySuccess("Đã xóa Kịch bản.");
      await fetchCampaigns();
      return true;
    } catch (error) {
      appStore.notifyError("Không thể xóa. Kịch bản có thể đang có người chạy.");
      return false;
    }
  };

  return {
    campaigns, isLoading, isProcessing,
    fetchCampaigns, toggleStatusAction, cloneAction, deleteAction
  };
});