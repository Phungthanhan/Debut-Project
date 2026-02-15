<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useDiscResultStore } from '../stores/disc-result.store';
import { CircleCheckFilled, CircleCloseFilled, Loading } from '@element-plus/icons-vue';

const route = useRoute();
const router = useRouter();
const store = useDiscResultStore();

const status = ref<'processing' | 'success' | 'failed'>('processing');
const message = ref('Đang xác thực giao dịch...');
const resultId = ref<string | null>(null);

onMounted(async () => {
  // Lấy txnRef để biết bài test nào
  // Format txnRef: DISC_{resultId}_{timestamp}
  const txnRef = route.query.vnp_TxnRef as string;
  
  if (txnRef && txnRef.startsWith('DISC_')) {
     const parts = txnRef.split('_');
     if (parts.length >= 2) resultId.value = parts[1] ?? null;
  }

  // Gọi API Verify
  const isSuccess = await store.verifyPayment(window.location.search);

  if (isSuccess) {
    status.value = 'success';
    message.value = 'Thanh toán thành công!';
  } else {
    status.value = 'failed';
    message.value = 'Giao dịch thất bại hoặc bị hủy.';
  }
});

const goBack = () => {
  if (resultId.value) {
    router.push({ name: 'DiscResult', params: { id: resultId.value } });
  } else {
    router.push('/disc/library');
  }
};
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-50 px-4">
    <div class="bg-white p-8 rounded-2xl shadow-xl max-w-md w-full text-center">
      
      <div v-if="status === 'processing'" class="py-8">
        <el-icon class="is-loading text-5xl text-blue-500 mb-4"><Loading /></el-icon>
        <h2 class="text-xl font-bold text-gray-800">Đang xử lý...</h2>
        <p class="text-gray-500 mt-2">Vui lòng không tắt trình duyệt.</p>
      </div>

      <div v-else-if="status === 'success'" class="py-8">
        <el-icon class="text-6xl text-green-500 mb-4"><CircleCheckFilled /></el-icon>
        <h2 class="text-2xl font-bold text-gray-800 mb-2">Thanh toán thành công!</h2>
        <p class="text-gray-500 mb-6">Báo cáo chi tiết của bạn đã được mở khóa.</p>
        
        <el-button type="primary" size="large" class="!w-full !font-bold" @click="goBack">
          Xem kết quả ngay
        </el-button>
      </div>

      <div v-else class="py-8">
        <el-icon class="text-6xl text-red-500 mb-4"><CircleCloseFilled /></el-icon>
        <h2 class="text-2xl font-bold text-gray-800 mb-2">Thanh toán thất bại</h2>
        <p class="text-gray-500 mb-6">{{ message }}</p>
        
        <div class="flex gap-3">
          <el-button class="!flex-1" @click="router.push('/')">Về trang chủ</el-button>
          <el-button type="primary" class="!flex-1" @click="goBack">Thử lại</el-button>
        </div>
      </div>

    </div>
  </div>
</template>