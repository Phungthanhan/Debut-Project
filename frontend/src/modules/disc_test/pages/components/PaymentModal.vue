<script setup lang="ts">
import { ref } from 'vue';
import { useDiscResultStore } from '../../stores/disc-result.store';
import { Money, Loading } from '@element-plus/icons-vue';

const props = defineProps<{
  modelValue: boolean;
  resultId: number;
  price?: number;
}>();

const emit = defineEmits(['update:modelValue']);
const store = useDiscResultStore();
const isRedirecting = ref(false);

const handleClose = () => {
  if (!isRedirecting.value) {
    emit('update:modelValue', false);
  }
};

const handlePayment = async () => {
  isRedirecting.value = true;
  await store.processPayment(props.resultId);
  // Lưu ý: Nếu thành công, trang sẽ reload sang VNPAY nên không cần set false
  // Nếu thất bại, store đã hiện ElMessage, ta reset lại nút
  isRedirecting.value = false; 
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
    <div class="text-center">
      <div class="bg-blue-50 p-6 rounded-xl border border-blue-100 mb-6">
        <p class="text-gray-500 mb-2 uppercase text-xs font-bold tracking-wider">Tổng thanh toán</p>
        <div class="text-4xl font-black text-blue-600">
          {{ new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price || 200000) }}
        </div>
        <div class="mt-4 text-sm text-gray-600 bg-white py-2 px-3 rounded border border-blue-100 inline-block">
          Thanh toán qua VNPAY (ATM/QR/Ví điện tử)
        </div>
      </div>

      <p class="text-gray-500 mb-8 px-4 text-sm">
        Bạn sẽ được chuyển hướng đến cổng thanh toán VNPAY an toàn.<br>
        Kết quả sẽ được mở khóa ngay sau khi hoàn tất.
      </p>

      <div class="flex justify-center gap-3">
        <el-button @click="handleClose" size="large" :disabled="isRedirecting">Để sau</el-button>
        <el-button 
          type="primary" 
          size="large" 
          class="!font-bold !px-8" 
          :loading="isRedirecting"
          @click="handlePayment"
        >
          {{ isRedirecting ? 'Đang chuyển hướng...' : 'Thanh toán ngay' }}
          <el-icon v-if="!isRedirecting" class="ml-2"><Money /></el-icon>
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>