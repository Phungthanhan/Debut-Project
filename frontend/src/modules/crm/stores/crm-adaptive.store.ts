// frontend/src/modules/crm/stores/crm-adaptive.store.ts
import { defineStore } from "pinia";
import { ref } from "vue";
import { ElMessage } from "element-plus";
import { CrmService } from "../services/crm-adaptive.service";
import type {
  DiscSuggestionResponse,
  AdaptiveEmailPreview,
  SendEmailPayload,
  CrmTemplate,
  CrmActivity,
} from "../services/crm-adaptive.service"; // 🌟 Lấy từ Service

export const useCrmStore = defineStore("crm", () => {
  const loading = ref(false);
  const discData = ref<DiscSuggestionResponse | null>(null);
  const templates = ref<CrmTemplate[]>([]);
  const activities = ref<CrmActivity[]>([]);

  const fetchDiscSuggestion = async (leadId: number) => {
    loading.value = true;
    try {
      const res: any = await CrmService.getDiscSuggestion(leadId);
      if (res.code === 1000) {
        discData.value = res.result;
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || "Không thể tải dữ liệu");
    } finally {
      loading.value = false;
    }
  };

  const previewEmail = async (leadId: number, templateId: number): Promise<AdaptiveEmailPreview | null> => {
    try {
      const res: any = await CrmService.previewAdaptiveEmail(leadId, { templateId });
      if (res.code === 1000) {
        return res.result;
      }
      return null;
    } catch (error: any) {
      ElMessage.error("Lỗi trộn kịch bản AI.");
      return null;
    }
  };

  const sendEmail = async (leadId: number, payload: SendEmailPayload) => {
    try {
      const res: any = await CrmService.sendAdaptiveEmail(leadId, payload);
      if (res.code === 1000) {
        ElMessage.success("Đã đẩy vào hàng đợi gửi qua Brevo thành công!");
        return true;
      }
      return false;
    } catch (error: any) {
      ElMessage.error("Lỗi kết nối máy chủ gửi mail.");
      return false;
    }
  };

  const fetchTemplates = async (discType?: string) => {
    try {
      const res: any = await CrmService.getTemplates(discType);
      if (res.code === 1000) templates.value = res.result;
    } catch (error) {
      console.error("Lỗi tải templates", error);
    }
  };

  const fetchActivities = async (leadId: number) => {
    try {
      const res: any = await CrmService.getActivities(leadId);
      if (res.code === 1000) activities.value = res.result;
    } catch (error) {
      console.error("Lỗi tải activities", error);
    }
  };

  return {
    loading,
    discData,
    templates,
    activities,
    fetchDiscSuggestion,
    previewEmail,
    sendEmail,
    fetchTemplates,
    fetchActivities,
  };
});