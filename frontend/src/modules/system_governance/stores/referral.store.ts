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
    // --- Reports ---
async fetchDashboardStats() {
  this.isLoading = true;
  try {
    // 1. Gọi riêng API Doanh thu (Nếu lỗi thì tự trả về null, không kéo sập hệ thống)
    superAdminService.getRevenueSummary({}).then(resRev => {
      const revData = this.unwrap(resRev);
      this.revenueStats.totalRevenue = revData?.revenue || 0;
      this.revenueStats.totalCommission = revData?.commission || 0;
    }).catch(err => console.warn("Lỗi API Doanh thu:", err));

    // 2. Gọi riêng API Chuyển đổi
    superAdminService.getConversionRate({}).then(resConv => {
      const convData = this.unwrap(resConv);
      this.revenueStats.conversionRate = convData?.conversionRate || convData?.conversion_rate || 0;
    }).catch(err => console.warn("Lỗi API Chuyển đổi:", err));

    // 3. Gọi riêng API Top Đối tác (Cái này khả năng cao backend không lỗi, sẽ hiện được data)
superAdminService.getTopReferrers({ limit: 10, period: 'ALL' }).then(resTop => {
  const topData = this.unwrap(resTop);
  this.topReferrers = topData?.content || topData || [];
}).catch(err => console.warn("Lỗi API Top Referrers:", err));

  } catch (e) {
    console.error("Lỗi fetchDashboardStats:", e);
  } finally {
    this.isLoading = false;
  }
}
  }
});