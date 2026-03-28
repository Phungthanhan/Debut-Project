import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmLeadDetailService } from '../services/crm-lead-detail.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmLeadDetailStore = defineStore('crmLeadDetail', () => {
  const appStore = useAppStore();
  
  const leadData = ref<any>(null);
  const activities = ref<any[]>([]);
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  const fetchLeadFullDetail = async (leadId: number) => {
    isLoading.value = true;
    try {
      // Gọi song song 2 API cho nhanh
      const [detailRes, activityRes] = await Promise.all([
        crmLeadDetailService.getLeadDetail(leadId),
        crmLeadDetailService.getActivities(leadId)
      ]);
      
      leadData.value = detailRes.result || detailRes.data;
      activities.value = activityRes.result || activityRes.data || [];
    } catch (error) {
      appStore.notifyError('Lỗi tải thông tin chi tiết khách hàng');
    } finally {
      isLoading.value = false;
    }
  };

  const saveLeadInfo = async (leadId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await crmLeadDetailService.updateLeadInfo(leadId, payload);
      appStore.notifySuccess('Cập nhật thông tin thành công');
      return true;
    } catch (error) {
      appStore.notifyError('Cập nhật thất bại');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const addActivityLog = async (leadId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await crmLeadDetailService.addActivity(leadId, payload);
      appStore.notifySuccess('Đã lưu nhật ký');
      // Reload lại danh sách activity
      const activityRes: any = await crmLeadDetailService.getActivities(leadId);
      activities.value = activityRes.result || activityRes.data || [];
      return true;
    } catch (error) {
      appStore.notifyError('Lỗi lưu nhật ký');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const createLeadTask = async (payload: any) => {
    isSubmitting.value = true;
    try {
      await crmLeadDetailService.createTask(payload);
      appStore.notifySuccess('Tạo nhắc hẹn thành công');
      return true;
    } catch (error) {
      appStore.notifyError('Tạo nhắc hẹn thất bại');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const closeLead = async (leadId: number, status: 'WON' | 'LOST', payload?: any) => {
    isSubmitting.value = true;
    try {
      if (status === 'WON') {
        await crmLeadDetailService.markAsWon(leadId);
        appStore.notifySuccess('Chúc mừng! Đã chốt đơn thành công 🎉');
      } else {
        await crmLeadDetailService.markAsLost(leadId, payload);
        appStore.notifySuccess('Đã đóng thẻ thất bại');
      }
      return true;
    } catch (error) {
      appStore.notifyError('Lỗi khi chốt thẻ');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  return {
    leadData,
    activities,
    isLoading,
    isSubmitting,
    fetchLeadFullDetail,
    saveLeadInfo,
    addActivityLog,
    createLeadTask,
    closeLead
  };
});