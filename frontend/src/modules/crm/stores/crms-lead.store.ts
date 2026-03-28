import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import CrmsLeadService, { type LeadDetailResponse, type LeadHistoryResponse } from '../services/crms-lead.service';

export const useCrmsLeadStore = defineStore('crmsLeadStore', () => {
  const leadDetail = ref<LeadDetailResponse | null>(null);
  const histories = ref<LeadHistoryResponse[]>([]);
  const loading = ref(false);

  const fetchDetailAndHistory = async (leadId: number) => {
    loading.value = true;
    try {
      const [detailRes, historyRes] = await Promise.all([
        CrmsLeadService.getLeadDetail(leadId),
        CrmsLeadService.getLeadHistories(leadId)
      ]);
      
      if (detailRes.code === 1000) leadDetail.value = detailRes.result;
      if (historyRes.code === 1000) histories.value = historyRes.result;
    } catch (e: any) {
      ElMessage.error('Lỗi khi tải dữ liệu chi tiết khách hàng');
    } finally {
      loading.value = false;
    }
  };

  const saveCustomData = async (leadId: number, customData: Record<string, any>) => {
    try {
      const res = await CrmsLeadService.updateLeadCustomData(leadId, { custom_data: customData });
      if (res.code === 1000) {
        ElMessage.success('Đã lưu thông tin khách hàng!');
        // Cập nhật state local
        if (leadDetail.value) {
          leadDetail.value.custom_data = { ...leadDetail.value.custom_data, ...customData };
        }
        return true;
      }
    } catch (e: any) {
      ElMessage.error('Lỗi khi lưu thông tin');
    }
    return false;
  };

  return {
    leadDetail, histories, loading,
    fetchDetailAndHistory, saveCustomData
  };
});