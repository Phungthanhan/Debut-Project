<template>
  <div class="min-h-screen bg-gray-50 flex flex-col items-center justify-center p-4">
    <div class="max-w-md w-full bg-white rounded-2xl shadow-xl p-8 text-center animate-fade-in">
      
      <div v-if="status === 'PROCESSING'" class="py-8">
        <el-icon class="is-loading text-6xl text-indigo-500 mb-6"><Loading /></el-icon>
        <h2 class="text-2xl font-bold text-gray-800 mb-2">Đang xác thực giao dịch...</h2>
        <p class="text-gray-500">Vui lòng không đóng trình duyệt lúc này.</p>
      </div>

      <div v-else-if="status === 'SUCCESS'" class="py-4">
        <div class="w-24 h-24 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-6">
          <el-icon class="text-5xl text-green-500"><CircleCheckFilled /></el-icon>
        </div>
        <h2 class="text-2xl font-bold text-gray-800 mb-2">Thanh toán thành công!</h2>
        <p class="text-gray-500 mb-8">{{ resultMessage }}</p>
        
        <div class="bg-gray-50 p-4 rounded-lg mb-8 text-sm text-left border border-gray-100">
          <div class="flex justify-between mb-2">
            <span class="text-gray-500">Mã giao dịch:</span>
            <span class="font-bold text-gray-800">{{ transactionNo }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">Số tiền:</span>
            <span class="font-bold text-indigo-600">{{ formatCurrency(amount) }}</span>
          </div>
        </div>

        <el-button type="primary" size="large" class="w-full !py-6 shadow-lg shadow-indigo-200 font-bold" @click="goHome">
          Về bảng điều khiển học tập
        </el-button>
      </div>

      <div v-else class="py-4">
        <div class="w-24 h-24 bg-red-100 rounded-full flex items-center justify-center mx-auto mb-6">
          <el-icon class="text-5xl text-red-500"><CircleCloseFilled /></el-icon>
        </div>
        <h2 class="text-2xl font-bold text-gray-800 mb-2">Giao dịch thất bại!</h2>
        <p class="text-gray-500 mb-8">{{ resultMessage }}</p>

        <div class="flex gap-4">
          <el-button @click="goHome" class="flex-1">Về trang chủ</el-button>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import CoachingGroupService from '../services/coaching_group.service';
import { Loading, CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue';

const route = useRoute();
const router = useRouter();

const status = ref<'PROCESSING' | 'SUCCESS' | 'FAILED'>('PROCESSING');
const resultMessage = ref('');
const amount = ref(0);
const transactionNo = ref('');

const formatCurrency = (val: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

onMounted(async () => {
  const queryParams = route.query;

  amount.value = Number(queryParams.vnp_Amount) / 100 || 0; 
  transactionNo.value = (queryParams.vnp_TransactionNo as string) || '';

  try {
    // [SỬA TẠI ĐÂY] Lấy chuỗi gốc chưa bị biến dạng từ trình duyệt (ví dụ: "?vnp_Amount=...")
    const rawQueryString = window.location.search; 

    // Gửi nguyên chuỗi gốc này xuống Service
    const res = await CoachingGroupService.verifyPaymentResult(rawQueryString);
    
    console.log("API thành công, dữ liệu là:", res);
    
    if (res.code === 1000 || res.code === 200) { 
      status.value = 'SUCCESS';
      resultMessage.value = 'Giao dịch đã được ghi nhận. Bạn đã được thêm vào lớp/bể chờ ghép lớp.';
    } else {
      status.value = 'FAILED';
      resultMessage.value = res.message || 'Giao dịch không hợp lệ.';
    }
  } catch (error: any) {
    console.log("CÓ LỖI XẢY RA RỒI, JUMP VÀO CATCH!");
    console.error(error);
    
    status.value = 'FAILED';
    resultMessage.value = error.response?.data?.message || 'Có lỗi xảy ra trong quá trình xác thực với ngân hàng.';
  }
});

const goHome = () => {
  router.push('/enrollment/dashboard'); // Đổi thành URL Dashboard học sinh của bạn
};
</script>

<style scoped>
@keyframes fadeIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}
.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}
</style>