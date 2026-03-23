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
} from "../models/crm-adaptive.model";

export const useCrmStore = defineStore("crm", () => {
  const loading = ref(false);
  const discData = ref<DiscSuggestionResponse | null>(null);
  const templates = ref<CrmTemplate[]>([]);
  const activities = ref<CrmActivity[]>([]);

  const fetchDiscSuggestion = async (leadId: number) => {
    loading.value = true;
    try {
      const res: any = await CrmService.getDiscSuggestion(leadId);
      // 🛠️ ĐÃ SỬA: Bỏ .data
      if (res.code === 1000) {
        discData.value = res.result;
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || "Không thể tải dữ liệu");
    } finally {
      loading.value = false;
    }
  };

  // 🛠️ TRẢ VỀ MODEL KHI PREVIEW
  const previewEmail = async (
    leadId: number,
    templateId: number,
  ): Promise<AdaptiveEmailPreview | null> => {
    try {
      const res: any = await CrmService.previewAdaptiveEmail(leadId, {
        templateId,
      });
      if (res.code === 1000) {
        return res.result;
      }
      return null;
    } catch (error: any) {
      ElMessage.error("Lỗi trộn kịch bản AI.");
      return null;
    }
  };

  // 🛠️ SỬ DỤNG MODEL Ở PAYLOAD
  const sendEmail = async (leadId: number, payload: SendEmailPayload) => {
    try {
      const res: any = await CrmService.sendAdaptiveEmail(leadId, payload);
      // 🛠️ ĐÃ SỬA: Bỏ .data
      if (res.code === 1000) {
        ElMessage.success("Gửi Email thành công!");
        return true;
      }
      return false;
    } catch (error: any) {
      ElMessage.error("Lỗi gửi mail");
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

  // 🛠️ THÊM ACTION: Lấy Lịch sử tương tác
  const fetchActivities = async (leadId: number) => {
    try {
      const res: any = await CrmService.getActivities(leadId);
      // 🛠️ ĐÃ SỬA: Bỏ .data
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
