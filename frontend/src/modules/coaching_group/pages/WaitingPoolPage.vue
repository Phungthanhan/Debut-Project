<template>
  <div class="min-h-screen bg-gray-50 flex items-center justify-center p-4">
    <div class="max-w-2xl w-full">
      
      <div v-if="store.loading" class="text-center py-20">
        <el-icon class="is-loading text-4xl text-indigo-600 mb-4"><Loading /></el-icon>
        <p class="text-gray-500">Đang kiểm tra trạng thái...</p>
      </div>

      <div v-else-if="statusData" class="bg-white rounded-3xl shadow-xl overflow-hidden animate-fade-in">
        
        <div class="bg-gradient-to-b from-indigo-50 to-white pt-12 pb-8 text-center relative overflow-hidden">
          <div class="absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2">
            <div class="w-48 h-48 bg-indigo-200 rounded-full opacity-50 animate-ping absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2"></div>
            <div class="w-32 h-32 bg-indigo-300 rounded-full opacity-40 animate-ping absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2" style="animation-delay: 0.5s"></div>
          </div>

          <div class="relative z-10 w-24 h-24 bg-indigo-600 rounded-full flex items-center justify-center mx-auto mb-6 shadow-xl shadow-indigo-200">
            <el-icon class="text-4xl text-white"><Search /></el-icon>
          </div>

          <h2 class="relative z-10 text-2xl md:text-3xl font-extrabold text-gray-800 mb-3">
            Đang tìm kiếm đồng đội...
          </h2>
          <p class="relative z-10 text-gray-500 max-w-md mx-auto px-4">
            Hệ thống AI đang đối chiếu <strong>Tính cách (DISC)</strong>, <strong>Kết quả Khảo sát</strong> và <strong>Giờ rảnh</strong> của bạn để ghép vào lớp học tối ưu nhất.
          </p>
        </div>

        <div class="p-8 border-t border-gray-100">
          <h3 class="font-bold text-gray-800 text-lg mb-4">Thông tin tiến trình học</h3>
          
          <div class="bg-gray-50 rounded-xl p-5 space-y-4 border border-gray-200">
            <div class="flex justify-between items-start border-b border-gray-200 pb-4 border-dashed">
              <span class="text-gray-500">Đang chờ lớp cho:</span>
              <div class="text-right">
                <div class="font-bold text-gray-800">{{ statusData.pathwayName || 'Lộ trình Coaching' }}</div>
                <el-tag size="small" type="primary" effect="dark" class="mt-1">
                  Buổi {{ statusData.targetSessionIndex || 1 }}
                </el-tag>
              </div>
            </div>

            <div class="flex justify-between items-start border-b border-gray-200 pb-4 border-dashed">
              <span class="text-gray-500">Thời gian đã chờ:</span>
              <span class="font-bold text-indigo-600">
                Ngày thứ {{ statusData.daysWaiting || 1 }} / 14 ngày
              </span>
            </div>

            <div class="flex justify-between items-start border-b border-gray-200 pb-4 border-dashed">
              <span class="text-gray-500">Tiền cọc (30%):</span>
              <span class="font-bold text-gray-800">
                <el-icon class="text-green-500 mr-1"><CircleCheckFilled /></el-icon> Đã thanh toán
              </span>
            </div>

            <div>
              <span class="text-gray-500 block mb-2">Các khung giờ bạn đã đăng ký:</span>
              <div class="flex flex-wrap gap-2">
                <el-tag 
                  v-for="(slot, idx) in statusData.selectedSlots" 
                  :key="idx"
                  type="info"
                  effect="plain"
                  class="font-medium bg-white"
                >
                  <el-icon class="mr-1"><Clock /></el-icon> {{ slot }}
                </el-tag>
                <span v-if="!statusData.selectedSlots?.length" class="text-sm font-bold text-gray-700">Linh hoạt mọi khung giờ</span>
              </div>
            </div>
          </div>

          <div class="mt-6 bg-green-50 border border-green-200 rounded-xl p-4 flex items-start">
            <el-icon class="text-green-600 text-xl mt-0.5 mr-3"><Lock /></el-icon>
            <div>
              <h4 class="font-bold text-green-800 text-sm">Cam kết hoàn tiền tự động</h4>
              <p class="text-green-700 text-xs mt-1 leading-relaxed">
                Trong trường hợp quá thời hạn quy định mà AI vẫn chưa ghép được lớp phù hợp với bạn, hệ thống sẽ tự động hoàn trả 100% số tiền cọc vào Ví nội bộ.
              </p>
            </div>
          </div>
          
          <div class="mt-8 flex justify-center">
             <el-button link type="danger" @click="handleCancelRequest">
               Tôi muốn rút khỏi lộ trình & Yêu cầu hoàn tiền
             </el-button>
          </div>
        </div>

      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { useCoachingGroupStore } from '../stores/coaching_group.store';
