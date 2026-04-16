import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmLeadDetailService, type LeadInteractionDto, type LeadEnrollmentDto } from '../services/crm-lead-detail.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmLeadDetailStore = defineStore('crmLeadDetail', () => {
  const appStore = useAppStore();

  const interactions = ref<LeadInteractionDto[]>([]);
  const enrollments = ref<LeadEnrollmentDto[]>([]);

  const isLoadingTimeline = ref(false);
  const isLoadingAutomation = ref(false);
  
  const leadData = ref<any>(null);
  const activities = ref<any[]>([]);
  
  // 🌟 THÊM KHAI BÁO STATE CHO LỊCH HẸN Ở ĐÂY
  const tasks = ref<any[]>([]); 
  
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  const extractData = (res: any, fallbackValue: any) => {
    if (!res) return fallbackValue;
    if (Array.isArray(res)) return res;
    return res.data !== undefined ? res.data : (res.result !== undefined ? res.result : fallbackValue);
  };

  const fetchLeadFullDetail = async (leadId: number) => {
    isLoading.value = true;
    try {
      // 🌟 CẬP NHẬT PROMISE.ALL ĐỂ GỌI ĐỒNG THỜI 3 API
      const [detailRes, activityRes, taskRes] = await Promise.all([
        crmLeadDetailService.getLeadDetail(leadId),
        crmLeadDetailService.getActivities(leadId).catch(() => []),
        crmLeadDetailService.getLeadTasks(leadId).catch(() => []) // Gọi API Lịch hẹn
      ]);
      
      leadData.value = extractData(detailRes, null);
      activities.value = extractData(activityRes, []);
      tasks.value = extractData(taskRes, []); // Lưu dữ liệu Lịch hẹn
      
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
    } catch (error: any) {
      const msg = error.response?.data?.message || 'Cập nhật thất bại';
      appStore.notifyError(msg);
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
      
      const activityRes: any = await crmLeadDetailService.getActivities(leadId).catch(() => []);
      activities.value = extractData(activityRes, []);
      return true;
    } catch (error) {
      appStore.notifyError('Lỗi lưu nhật ký');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const updateActivityLog = async (activityId: number, payload: any) => {
    try {
      await crmLeadDetailService.updateActivity(activityId, payload);
      if (leadData.value?.id) {
        const activityRes: any = await crmLeadDetailService.getActivities(leadData.value.id).catch(() => []);
        activities.value = extractData(activityRes, []);
      }
      return true;
    } catch (error) {
      appStore.notifyError('Lỗi cập nhật ghi chú');
      return false;
    }
  };

  const deleteActivityLog = async (activityId: number) => {
    try {
      await crmLeadDetailService.deleteActivity(activityId);
      if (leadData.value?.id) {
        const activityRes: any = await crmLeadDetailService.getActivities(leadData.value.id).catch(() => []);
        activities.value = extractData(activityRes, []);
      }
      return true;
    } catch (error) {
      appStore.notifyError('Lỗi xóa ghi chú');
      return false;
    }
  };

  const createLeadTask = async (payload: any) => {
    isSubmitting.value = true;
    try {
      await crmLeadDetailService.createTask(payload);
      appStore.notifySuccess('Tạo nhắc hẹn thành công');
      
      // 🌟 TẢI LẠI DANH SÁCH NHẮC HẸN SAU KHI TẠO MỚI THÀNH CÔNG
      if (leadData.value?.id) {
        const taskRes: any = await crmLeadDetailService.getLeadTasks(leadData.value.id).catch(() => []);
        tasks.value = extractData(taskRes, []);
      }
      return true;
    } catch (error: any) {
      const msg = error.response?.data?.message || 'Tạo nhắc hẹn thất bại';
      appStore.notifyError(msg);
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const closeLead = async (leadId: number, status: 'WON' | 'LOST', payload?: any) => {
    isSubmitting.value = true;
    try {
      if (status === 'WON') {
        // 🌟 Thêm payload vào đây
        await crmLeadDetailService.markAsWon(leadId, payload); 
        appStore.notifySuccess('Chúc mừng! Đã chốt đơn thành công 🎉');
      } else {
        await crmLeadDetailService.markAsLost(leadId, payload);
        appStore.notifySuccess('Đã đóng thẻ thất bại');
      }
      return true;
    } catch (error: any) {
      const msg = error.response?.data?.message || 'Lỗi khi chốt thẻ';
      appStore.notifyError(msg);
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const toggleEmailSubscription = async (leadId: number, isSubscribed: boolean) => {
    try {
      await crmLeadDetailService.toggleSubscription(leadId, isSubscribed);
      appStore.notifySuccess(isSubscribed ? "Đã BẬT quyền nhận Email" : "Đã TẮT quyền nhận Email");
      return true;
    } catch (error: any) {
      const msg = error.response?.data?.message || "Không thể thay đổi trạng thái nhận Email lúc này.";
      appStore.notifyError(msg);
      return false;
    }
  };

  const fetchInteractions = async (leadId: number) => {
    isLoadingTimeline.value = true;
    try {
      const res: any = await crmLeadDetailService.getLeadInteractions(leadId);
      interactions.value = extractData(res, []);
    } catch (e) {
      console.error(e);
    } finally {
      isLoadingTimeline.value = false;
    }
  };

  const fetchEnrollments = async (leadId: number) => {
    isLoadingAutomation.value = true;
    try {
      const res: any = await crmLeadDetailService.getLeadEnrollments(leadId);
      enrollments.value = extractData(res, []);
    } catch (e) {
      console.error(e);
    } finally {
      isLoadingAutomation.value = false;
    }
  };

  const cancelAutomation = async (enrollmentId: number, leadId: number) => {
    try {
      await crmLeadDetailService.cancelEnrollment(enrollmentId);
      appStore.notifySuccess("Đã rút khách hàng khỏi kịch bản thành công.");
      await fetchEnrollments(leadId);
    } catch (error: any) {
      const msg = error.response?.data?.message || "Không thể rút khách khỏi kịch bản.";
      appStore.notifyError(msg);
    }
  };

  const retryAutomation = async (enrollmentId: number, leadId: number) => {
    try {
      await crmLeadDetailService.retryEnrollment(enrollmentId);
      appStore.notifySuccess("Đã kích hoạt chạy lại bước lỗi.");
      await fetchEnrollments(leadId);
    } catch (error: any) {
      const msg = error.response?.data?.message || "Không thể chạy lại kịch bản.";
      appStore.notifyError(msg);
    }
  };

  return {
    leadData,
    activities,
    tasks, // 🌟 EXPORT state tasks ra ngoài để Vue đọc được
    isLoading,
    isSubmitting,
    interactions, 
    enrollments, 
    isLoadingTimeline, 
    isLoadingAutomation,
    fetchLeadFullDetail,
    saveLeadInfo,
    addActivityLog,
    updateActivityLog,
    deleteActivityLog,
    createLeadTask,
    closeLead,
    toggleEmailSubscription, 
    fetchInteractions, 
    fetchEnrollments, 
    cancelAutomation, 
    retryAutomation
  };
});