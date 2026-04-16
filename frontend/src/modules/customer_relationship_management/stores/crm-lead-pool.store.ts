import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmLeadPoolService } from '../services/crm-lead-pool.service';
import { crmStaffManagerService } from '../services/crm-staff-manager.service'; // Để lấy profile sale
import { useAppStore } from '@/stores/app.store';

export const useCrmLeadPoolStore = defineStore('crmLeadPool', () => {
  const appStore = useAppStore();
  
  const leads = ref<any[]>([]);
  const totalElements = ref(0);
  const myProfile = ref<any>(null); // 🌟 Lưu hồ sơ Sale của tôi
  
  const isLoading = ref(false);
  const isClaiming = ref(false);

  // Lấy thông tin hồ sơ của tôi để check quyền/sức chứa
  const fetchMyProfile = async (userId: number) => {
    try {
      // Giả sử API trả về list status, ta tìm đúng mình
      const res: any = await crmStaffManagerService.getStaffStatus(); 
      const list = res.result || res.data || [];
      myProfile.value = list.find((s: any) => s.userId === userId) || null;
    } catch (e) {
      console.error("Không thể xác thực hồ sơ Sale");
    }
  };

  const fetchUnassignedLeads = async (params: any) => {
    if (!params.pipelineId) return; // 🌟 Bắt buộc phải có PipelineId mới gọi
    isLoading.value = true;
    try {
      const res: any = await crmLeadPoolService.getUnassignedLeads(params);
      leads.value = res.result?.content || res.data?.content || [];
      totalElements.value = res.result?.totalElements || res.data?.totalElements || 0;
    } catch (error) {
      appStore.notifyError('Lỗi tải danh sách Ao Khách hàng');
    } finally {
      isLoading.value = false;
    }
  };

  const claimLeads = async (leadIds: number[]) => {
    isClaiming.value = true;
    try {
      await crmLeadPoolService.claimBulkLeads(leadIds);
      appStore.notifySuccess(`Thành công! Đã nhận ${leadIds.length} khách hàng 🎉`);
      if (myProfile.value) myProfile.value.currentLeadsCount += leadIds.length;
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi nhận khách');
      return false;
    } finally {
      isClaiming.value = false;
    }
  };

  return {
    leads, totalElements, myProfile, isLoading, isClaiming,
    fetchUnassignedLeads, claimLeads, fetchMyProfile
  };
});