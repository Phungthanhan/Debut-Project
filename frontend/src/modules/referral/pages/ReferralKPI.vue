// frontend/src/modules/referral/pages/ReferralKPI.vue
<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useReferralStore } from '../stores/referral.service';
import { storeToRefs } from 'pinia';
import { TrendingUp, Users, CheckCircle2, Loader2, Copy, Check, Award, DollarSign, Clock, XCircle, ArrowRight } from 'lucide-vue-next';

const props = defineProps<{ mode: 'MONEY' | 'POINTS' }>();
const referralStore = useReferralStore();
const { dashboardData, isLoading } = storeToRefs(referralStore);
const { fetchDashboard } = referralStore;

const isCopied = ref(false);

const formatReward = (v: number) => {
  if (!v) return props.mode === 'POINTS' ? '0 pt' : '0 đ';
  if (props.mode === 'POINTS') return `+${v} pt`;
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v);
};

const copyCode = () => {
  if (dashboardData.value?.myCode) {
    navigator.clipboard.writeText(dashboardData.value.myCode);
    isCopied.value = true;
    setTimeout(() => isCopied.value = false, 2000);
  }
};

// Tính tỷ lệ chuyển đổi
const conversionRate = computed(() => {
  const total = dashboardData.value?.totalInvited || 0;
  const success = dashboardData.value?.successCount || 0;
  if (total === 0) return 0;
  return Math.round((success / total) * 100);
});

onMounted(() => {
  fetchDashboard();
});
</script>

