import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmTaskService, type TaskResponse } from '../services/crm-task.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmTaskStore = defineStore('crmTask', () => {
  const appStore = useAppStore();
  
  const tasks = ref<TaskResponse[]>([]);
  const totalElements = ref(0);
  const overdueCount = ref(0);
  
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  const fetchTasks = async (params: any) => {
    isLoading.value = true;
    try {
      const res: any = await crmTaskService.getMyTasks(params);
      tasks.value = res.result?.content || res.data?.content || [];
      totalElements.value = res.result?.totalElements || res.data?.totalElements || 0;
    } catch (error) {
      appStore.notifyError('Lỗi tải danh sách công việc');
    } finally {
      isLoading.value = false;
    }
  };

  const fetchOverdueCount = async () => {
    try {
      const res: any = await crmTaskService.countOverdueTasks();
      overdueCount.value = res.result || res.data || 0;
    } catch (error) {
      console.error('Lỗi đếm task quá hạn', error);
    }
  };

  const completeTask = async (taskId: number) => {
    try {
      await crmTaskService.completeTask(taskId);
      appStore.notifySuccess('Đã hoàn thành công việc! 👏');
      // Tìm và cập nhật state local để UI phản hồi ngay lập tức, không cần gọi lại API
      const task = tasks.value.find(t => t.id === taskId);
      if (task) task.status = 'COMPLETED';
      
      // Update lại số lượng quá hạn nếu task đó đang bị trễ
      fetchOverdueCount();
      return true;
    } catch (error) {
      appStore.notifyError('Lỗi cập nhật trạng thái');
      return false;
    }
  };

  const updateTask = async (taskId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await crmTaskService.updateTask(taskId, payload);
      appStore.notifySuccess('Đã cập nhật lịch hẹn');
      return true;
    } catch (error) {
      appStore.notifyError('Cập nhật thất bại');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  return {
    tasks,
    totalElements,
    overdueCount,
    isLoading,
    isSubmitting,
    fetchTasks,
    fetchOverdueCount,
    completeTask,
    updateTask
  };
});