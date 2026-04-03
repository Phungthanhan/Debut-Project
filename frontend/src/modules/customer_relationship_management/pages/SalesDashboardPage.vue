<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50" v-loading="store.isLoading">
    
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">🚀 Chào buổi sáng, Chiến thần!</h1>
        <p class="text-slate-500 font-medium mt-1">Hôm nay là một ngày tuyệt vời để bùng nổ doanh số.</p>
      </div>
      <el-button type="primary" size="large" class="!rounded-xl !bg-slate-800 !border-none font-bold px-6 shadow-md shadow-slate-300" @click="goToKanban">
        Vào Bàn Làm Việc (Kanban) ➔
      </el-button>
    </div>
    <div v-if="store.dashboardData?.kpi?.status === 'PENDING_APPROVAL'" class="bg-orange-50 border border-orange-200 rounded-3xl p-6 shadow-sm flex flex-col xl:flex-row items-start xl:items-center justify-between gap-6 animate-fade-in shrink-0">
      <div class="flex gap-4">
        <div class="text-4xl">⚠️</div>
        <div>
          <h3 class="text-orange-800 font-black text-lg mb-1">Quản lý vừa gửi yêu cầu điều chỉnh Chỉ tiêu (KPI) tháng này!</h3>
          <p class="text-sm font-medium text-orange-700 bg-orange-100/50 p-2 rounded-lg border border-orange-100 inline-block mb-3">
            Lý do: <i>"{{ store.dashboardData.kpi.reviseReason }}"</i>
          </p>
          <div class="flex flex-wrap gap-x-8 gap-y-2 mt-1">
            <div>
              <span class="text-xs font-bold text-orange-400 uppercase tracking-widest block">Chỉ tiêu Cũ</span>
              <span class="text-sm font-bold text-slate-500 line-through">{{ formatCurrency(store.dashboardData.kpi.targetRevenue) }} / {{ store.dashboardData.kpi.targetLeads }} khách</span>
            </div>
            <div>
              <span class="text-xs font-bold text-emerald-500 uppercase tracking-widest block">Chỉ tiêu Mới đề xuất</span>
              <span class="text-lg font-black text-emerald-600">{{ formatCurrency(store.dashboardData.kpi.proposedTargetRevenue) }} / {{ store.dashboardData.kpi.proposedTargetLeads }} khách</span>
            </div>
          </div>
        </div>
      </div>
      <div class="flex gap-3 w-full xl:w-auto shrink-0 mt-4 xl:mt-0">
        <el-button type="danger" plain @click="store.rejectKpiAction(store.dashboardData.kpi.kpiId)" :loading="store.isSubmitting" class="!rounded-xl font-bold flex-1 xl:flex-none !h-12">Từ chối</el-button>
        <el-button type="success" @click="store.approveKpiAction(store.dashboardData.kpi.kpiId)" :loading="store.isSubmitting" class="!rounded-xl !bg-emerald-500 !border-none font-black shadow-lg shadow-emerald-200 text-white flex-1 xl:flex-none !h-12 px-8">
          👍 Chấp nhận Số Mới
        </el-button>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-6" v-if="store.dashboardData?.kpi">
      
      <div class="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm relative overflow-hidden">
        <div class="absolute top-0 right-0 p-4 opacity-10 text-6xl">💰</div>
        <h3 class="text-xs font-black text-slate-400 uppercase tracking-widest mb-4">Tiến độ Doanh thu Tháng</h3>
        
        <div class="flex items-end justify-between mb-2">
          <span class="text-3xl font-black text-emerald-600">{{ formatCurrency(store.dashboardData.kpi.actualRevenue) }}</span>
          <span class="text-sm font-bold text-slate-500 mb-1">/ {{ formatCurrency(store.dashboardData.kpi.targetRevenue) }}</span>
        </div>
        
        <el-progress 
          :percentage="calculatePercent(store.dashboardData.kpi.actualRevenue, store.dashboardData.kpi.targetRevenue)" 
          :stroke-width="14" 
          color="#10b981" 
          :show-text="false" 
          class="mb-2"
        />
        <p class="text-xs font-bold text-slate-500 text-right">
          Đạt <span class="text-emerald-600 font-black">{{ calculatePercent(store.dashboardData.kpi.actualRevenue, store.dashboardData.kpi.targetRevenue) }}%</span> chỉ tiêu
        </p>
      </div>

      <div class="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm relative overflow-hidden">
        <div class="absolute top-0 right-0 p-4 opacity-10 text-6xl">🎯</div>
        <h3 class="text-xs font-black text-slate-400 uppercase tracking-widest mb-4">Tiến độ Khách Chốt Deal</h3>
        
        <div class="flex items-end justify-between mb-2">
          <span class="text-3xl font-black text-indigo-600">{{ store.dashboardData.kpi.actualLeads || 0 }} <span class="text-lg">khách</span></span>
          <span class="text-sm font-bold text-slate-500 mb-1">/ {{ store.dashboardData.kpi.targetLeads || 0 }} khách</span>
        </div>
        
        <el-progress 
          :percentage="calculatePercent(store.dashboardData.kpi.actualLeads, store.dashboardData.kpi.targetLeads)" 
          :stroke-width="14" 
          color="#4f46e5" 
          :show-text="false" 
          class="mb-2"
        />
        <p class="text-xs font-bold text-slate-500 text-right">
          Đạt <span class="text-indigo-600 font-black">{{ calculatePercent(store.dashboardData.kpi.actualLeads, store.dashboardData.kpi.targetLeads) }}%</span> chỉ tiêu
        </p>
      </div>

    </div>
    
    <div v-else class="bg-indigo-50 border border-indigo-100 p-6 rounded-3xl text-center">
      <span class="text-4xl block mb-2">🤷‍♂️</span>
      <p class="font-bold text-indigo-800">Tháng này bạn chưa được giao chỉ tiêu (KPI).</p>
      <p class="text-sm text-indigo-600 mt-1">Hãy liên hệ Quản lý để nhận mục tiêu chiến đấu nhé!</p>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 flex-1 min-h-[400px]">
      
      <div class="bg-white rounded-3xl border border-slate-100 shadow-sm flex flex-col overflow-hidden">
        <div class="p-5 border-b border-slate-100 bg-amber-50/50">
          <h3 class="font-black text-slate-800 flex items-center gap-2 text-lg">
            <span>📅</span> Khách hẹn chốt tuần này
          </h3>
          <p class="text-xs font-medium text-slate-500 mt-1">Nắm bắt ngay để không vuột mất doanh thu</p>
        </div>
        
        <div class="p-5 flex-1 overflow-y-auto custom-scrollbar">
          <div v-if="(store.dashboardData?.upcomingLeads?.length || 0) > 0" class="space-y-4">
            <div 
              v-for="lead in store.dashboardData?.upcomingLeads" :key="lead.leadId"
              class="flex items-center justify-between p-4 rounded-2xl border border-slate-100 hover:border-amber-300 hover:shadow-md transition-all cursor-pointer group"
              @click="openKanbanLead(lead.leadId)"
            >
              <div>
                <p class="font-bold text-slate-800 text-sm group-hover:text-amber-600 transition-colors line-clamp-1" :title="lead.studentName">{{ lead.studentName }}</p>
                <div class="flex items-center gap-3 mt-1">
                  <span class="text-[11px] font-medium text-slate-500">📞 {{ lead.phone }}</span>
                  <span class="text-[11px] font-black text-emerald-600">{{ formatCurrency(lead.expectedRevenue) }}</span>
                </div>
              </div>
              <div class="text-right shrink-0">
                <p class="text-[10px] font-black text-slate-400 uppercase">Dự kiến chốt</p>
                <p class="text-sm font-bold text-amber-600">{{ formatDate(lead.expectedClosingDate) }}</p>
              </div>
            </div>
          </div>
          <el-empty v-else description="Tuần này chưa có lịch hẹn chốt nào." :image-size="80" />
        </div>
      </div>

      <div class="bg-white rounded-3xl border border-slate-100 shadow-sm flex flex-col overflow-hidden">
        <div class="p-5 border-b border-slate-100 bg-rose-50/50">
          <h3 class="font-black text-slate-800 flex items-center gap-2 text-lg">
            <span>⚠️</span> Cảnh báo: Khách đang bị ngâm
          </h3>
          <p class="text-xs font-medium text-rose-500 mt-1">Quá 3 ngày chưa cập nhật trạng thái. Cẩn thận đối thủ cướp!</p>
        </div>
        
        <div class="p-5 flex-1 overflow-y-auto custom-scrollbar">
          <div v-if="(store.dashboardData?.staleLeads?.length || 0) > 0" class="space-y-4">
            <div 
              v-for="lead in store.dashboardData?.staleLeads" :key="lead.leadId"
              class="flex items-center justify-between p-4 rounded-2xl border border-rose-100 bg-rose-50/20 hover:bg-rose-50 transition-all cursor-pointer group"
              @click="openKanbanLead(lead.leadId)"
            >
              <div>
                <p class="font-bold text-slate-800 text-sm group-hover:text-rose-600 line-clamp-1" :title="lead.studentName">{{ lead.studentName }}</p>
                <p class="text-[11px] font-medium text-slate-500 mt-1">Tương tác cuối: {{ formatDateTime(lead.lastInteractionAt) }}</p>
              </div>
              <div class="text-right shrink-0">
                <el-tag type="danger" effect="dark" class="!rounded-lg !font-black !border-none">
                  Bỏ quên {{ lead.daysStale }} ngày
                </el-tag>
              </div>
            </div>
          </div>
          <el-empty v-else description="Tuyệt vời! Bạn đang chăm sóc khách rất sát sao." :image-size="80" />
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCrmSalesDashboardStore } from '../stores/crm-sales-dashboard.store';
import dayjs from 'dayjs';

const router = useRouter();
const store = useCrmSalesDashboardStore();

onMounted(() => {
  store.fetchDashboardData();
});

const goToKanban = () => {
  router.push({ name: 'CrmSmartKanban' }); 
};

const openKanbanLead = (leadId: number) => {
  router.push({ 
    name: 'CrmSmartKanban', 
    query: { openLead: leadId } 
  });
};

// --- UTILS FORMAT ---
const formatCurrency = (value?: number) => {
  if (!value) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

const formatDate = (dateString?: string) => {
  if (!dateString) return 'Chưa có';
  return dayjs(dateString).format('DD/MM/YYYY');
};

const formatDateTime = (dateString?: string) => {
  if (!dateString) return 'Chưa có';
  return dayjs(dateString).format('DD/MM HH:mm');
};

const calculatePercent = (actual?: number, target?: number) => {
  if (!target || target === 0) return 0;
  if (!actual) return 0;
  const p = (actual / target) * 100;
  return p > 100 ? 100 : Math.round(p);
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }
.custom-scrollbar:hover::-webkit-scrollbar-thumb { background: #94a3b8; }
</style>