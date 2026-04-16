<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useDiscResultStore } from '../stores/disc-result.store';
import { CircleCheckFilled, CircleCloseFilled, Loading, ArrowRight } from '@element-plus/icons-vue';
// Import thêm service để gọi API
import DiscClientService from '../services/disc.service'; 

const route = useRoute();
const router = useRouter();
const store = useDiscResultStore();

const status = ref<'processing' | 'success' | 'failed'>('processing');
const message = ref('Đang xác thực giao dịch...');
const resultId = ref<string | null>(null);

// Thêm biến loading khi click nút Tiếp tục
const isNavigating = ref(false); 

onMounted(async () => {
  const txnRef = route.query.vnp_TxnRef as string;
  if (txnRef && txnRef.startsWith('DISC_')) {
     const parts = txnRef.split('_');
     if (parts.length >= 2) resultId.value = parts[1] ?? null;
  }

  const isSuccess = await store.verifyPayment(window.location.search);

  if (isSuccess) {
    status.value = 'success';
    message.value = 'Thanh toán thành công!';
  } else {
    status.value = 'failed';
    message.value = 'Giao dịch thất bại hoặc bị hủy.';
  }
});

// LOGIC ĐIỀU HƯỚNG THÔNG MINH SAU KHI THANH TOÁN
const handleContinue = async () => {
  if (!resultId.value) {
    router.push('/disc/library');
    return;
  }

  // Nếu thanh toán thất bại, cho về trang kết quả để có thể bấm thanh toán lại
  if (status.value !== 'success') {
    router.push({ name: 'DiscResult', params: { id: resultId.value } });
    return;
  }

  isNavigating.value = true;
  try {
    // Gọi API để lấy thông tin bài Test xem có cấu hình Holland không
    const res = await DiscClientService.getResultDetail(Number(resultId.value));
    
    if (res.code === 1000) {
      const data = res.result;

      // 1. NẾU CÓ HOLLAND -> Đẩy sang trang Holland
      if (data.has_holland_test) {
        router.push({ name: 'HollandExam', query: { discAttemptId: resultId.value } });
      } 
      // 2. NẾU KHÔNG HOLLAND NHƯNG CÓ SURVEY -> Đẩy sang Survey
      else if (data.linked_survey_id) {
        router.push({ name: 'SurveyExam', params: { id: data.linked_survey_id }, query: { discAttemptId: resultId.value } });
      } 
      // 3. KHÔNG CÓ CẢ 2 -> Về trang Kết quả
      else {
        router.push({ name: 'DiscResult', params: { id: resultId.value } });
      }
    } else {
      // Fallback an toàn
      router.push({ name: 'DiscResult', params: { id: resultId.value } });
    }
  } catch (error) {
    // Nếu lỗi mạng, vẫn đẩy về trang kết quả cho an toàn
    router.push({ name: 'DiscResult', params: { id: resultId.value } });
  } finally {
    isNavigating.value = false;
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
        <p class="text-gray-500 mb-6">Bạn đã mở khóa các bài đánh giá chuyên sâu.</p>
        
        <el-button 
            type="primary" 
            size="large" 
            class="!w-full !font-bold !h-12 !text-lg shadow-lg shadow-blue-200" 
            :loading="isNavigating"
            @click="handleContinue"
        >
          Tiếp tục <el-icon class="ml-2"><ArrowRight /></el-icon>
        </el-button>
      </div>

      <div v-else class="py-8">
        <el-icon class="text-6xl text-red-500 mb-4"><CircleCloseFilled /></el-icon>
        <h2 class="text-2xl font-bold text-gray-800 mb-2">Thanh toán thất bại</h2>
        <p class="text-gray-500 mb-6">{{ message }}</p>
        
        <div class="flex gap-3">
          <el-button class="!flex-1" @click="router.push('/')">Về trang chủ</el-button>
          <el-button type="primary" class="!flex-1" :loading="isNavigating" @click="handleContinue">Thử lại</el-button>
        </div>
      </div>

    </div>
  </div>
</template>