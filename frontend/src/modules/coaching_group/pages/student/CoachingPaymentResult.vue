<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { CircleCheckFilled, CircleCloseFilled, ArrowRight } from '@element-plus/icons-vue';

const route = useRoute();
const router = useRouter();

// Lấy thông tin từ URL: ?status=Success&transactionId=217
const status = computed(() => route.query.status as string);
const transactionId = computed(() => route.query.transactionId as string);

const isSuccess = computed(() => status.value === 'Success');

// Đếm ngược tự động quay về trang trạng thái
const countdown = ref(5);
const startCountdown = () => {
  const timer = setInterval(() => {
    countdown.value--;
    if (countdown.value <= 0) {
      clearInterval(timer);
      goToStatus();
    }
  }, 1000);
};

const goToStatus = () => {
  router.push('/group-coaching/my-status');
};

onMounted(() => {
  startCountdown();
});
</script>

<template>
  <div class="min-h-screen bg-slate-50 flex items-center justify-center p-4">
    <div class="max-w-md w-full bg-white rounded-2xl shadow-2xl p-8 text-center border border-slate-100">
      
      <div v-if="isSuccess" class="animate-bounce-in">
        <el-result
          icon="success"
          title="Thanh toán thành công!"
          sub-title="Cảm ơn bạn đã hoàn tất phí cam kết thiện chí."
        >
          <template #extra>
            <div class="bg-slate-50 rounded-lg p-4 mb-6 border border-dashed border-slate-300">
              <p class="text-xs text-slate-500 uppercase font-bold tracking-wider">Mã giao dịch</p>
              <p class="text-lg font-mono font-bold text-slate-800">#{{ transactionId }}</p>
            </div>
            
            <p class="text-sm text-slate-400 mb-6">
              Hệ thống đang bắt đầu ghép nhóm cho bạn.<br>
              Tự động quay lại sau <span class="font-bold text-indigo-600">{{ countdown }}s</span>...
            </p>

            <el-button type="primary" size="large" @click="goToStatus" class="!rounded-full !px-8 shadow-lg shadow-indigo-100">
              Xem trạng thái hàng chờ <el-icon class="ml-2"><ArrowRight /></el-icon>
            </el-button>
          </template>
        </el-result>
      </div>

      <div v-else>
        <el-result
          icon="error"
          title="Giao dịch thất bại"
          sub-title="Đã có lỗi xảy ra trong quá trình thanh toán hoặc bạn đã hủy giao dịch."
        >
          <template #extra>
            <el-button type="primary" plain @click="goToStatus">Quay lại kiểm tra</el-button>
            <el-button type="primary" @click="router.push('/group-coaching/register')">Thử lại</el-button>
          </template>
        </el-result>
      </div>

    </div>
  </div>
</template>

<style scoped>
.animate-bounce-in {
  animation: bounceIn 0.8s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

@keyframes bounceIn {
  0% { transform: scale(0.3); opacity: 0; }
  50% { transform: scale(1.05); opacity: 1; }
  70% { transform: scale(0.9); }
  100% { transform: scale(1); }
}
</style>