<template>
  <div class="p-6 max-w-7xl mx-auto min-h-screen">
    
    <div class="flex flex-col lg:flex-row justify-between items-start lg:items-center gap-6 mb-10">
      <div>
        <h1 class="text-3xl font-black text-gray-900 flex items-center gap-3 tracking-tight">
          <div class="p-2 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-xl shadow-lg shadow-indigo-500/30 text-white">
            <component :is="props.mode === 'POINTS' ? Award : TrendingUp" class="w-6 h-6" />
          </div>
          Performance Cockpit
        </h1>
        <p class="text-gray-500 mt-2 font-medium">Trung tâm phân tích hiệu suất và dòng chảy chuyển đổi giới thiệu.</p>
      </div>
      
      <div @click="copyCode" class="relative group cursor-pointer overflow-hidden rounded-2xl bg-white border border-gray-100 shadow-[0_8px_30px_rgb(0,0,0,0.04)] hover:shadow-[0_8px_30px_rgb(79,70,229,0.1)] transition-all duration-300 pl-6 pr-16 py-4 flex items-center gap-6">
        <div class="absolute right-0 top-0 bottom-0 w-12 bg-indigo-50 border-l border-indigo-100 border-dashed flex items-center justify-center group-hover:bg-indigo-600 group-hover:text-white transition-colors text-indigo-400">
          <component :is="isCopied ? Check : Copy" class="w-5 h-5" />
        </div>
        <div>
          <p class="text-[10px] uppercase font-black tracking-widest text-gray-400 mb-1">Mã định danh (Affiliate)</p>
          <p class="font-mono text-2xl font-black text-transparent bg-clip-text bg-gradient-to-r from-indigo-600 to-purple-600">{{ dashboardData?.myCode || '---' }}</p>
        </div>
      </div>
    </div>

    <div v-if="isLoading" class="flex justify-center py-32"><Loader2 class="animate-spin w-10 h-10 text-indigo-600"/></div>

    <div v-else class="space-y-8">
      
      <div class="bg-white rounded-3xl p-8 border border-gray-100 shadow-sm relative overflow-hidden">
        <div class="absolute -right-20 -top-20 w-64 h-64 bg-indigo-50 rounded-full blur-3xl opacity-50"></div>
        <h2 class="text-sm font-bold uppercase tracking-widest text-gray-400 mb-8">Phễu chuyển đổi (Funnel)</h2>
        
        <div class="flex flex-col md:flex-row items-center justify-between gap-4 md:gap-2">
          
          <div class="w-full md:w-1/4 bg-gray-50/50 rounded-2xl p-6 border border-gray-100 relative group hover:border-blue-200 transition-colors">
            <div class="flex justify-between items-start mb-4">
              <div class="p-3 bg-white shadow-sm rounded-xl text-blue-600"><Users class="w-6 h-6"/></div>
              <span class="text-xs font-bold text-gray-400">Bước 1</span>
            </div>
            <p class="text-3xl font-black text-gray-800">{{ dashboardData?.totalInvited || 0 }}</p>
            <p class="text-sm font-medium text-gray-500 mt-1">Tổng khách đổ về</p>
          </div>

          <ArrowRight class="hidden md:block w-8 h-8 text-gray-300" />

          <div class="w-full md:w-1/4 bg-orange-50/30 rounded-2xl p-6 border border-orange-100 relative group hover:border-orange-300 transition-colors">
            <div class="flex justify-between items-start mb-4">
              <div class="p-3 bg-white shadow-sm rounded-xl text-orange-500"><Clock class="w-6 h-6"/></div>
              <span class="text-xs font-bold text-orange-300">Bước 2</span>
            </div>
            <p class="text-3xl font-black text-orange-600">{{ dashboardData?.pendingCount || 0 }}</p>
            <p class="text-sm font-medium text-orange-500/70 mt-1">Đang cày cuốc (Pending)</p>
          </div>

          <ArrowRight class="hidden md:block w-8 h-8 text-gray-300" />

          <div class="w-full md:w-1/4 bg-emerald-50/50 rounded-2xl p-6 border border-emerald-100 relative group hover:border-emerald-300 transition-colors">
            <div class="flex justify-between items-start mb-4">
              <div class="p-3 bg-white shadow-sm rounded-xl text-emerald-600"><CheckCircle2 class="w-6 h-6"/></div>
              <span class="text-xs font-bold text-emerald-400">Đích đến</span>
            </div>
            <div class="flex items-end gap-3">
              <p class="text-3xl font-black text-emerald-700">{{ dashboardData?.successCount || 0 }}</p>
              <p class="text-sm font-bold text-emerald-500 mb-1 pb-0.5">~ {{ conversionRate }}%</p>
            </div>
            <p class="text-sm font-medium text-emerald-600/70 mt-1">Tốt nghiệp (Win)</p>
          </div>
        </div>

        <div class="mt-8 pt-8 border-t border-gray-100 flex flex-col md:flex-row justify-between items-center gap-6">
          <div class="flex items-center gap-4">
             <div class="w-16 h-16 rounded-full bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center text-white shadow-lg shadow-indigo-500/20">
               <component :is="props.mode === 'POINTS' ? Award : DollarSign" class="w-8 h-8" />
             </div>
             <div>
               <p class="text-sm font-bold text-gray-500 mb-1">{{ props.mode === 'POINTS' ? 'Tài sản uy tín (Đã nhận)' : 'Lợi nhuận gộp (Đã nhận)' }}</p>
               <h3 class="text-4xl font-black text-transparent bg-clip-text bg-gradient-to-r from-indigo-600 to-purple-600">
                 {{ formatReward(dashboardData?.totalEarned || 0) }}
               </h3>
             </div>
          </div>
          <div class="bg-gray-900 text-white px-6 py-4 rounded-2xl flex items-center gap-4">
             <div>
               <p class="text-xs font-medium text-gray-400 mb-1">Dòng tiền dự kiến (Tương lai)</p>
               <p class="text-xl font-bold text-emerald-400">+ {{ formatReward(dashboardData?.pendingAmount || 0) }}</p>
             </div>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-3xl shadow-sm border border-gray-100 p-8">
        <div class="flex justify-between items-center mb-8">
          <h2 class="text-lg font-black text-gray-800">Dòng thời gian sự kiện</h2>
          <span class="px-3 py-1 bg-indigo-50 text-indigo-600 text-xs font-bold rounded-full">Real-time Radar</span>
        </div>

        <div v-if="!dashboardData?.recentLeads?.length" class="text-center py-10 opacity-50">
          <Clock class="w-12 h-12 mx-auto mb-3 text-gray-400"/>
          <p class="font-medium text-gray-500">Radar chưa bắt được tín hiệu nào.</p>
        </div>

        <div v-else class="relative border-l-2 border-gray-100 ml-4 space-y-8 pb-4">
          <div v-for="(lead, idx) in dashboardData.recentLeads" :key="idx" class="relative pl-8">
            
            <div class="absolute -left-[9px] top-1 w-4 h-4 rounded-full border-4 border-white"
              :class="{
                'bg-emerald-500 shadow-[0_0_10px_rgba(16,185,129,0.4)]': lead.leadStatus.includes('ĐÃ NHẬN THƯỞNG'),
                'bg-orange-400 shadow-[0_0_10px_rgba(251,146,60,0.4)] animate-pulse': lead.leadStatus.includes('CHỜ HỌC XONG'),
                'bg-red-500': lead.leadStatus.includes('ĐÃ HOÀN TIỀN') || lead.leadStatus.includes('HỦY')
              }">
            </div>

            <div class="bg-gray-50 hover:bg-gray-100/80 transition-colors p-5 rounded-2xl border border-gray-100/50 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
              <div>
                <p class="text-xs font-bold text-gray-400 mb-1">{{ new Date(lead.createdAt).toLocaleString('vi-VN') }}</p>
                <p class="text-base font-bold text-gray-800">
                  <span class="text-indigo-600">{{ lead.studentName || 'Học viên bí ẩn' }}</span> 
                  đã kích hoạt mã qua khóa học 
                  <span class="font-semibold text-gray-600">"{{ lead.classTitle }}"</span>
                </p>
              </div>
              <div class="shrink-0 text-right flex flex-col items-end">
                <span class="text-lg font-black" :class="props.mode === 'POINTS' ? 'text-indigo-600' : 'text-emerald-600'">
                  {{ formatReward(lead.amount) }}
                </span>
                <span class="text-[10px] font-black uppercase tracking-wider px-2 py-1 rounded mt-1"
                  :class="{
                    'bg-emerald-100 text-emerald-700': lead.leadStatus.includes('ĐÃ NHẬN THƯỞNG'),
                    'bg-orange-100 text-orange-700': lead.leadStatus.includes('CHỜ HỌC XONG'),
                    'bg-red-100 text-red-700': lead.leadStatus.includes('ĐÃ HOÀN TIỀN') || lead.leadStatus.includes('HỦY')
                  }">
                  {{ lead.leadStatus }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>