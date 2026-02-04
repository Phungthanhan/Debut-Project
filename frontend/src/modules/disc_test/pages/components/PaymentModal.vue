<script setup lang="ts">
import { ref, onUnmounted, watch } from 'vue';
import { useDiscResultStore } from '../../stores/disc-result.store';
import { Check, Loading, Money, CopyDocument } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const props = defineProps<{
  modelValue: boolean; // v-model visible
  resultId: number;
  price?: number;
}>();

const emit = defineEmits(['update:modelValue', 'success']);
const store = useDiscResultStore();

// State quản lý luồng thanh toán
const step = ref<'info' | 'waiting' | 'success'>('info');
const pollingInterval = ref<any>(null);
const qrCodeUrl = ref('https://img.vietqr.io/image/MB-0000000000-compact2.jpg'); // Ảnh QR mẫu

// Khi mở modal -> Reset trạng thái
watch(() => props.modelValue, (val) => {
  if (val) {
    step.value = 'info';
    stopPolling();
  }
});

// Hủy polling khi tắt modal hoặc component bị hủy
onUnmounted(() => stopPolling());

const handleClose = () => {
  stopPolling();
  emit('update:modelValue', false);
};

const stopPolling = () => {
  if (pollingInterval.value) {
    clearInterval(pollingInterval.value);
    pollingInterval.value = null;
  }
};

// BƯỚC 1: Người dùng bấm "Thanh toán ngay"
const handleCreatePayment = async () => {
  step.value = 'waiting';
  
  // 1. Gọi API tạo đơn (API 19)
  const success = await store.processPayment(props.resultId); // Lưu ý: Cần update store hàm này (xem bên dưới)
  
  // Ở logic Mock này, processPayment chỉ trigger tạo đơn, 
  // việc check status sẽ do hàm polling đảm nhận.
  
  // 2. Bắt đầu Polling (API 20)
  startPolling();
};

const startPolling = () => {
  // Gọi ngay lần đầu
  checkStatus();

  // Lặp lại mỗi 2 giây
  pollingInterval.value = setInterval(() => {
    checkStatus();
  }, 2000);
};

const checkStatus = async () => {
  try {
    const isPaid = await store.checkPaymentStatus(props.resultId);
    if (isPaid) {
      // Thanh toán thành công!
      step.value = 'success';
      stopPolling();
      
      // Đợi 2s cho user sướng rồi đóng modal
      setTimeout(async () => {
        emit('success'); // Báo cho cha biết để reload data
        handleClose();
        
        // Reload lại kết quả (để lấy Full Report)
        await store.loadResult(props.resultId);
      }, 2000);
    }
  } catch (e) {
    console.error("Polling error", e);
  }
};
</script>

<template>
  <el-dialog 
    :model-value="modelValue" 
    title="Mở khóa báo cáo chi tiết" 
    width="450px" 
    @close="handleClose"
    center
    append-to-body
    class="payment-modal"
  >
    <div v-if="step === 'info'" class="text-center">
      <div class="bg-blue-50 p-6 rounded-xl border border-blue-100 mb-6">
        <p class="text-gray-500 mb-2 uppercase text-xs font-bold tracking-wider">Tổng thanh toán</p>
        <div class="text-4xl font-black text-blue-600">
          {{ new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price || 200000) }}
        </div>
        <div class="mt-4 text-sm text-gray-600 bg-white py-2 px-3 rounded border border-blue-100 inline-block">
          Mở khóa trọn đời • Full 20+ trang báo cáo
        </div>
      </div>

      <p class="text-gray-500 mb-8 px-4 text-sm">
        Sau khi thanh toán, hệ thống sẽ tự động phân tích và gửi kết quả chi tiết cho bạn trong vòng 30 giây.
      </p>

      <div class="flex justify-center gap-3">
        <el-button @click="handleClose" size="large">Để sau</el-button>
        <el-button type="primary" size="large" class="!font-bold !px-8" @click="handleCreatePayment">
          Thanh toán ngay
          <el-icon class="ml-2"><Money /></el-icon>
        </el-button>
      </div>
    </div>

    <div v-else-if="step === 'waiting'" class="text-center py-4">
      <h3 class="font-bold text-gray-800 text-lg mb-2">Quét mã QR để thanh toán</h3>
      <p class="text-xs text-orange-500 mb-4 bg-orange-50 inline-block px-3 py-1 rounded-full animate-pulse">
        Hệ thống đang chờ xác nhận giao dịch...
      </p>

      <div class="relative w-60 h-60 mx-auto mb-6 p-2 border-2 border-dashed border-blue-200 rounded-xl">
        <img :src="qrCodeUrl" class="w-full h-full object-contain rounded-lg" alt="QR Code" />
        
        <div class="absolute inset-0 flex items-center justify-center bg-white/30 backdrop-blur-[1px]">
           <div class="bg-white p-2 rounded-full shadow-lg">
             <el-icon class="is-loading text-3xl text-blue-600"><Loading /></el-icon>
           </div>
        </div>
      </div>
      
      <p class="text-sm text-gray-400 italic">
        (Giả lập: Vui lòng đợi khoảng 10 giây...)
      </p>
    </div>

    <div v-else class="py-10 text-center animate-bounce-in">
      <div class="w-20 h-20 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-6">
        <el-icon class="text-green-500 text-5xl"><Check /></el-icon>
      </div>
      <h3 class="text-2xl font-bold text-green-600 mb-2">Thanh toán thành công!</h3>
      <p class="text-gray-500">Đang mở khóa báo cáo của bạn...</p>
    </div>
  </el-dialog>
</template>

<style scoped>
.animate-bounce-in {
  animation: bounceIn 0.5s;
}
@keyframes bounceIn {
  0% { transform: scale(0.3); opacity: 0; }
  50% { transform: scale(1.05); }
  70% { transform: scale(0.9); }
  100% { transform: scale(1); opacity: 1; }
}
</style>