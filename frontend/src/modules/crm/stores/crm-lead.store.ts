// frontend/src/modules/crm/stores/crm-lead.store.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmLeadService } from '../services/crm-lead.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmLeadStore = defineStore('crmLead', () => {
  const appStore = useAppStore();

  const isSubmitting = ref(false);
  const isLoadingSales = ref(false);
  const salesStaffList = ref<any[]>([]); 
  const leadsList = ref<any[]>([]);
  const isLoadingLeads = ref(false);

  const quickCapture = async (payload: any) => {
    isSubmitting.value = true;
    try {
      const result = await crmLeadService.quickCapture(payload);
      appStore.notifySuccess('🚀 Đã phân tích điểm và bắn Lead thành công!');
      return result;
    } catch (error: any) {
      const errorMsg = error.response?.data?.message || 'Có lỗi xảy ra khi tạo Lead';
      appStore.notifyError(errorMsg);
      throw error;
    } finally {
      isSubmitting.value = false;
    }
  };

  const fetchSalesStaff = async () => {
    if (salesStaffList.value?.length > 0) return salesStaffList.value;

    isLoadingSales.value = true;
    try {
      const response: any = await crmLeadService.getSalesStaffList();
      salesStaffList.value = response.result || response.data?.result || response.data || [];
      return salesStaffList.value;
    } catch (error: any) {
      appStore.notifyError('Không thể tải danh sách nhân viên Sale');
      throw error;
    } finally {
      isLoadingSales.value = false;
    }
  };

  const assignLeadManually = async (leadId: number, saleId: number) => {
    isSubmitting.value = true;
    try {
      const response = await crmLeadService.assignLeadManually(leadId, { saleId });
      appStore.notifySuccess('✅ Đã phân công khách hàng thành công!');
      return response;
    } catch (error: any) {
      const errorMsg = error.response?.data?.message || 'Lỗi khi phân công nhân viên';
      appStore.notifyError(errorMsg);
      throw error;
    } finally {
      isSubmitting.value = false;
    }
  };

  const fetchAllLeads = async () => {
    isLoadingLeads.value = true;
    try {
      const response: any = await crmLeadService.getAllLeads();
      leadsList.value = response.result || response.data;
    } catch (error: any) {
      console.error("Lỗi thực sự từ API:", error);
      appStore.notifyError('Lỗi khi tải danh sách Lead');
    } finally {
      isLoadingLeads.value = false;
    }
  };

  return {
    isSubmitting,
    isLoadingSales,
    salesStaffList,
    leadsList,
    isLoadingLeads,
    quickCapture,
    fetchSalesStaff,
    assignLeadManually,
    fetchAllLeads
  };
});