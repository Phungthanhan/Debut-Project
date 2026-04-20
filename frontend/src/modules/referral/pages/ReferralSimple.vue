<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useReferralStore } from '../stores/referral.service';
import { storeToRefs } from 'pinia';
import { Copy, Check, Gift, Users, Loader2, Clock, Info } from 'lucide-vue-next';

const referralStore = useReferralStore();
const { dashboardData, isLoading } = storeToRefs(referralStore);
const { fetchDashboard } = referralStore;

const isCopied = ref(false);

const copyCode = () => {
  if (dashboardData.value?.myCode) {
    navigator.clipboard.writeText(dashboardData.value.myCode);
    isCopied.value = true;
    setTimeout(() => isCopied.value = false, 2000);
  }
};

const formatMoney = (v: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v);
const formatDate = (d: string) => new Date(d).toLocaleDateString('vi-VN');

onMounted(() => {
  fetchDashboard();
});
</script>
<template>
  <div class="max-w-4xl mx-auto p-4 py-10 min-h-screen">
    
    <div v-if="isLoading" class="flex justify-center py-32"><Loader2 class="animate-spin w-10 h-10 text-blue-600" /></div>
        
    <div v-else class="space-y-8">
      
      <div class="relative bg-gradient-to-r from-blue-600 to-indigo-700 rounded-[2rem] p-8 md:p-12 text-white shadow-2xl shadow-blue-900/20 overflow-hidden">
        <div class="absolute -left-6 top-1/2 -translate-y-1/2 w-12 h-12 bg-gray-50 rounded-full"></div>
        <div class="absolute -right-6 top-1/2 -translate-y-1/2 w-12 h-12 bg-gray-50 rounded-full"></div>
        <div class="absolute left-0 right-0 top-1/2 border-t-2 border-dashed border-white/20"></div>

        <div class="relative z-10 flex flex-col md:flex-row items-center justify-between gap-10">
          <div class="text-center md:text-left flex-1 pb-8 md:pb-0 md:pr-10">
            <div class="inline-block px-3 py-1 bg-white/20 rounded-full text-xs font-black tracking-widest uppercase mb-4 backdrop-blur-sm">Chương trình đối tác</div>
            <h1 class="text-3xl md:text-4xl font-black leading-tight mb-3">Mời bạn cùng học,<br>Nhận quà đầy túi!</h1>
            <p class="text-blue-100 font-medium">Chia sẻ mã định danh của bạn. Khi bạn bè nhập mã, họ được giảm giá, bạn nhận tiền mặt vào ví.</p>
          </div>
          
          <div class="flex-shrink-0 bg-white p-6 rounded-3xl text-center shadow-xl transform rotate-2 hover:rotate-0 transition-transform duration-300 w-full md:w-auto">
            <p class="text-xs font-black text-gray-400 uppercase tracking-widest mb-2">Mã của bạn</p>
            <p class="text-3xl font-mono font-black text-indigo-700 tracking-wider mb-4 border-2 border-indigo-100 border-dashed py-3 px-6 rounded-2xl bg-indigo-50/50">
              {{ dashboardData?.myCode }}
            </p>
            <button @click="copyCode" class="w-full py-4 rounded-xl font-black text-sm uppercase tracking-widest transition-all flex items-center justify-center gap-2" :class="isCopied ? 'bg-emerald-500 text-white shadow-lg shadow-emerald-500/30' : 'bg-indigo-600 text-white hover:bg-indigo-700 shadow-lg shadow-indigo-600/30'">
              <component :is="isCopied ? Check : Copy" class="w-5 h-5" />
              {{ isCopied ? 'Đã sao chép vào bộ nhớ' : 'Chạm để Copy' }}
            </button>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-3xl p-3 border border-gray-100 shadow-sm flex flex-wrap md:flex-nowrap gap-2">
        <div class="flex-1 bg-gray-50/80 rounded-2xl p-4 flex items-center gap-4">
          <div class="w-12 h-12 rounded-full bg-white shadow-sm flex items-center justify-center text-gray-500"><Users class="w-5 h-5"/></div>
          <div>
            <p class="text-xs font-bold text-gray-400 uppercase">Đã mời</p>
            <p class="text-xl font-black text-gray-800">{{ dashboardData?.totalInvited || 0 }} <span class="text-sm font-medium">bạn</span></p>
          </div>
        </div>
        <div class="flex-1 bg-amber-50/50 rounded-2xl p-4 flex items-center gap-4 border border-amber-100/50">
          <div class="w-12 h-12 rounded-full bg-white shadow-sm flex items-center justify-center text-amber-500"><Clock class="w-5 h-5"/></div>
          <div>
            <p class="text-xs font-bold text-amber-600/70 uppercase">Tiền đang về</p>
            <p class="text-xl font-black text-amber-600">{{ formatMoney(dashboardData?.pendingAmount || 0) }}</p>
          </div>
        </div>
        <div class="flex-1 bg-emerald-50/50 rounded-2xl p-4 flex items-center gap-4 border border-emerald-100/50">
          <div class="w-12 h-12 rounded-full bg-emerald-500 shadow-md shadow-emerald-500/20 flex items-center justify-center text-white"><Gift class="w-5 h-5"/></div>
          <div>
            <p class="text-xs font-bold text-emerald-600/70 uppercase">Tiền đã vào ví</p>
            <p class="text-xl font-black text-emerald-700">{{ formatMoney(dashboardData?.totalEarned || 0) }}</p>
          </div>
        </div>
      </div>

      <div class="mt-10">
        <h3 class="text-lg font-black text-gray-800 mb-6 px-2">Nhật ký mời bạn bè</h3>
        
        <div v-if="!dashboardData?.recentLeads?.length" class="text-center py-16 bg-white rounded-3xl border border-gray-100 border-dashed">
          <Gift class="w-12 h-12 mx-auto text-gray-300 mb-4" />
          <p class="font-bold text-gray-600">Bạn chưa mời ai cả.</p>
          <p class="text-sm text-gray-400 mt-1">Gửi mã cho bạn bè ngay để điền vào khoảng trống này nhé!</p>
        </div>

        <div v-else class="space-y-4">
          <div v-for="lead in dashboardData.recentLeads" :key="lead.studentId" class="bg-white p-4 rounded-2xl border border-gray-100 shadow-[0_2px_10px_rgb(0,0,0,0.02)] flex items-center gap-4 hover:-translate-y-1 transition-transform">
            
            <div class="w-12 h-12 shrink-0 rounded-xl flex items-center justify-center"
                 :class="{'bg-emerald-100 text-emerald-600': lead.leadStatus.includes('ĐÃ NHẬN THƯỞNG'), 'bg-orange-100 text-orange-500': lead.leadStatus.includes('CHỜ HỌC XONG'), 'bg-gray-100 text-gray-400': !lead.leadStatus.includes('ĐÃ NHẬN THƯỞNG') && !lead.leadStatus.includes('CHỜ HỌC XONG')}">
              <CheckCircle2 v-if="lead.leadStatus.includes('ĐÃ NHẬN THƯỞNG')" class="w-6 h-6" />
              <Clock v-else-if="lead.leadStatus.includes('CHỜ HỌC XONG')" class="w-6 h-6" />
              <XCircle v-else class="w-6 h-6" />
            </div>

            <div class="flex-1">
              <p class="text-sm font-medium text-gray-600">Bạn <strong class="text-gray-900">{{ lead.studentName }}</strong> đã dùng mã mua lớp <strong class="text-gray-900">{{ lead.classTitle }}</strong></p>
              <p class="text-xs text-gray-400 mt-0.5">{{ formatDate(lead.createdAt) }} • <span class="font-bold" :class="{'text-emerald-500': lead.leadStatus.includes('ĐÃ NHẬN THƯỞNG'), 'text-orange-400': lead.leadStatus.includes('CHỜ HỌC XONG')}">{{ lead.leadStatus }}</span></p>
            </div>

            <div class="shrink-0 text-right">
              <div class="text-lg font-black" :class="lead.leadStatus.includes('HỦY') ? 'text-gray-300 line-through' : 'text-indigo-600'">
                + {{ formatMoney(lead.amount) }}
              </div>
            </div>
            
          </div>
        </div>
      </div>

    </div>
  </div>
</template>