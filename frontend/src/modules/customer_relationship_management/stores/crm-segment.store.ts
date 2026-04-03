import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmSegmentService, type CrmSegmentResponse, type CrmSegmentRequest, type LeadPreviewDto } from '../services/crm-segment.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmSegmentStore = defineStore('crmSegment', () => {
  const appStore = useAppStore();
  
  const segments = ref<CrmSegmentResponse[]>([]);
  const previewLeads = ref<LeadPreviewDto[]>([]);
  
  const isLoading = ref(false);
  const isSaving = ref(false);
  const isPreviewing = ref(false);

  // 🌟 Hàm tiện ích bóc vỏ dữ liệu chuẩn Enterprise (Export ra để Vue xài)
  const extractData = (res: any, fallbackValue: any) => {
    if (!res) return fallbackValue;
    if (Array.isArray(res)) return res;
    return res.data !== undefined ? res.data : (res.result !== undefined ? res.result : fallbackValue);
  };

  const fetchSegments = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmSegmentService.getSegments();
      segments.value = extractData(res, []);
    } catch (error) {
      appStore.notifyError("Không thể tải danh sách Phân khúc.");
    } finally {
      isLoading.value = false;
    }
  };

  const saveSegmentAction = async (id: number | null, data: CrmSegmentRequest) => {
    isSaving.value = true;
    try {
      if (id) {
        await crmSegmentService.updateSegment(id, data);
        appStore.notifySuccess("Cập nhật Phân khúc thành công");
      } else {
        await crmSegmentService.createSegment(data);
        appStore.notifySuccess("Tạo Phân khúc mới thành công");
      }
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || "Lỗi lưu Phân khúc");
      return false;
    } finally {
      isSaving.value = false;
    }
  };

  const deleteSegmentAction = async (id: number) => {
    try {
      await crmSegmentService.deleteSegment(id);
      appStore.notifySuccess("Đã xóa Phân khúc");
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || "Không thể xóa Phân khúc này");
      return false;
    }
  };

  const previewAction = async (filtersJson: Record<string, any>) => {
    isPreviewing.value = true;
    previewLeads.value = []; // Clear cũ
    try {
      const res: any = await crmSegmentService.previewSegment(filtersJson);
      previewLeads.value = extractData(res, []);
      
      if (previewLeads.value.length === 0) {
        appStore.notifyWarning("Không có khách hàng nào thỏa mãn điều kiện này.");
      } else {
        appStore.notifySuccess(`Tìm thấy mẫu ${previewLeads.value.length} khách hàng.`);
      }
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || "Lỗi khi chạy thử bộ lọc");
    } finally {
      isPreviewing.value = false;
    }
  };

  return {
    segments, previewLeads, isLoading, isSaving, isPreviewing, extractData,
    fetchSegments, saveSegmentAction, deleteSegmentAction, previewAction
  };
});