import request from '@/shared/services/request';

export interface AutomationNode {
  id?: number | string; 
  nodeType: 'TRIGGER' | 'ACTION_SEND_EMAIL' | 'ACTION_SEND_ZALO' | 'DELAY' | 'CONDITION';
  configJson: Record<string, any>;
  nextNodeId?: number | string | null;
  falseNextNodeId?: number | string | null;
  frontendId?: string; // 🌟 PHẢI CÓ ĐỂ MAPPING
}

export interface CampaignDetailResponse {
  campaign: CampaignInfo; // 🌟 BỌC BÊN NGOÀI
  nodes: AutomationNode[]; 
}

export interface CampaignInfo {
  id: number;
  name: string;
  description?: string;
  triggerType: string;
  triggerCondition: string;
  entryNodeId?: number | null;
  exitSegmentId?: number | null;
  isActive: boolean;
}

export const crmWorkflowService = {
  getCampaignDetail(id: number) {
    return request.get<any, CampaignDetailResponse>(`/crm/automation/campaigns/${id}`);
  },

  saveCampaign(id: number | 'new', data: any) {
    if (id === 'new') {
      return request.post<any, CampaignDetailResponse>('/crm/automation/campaigns', data);
    }
    return request.put<any, CampaignDetailResponse>(`/crm/automation/campaigns/${id}`, data);
  },

  getSegments() {
    return request.get('/crm/automation/segments');
  },
  
  getTemplates(channel?: string) {
    const url = channel ? `/crm/automation/templates?channel=${channel}` : '/crm/automation/templates';
    return request.get(url);
  }
};