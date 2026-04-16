// frontend/src/modules/referral/pages/ReferralKPI.vue
<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useReferralStore } from '../stores/referral.service';
import { storeToRefs } from 'pinia';
import { TrendingUp, Users, Calendar, CheckCircle2, Loader2, Copy, Check, Award, DollarSign } from 'lucide-vue-next';

const props = defineProps<{ mode: 'MONEY' | 'POINTS' }>();
const referralStore = useReferralStore();
const { dashboardData, isLoading } = storeToRefs(referralStore);
const { fetchDashboard } = referralStore;

const isCopied = ref(false);

const formatDate = (d: string) => new Date(d).toLocaleDateString('vi-VN');

// Tự động định dạng: Nếu mode POINTS thì thêm chữ 'pt', nếu MONEY thì format tiền VNĐ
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

onMounted(() => {
  fetchDashboard();
});
</script>

<template>
  <div class="p-6 max-w-7xl mx-auto">
    <div class="mb-8 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
          <component :is="props.mode === 'POINTS' ? Award : TrendingUp" class="w-6 h-6 text-indigo-600" />
          Báo cáo Hiệu quả Giới thiệu (KPI)
        </h1>
        <p class="text-sm text-gray-500 mt-1">
          {{ props.mode === 'POINTS' ? 'Theo dõi điểm uy tín tích lũy từ việc giới thiệu học viên.' : 'Thống kê hoa hồng và số lượng học viên bạn đã mang về.' }}
        </p>
      </div>
      
      <div v-if="dashboardData?.myCode" 
           class="flex items-center gap-3 bg-white px-4 py-2 rounded-xl border border-indigo-100 shadow-sm cursor-pointer hover:border-indigo-300 hover:shadow-md transition-all" 
           @click="copyCode">
        <div class="flex flex-col">
          <span class="text-[10px] text-gray-400 font-bold uppercase tracking-wider">Mã giới thiệu</span>
          <span class="font-mono font-bold text-indigo-700 text-lg leading-none">{{ dashboardData.myCode }}</span>
        </div>
        <div class="w-8 h-8 rounded-full flex items-center justify-center" :class="isCopied ? 'bg-green-100 text-green-600' : 'bg-indigo-50 text-indigo-500'">
          <component :is="isCopied ? Check : Copy" class="w-4 h-4" />
        </div>
      </div>
    </div>

    <div v-if="isLoading" class="flex justify-center h-64 items-center">
      <Loader2 class="animate-spin w-8 h-8 text-indigo-600"/>
    </div>

    <div v-else class="space-y-6">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div class="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm flex items-center justify-between">
          <div>
            <p class="text-xs font-bold text-gray-400 uppercase tracking-wide mb-1">Tháng này</p>
            <h3 class="text-3xl font-black text-gray-800">{{ dashboardData?.monthlyUsage || 0 }}</h3>
            <p class="text-xs text-gray-500 mt-1 font-medium">Lượt sử dụng mã</p>
          </div>
          <div class="w-14 h-14 bg-blue-50 text-blue-600 rounded-2xl flex items-center justify-center rotate-3"><Calendar class="w-7 h-7"/></div>
        </div>

        <div class="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm flex items-center justify-between">
          <div>
            <p class="text-xs font-bold text-gray-400 uppercase tracking-wide mb-1">
              {{ props.mode === 'POINTS' ? 'Tổng Điểm Uy Tín' : 'Tổng Hoa Hồng' }}
            </p>
            <h3 class="text-3xl font-black" :class="props.mode === 'POINTS' ? 'text-indigo-600' : 'text-green-600'">
               {{ formatReward(dashboardData?.totalEarned || 0) }}
            </h3>
            <p class="text-xs text-gray-500 mt-1 font-medium">
               Toàn thời gian
            </p>
          </div>
          <div class="w-14 h-14 rounded-2xl flex items-center justify-center -rotate-3" :class="props.mode === 'POINTS' ? 'bg-indigo-50 text-indigo-600' : 'bg-green-50 text-green-600'">
            <component :is="props.mode === 'POINTS' ? Award : DollarSign" class="w-7 h-7"/>
          </div>
        </div>

        <div class="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm flex items-center justify-between">
          <div>
            <p class="text-xs font-bold text-gray-400 uppercase tracking-wide mb-1">Đã chuyển đổi</p>
            <h3 class="text-3xl font-black text-gray-800">{{ dashboardData?.totalInvited || 0 }}</h3>
            <div class="text-xs font-bold mt-1 flex items-center gap-1 text-green-600">
              <CheckCircle2 class="w-3 h-3" /> Mã đang hoạt động
            </div>
          </div>
          <div class="w-14 h-14 bg-purple-50 text-purple-600 rounded-2xl flex items-center justify-center rotate-3"><Users class="w-7 h-7"/></div>
        </div>
      </div>

      <div class="bg-white rounded-2xl border border-gray-200 shadow-sm overflow-hidden">
        <div class="px-6 py-5 border-b border-gray-100 bg-gray-50/50 flex justify-between items-center">
          <h3 class="font-bold text-gray-800 text-sm uppercase tracking-wide">Chi tiết khách hàng (Leads)</h3>
          <span class="text-xs font-medium text-gray-500 bg-white px-2 py-1 rounded border border-gray-200 shadow-sm">Real-time</span>
        </div>
        
        <div class="overflow-x-auto">
          <table class="w-full text-sm text-left">
            <thead class="text-xs text-gray-500 uppercase bg-white border-b">
              <tr>
                <th class="px-6 py-4 font-bold">Học viên</th>
                <th class="px-6 py-4 font-bold">Dịch vụ / Khóa học</th>
                <th class="px-6 py-4 font-bold">Ngày ghi nhận</th>
                <th class="px-6 py-4 font-bold text-right">{{ props.mode === 'POINTS' ? 'Điểm thưởng' : 'Hoa hồng' }}</th>
                <th class="px-6 py-4 font-bold text-center">Trạng thái</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="lead in dashboardData?.recentLeads" :key="lead.studentId" class="border-b last:border-0 hover:bg-gray-50/80 transition-colors">
                <td class="px-6 py-4 font-bold text-gray-800">{{ lead.studentName }}</td>
                <td class="px-6 py-4 text-gray-500">{{ lead.classTitle }}</td>
                <td class="px-6 py-4 text-gray-500">{{ formatDate(lead.createdAt) }}</td>
                <td class="px-6 py-4 text-right font-bold" :class="props.mode === 'POINTS' ? 'text-indigo-600' : 'text-green-600'">
                  {{ formatReward(lead.amount) }} 
                </td>
                <td class="px-6 py-4 text-center">
                  <span class="px-3 py-1.5 rounded-lg text-[10px] font-black uppercase tracking-wider" 
                    :class="{
                      'bg-green-100 text-green-700': lead.leadStatus === 'PAID',
                      'bg-yellow-100 text-yellow-700': lead.leadStatus === 'PENDING',
                      'bg-red-100 text-red-700': lead.leadStatus === 'CANCELLED'
                    }">
                    {{ lead.leadStatus === 'PAID' ? 'Thành công' : (lead.leadStatus === 'PENDING' ? 'Đang xử lý' : 'Thất bại') }}
                  </span>
                </td>
              </tr>
              <tr v-if="!dashboardData?.recentLeads?.length">
                <td colspan="5" class="px-6 py-16 text-center text-gray-400">
                  <div class="flex flex-col items-center justify-center">
                    <Users class="w-12 h-12 mb-3 text-gray-200" />
                    <p class="font-medium">Chưa có dữ liệu chuyển đổi.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>