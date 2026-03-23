// frontend/src/modules/crm/services/crm-config.service.ts
import request from '@/shared/services/request';
import type { ScoringRuleConfig, CrmTag } from '../models/crm-config.model';

// Đã bỏ '/api/v1' vì request.ts đã tự động handle
const BASE_URL = '/crm'; 


export const crmConfigService = {
  async getTags(): Promise<CrmTag[]> {
    const res: any = await request.get(`${BASE_URL}/tags`);
    return res.result || res.data;
  },

  async getScoringRules(): Promise<ScoringRuleConfig> {
    const res: any = await request.get(`${BASE_URL}/configs/scoring-rules`);
    return res.result || res.data;
  },

  async updateScoringRules(config: ScoringRuleConfig): Promise<ScoringRuleConfig> {
    const res: any = await request.put(`${BASE_URL}/configs/scoring-rules`, config);
    return res.result || res.data;
  }
};