// frontend/src/modules/customer_relationship_management/stores/crm-staff-manager.store.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmStaffManagerService, type StaffStatusResponse, type KpiResponse, type PipelineAssignRequest, type PipelineStaffStatResponse } from '../services/crm-staff-manager.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmStaffManagerStore = defineStore('crmStaffManager', () => {
  const appStore = useAppStore();
  
  const staffList = ref<StaffStatusResponse[]>([]);
  const kpiList = ref<KpiResponse[]>([]);
  
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  const currentRadarStat = ref<PipelineStaffStatResponse | null>(null);
  const isRadarLoading = ref(false);
  const noRoleUsers = ref<any[]>([]);
  const isAssigning = ref(false);

  const fetchNoRoleUsers = async () => {
    try {
      const res: any = await crmStaffManagerService.getUsersWithoutRole();
      noRoleUsers.value = res.data?.result || res.result || res || [];
    } catch (error: any) {
      console.error("Lỗi lấy danh sách User trống quyền", error);
      // Bạn có thể không cần notify lỗi này lên giao diện để tránh làm phiền nếu list trống
    }
  };

  const assignRolesAction = async (userIds: number[], roleName: string) => {
    isAssigning.value = true;
    try {
      await crmStaffManagerService.assignRoles({ userIds, roleName });
      appStore.notifySuccess(`Cấp quyền ${roleName} thành công!`);
      
      // Refresh lại 2 bảng
      fetchNoRoleUsers();
      fetchStaffStatus();
      return true;
    } catch (error: any) {
      // 🌟 LẤY LỖI TỪ BACKEND
      appStore.notifyError(error.response?.data?.message || error.message || "Lỗi hệ thống khi cấp quyền");
      return false;
    } finally {
      isAssigning.value = false;
    }
  };

  const fetchStaffStatus = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmStaffManagerService.getStaffStatus();
      staffList.value = res.result || res.data || [];
    } catch (error: any) { 
      appStore.notifyError(error.response?.data?.message || 'Lỗi tải danh sách nhân viên'); 
    } 
    finally { isLoading.value = false; }
  };

  const toggleStatus = async (userId: number) => {
    try {
      await crmStaffManagerService.toggleStaffStatus(userId);
      appStore.notifySuccess('Đã thay đổi trạng thái nhận khách');
      return true;
    } catch (error: any) { 
      // 🌟 LẤY LỖI TỪ BACKEND
      appStore.notifyError(error.response?.data?.message || 'Lỗi thay đổi trạng thái'); 
      return false; 
    }
  };

  const updateCapacityAction = async (userId: number, newCapacity: number) => {
    try {
      await crmStaffManagerService.updateCapacity(userId, newCapacity);
      appStore.notifySuccess('Đã cập nhật sức chứa của Sale!');
      await fetchStaffStatus();
      return true;
    } catch (error: any) { 
      // 🌟 LẤY LỖI TỪ BACKEND
      appStore.notifyError(error.response?.data?.message || 'Lỗi cập nhật sức chứa'); 
      return false; 
    }
  };

  const analyzeRevocationAction = async (userId: number, pipelineIds: number[]) => {
    isLoading.value = true;
    try {
      const payload = {
        pipelines: pipelineIds.map(id => ({ 
          pipelineId: id, 
          maxCapacity: 10 
        }))
      };
      
      const res: any = await crmStaffManagerService.analyzeRevocation(userId, payload);
      return res.result || res.data;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi phân tích quyền truy cập');
      return null;
    } finally {
      isLoading.value = false;
    }
  };

  const updateAllowedPipelinesAction = async (userId: number, payload: PipelineAssignRequest) => {
    isSubmitting.value = true;
    try {
      await crmStaffManagerService.updateAllowedPipelines(userId, payload);
      appStore.notifySuccess('Phân công luồng và xử lý dữ liệu thành công!');
      await fetchStaffStatus();
      return true;
    } catch (error: any) {
      // 🌟 LẤY LỖI TỪ BACKEND
      appStore.notifyError(error.response?.data?.message || 'Lỗi phân công luồng');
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
    } catch (error: any) { 
      // 🌟 LẤY LỖI TỪ BACKEND
      appStore.notifyError(error.response?.data?.message || 'Lỗi điều chuyển khách hàng'); 
      return false; 
    } 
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
    } catch (error: any) { 
      appStore.notifyError(error.response?.data?.message || 'Lỗi chia số tự động'); 
      return false; 
    } 
    finally { isSubmitting.value = false; }
  };

  // --- KPI ACTIONS ---
  const fetchKpis = async (periodType: string, targetPeriod: string) => {
    isLoading.value = true;
    try {
      const res: any = await crmStaffManagerService.getKpis(periodType, targetPeriod);
      kpiList.value = res.result || res.data || [];
    } catch (error: any) { 
      appStore.notifyError(error.response?.data?.message || 'Lỗi tải bảng KPI'); 
    } 
    finally { isLoading.value = false; }
  };

  const saveKpi = async (payload: KpiResponse) => {
    isSubmitting.value = true;
    try {
      if (payload.id) {
        await crmStaffManagerService.updateKpi(payload.id, { 
          targetLeads: payload.targetLeads, targetRevenue: payload.targetRevenue, deadline: payload.deadline
        });
      } else {
        await crmStaffManagerService.createKpi(payload);
      }
      appStore.notifySuccess('Đã lưu bản nháp KPI');
      return true;
    } catch (error: any) { 
      appStore.notifyError(error.response?.data?.message || 'Lỗi lưu KPI'); 
      return false; 
    } 
    finally { isSubmitting.value = false; }
  };

  const importBulkKpisAction = async (payload: any) => {
    isSubmitting.value = true;
    try {
      await crmStaffManagerService.importBulkKpis(payload);
      appStore.notifySuccess('Đã nạp bản nháp KPI thành công từ Excel!');
      await fetchKpis(payload.periodType, payload.targetPeriod);
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi nạp file Excel');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const lockKpisAction = async (periodType: string, targetPeriod: string) => {
    isSubmitting.value = true;
    try {
      await crmStaffManagerService.lockKpis(periodType, targetPeriod);
      appStore.notifySuccess(`Đã ban hành KPI cho kỳ ${targetPeriod}! Tất cả bản ghi đã bị khóa.`);
      await fetchKpis(periodType, targetPeriod);
      return true;
    } catch (error: any) { 
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi chốt KPI'); 
      return false; 
    }
    finally { isSubmitting.value = false; }
  };

  const reviseKpiAction = async (id: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await crmStaffManagerService.reviseKpi(id, payload);
      appStore.notifySuccess('Đã điều chỉnh KPI thành công và ghi nhận vào Log!');
      return true;
    } catch (error: any) { 
      appStore.notifyError(error.response?.data?.message || 'Lỗi điều chỉnh KPI'); 
      return false; 
    } finally { 
      isSubmitting.value = false; 
    }
  };

  const fetchPipelineStaffStatsAction = async (pipelineId: number) => {
    isRadarLoading.value = true;
    currentRadarStat.value = null; // Reset
    try {
      const res: any = await crmStaffManagerService.getPipelineStaffStats(pipelineId);
      currentRadarStat.value = res.result || res.data || res;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi tải dữ liệu Radar Luồng');
    } finally {
      isRadarLoading.value = false;
    }
  };

  const cancelKpiRevisionAction = async (id: number) => {
    isSubmitting.value = true;
    try {
      await crmStaffManagerService.cancelKpiRevision(id);
      appStore.notifySuccess('Đã thu hồi yêu cầu thay đổi KPI!');
      return true;
    } catch (error: any) { 
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi thu hồi yêu cầu'); 
      return false; 
    } finally { 
      isSubmitting.value = false; 
    }
  };

  const getActiveLeadsForReassignAction = async (userId: number) => {
    try {
      const res: any = await crmStaffManagerService.getActiveLeadsForReassign(userId);
      return res.result || res.data || [];
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi tải danh sách khách hàng đang chăm sóc');
      return [];
    }
  };

  return {
    staffList, kpiList, isLoading, isSubmitting, noRoleUsers, isAssigning, assignRolesAction, fetchNoRoleUsers,
    fetchStaffStatus, toggleStatus, updateCapacityAction, analyzeRevocationAction, updateAllowedPipelinesAction, 
    reassignLeads, triggerAutoDistribute, fetchKpis, saveKpi,
    currentRadarStat, isRadarLoading, fetchPipelineStaffStatsAction,
    importBulkKpisAction, lockKpisAction, reviseKpiAction, cancelKpiRevisionAction, getActiveLeadsForReassignAction 
  };
});