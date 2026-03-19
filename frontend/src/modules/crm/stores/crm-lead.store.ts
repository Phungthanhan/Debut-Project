// frontend/src/modules/crm/stores/crm-lead.store.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmLeadService } from '../services/crm-lead.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmLeadStore = defineStore('crmLead', () => {
  const appStore = useAppStore();

  // --- STATE ---
  const isSubmitting = ref(false);
  const isLoadingSales = ref(false);
  const salesStaffList = ref<any[]>([]); // Lưu danh sách nhân viên Sale
  const leadsList = ref<any[]>([]);
  const isLoadingLeads = ref(false);

  // --- ACTIONS CŨ (GIỮ NGUYÊN) ---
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

  // --- ACTIONS MỚI THÊM: LẤY DANH SÁCH SALE ---
  const fetchSalesStaff = async () => {
    // 1. Check an toàn (thêm dấu ? để không bao giờ bị lỗi undefined)
    if (salesStaffList.value?.length > 0) return salesStaffList.value;

    isLoadingSales.value = true;
    try {
      const response: any = await crmLeadService.getSalesStaffList();

      // 2. CHỌN ĐÚNG BIẾN "result" VÀ BỌC BẢO VỆ (|| [])
      // Nếu API trả về mảng thì lấy, không thì gán mảng rỗng để không bao giờ bị undefined
      salesStaffList.value = response.result || response.data?.result || response.data || [];

      return salesStaffList.value;
    } catch (error: any) {
      appStore.notifyError('Không thể tải danh sách nhân viên Sale');
      throw error;
    } finally {
      isLoadingSales.value = false;
    }
  };

  // --- ACTIONS MỚI THÊM: GÁN LEAD THỦ CÔNG ---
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
      // BẪY LOG 1: Xem data trả về là cái gì
      console.log("Data từ API trả về:", response);

      leadsList.value = response.result || response.data;
    } catch (error: any) {
      // BẪY LOG 2: In lỗi thực sự ra console
      console.error("Lỗi thực sự từ API:", error);
      appStore.notifyError('Lỗi khi tải danh sách Lead');
    } finally {
      isLoadingLeads.value = false;
    }
  };

  // Nhớ export các state và hàm mới ra nhé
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