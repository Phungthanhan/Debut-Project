import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmStaffManagerService, type StaffStatusResponse, type KpiResponse } from '../services/crm-staff-manager.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmStaffManagerStore = defineStore('crmStaffManager', () => {
  const appStore = useAppStore();
  
  const staffList = ref<StaffStatusResponse[]>([]);
  const kpiList = ref<KpiResponse[]>([]);
  
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  const fetchStaffStatus = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmStaffManagerService.getStaffStatus();
      staffList.value = res.result || res.data || [];
    } catch (error) { appStore.notifyError('Lỗi tải danh sách nhân viên'); } 
    finally { isLoading.value = false; }
  };

  const toggleStatus = async (userId: number) => {
    try {
      await crmStaffManagerService.toggleStaffStatus(userId);
      appStore.notifySuccess('Đã thay đổi trạng thái nhận khách');
      return true;
    } catch (error) { appStore.notifyError('Lỗi thay đổi trạng thái'); return false; }
  };

  const updateCapacityAction = async (userId: number, newCapacity: number) => {
    try {
      await crmStaffManagerService.updateCapacity(userId, newCapacity);
      appStore.notifySuccess('Đã cập nhật sức chứa của Sale!');
      await fetchStaffStatus();
      return true;
    } catch (error) { appStore.notifyError('Lỗi cập nhật sức chứa'); return false; }
  };

  // 🌟 ACTION MỚI: Phân công Luồng
  const updateAllowedPipelinesAction = async (userId: number, pipelineIds: number[]) => {
    isSubmitting.value = true;
    try {
      await crmStaffManagerService.updateAllowedPipelines(userId, pipelineIds);
      appStore.notifySuccess('Phân công luồng thành công!');
      await fetchStaffStatus();
      return true;
    } catch (error) {
      appStore.notifyError('Lỗi phân công luồng');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const reassignLeads = async (payload: { leadIds: number[]; newAssigneeId: number }) => {
    isSubmitting.value = true;
    try {
      await crmStaffManagerService.reassignLeads(payload);
      appStore.notifySuccess('Điều chuyển khách hàng thành công!');
      await fetchStaffStatus(); 
      return true;
    } catch (error) { appStore.notifyError('Lỗi điều chuyển khách hàng'); return false; } 
    finally { isSubmitting.value = false; }
  };

  const triggerAutoDistribute = async (pipelineId: number) => {
    isSubmitting.value = true;
    try {
      const res: any = await crmStaffManagerService.distributeAuto(pipelineId);
      const msg = res.result || res.data || res;
      appStore.notifySuccess(typeof msg === 'string' ? msg : 'Đã chia số tự động thành công!');
      await fetchStaffStatus();
      return true;
    } catch (error) { appStore.notifyError('Lỗi chia số tự động'); return false; } 
    finally { isSubmitting.value = false; }
  };

  const fetchKpis = async (periodType: string, targetPeriod: string) => {
    isLoading.value = true;
    try {
      const res: any = await crmStaffManagerService.getKpis(periodType, targetPeriod);
      kpiList.value = res.result || res.data || [];
    } catch (error) { appStore.notifyError('Lỗi tải bảng KPI'); } 
    finally { isLoading.value = false; }
  };

  const saveKpi = async (payload: KpiResponse) => {
    isSubmitting.value = true;
    try {
      if (payload.id) {
        await crmStaffManagerService.updateKpi(payload.id, { 
          targetLeads: payload.targetLeads, 
          targetRevenue: payload.targetRevenue,
          deadline: payload.deadline
        });
      } else {
        await crmStaffManagerService.createKpi(payload);
      }
      appStore.notifySuccess('Đã lưu chỉ tiêu KPI');
      return true;
    } catch (error: any) { appStore.notifyError(error.response?.data?.message || 'Lỗi lưu KPI'); return false; } 
    finally { isSubmitting.value = false; }
  };

  return {
    staffList, kpiList, isLoading, isSubmitting,
    fetchStaffStatus, toggleStatus, updateCapacityAction, updateAllowedPipelinesAction, 
    reassignLeads, triggerAutoDistribute, fetchKpis, saveKpi
  };
});