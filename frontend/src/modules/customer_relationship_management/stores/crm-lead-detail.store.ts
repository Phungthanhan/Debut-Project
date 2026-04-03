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
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  // 🌟 Hàm tiện ích bóc vỏ dữ liệu chuẩn Enterprise
  const extractData = (res: any, fallbackValue: any) => {
    if (!res) return fallbackValue;
    if (Array.isArray(res)) return res;
    return res.data !== undefined ? res.data : (res.result !== undefined ? res.result : fallbackValue);
  };

  const fetchLeadFullDetail = async (leadId: number) => {
    isLoading.value = true;
    try {
      const [detailRes, activityRes] = await Promise.all([
        crmLeadDetailService.getLeadDetail(leadId),
        // 🌟 Bọc catch cho activity, lỗi thì trả về [] để cứu sống giao diện chính
        crmLeadDetailService.getActivities(leadId).catch(() => [])
      ]);
      
      // 🌟 Dùng extractData bóc vỏ an toàn
      leadData.value = extractData(detailRes, null);
      activities.value = extractData(activityRes, []);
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
      
      // 🌟 Bóc vỏ an toàn khi reload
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

  const createLeadTask = async (payload: any) => {
    isSubmitting.value = true;
    try {
      await crmLeadDetailService.createTask(payload);
      appStore.notifySuccess('Tạo nhắc hẹn thành công');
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
        await crmLeadDetailService.markAsWon(leadId);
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

  // 2. Tải Nhật ký (Kết hợp nếu bác có log gọi điện/note cũ thì merge vào đây)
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

  // 3. Tải trạng thái Tự động hóa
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

  // 4. Các Action Cứu hộ / Hủy
  const cancelAutomation = async (enrollmentId: number, leadId: number) => {
    try {
      await crmLeadDetailService.cancelEnrollment(enrollmentId);
      appStore.notifySuccess("Đã rút khách hàng khỏi kịch bản thành công.");
      await fetchEnrollments(leadId); // Refresh
    } catch (error: any) {
      const msg = error.response?.data?.message || "Không thể rút khách khỏi kịch bản.";
      appStore.notifyError(msg);
    }
  };

  const retryAutomation = async (enrollmentId: number, leadId: number) => {
    try {
      await crmLeadDetailService.retryEnrollment(enrollmentId);
      appStore.notifySuccess("Đã kích hoạt chạy lại bước lỗi.");
      await fetchEnrollments(leadId); // Refresh
    } catch (error: any) {
      const msg = error.response?.data?.message || "Không thể chạy lại kịch bản.";
      appStore.notifyError(msg);
    }
  };

  return {
    leadData,
    activities,
    isLoading,
    isSubmitting,
    interactions, 
    enrollments, 
    isLoadingTimeline, 
    isLoadingAutomation,
    fetchLeadFullDetail,
    saveLeadInfo,
    addActivityLog,
    createLeadTask,
    closeLead,
    toggleEmailSubscription, 
    fetchInteractions, 
    fetchEnrollments, 
    cancelAutomation, 
    retryAutomation
  };
});