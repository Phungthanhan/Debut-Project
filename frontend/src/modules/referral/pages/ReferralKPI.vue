<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ReferralAPI, type ReferralDashboardData } from '../services/referral.api';
import { TrendingUp, Users, Calendar, CheckCircle2, Loader2, Copy, Check } from 'lucide-vue-next';

const data = ref<ReferralDashboardData | null>(null);
const isLoading = ref(true);
const isCopied = ref(false);

const formatDate = (d: string) => new Date(d).toLocaleDateString('vi-VN');

const copyCode = () => {
  if (data.value?.myCode) {
    navigator.clipboard.writeText(data.value.myCode);
    isCopied.value = true;
    setTimeout(() => isCopied.value = false, 2000);
  }
};

onMounted(async () => {
  isLoading.value = true;
  try {
    const res: any = await ReferralAPI.getDashboard();
    data.value = res.result;
  } finally { 
    isLoading.value = false; 
  }
});
</script>

<template>
  <div class="p-6">
    <div class="mb-6 flex justify-between items-end">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">Hiệu quả giới thiệu (KPI)</h1>
        <p class="text-sm text-gray-500">Thống kê số lượng học viên bạn đã giới thiệu thành công.</p>
      </div>
      
      <div v-if="data?.myCode" class="flex items-center gap-2 bg-white px-3 py-1.5 rounded-lg border border-gray-200 shadow-sm">
        <span class="text-xs text-gray-400 font-bold uppercase">Mã của bạn:</span>
        <span class="font-mono font-bold text-blue-600">{{ data.myCode }}</span>
        <button @click="copyCode" class="text-gray-400 hover:text-blue-600 transition">
          <component :is="isCopied ? Check : Copy" class="w-4 h-4" />
        </button>
      </div>
    </div>

    <div v-if="isLoading" class="flex justify-center h-64 items-center"><Loader2 class="animate-spin w-8 h-8 text-primary"/></div>

    <div v-else class="space-y-6">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        
        <div class="bg-white p-5 rounded-xl border border-purple-100 shadow-sm flex items-center justify-between">
          <div>
            <p class="text-xs font-bold text-purple-500 uppercase tracking-wide">Tháng này</p>
            <h3 class="text-3xl font-bold text-gray-800 mt-1">{{ data?.monthlyUsage || 0 }}</h3>
            <p class="text-xs text-gray-400 mt-1">Lượt đăng ký mới</p>
          </div>
          <div class="p-3 bg-purple-50 text-purple-600 rounded-full"><Calendar class="w-6 h-6"/></div>
        </div>

        <div class="bg-white p-5 rounded-xl border border-blue-100 shadow-sm flex items-center justify-between">
          <div>
            <p class="text-xs font-bold text-blue-500 uppercase tracking-wide">Tổng tích lũy</p>
            <h3 class="text-3xl font-bold text-gray-800 mt-1">{{ data?.totalInvited || 0 }}</h3>
            <p class="text-xs text-gray-400 mt-1">Học viên đã giới thiệu</p>
          </div>
          <div class="p-3 bg-blue-50 text-blue-600 rounded-full"><Users class="w-6 h-6"/></div>
        </div>

        <div class="bg-white p-5 rounded-xl border border-green-100 shadow-sm flex items-center justify-between">
          <div>
            <p class="text-xs font-bold text-green-600 uppercase tracking-wide">Trạng thái</p>
            <h3 class="text-lg font-bold text-gray-800 mt-2 flex items-center gap-2">
              <CheckCircle2 class="w-5 h-5 text-green-500" /> Hoạt động
            </h3>
          </div>
          <div class="p-3 bg-green-50 text-green-600 rounded-full"><TrendingUp class="w-6 h-6"/></div>
        </div>
      </div>

      <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
        <div class="px-6 py-4 border-b border-gray-100 bg-gray-50/50">
          <h3 class="font-bold text-gray-700 text-sm uppercase">Danh sách học viên gần đây</h3>
        </div>
        <table class="w-full text-sm text-left">
          <thead class="text-xs text-gray-500 uppercase bg-gray-50 border-b">
            <tr>
              <th class="px-6 py-3">Học viên</th>
              <th class="px-6 py-3">Lớp học đăng ký</th>
              <th class="px-6 py-3">Ngày ghi nhận</th>
              <th class="px-6 py-3 text-center">Trạng thái</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="lead in data?.recentLeads" :key="lead.studentId" class="border-b last:border-0 hover:bg-gray-50 transition">
              <td class="px-6 py-4 font-medium text-gray-900">{{ lead.studentName }}</td>
              <td class="px-6 py-4 text-gray-500">{{ lead.classTitle }}</td>
              <td class="px-6 py-4 text-gray-500">{{ formatDate(lead.createdAt) }}</td>
              <td class="px-6 py-4 text-center">
                <span class="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wide border" 
                  :class="{
                    'bg-green-50 text-green-700 border-green-200': lead.leadStatus === 'PAID',
                    'bg-yellow-50 text-yellow-700 border-yellow-200': lead.leadStatus === 'PENDING',
                    'bg-red-50 text-red-700 border-red-200': lead.leadStatus === 'CANCELLED'
                  }">
                  {{ lead.leadStatus === 'PAID' ? 'Thành công' : (lead.leadStatus === 'PENDING' ? 'Chờ xử lý' : 'Đã hủy') }}
                </span>
              </td>
            </tr>
            <tr v-if="!data?.recentLeads.length">
              <td colspan="4" class="px-6 py-10 text-center text-gray-400">
                Chưa có dữ liệu giới thiệu nào trong tháng này.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>