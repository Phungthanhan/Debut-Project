<template>
  <div class="dashboard-wrapper bg-slate-50 min-h-screen p-6 md:p-8">
    <div
      class="welcome-banner flex flex-col md:flex-row justify-between items-start md:items-center bg-white p-6 rounded-2xl shadow-sm border border-slate-200 mb-6 gap-4"
    >
      <div>
        <h1 class="text-2xl font-bold text-slate-800 flex items-center gap-2">
          <Activity class="w-6 h-6 text-blue-600" />
          Trung tâm Điều khiển (Command Center)
        </h1>
        <p class="text-sm text-slate-500 mt-1">
          Tổng quan tình trạng hệ thống và hiệu suất kinh doanh ngày
          <strong class="text-slate-700">{{ currentDate }}</strong
          >.
        </p>
      </div>
      <div
        class="system-status flex items-center gap-2 bg-emerald-50 px-4 py-2 rounded-full border border-emerald-100"
      >
        <span
          class="status-dot w-2.5 h-2.5 bg-emerald-500 rounded-full animate-pulse"
        ></span>
        <span class="text-sm font-bold text-emerald-700">Hệ thống Live</span>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-6">
      <BaseCard
        class="kpi-card border-l-4 border-l-blue-500 p-5 border-y-0 border-r-0 shadow-sm relative overflow-hidden bg-white"
      >
        <div class="flex justify-between items-start mb-2">
          <span
            class="text-[13px] font-bold text-slate-500 uppercase tracking-wider"
            >Quản trị viên</span
          >
          <div
            class="w-10 h-10 rounded-xl bg-blue-50 flex items-center justify-center text-blue-600"
          >
            <Users class="w-5 h-5" />
          </div>
        </div>
        <div
          class="text-3xl font-black text-slate-800"
          v-loading="adminStore.isLoading"
        >
          {{ adminStore.totalAdmins || 0 }}
          <span class="text-sm font-semibold text-slate-400">tài khoản</span>
        </div>
      </BaseCard>

      <BaseCard
        class="kpi-card border-l-4 border-l-emerald-500 p-5 border-y-0 border-r-0 shadow-sm relative overflow-hidden bg-white"
      >
        <div class="flex justify-between items-start mb-2">
          <span
            class="text-[13px] font-bold text-slate-500 uppercase tracking-wider"
            >Doanh thu Referral</span
          >
          <div
            class="w-10 h-10 rounded-xl bg-emerald-50 flex items-center justify-center text-emerald-600"
          >
            <CircleDollarSign class="w-5 h-5" />
          </div>
        </div>
        <div
          class="text-3xl font-black text-slate-800 truncate"
          v-loading="referralStore.isLoading"
        >
          {{ formatCurrency(referralStore.revenueStats?.totalRevenue || 0) }}
        </div>
      </BaseCard>

      <BaseCard
        class="kpi-card border-l-4 border-l-amber-500 p-5 border-y-0 border-r-0 shadow-sm relative overflow-hidden bg-white"
      >
        <div class="flex justify-between items-start mb-2">
          <span
            class="text-[13px] font-bold text-slate-500 uppercase tracking-wider"
            >Tổng Hoa hồng</span
          >
          <div
            class="w-10 h-10 rounded-xl bg-amber-50 flex items-center justify-center text-amber-600"
          >
            <Gift class="w-5 h-5" />
          </div>
        </div>
        <div
          class="text-3xl font-black text-slate-800 truncate"
          v-loading="referralStore.isLoading"
        >
          {{ formatCurrency(referralStore.revenueStats?.totalCommission || 0) }}
        </div>
      </BaseCard>

      <BaseCard
        class="kpi-card border-l-4 border-l-purple-500 p-5 border-y-0 border-r-0 shadow-sm relative overflow-hidden bg-white"
      >
        <div class="flex justify-between items-start mb-2">
          <span
            class="text-[13px] font-bold text-slate-500 uppercase tracking-wider"
            >Tỉ lệ chuyển đổi</span
          >
          <div
            class="w-10 h-10 rounded-xl bg-purple-50 flex items-center justify-center text-purple-600"
          >
            <TrendingUp class="w-5 h-5" />
          </div>
        </div>
        <div
          class="text-3xl font-black text-slate-800"
          v-loading="referralStore.isLoading"
        >
          {{ referralStore.revenueStats?.conversionRate || 0
          }}<span class="text-2xl text-slate-400">%</span>
        </div>
      </BaseCard>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <div class="col-span-1 lg:col-span-2">
        <BaseCard
          class="border-none shadow-sm rounded-2xl h-full p-0 overflow-hidden bg-white flex flex-col"
        >
          <div
            class="p-5 border-b border-slate-100 flex justify-between items-center bg-slate-50/50"
          >
            <span
              class="font-bold text-slate-800 text-base flex items-center gap-2"
            >
              <Trophy class="w-5 h-5 text-amber-500" /> Top 10 Đối tác Giới
              thiệu
            </span>
            <BaseButton
              variant="ghost"
              size="sm"
              class="text-blue-600"
              @click="$router.push('/super-admin/referral-campaigns')"
            >
              Xem tất cả &rarr;
            </BaseButton>
          </div>

          <div
            class="flex-1 overflow-x-auto"
            v-loading="referralStore.isLoading"
          >
            <table class="w-full text-left border-collapse">
              <thead
                class="bg-slate-50/50 text-[11px] uppercase tracking-wider text-slate-500 border-b border-slate-100"
              >
                <tr>
                  <th class="p-4 font-bold text-center w-20">Hạng</th>
                  <th class="p-4 font-bold">Họ tên & Email</th>
                  <th class="p-4 font-bold text-center">Khách hàng</th>
                  <th class="p-4 font-bold text-right">Hoa hồng nhận</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-if="
                    !referralStore.topReferrers ||
                    referralStore.topReferrers.length === 0
                  "
                >
                  <td colspan="4" class="p-12 text-center">
                    <div
                      class="flex flex-col items-center justify-center text-slate-400"
                    >
                      <Trophy class="w-10 h-10 mb-3 text-slate-200" />
                      <span class="text-sm font-medium"
                        >Chưa có dữ liệu thống kê đối tác xuất sắc.</span
                      >
                    </div>
                  </td>
                </tr>

                <tr
                  v-for="(row, index) in referralStore.topReferrers"
                  :key="index"
                  class="border-b border-slate-50 hover:bg-slate-50/50 transition-colors"
                >
                  <td class="p-4 text-center">
                    <span
                      class="font-black italic"
                      :class="getRankColor(row.rank || index + 1)"
                    >
                      #{{ row.rank || index + 1 }}
                    </span>
                  </td>
                  <td class="p-4">
                    <div class="flex flex-col">
                      <span class="font-bold text-slate-700 text-[13px]">{{
                        row.fullName || "Người dùng"
                      }}</span>
                      <span class="font-medium text-slate-400 text-[11px]">{{
                        row.email || "N/A"
                      }}</span>
                    </div>
                  </td>
                  <td class="p-4 text-center">
                    <BaseBadge
                      variant="secondary"
                      class="font-mono text-[11px] px-2 py-0.5"
                    >
                      {{ row.totalReferred || 0 }} lượt
                    </BaseBadge>
                  </td>
                  <td class="p-4 text-right">
                    <span class="font-black text-emerald-600 text-[13px]">
                      {{ formatCurrency(row.totalCommission || 0) }}
                    </span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </BaseCard>
      </div>

      <div class="col-span-1">
        <BaseCard
          class="border-none shadow-sm rounded-2xl h-full flex flex-col p-0 bg-white"
        >
          <div
            class="p-5 border-b border-slate-100 flex justify-between items-center bg-slate-50/50"
          >
            <span
              class="font-bold text-slate-800 flex items-center gap-2 text-base"
            >
              <Monitor class="w-4 h-4 text-blue-500" /> Audit Logs Mới Nhất
            </span>
            <BaseButton
              variant="ghost"
              size="sm"
              class="text-blue-600"
              @click="$router.push('/super-admin/audit-logs')"
            >
              Chi tiết
            </BaseButton>
          </div>

          <div
            class="flex-1 overflow-y-auto p-5"
            style="max-height: 400px"
            v-loading="auditLogStore.isLoading"
          >
            <div
              v-if="recentLogs.length === 0 && !auditLogStore.isLoading"
              class="text-center py-12 text-slate-400 text-sm"
            >
              Không có hoạt động nào gần đây.
            </div>

            <div
              v-for="(log, index) in recentLogs"
              :key="index"
              class="mb-4 pb-4 border-b border-slate-100 last:border-0 last:pb-0"
            >
              <div class="flex justify-between items-start mb-1.5">
                <span class="text-[13px] font-bold text-slate-800">{{
                  log.actorEmail || "Hệ thống"
                }}</span>
                <span
                  class="text-[10px] font-medium text-slate-500 bg-slate-100 px-2 py-0.5 rounded"
                  >{{ formatTime(log.createdAt) }}</span
                >
              </div>
              <div class="flex items-center gap-2 mt-1">
                <BaseBadge
                  :variant="getActionColor(log.action)"
                  class="text-[9px] px-1.5 py-0"
                  >{{ log.action }}</BaseBadge
                >
                <span
                  class="text-xs font-mono text-slate-500 truncate max-w-[180px]"
                  :title="log.targetEntity"
                  >{{ log.targetEntity || "N/A" }}</span
                >
              </div>
            </div>
          </div>
        </BaseCard>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, computed } from "vue";
