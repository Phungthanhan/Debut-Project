// frontend/src/modules/crm/stores/crm-sale.store.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmSaleService } from '../services/crm-sale.service';
import { ElMessage } from 'element-plus';

export const useCrmSaleStore = defineStore('crm-sale', () => {
  const salesList = ref<any[]>([]);
  const isLoading = ref(false);
  const isToggling = ref(false);

  const fetchSalesStaff = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmSaleService.getSalesStaffList();
      salesList.value = res.result || res.data || [];
    } catch (error) {
      ElMessage.error('Không thể tải danh sách nhân viên Sale');
      console.error(error);
    } finally {
      isLoading.value = false;
    }
  };

  const toggleSaleAutoReceive = async (sale: any, newStatus: boolean) => {
    isToggling.value = true;
    try {
      await crmSaleService.toggleAutoAssign(sale.id, newStatus);
      ElMessage.success(`Đã ${newStatus ? 'BẬT' : 'KHÓA'} tính năng chia Lead cho ${sale.fullName}`);
    } catch (error) {
      sale.isAutoReceive = !newStatus;
      ElMessage.error('Lỗi khi cập nhật trạng thái');
      console.error(error);
    } finally {
      isToggling.value = false;
    }
  };

  return {
    salesList,
    isLoading,
    isToggling,
    fetchSalesStaff,
    toggleSaleAutoReceive
  };
});