import { Search, Loading, Clock, Lock, CircleCheckFilled } from '@element-plus/icons-vue';
import { ElMessageBox, ElMessage } from 'element-plus';

const router = useRouter();
const store = useCoachingGroupStore();

const statusData = computed(() => store.journeyStatus);

onMounted(async () => {
  try {
    await store.fetchJourneyStatus();

    // 🔥 FIX 1: Nếu API trả về null/lỗi, tức là User KHÔNG CÓ TRONG BỂ CHỜ
    if (!statusData.value) {
      ElMessage.warning('Bạn hiện không có Lộ trình Coaching nào đang chờ ghép lớp.');
      return router.replace('/dashboard'); // Đá về trang chủ
    }

    const stage = statusData.value?.currentStage;
    console.log(stage)

    // 🔥 FIX 2: Bổ sung các trạng thái kết thúc hành trình chờ
    if (stage === 'CANCELLED' || stage === 'NO_PACKAGE') {
      ElMessage.info('Lộ trình này đã được hủy/hoàn tiền.');
      return router.replace('/dashboard');
    }
    
    // 1. Đã ghép lớp nhưng CHƯA nộp nốt 70% -> Văng sang trang Checkout
    if (stage === 'MATCHED') {
      return router.replace(`/coaching-group/matched/${statusData.value?.matchedClassId}`);
    } 
    
    // 2. Đã có lớp chính thức (Đã đóng full 100%) -> Văng sang Dashboard Học tập
    if (stage === 'IN_CLASS') {
      ElMessage.success('Bạn đã có lớp chính thức!');
      return router.replace('/dashboard'); 
    }
  } catch (error) {
    // Xử lý lỗi API (ví dụ Backend trả về 404 Not Found khi user không ở trong Pool)
    console.error("Lỗi khi fetch trạng thái hành trình:", error);
    ElMessage.warning('Không tìm thấy thông tin tiến trình của bạn.');
    router.replace('/dashboard');
  }
});

// Hàm xử lý nút Hủy
const handleCancelRequest = () => {
  ElMessageBox.confirm(
    'Bạn có chắc chắn muốn rút khỏi lộ trình này? Phí cọc sẽ được hoàn lại vào ví tín dụng theo chính sách của hệ thống.',
    'Xác nhận hủy',
    { confirmButtonText: 'Đồng ý hủy', cancelButtonText: 'Tiếp tục chờ', type: 'warning' }
  ).then(() => {
    const pathwayId = statusData.value?.pathwayId;
    if (!pathwayId) return ElMessage.error("Lỗi dữ liệu: Không tìm thấy ID Gói Lộ Trình.");
    
    // Đẩy pathwayId sang trang Refund Request
    router.push({ name: 'RefundRequest', params: { id: pathwayId } });
  }).catch(() => {});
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
@keyframes ping {
  75%, 100% {
    transform: translate(-50%, -50%) scale(2);
    opacity: 0;
  }
}
.animate-ping {
  animation: ping 2s cubic-bezier(0, 0, 0.2, 1) infinite;
}
</style>