// frontend/src/modules/coaching_group/pages/MatchedCheckoutPage.vue
<template>
  <div class="min-h-screen bg-gray-50 py-10 px-4 sm:px-6 lg:px-8 flex items-center justify-center">
    <div class="max-w-2xl w-full">
      
      <div v-if="!journeyStatus" class="text-center py-20">
        <el-icon class="is-loading text-4xl text-indigo-600 mb-4"><Loading /></el-icon>
        <p class="text-gray-500">Đang tải thông tin lớp học...</p>
      </div>

      <div v-else class="bg-white rounded-3xl shadow-2xl overflow-hidden animate-fade-in border border-gray-100">
        
        <div class="bg-gradient-to-r from-green-500 to-emerald-600 p-8 text-center text-white relative overflow-hidden">
          <div class="absolute -top-10 -right-10 opacity-20 text-9xl">🎉</div>
          <div class="w-20 h-20 bg-white/20 backdrop-blur-md rounded-full flex items-center justify-center mx-auto mb-4 border-2 border-white/40">
            <el-icon class="text-4xl text-white"><Medal /></el-icon>
          </div>
          <h1 class="text-2xl md:text-3xl font-extrabold mb-2">
            AI Đã Ghép Lớp Thành Công!
          </h1>
          <p class="text-green-50 text-sm md:text-base">
            Lớp học được thiết kế dành riêng cho nhóm tính cách của bạn đã sẵn sàng.
          </p>
        </div>

        <div class="p-6 md:p-8">
          <h3 class="font-bold text-gray-800 text-lg mb-4 flex items-center">
            <el-icon class="mr-2 text-indigo-600"><Tickets /></el-icon> Thông tin Lớp & Thanh toán
          </h3>

          <div class="bg-gray-50 rounded-2xl p-6 border border-gray-200 mb-6 space-y-4">
            
            <div class="flex flex-col pb-4 border-b border-gray-200 border-dashed">
              <span class="text-gray-500 text-sm mb-1">Tên Lớp (Phân loại tự động):</span>
              <span class="font-black text-indigo-900 text-lg leading-tight">
                {{ journeyStatus.className || `${journeyStatus.pathwayName} - Buổi ${journeyStatus.targetSessionIndex}` }}
              </span>
            </div>

            <div class="flex justify-between items-center text-sm mt-4">
              <span class="text-gray-500">Tổng học phí Lộ trình:</span>
              <span class="font-medium text-gray-700">{{ formatCurrency(totalPrice) }}</span>
            </div>

            <div v-if="discountAmount > 0" class="flex justify-between items-center text-sm mt-2 text-green-600">
              <span>Đã trừ Khuyến mãi đợt 1:</span>
              <span class="font-medium">- {{ formatCurrency(discountAmount) }}</span>
            </div>

            <div class="flex justify-between items-center text-sm mt-2">
              <span class="text-gray-500">Đã đặt cọc (30%):</span>
              <span class="font-medium text-indigo-600">- {{ formatCurrency(depositAmount) }}</span>
            </div>

            <div class="flex justify-between items-center pt-4 border-t border-gray-200 mt-4">
              <span class="font-bold text-gray-800 text-lg">Cần thanh toán nốt:</span>
              <span class="font-black text-indigo-600 text-2xl">{{ formatCurrency(finalAmount) }}</span>
            </div>
          </div>

          <div class="mb-8 relative">
            <div 
              class="border-2 rounded-2xl p-5 transition-all"
              :class="useCredit ? 'border-indigo-500 bg-indigo-50/50' : 'border-gray-200 bg-white'"
            >
              <div class="flex justify-between items-center cursor-pointer" @click="useCredit = !useCredit">
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 rounded-full bg-orange-100 text-orange-500 flex items-center justify-center">
                    <el-icon class="text-xl"><Wallet /></el-icon>
                  </div>
                  <div>
                    <h4 class="font-bold text-gray-800">Sử dụng Ví tín dụng</h4>
                    <p class="text-xs text-gray-500 mt-0.5">Số dư hiện tại: <span class="font-bold text-orange-600">{{ formatCurrency(store.walletBalance) }}</span></p>
                  </div>
                </div>
                <el-switch 
                  v-model="useCredit" 
                  style="--el-switch-on-color: #4f46e5"
                  @click.stop
                />
              </div>

              <div v-if="useCredit" class="mt-4 pt-4 border-t border-indigo-100/50 text-sm animate-fade-in space-y-2">
                <div class="flex justify-between">
                  <span class="text-gray-600">Trừ tiền trong ví:</span>
                  <span class="font-bold text-orange-500">- {{ formatCurrency(walletDeduction) }}</span>
                </div>
                <div class="flex justify-between font-bold text-indigo-800" v-if="cashNeeded > 0">
                  <span>Còn lại trả qua VNPay:</span>
                  <span>{{ formatCurrency(cashNeeded) }}</span>
                </div>
                <div class="flex justify-between font-bold text-green-600" v-else>
                  <span>Thanh toán hoàn toàn bằng ví:</span>
                  <span><el-icon><Select /></el-icon> Đủ số dư</span>
                </div>
              </div>
            </div>
          </div>

          <el-button 
            type="primary" 
            class="w-full !py-7 text-lg font-bold shadow-xl shadow-indigo-200 uppercase tracking-wider"
            :loading="store.processingFinalPayment"
            @click="handleCheckout"
          >
            {{ cashNeeded > 0 ? 'Thanh toán & Vào lớp ngay' : 'Xác nhận trừ ví & Vào lớp' }}
            <el-icon class="ml-2"><Right /></el-icon>
          </el-button>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useCoachingGroupStore } from '../stores/coaching_group.store';
