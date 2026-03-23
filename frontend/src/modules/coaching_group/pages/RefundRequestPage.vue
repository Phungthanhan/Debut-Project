<template>
  <div class="min-h-screen bg-gray-50 flex items-center justify-center p-4">
    <div class="max-w-xl w-full">
      
      <el-button link class="mb-4 text-gray-500 hover:text-indigo-600 font-medium" @click="$router.back()">
        <el-icon class="mr-1"><Back /></el-icon> Quay lại
      </el-button>

      <div class="bg-white rounded-3xl shadow-xl overflow-hidden animate-fade-in border border-red-50">
        
        <div class="bg-red-50 p-8 text-center border-b border-red-100">
          <div class="w-20 h-20 bg-red-100 text-red-500 rounded-full flex items-center justify-center mx-auto mb-4 border border-red-200">
            <el-icon class="text-4xl"><WarningFilled /></el-icon>
          </div>
          <h2 class="text-2xl font-extrabold text-red-600 mb-2">Yêu cầu Hủy & Hoàn tiền</h2>
          <p class="text-red-400 text-sm">Hành động này không thể hoàn tác. Lộ trình ghép lớp của bạn sẽ bị hủy bỏ.</p>
        </div>

        <div v-if="store.loadingPreview" class="p-10 text-center">
          <el-icon class="is-loading text-4xl text-red-400 mb-3"><Loading /></el-icon>
          <p class="text-gray-500">Đang tính toán chính sách hoàn tiền...</p>
        </div>

        <div v-else-if="previewData" class="p-8">
          
          <div class="bg-gray-50 rounded-2xl p-6 mb-6 space-y-4 border border-gray-200">
            <div class="flex justify-between items-center text-sm border-b border-gray-200 pb-3 border-dashed">
              <span class="text-gray-500">Tổng tiền đã đóng:</span>
              <span class="font-bold text-gray-800">{{ formatCurrency(previewData.totalPaid) }}</span>
            </div>
            
            <div class="flex justify-between items-center text-sm border-b border-gray-200 pb-3 border-dashed">
              <span class="text-gray-500">Phí khấu trừ (Phạt/Đã học):</span>
              <span class="font-bold text-red-500">- {{ formatCurrency(previewData.feeAmount) }}</span>
            </div>

            <div class="flex justify-between items-center pt-2">
              <span class="font-bold text-gray-800 text-lg">Số tiền thực nhận lại:</span>
              <span class="font-black text-green-600 text-2xl">{{ formatCurrency(previewData.refundAmount) }}</span>
            </div>
          </div>

          <div class="bg-blue-50 border border-blue-100 rounded-xl p-4 mb-8 flex items-start text-sm">
            <el-icon class="text-blue-500 text-lg mt-0.5 mr-3"><InfoFilled /></el-icon>
            <div>
              <span class="font-bold text-blue-800 block mb-1">Chính sách đang áp dụng:</span>
              <p class="text-blue-600 leading-relaxed">{{ previewData.appliedRule }}</p>
            </div>
          </div>

          <label class="flex items-start cursor-pointer mb-8 bg-gray-50 p-4 rounded-xl border border-gray-200 hover:bg-gray-100 transition-colors">
            <input type="checkbox" v-model="isConfirmed" class="mt-1 w-4 h-4 text-red-600 rounded border-gray-300 focus:ring-red-500">
            <span class="ml-3 text-sm text-gray-700 font-medium">
              Tôi đồng ý với chính sách khấu trừ ở trên và muốn hoàn số tiền <span class="font-bold text-green-600">{{ formatCurrency(previewData.refundAmount) }}</span> vào Ví tín dụng của hệ thống.
            </span>
          </label>

          <div class="flex gap-4">
            <el-button size="large" class="flex-1 font-bold" @click="$router.back()">Đổi ý, không hủy nữa</el-button>
            <el-button 
              type="danger" 
              size="large" 
              class="flex-1 font-bold shadow-lg shadow-red-200" 
              :disabled="!isConfirmed"
              :loading="store.cancelingClass"
              @click="handleConfirmCancel"
            >
              Xác nhận Hủy lớp
            </el-button>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useCoachingGroupStore } from '../stores/coaching_group.store';
import { WarningFilled, InfoFilled, Loading, Back } from '@element-plus/icons-vue';

const route = useRoute();
const router = useRouter();
const store = useCoachingGroupStore();

const classId = Number(route.params.id);
const isConfirmed = ref(false);

const previewData = computed(() => store.refundPreview);

onMounted(() => {
  if (classId) {
    store.fetchRefundPreview(classId);
  }
});

const formatCurrency = (val: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

const handleConfirmCancel = async () => {
  if (!isConfirmed.value) return;

  const success = await store.confirmCancelAndRefund(classId);
  if (success) {
    // Hủy thành công, bay về Ví Tín Dụng để user xem tiền vừa được hoàn
    router.replace('/enrollment/coaching-group/wallet');
  }
};
</script>

<style scoped>
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}
</style>