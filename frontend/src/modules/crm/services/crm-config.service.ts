import request from '@/shared/services/request';

// ==========================================
// MODELS
// ==========================================
export interface RatingWeight {
  '5_star': number;
  '4_star': number;
  '3_star': number;
}

export interface DiscWeight {
  per_test: number;
  max_score: number;
}

export interface AttendanceWeight {
  above_70_percent: number;
  below_70_percent: number;
}

export interface Threshold {
  hot_min: number;
  warm_min: number;
}

export interface ScoringRuleConfig {
  ratingWeight: RatingWeight;
  discWeight: DiscWeight;
  attendanceWeight: AttendanceWeight;
  threshold: Threshold;
}

export interface CrmTag {
  id: number;
  code: string;
  name: string;
  color: string;
  isActive: boolean;
}

// ==========================================
// SERVICE
// ==========================================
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