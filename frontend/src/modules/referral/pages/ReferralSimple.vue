<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ReferralAPI, type ReferralDashboardData } from '../services/referral.api';
import { Copy, Check, Gift, Users, Loader2 } from 'lucide-vue-next';

const data = ref<ReferralDashboardData | null>(null);
const isLoading = ref(true);
const isCopied = ref(false);

const fetchDashboard = async () => {
  isLoading.value = true;
  try {
    const res: any = await ReferralAPI.getDashboard();
    data.value = res.result; 
  } catch (error) {
    console.error(error);
  } finally { 
    isLoading.value = false; 
  }
};

const copyCode = () => {
  if (data.value?.myCode) {
    navigator.clipboard.writeText(data.value.myCode);
    isCopied.value = true;
    setTimeout(() => isCopied.value = false, 2000);
  }
};

const formatMoney = (v: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v);

onMounted(fetchDashboard);
</script>

<template>
  <div class="container mx-auto px-4 py-8 max-w-3xl">
    <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
      <div class="bg-gradient-to-r from-orange-500 to-red-600 p-6 text-white text-center">
        <h1 class="text-xl font-bold">Giới thiệu bạn bè - Nhận quà liền tay</h1>
        <p class="text-white/90 text-sm mt-1">Chia sẻ mã để tích lũy thưởng.</p>
      </div>

      <div class="p-6">
        <div v-if="isLoading" class="flex justify-center py-8"><Loader2 class="animate-spin text-orange-500" /></div>
        
        <div v-else>
          <div class="bg-gray-50 border border-gray-200 rounded-xl p-5 flex flex-col sm:flex-row items-center justify-between gap-4 mb-6">
            <div class="text-center sm:text-left">
              <p class="text-[10px] font-bold text-gray-400 uppercase tracking-widest mb-1">Mã của bạn</p>
              <p class="text-3xl font-mono font-bold text-gray-800 tracking-wider">{{ data?.myCode }}</p>
            </div>
            <button 
              @click="copyCode"
              class="px-5 py-2.5 rounded-lg font-bold transition-all flex items-center gap-2 shadow-sm text-sm"
              :class="isCopied ? 'bg-green-100 text-green-700' : 'bg-white text-orange-600 border border-orange-100 hover:bg-orange-50'"
            >
              <component :is="isCopied ? Check : Copy" class="w-4 h-4" />
              {{ isCopied ? 'Đã chép' : 'Sao chép' }}
            </button>
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div class="p-4 rounded-xl border border-gray-100 text-center">
              <div class="flex justify-center mb-2 text-blue-500"><Users class="w-6 h-6" /></div>
              <p class="text-xs text-gray-500 uppercase font-bold">Đã giới thiệu</p>
              <p class="text-2xl font-bold text-gray-800 mt-1">{{ data?.totalInvited || 0 }}</p>
            </div>
            <div class="p-4 rounded-xl border border-gray-100 text-center">
              <div class="flex justify-center mb-2 text-green-500"><Gift class="w-6 h-6" /></div>
              <p class="text-xs text-gray-500 uppercase font-bold">Tổng thưởng</p>
              <p class="text-2xl font-bold text-green-600 mt-1">{{ formatMoney(data?.totalEarned || 0) }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>