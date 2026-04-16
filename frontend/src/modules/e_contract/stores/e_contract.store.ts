import { defineStore } from 'pinia';
import { ref } from 'vue';
import { EContractService } from '../services/e_contract.service';
import type { DocumentTemplate, SignContractPayload } from '../types/e_contract.type';
import { ElMessage } from 'element-plus';

export const useEContractStore = defineStore('e_contract', () => {
  const pendingTemplates = ref<DocumentTemplate[]>([]); // Đã đổi thành Mảng
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  const checkPendingContracts = async () => {
    isLoading.value = true;
    try {
      const res = await EContractService.getPendingContracts();
      const data = (res as any).data || res;
      pendingTemplates.value = Array.isArray(data.result) ? data.result : [];
    } catch (error) {
      pendingTemplates.value = [];
    } finally {
      isLoading.value = false;
    }
  };

  const submitSignature = async (base64Signature: string, formData: { fullName: string, cccd: string }, templateCode: string) => {
    isSubmitting.value = true;
    try {
      const payload: SignContractPayload = {
        templateCode: templateCode,
        base64Signature,
        formData
      };
      
      await EContractService.signContract(payload);
      return true;
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi khi lưu chữ ký!');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  return { pendingTemplates, isLoading, isSubmitting, checkPendingContracts, submitSignature };
});