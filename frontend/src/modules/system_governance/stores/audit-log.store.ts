// frontend/src/modules/system_governance/stores/audit-log.store.ts
import { defineStore } from 'pinia';
import { superAdminService } from '../services/super-admin.service'; // 🔥 Import Service Chung

export interface AuditLog { id: number; createdAt: string; actorEmail: string; action: string; targetEntity: string; beforeData: string; afterData: string; actorRole: string; }

export const useAuditLogStore = defineStore('audit-log', {
  state: () => ({
    isLoading: false,
    auditLogs: [] as AuditLog[],
    totalLogs: 0,
    actionTypes: [] as string[],
  }),

  actions: {
    unwrap(res: any) { return res.result || res.data || res; },

    async fetchAuditActions() {
      try {
        const res = await superAdminService.getAuditActions();
        this.actionTypes = this.unwrap(res) || [];
      } catch (e) { console.error(e); }
    },

    async fetchAuditLogs(params: any = {}) {
      this.isLoading = true;
      try {
        const res = await superAdminService.getAuditLogs(params);
        const payload = this.unwrap(res);
        if (payload?.content) {
            this.auditLogs = payload.content;
            this.totalLogs = payload.totalElements;
        }
      } finally { this.isLoading = false; }
    }
  }
});