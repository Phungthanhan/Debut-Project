<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { EnrollmentAPI } from '../services/api';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const route = useRoute();
const router = useRouter();
const status = ref<'loading' | 'success' | 'error'>('loading');

onMounted(async () => {
  const query = route.query;
  const responseCode = query.vnp_ResponseCode as string;

  try {
    // 1. Luôn gọi API để Backend lưu log/cập nhật DB (dù thành công hay thất bại)
    await EnrollmentAPI.verifyPayment(query);

    // 2. Tự quyết định giao diện dựa trên mã VNPAY trả về
    if (responseCode === '00') {
      status.value = 'success';
    } else {
      status.value = 'error'; // Báo lỗi nếu mã khác 00 (khách hủy, thiếu tiền...)
    }
  } catch (error) {
    // Nếu API sập hoặc sai chữ ký bảo mật
    status.value = 'error';
  }
});
</script>

<template>
  <div class="min-h-[60vh] flex flex-col items-center justify-center p-4 text-center">
    
    <div v-if="status === 'loading'" class="flex flex-col items-center">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mb-4"></div>
      <h2 class="text-xl font-semibold">Đang xử lý thanh toán...</h2>
      <p class="text-slate-500">Vui lòng không tắt trình duyệt.</p>
    </div>

    <div v-else-if="status === 'success'" class="flex flex-col items-center animate-in fade-in zoom-in duration-300">
      <div class="w-16 h-16 bg-green-100 text-green-600 rounded-full flex items-center justify-center mb-4">
        <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
      </div>
      <h2 class="text-2xl font-bold text-slate-900 mb-2">Thanh Toán Thành Công!</h2>
      <p class="text-slate-600 mb-6">Chào mừng bạn gia nhập lớp học. Hãy kiểm tra lộ trình ngay.</p>
      <BaseButton @click="router.push('/enrollment/my-learning')">Vào Học Ngay</BaseButton>
    </div>

    <div v-else class="flex flex-col items-center">
      <div class="w-16 h-16 bg-red-100 text-red-600 rounded-full flex items-center justify-center mb-4">
        <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
      </div>
      <h2 class="text-2xl font-bold text-slate-900 mb-2">Thanh Toán Thất Bại</h2>
      <p class="text-slate-600 mb-6">Có lỗi xảy ra trong quá trình giao dịch hoặc bạn đã hủy thao tác.</p>
      <div class="flex gap-4">
        <BaseButton variant="outline" @click="router.push('/enrollment/packages')">Về Trang Chủ</BaseButton>
        <BaseButton @click="router.go(-1)">Thử Lại</BaseButton>
      </div>
    </div>
  </div>
</template>