import { formatCurrency } from "@/shared/utils/format";
import {
  Users,
  CircleDollarSign,
  Gift,
  TrendingUp,
  Activity,
  Monitor,
  Trophy,
} from "lucide-vue-next";

// Import các Store đã được chia nhỏ của bạn
import { useAdminIamStore } from "@/modules/system_governance/stores/admin-iam.store";
import { useReferralStore } from "@/modules/system_governance/stores/referral.store";
import { useAuditLogStore } from "@/modules/system_governance/stores/audit-log.store";

// Shared Components
import BaseCard from "@/shared/components/base/BaseCard.vue";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseBadge from "@/shared/components/base/BaseBadge.vue";

// Khởi tạo 3 stores
const adminStore = useAdminIamStore();
const referralStore = useReferralStore();
const auditLogStore = useAuditLogStore();

const currentDate = computed(() => {
  return new Date().toLocaleDateString("vi-VN", {
    weekday: "long",
    year: "numeric",
    month: "long",
    day: "numeric",
  });
});

// Trích xuất log từ auditLogStore
const recentLogs = computed(() => {
  const logs = auditLogStore.auditLogs;
  return logs.slice(0, 6);
});

// GỌI API KHI COMPONENT LOAD LÊN
onMounted(() => {
  // 1. Lấy tổng admin (Từ Admin IAM Store)
  adminStore.fetchAdmins(1, 1, "");

  // 2. Lấy dữ liệu Doanh thu, Tỷ lệ chuyển đổi & Top Referrers (Từ Referral Store)
  // Trong file referral.store.ts, bạn đã gộp 3 API này vào hàm fetchDashboardStats()
  referralStore.fetchDashboardStats();

  // 3. Lấy Audit Logs (Từ Audit Log Store)
  auditLogStore.fetchAuditLogs({ page: 1, limit: 6 });
});

// --- UTILS FORMAT UI ---
const getRankColor = (rank: number) => {
  if (rank === 1) return "text-amber-500 text-[16px]";
  if (rank === 2) return "text-slate-400 text-[15px]";
  if (rank === 3) return "text-orange-400 text-[14px]";
  return "text-slate-400 text-[13px]";
};

const formatTime = (isoStr: string) => {
  if (!isoStr) return "";
  const d = new Date(isoStr);
  return `${d.getHours().toString().padStart(2, "0")}:${d.getMinutes().toString().padStart(2, "0")} - ${d.getDate()}/${d.getMonth() + 1}`;
};

const getActionColor = (action: string) => {
  if (!action) return "secondary";
  if (action.includes("CREATE")) return "success";
  if (action.includes("UPDATE")) return "warning";
  if (action.includes("DELETE") || action.includes("REVOKE"))
    return "destructive";
  return "primary";
};
</script>
