import request from '@/shared/services/request';

export interface CrmBlacklistResponse {
  id: number;
  emailOrPhone: string;
  reason: string;
  createdAt: string;
}

export const crmBlacklistService = {
  getBlacklist() {
    return request.get<any, CrmBlacklistResponse[]>('/crm/automation/admin/blacklist');
  },

  importBlacklist(emails: string[], reason: string) {
    return request.post<any, string>('/crm/automation/admin/blacklist/import', { 
      emails, 
      reason 
    });
  },

  removeBlacklist(id: number) {
    return request.delete<any, string>(`/crm/automation/admin/blacklist/${id}`);
  }
};