import { Medal, Tickets, Wallet, Select, Right, Loading } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';

const route = useRoute();
const router = useRouter();
const store = useCoachingGroupStore();

const matchedClassId = Number(route.params.id);
const useCredit = ref(false);

const journeyStatus = computed(() => store.journeyStatus);

// ==== 🔥 FIX LOGIC TÍNH TOÁN TIỀN BẠC CHUẨN XÁC ====
const depositAmount = computed(() => journeyStatus.value?.depositAmount || 0);
const totalPrice = computed(() => journeyStatus.value?.totalPrice || 0);
const discountAmount = computed(() => journeyStatus.value?.discountAmount || 0);

// Tự động tính toán số tiền còn lại (Giá gốc - Khuyến mãi - Cọc) thay vì tin tưởng mù quáng vào API
const finalAmount = computed(() => {
  const calculated = totalPrice.value - discountAmount.value - depositAmount.value;
  return Math.max(0, calculated);
});

const walletDeduction = computed(() => {
  if (!useCredit.value) return 0;
  return Math.min(store.walletBalance, finalAmount.value);
});

const cashNeeded = computed(() => {
  return finalAmount.value - walletDeduction.value;
});

const formatCurrency = (val: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

onMounted(async () => {
  if (!store.journeyStatus) {
    await store.fetchJourneyStatus();
  }
  await store.fetchWalletBalance();
});

const handleCheckout = async () => {
  const result = await store.processFinalPayment(matchedClassId, useCredit.value);
  
  if (result) {
    if (result.paymentUrl) {
      window.location.href = result.paymentUrl;
    } else {
      ElMessageBox.alert(
        'Thanh toán thành công! Chào mừng bạn chính thức gia nhập lớp học.',
        'Vào lớp thành công',
        {
          confirmButtonText: 'Đến không gian lớp học',
          type: 'success',
          callback: () => {
            router.push('/enrollment/my-learning'); 
          }
        }
      );
    }
  }
};
</script>

<style scoped>
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
.animate-fade-in {
  animation: fadeIn 0.5s ease-out forwards;
}
</style>