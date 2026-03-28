// frontend/src/modules/crm/stores/crm-config.store.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmConfigService } from '../services/crm-config.service';
import type { ScoringRuleConfig } from '../services/crm-config.service'; // 🌟 Lấy từ Service
import { useAppStore } from '@/stores/app.store';

export const useCrmConfigStore = defineStore('crmConfig', () => {
  const appStore = useAppStore();
  
  const rules = ref<ScoringRuleConfig | null>(null);
  const isLoading = ref(false);
  const isSaving = ref(false);

  const fetchRules = async () => {
    isLoading.value = true;
    try {
      rules.value = await crmConfigService.getScoringRules();
    } catch (error) {
      appStore.notifyError('Không thể tải cấu hình chấm điểm');
    } finally {
      isLoading.value = false;
    }
  };

  const updateRules = async (newConfig: ScoringRuleConfig) => {
    isSaving.value = true;
    try {
      const updated = await crmConfigService.updateScoringRules(newConfig);
      rules.value = updated;
      appStore.notifySuccess('Lưu cấu hình thành công!');
      return true;
    } catch (error) {
      appStore.notifyError('Có lỗi xảy ra khi lưu cấu hình');
      return false;
    } finally {
      isSaving.value = false;
    }
  };

  return { rules, isLoading, isSaving, fetchRules, updateRules };
});