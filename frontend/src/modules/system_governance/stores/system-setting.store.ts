// frontend/src/modules/system_governance/stores/system-setting.store.ts
import { defineStore } from 'pinia';
import { superAdminService } from '../services/super-admin.service'; // 🔥 Import Service Chung

export const useSystemSettingStore = defineStore('system-setting', {
  state: () => ({
    isLoading: false,
    systemRules: [] as any[],
    featureFlags: [] as any[],
  }),

  actions: {
    unwrap(res: any) { return res.result || res.data || res; },

    async fetchSystemRules() {
       try {
           const res = await superAdminService.getSystemRules();
           this.systemRules = this.unwrap(res) || [];
       } catch(e) { console.error(e); }
    },

    async updateSystemRule(key: string, val: any) {
       return await superAdminService.updateSystemRule(key, val);
    },

    async fetchFeatureFlags() {
       try {
           const res = await superAdminService.getFeatureFlags();
           this.featureFlags = this.unwrap(res) || [];
       } catch(e) { console.error(e); }
    },

    async requestOtpForAction() {
      return await superAdminService.requestOtp();
    },

    async toggleFeatureFlagWithOtp(key: string, isEnabled: boolean, otp: string) {
      return await superAdminService.toggleFeatureFlag(key, { isEnabled, otp });
    }
  }
});