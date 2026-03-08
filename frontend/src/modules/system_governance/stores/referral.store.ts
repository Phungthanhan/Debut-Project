// frontend/src/modules/system_governance/stores/referral.store.ts
import { defineStore } from 'pinia';
import { superAdminService } from '../services/super-admin.service'; // 🔥 Import Service Chung
import type { 
  ReferralCampaign, ReferralCode, RewardRule, TopReferrer, 
  RevenueStats, CreateCampaignDto, UpdateRewardRuleDto 
} from '../models/referral.model';

export const useReferralStore = defineStore('referral-governance', {
  state: () => ({
    isLoading: false,
    campaigns: [] as ReferralCampaign[],
    currentRewardRules: [] as RewardRule[],
    referralCodes: [] as ReferralCode[],
    topReferrers: [] as TopReferrer[],
    revenueStats: { totalRevenue: 0, totalCommission: 0, conversionRate: 0 } as RevenueStats
  }),

  actions: {
    unwrap(res: any) { return res.result || res.data || res; },

    // --- Campaigns ---
    async fetchCampaigns() {
      this.isLoading = true;
      try {
        const res = await superAdminService.getCampaigns({ limit: 100 });
        const data = this.unwrap(res);
        this.campaigns = data.content || data || [];
      } finally { this.isLoading = false; }
    },

    async createCampaign(payload: CreateCampaignDto) {
      return await superAdminService.createCampaign(payload);
    },

    async updateCampaign(id: number, payload: CreateCampaignDto) {
      return await superAdminService.updateCampaign(id, payload);
    },

    async deleteCampaign(id: number) {
      return await superAdminService.deleteCampaign(id);
    },

    // --- Reward Rules ---
    async fetchRewardRules(campaignId: number) {
      try {
        const res = await superAdminService.getRewardRules(campaignId);
        this.currentRewardRules = this.unwrap(res) || [];
      } catch (e) { console.error(e); this.currentRewardRules = []; }
    },

    async updateRewardRule(id: number, payload: UpdateRewardRuleDto) {
      return await superAdminService.updateRewardRule(id, payload);
    },

    // --- Codes ---
    async fetchCodes(search = '') {
      this.isLoading = true;
      try {
        const res = await superAdminService.getReferralCodes({ search, limit: 20 });
        const data = this.unwrap(res);
        this.referralCodes = data.content || data || [];
      } finally { this.isLoading = false; }
    },

    async toggleCode(id: number) {
      return await superAdminService.toggleReferralCode(id);
    },

    // --- Reports ---
    async fetchDashboardStats() {
      try {
        const [resRev, resConv, resTop] = await Promise.all([
          superAdminService.getRevenueSummary({}),
          superAdminService.getConversionRate({}),
          superAdminService.getTopReferrers({ limit: 10 })
        ]);

        const revData = this.unwrap(resRev);
        const convData = this.unwrap(resConv);
        const topData = this.unwrap(resTop);

        this.revenueStats = {
          totalRevenue: revData?.total_revenue || 0,
          totalCommission: revData?.total_commission || 0,
          conversionRate: convData?.conversion_rate || 0
        };
        this.topReferrers = topData || [];
      } catch (e) { console.error(e); }
    }
  }
});