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
  <div class="container mx-auto px-4 py-8 max-w-4xl">
    <div v-if="isLoading" class="flex justify-center py-20">
      <Loader2 class="animate-spin w-10 h-10 text-blue-500" />
    </div>
        
    <div v-else class="space-y-6">
      <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div class="bg-gradient-to-r from-blue-600 to-indigo-700 p-8 text-white text-center relative overflow-hidden">
          <div class="relative z-10">
            <h1 class="text-2xl md:text-3xl font-extrabold mb-2">Giới thiệu bạn bè - Nhận quà liền tay</h1>
            <p class="text-blue-100 text-sm md:text-base max-w-xl mx-auto">
              Nhận ngay tiền mặt vào Ví tín dụng cho mỗi lượt bạn bè đăng ký khóa học thành công qua mã giới thiệu của bạn.
            </p>
          </div>
        </div>

        <div class="p-6 bg-blue-50/50 border-b border-gray-100">
          <h3 class="text-sm font-bold text-blue-800 mb-4 flex items-center gap-2">
            <Info class="w-4 h-4" /> Cách thức hoạt động:
          </h3>
          <div class="grid grid-cols-1 md:grid-cols-3 gap-4 text-sm">
            <div class="bg-white p-4 rounded-xl shadow-sm border border-blue-100">
              <span class="bg-blue-100 text-blue-700 font-bold px-2 py-1 rounded text-xs mr-2">Bước 1</span>
              <span class="text-gray-600">Copy mã giới thiệu và gửi cho bạn bè.</span>
            </div>
            <div class="bg-white p-4 rounded-xl shadow-sm border border-blue-100">
              <span class="bg-blue-100 text-blue-700 font-bold px-2 py-1 rounded text-xs mr-2">Bước 2</span>
              <span class="text-gray-600">Bạn bè nhập mã lúc thanh toán để được giảm giá.</span>
            </div>
            <div class="bg-white p-4 rounded-xl shadow-sm border border-blue-100">
              <span class="bg-blue-100 text-blue-700 font-bold px-2 py-1 rounded text-xs mr-2">Bước 3</span>
              <span class="text-gray-600">Bạn nhận tiền vào ví (Chờ đối soát 7 ngày).</span>
            </div>
          </div>
        </div>

        <div class="p-6 sm:p-8">
          <div class="flex flex-col md:flex-row items-center justify-between gap-6 bg-gray-50 border border-gray-200 rounded-2xl p-6 mb-8">
            <div class="text-center md:text-left">
              <p class="text-xs font-bold text-gray-500 uppercase tracking-widest mb-2">Mã giới thiệu của bạn</p>
              <p class="text-4xl font-mono font-black text-indigo-700 tracking-widest bg-white px-4 py-2 rounded-lg border border-indigo-100 shadow-sm">
                {{ dashboardData?.myCode }}
              </p>
            </div>
            <button 
              @click="copyCode"
              class="px-8 py-4 rounded-xl font-bold transition-all flex items-center gap-2 shadow-md text-base w-full md:w-auto justify-center"
              :class="isCopied ? 'bg-green-500 text-white hover:bg-green-600' : 'bg-indigo-600 text-white hover:bg-indigo-700'"
            >
              <component :is="isCopied ? Check : Copy" class="w-5 h-5" />
              {{ isCopied ? 'Đã sao chép!' : 'Sao chép mã' }}
            </button>
          </div>

          <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div class="p-5 rounded-2xl border border-gray-100 bg-white shadow-sm flex items-center gap-4">
              <div class="p-3 bg-blue-50 text-blue-600 rounded-full"><Users class="w-6 h-6" /></div>
              <div>
                <p class="text-[10px] text-gray-500 uppercase font-bold">Đã giới thiệu</p>
                <p class="text-2xl font-bold text-gray-800">{{ dashboardData?.totalInvited || 0 }} <span class="text-sm font-normal text-gray-500">người</span></p>
              </div>
            </div>
            
            <div class="p-5 rounded-2xl border border-orange-100 bg-orange-50/50 shadow-sm flex items-center gap-4">
              <div class="p-3 bg-orange-100 text-orange-600 rounded-full"><Clock class="w-6 h-6" /></div>
              <div>
                <p class="text-[10px] text-orange-600 uppercase font-bold">Đang chờ duyệt</p>
                <p class="text-2xl font-bold text-orange-700">{{ formatMoney(dashboardData?.pendingAmount || 0) }}</p>
              </div>
            </div>

            <div class="p-5 rounded-2xl border border-green-100 bg-green-50/50 shadow-sm flex items-center gap-4">
              <div class="p-3 bg-green-100 text-green-600 rounded-full"><Gift class="w-6 h-6" /></div>
              <div>
                <p class="text-[10px] text-green-600 uppercase font-bold">Tiền đã nhận</p>
                <p class="text-2xl font-bold text-green-700">{{ formatMoney(dashboardData?.totalEarned || 0) }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div class="px-6 py-5 border-b border-gray-100 flex justify-between items-center bg-gray-50/30">
          <h3 class="font-bold text-gray-800">Lịch sử giới thiệu</h3>
          <span class="text-xs text-gray-500 font-medium">Chỉ hiển thị 5 giao dịch gần nhất</span>
        </div>
        
        <div class="overflow-x-auto">
          <table class="w-full text-sm text-left">
            <thead class="text-xs text-gray-500 uppercase bg-gray-50/80 border-b">
              <tr>
                <th class="px-6 py-4">Bạn bè</th>
                <th class="px-6 py-4">Khóa học</th>
                <th class="px-6 py-4">Ngày nhận</th>
                <th class="px-6 py-4 text-right">Trạng thái</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="lead in dashboardData?.recentLeads" :key="lead.studentId" class="border-b last:border-0 hover:bg-gray-50/50 transition">
                <td class="px-6 py-4 font-medium text-gray-900 flex items-center gap-2">
                  <div class="w-8 h-8 rounded-full bg-blue-100 text-blue-600 flex items-center justify-center font-bold text-xs">
                    {{ lead.studentName.charAt(0).toUpperCase() }}
                  </div>
                  {{ lead.studentName }}
                </td>
                <td class="px-6 py-4 text-gray-500">{{ lead.classTitle }}</td>
                <td class="px-6 py-4 text-gray-500">{{ formatDate(lead.createdAt) }}</td>
                <td class="px-6 py-4 text-right">
                  <span class="px-3 py-1.5 rounded-md text-[11px] font-bold uppercase tracking-wide border" 
                    :class="{
                      'bg-green-50 text-green-700 border-green-200': lead.leadStatus === 'PAID',
                      'bg-orange-50 text-orange-700 border-orange-200': lead.leadStatus === 'PENDING',
                      'bg-red-50 text-red-700 border-red-200': lead.leadStatus === 'CANCELLED'
                    }">
                    {{ lead.leadStatus === 'PAID' ? 'Thành công' : (lead.leadStatus === 'PENDING' ? 'Chờ đối soát' : 'Đã hủy') }}
                  </span>
                </td>
              </tr>
              <tr v-if="!dashboardData?.recentLeads?.length">
                <td colspan="4" class="px-6 py-12 text-center text-gray-400">
                  <div class="flex flex-col items-center justify-center">
                    <Users class="w-12 h-12 mb-3 text-gray-200" />
                    <p>Bạn chưa giới thiệu thành công người bạn nào.</p>
                    <p class="text-xs mt-1">Hãy copy mã và chia sẻ ngay nhé!</p>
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