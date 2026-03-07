<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useAdminCoachingStore } from '../../stores/admin-coaching.store';
import { MagicStick, Setting, Refresh } from '@element-plus/icons-vue';
import { ElMessage, ElNotification } from 'element-plus';
import type { TriggerMatchingRequest } from '../../services/admin-coaching.service';

const store = useAdminCoachingStore();

// State cho Dialog cấu hình
const dialogVisible = ref(false);
const isProcessing = ref(false);

// Form cấu hình mặc định
const form = ref<TriggerMatchingRequest>({
  targetTopic: '',
  minGroupSize: 5,
  maxGroupSize: 15
});

// Danh sách chủ đề (Mock hoặc lấy từ API Config)
const topicOptions = [
  'Sales B2B Thực Chiến',
  'Kỹ năng Lãnh đạo',
  'Marketing Căn bản',
  'Giao tiếp Tiếng Anh'
];

const openDialog = () => {
  dialogVisible.value = true;
};

const handleTrigger = async () => {
//   if (!form.value.targetTopic) {
//     ElMessage.warning('Vui lòng chọn chủ đề cần ghép!');
//     return;
//   }

  isProcessing.value = true;
  dialogVisible.value = false; // Đóng dialog để hiện loading to

  try {
    const res = await store.triggerAiMatching(form.value);
    
    // Hiển thị thông báo thành công
    ElNotification({
      title: 'AI Đang Xử Lý 🤖',
      message: res.message || 'Yêu cầu đã được gửi. Hệ thống đang phân tích...',
      type: 'success',
      duration: 5000,
    });

    // TODO: Sau bước này sẽ gọi API getSuggestions để xem kết quả (ở bài sau)
    
  } catch (error) {
    ElMessage.error('Có lỗi xảy ra khi gọi AI.');
  } finally {
    isProcessing.value = false;
  }
};
</script>

<template>
  <div class="p-6 bg-slate-50 min-h-screen">
    
    <div class="max-w-5xl mx-auto">
      <div class="mb-8 text-center">
        <h1 class="text-3xl font-bold text-slate-800 mb-2">Bảng Điều Khiển AI Matching 🧠</h1>
        <p class="text-slate-500">Sử dụng thuật toán AI để tự động gom nhóm học viên dựa trên sở thích và lịch rảnh.</p>
      </div>

      <div class="bg-white rounded-2xl shadow-xl p-10 text-center border border-indigo-100 relative overflow-hidden">
        
        <div class="absolute top-0 left-0 w-full h-2 bg-gradient-to-r from-purple-500 via-pink-500 to-red-500"></div>

        <div class="py-10">
          <div class="mb-8">
            <div class="w-24 h-24 bg-indigo-50 rounded-full flex items-center justify-center mx-auto mb-4 animate-bounce-slow">
              <el-icon class="text-5xl text-indigo-600"><MagicStick /></el-icon>
            </div>
            <h2 class="text-2xl font-bold text-slate-700">Sẵn sàng kích hoạt?</h2>
            <p class="text-slate-500 mt-2 max-w-md mx-auto">
              Hệ thống sẽ quét toàn bộ danh sách "Đã cọc - Chờ ghép" và tạo ra các nhóm tối ưu nhất.
            </p>
          </div>

          <el-button 
            type="primary" 
            size="large" 
            class="!text-lg !px-10 !h-14 !rounded-full shadow-lg shadow-indigo-300 hover:shadow-indigo-400 transition-all transform hover:scale-105 bg-gradient-to-r from-indigo-600 to-purple-600 border-none"
            :loading="isProcessing"
            @click="openDialog"
          >
            <el-icon class="mr-2"><MagicStick /></el-icon> 
            {{ isProcessing ? 'AI Đang Tính Toán...' : 'Kích Hoạt Phép Thuật AI' }}
          </el-button>
        </div>

      </div>

      <el-dialog
        v-model="dialogVisible"
        title="Cấu hình Tham số AI"
        width="500px"
        align-center
      >
        <div class="space-y-4 py-2">
          
          <div>
  <label class="block text-sm font-bold text-slate-700 mb-1">Chọn Chủ đề (Topic)</label>
  
  <el-select 
    v-model="form.targetTopic" 
    placeholder="(Bỏ trống để quét tất cả chủ đề)" 
    class="w-full" 
    size="large"
    clearable 
  >
    <el-option v-for="topic in topicOptions" :key="topic" :label="topic" :value="topic" />
  </el-select>
  
  <p class="text-xs text-slate-400 mt-1">
    <span v-if="form.targetTopic">AI sẽ chỉ ghép nhóm cho chủ đề: <b>{{ form.targetTopic }}</b></span>
    <span v-else class="text-indigo-600 font-bold">AI sẽ quét toàn bộ hàng chờ và tự phân loại theo chủ đề.</span>
  </p>
</div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-bold text-slate-700 mb-1">Min Size (Người)</label>
              <el-input-number v-model="form.minGroupSize" :min="2" :max="20" class="w-full" />
            </div>
            <div>
              <label class="block text-sm font-bold text-slate-700 mb-1">Max Size (Người)</label>
              <el-input-number v-model="form.maxGroupSize" :min="form.minGroupSize" :max="50" class="w-full" />
            </div>
          </div>

          <div class="bg-blue-50 p-3 rounded-lg flex gap-2 items-start text-xs text-blue-600 mt-2">
            <el-icon class="text-lg"><Setting /></el-icon>
            <p>Hệ thống sẽ ưu tiên ghép những người có cùng trình độ và lịch rảnh trùng khớp nhất.</p>
          </div>

          <div class="flex justify-end pt-6 gap-3">
            <el-button @click="dialogVisible = false">Hủy</el-button>
            <el-button type="primary" :loading="isProcessing" @click="handleTrigger">Xác nhận Bắt đầu</el-button>
          </div>
        </div>
      </el-dialog>

    </div>
  </div>
</template>

<style scoped>
.animate-bounce-slow {
  animation: bounce 3s infinite;
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(-5%);
    animation-timing-function: cubic-bezier(0.8, 0, 1, 1);
  }
  50% {
    transform: translateY(0);
    animation-timing-function: cubic-bezier(0, 0, 0.2, 1);
  }
}
</style>