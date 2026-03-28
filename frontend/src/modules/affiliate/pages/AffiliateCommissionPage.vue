<template>
  <div class="p-4 md:p-6 bg-gray-50 min-h-screen">
    
    <div class="mb-8">
      <h1 class="text-2xl font-bold text-gray-800 mb-4">Ví thu nhập 💳</h1>
      
      <div class="bg-gradient-to-r from-gray-800 to-gray-900 rounded-2xl p-6 text-white shadow-xl relative overflow-hidden max-w-md">
        <div class="absolute top-0 right-0 w-32 h-32 bg-white opacity-5 rounded-full -mr-10 -mt-10"></div>
        <div class="absolute bottom-0 right-10 w-24 h-24 bg-white opacity-5 rounded-full -mb-10"></div>
        
        <div class="relative z-10">
          <p class="text-gray-400 text-sm mb-1">Tổng hoa hồng đã nhận (VND)</p>
          <h2 class="text-4xl font-extrabold tracking-wider mb-6">
            {{ formatCurrency(commissionStore.totalSettledAmount) }}
          </h2>
          
          <div class="flex justify-between items-end">
            <div>
              <p class="text-xs text-gray-400">Trạng thái ví</p>
              <p class="text-sm font-medium text-green-400 flex items-center mt-1">
                <el-icon class="mr-1"><CircleCheckFilled /></el-icon> Đang hoạt động
              </p>
            </div>
            <el-button type="primary" plain class="!bg-white/10 !text-white !border-white/20 font-bold hover:!bg-white/20">
              Rút tiền
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden max-w-3xl">
      <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50/50">
        <h3 class="font-bold text-gray-800">Lịch sử giao dịch</h3>
        <el-button size="small" :icon="Refresh" circle @click="commissionStore.fetchHistory" :loading="commissionStore.loading" />
      </div>

      <div v-loading="commissionStore.loading" class="min-h-[300px]">
        
        <div v-if="commissionStore.history.length === 0 && !commissionStore.loading" class="py-12 text-center">
          <el-empty description="Chưa có phát sinh giao dịch nào" :image-size="100" />
        </div>

        <div class="divide-y divide-gray-50">
          <div 
            v-for="(tx, index) in commissionStore.history" 
            :key="index"
            class="px-6 py-4 flex items-center justify-between hover:bg-gray-50 transition-colors"
          >
            <div class="flex items-center gap-4">
              <div 
                class="w-10 h-10 rounded-full flex items-center justify-center shrink-0"
                :class="tx.status === 'SETTLED' ? 'bg-green-100 text-green-600' : 'bg-yellow-100 text-yellow-600'"
              >
                <el-icon class="text-xl" v-if="tx.status === 'SETTLED'"><Money /></el-icon>
                <el-icon class="text-xl" v-else><Clock /></el-icon>
              </div>
              
              <div>
                <p class="font-bold text-gray-800 text-sm mb-1">
                  Hoa hồng đơn hàng #{{ tx.order_id }}
                </p>
                <p class="text-xs text-gray-500">
                  Phát sinh từ tệp khách hàng F{{ tx.level_from }}
                </p>
              </div>
            </div>

            <div class="text-right">
              <p 
                class="font-bold text-base mb-1"
                :class="tx.status === 'SETTLED' ? 'text-green-600' : 'text-yellow-600'"
              >
                + {{ formatCurrency(tx.net_amount) }}
              </p>
              <el-tag 
                size="small" 
                :type="tx.status === 'SETTLED' ? 'success' : 'warning'"
                effect="plain"
                class="!border-none !px-0"
              >
                {{ tx.status === 'SETTLED' ? 'Đã cộng vào ví' : 'Đang chờ đối soát' }}
              </el-tag>
            </div>
          </div>
        </div>

      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { useAffiliateCommissionStore } from '../stores/affiliate-commission.store';
import { CircleCheckFilled, Money, Clock, Refresh } from '@element-plus/icons-vue';

const commissionStore = useAffiliateCommissionStore();

onMounted(() => {
  commissionStore.fetchHistory();
});

// Hàm format tiền tệ VNĐ, ẩn đi phần lẻ thập phân .00
const formatCurrency = (amount: number) => {
  return new Intl.NumberFormat('vi-VN', { 
    style: 'currency', 
    currency: 'VND',
    maximumFractionDigits: 0 
  }).format(amount);
};
</script>