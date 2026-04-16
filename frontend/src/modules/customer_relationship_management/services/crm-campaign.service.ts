import request from '@/shared/services/request';

// --- INTERFACES ---
export interface CrmCampaignResponse {
  id: number;
  name: string;
  description: string;
  triggerType: string;
  triggerCondition: string;
  entryNodeId: number | null;
  isActive: boolean;        
  createdAt: string;
  updatedAt: string;
  enrolledCount?: number;
  openRate?: number;
  clickRate?: number;
}

export const crmCampaignService = {
  getCampaigns() {
    return request.get<any, CrmCampaignResponse[]>('/crm/automation/campaigns');
  },

  // Thay đổi trạng thái Bật/Tắt
  toggleCampaign(id: number, isActive: boolean) {
    return request.patch<any, void>(`/crm/automation/campaigns/${id}/toggle?isActive=${isActive}`);
  },

  // Nhân bản toàn bộ Kịch bản (Cây Node)
  cloneCampaign(id: number) {
    return request.post<any, CrmCampaignResponse>(`/crm/automation/campaigns/${id}/clone`);
  },

  // Xóa Kịch bản
  deleteCampaign(id: number) {
    return request.delete<any, void>(`/crm/automation/campaigns/${id}`);
  },
  
};