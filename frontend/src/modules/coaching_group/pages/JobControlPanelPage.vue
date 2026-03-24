<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800">Job Control Panel ⚙️</h1>
      <p class="text-gray-500 text-sm mt-1">Điều khiển thủ công các tiến trình chạy ngầm (Cron Jobs) của hệ thống.</p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      
      <el-card shadow="hover" class="rounded-xl border border-indigo-100 bg-white">
        <div class="text-center py-4">
          <div class="w-16 h-16 mx-auto bg-indigo-50 text-indigo-600 rounded-full flex items-center justify-center mb-4">
            <el-icon class="text-3xl"><Connection /></el-icon>
          </div>
          <h3 class="font-bold text-lg text-gray-800 mb-2">Quét & Khớp Lớp</h3>
          <p class="text-xs text-gray-500 mb-6 px-4">
            Quét Bể chờ và Lịch rảnh Giảng viên. Tự động gom học sinh thành lớp mới nếu đủ điều kiện (Match Score).
          </p>
          <el-button v-permission="'COACHING_POOL_MOVE'" type="primary" class="w-full font-bold shadow-md shadow-indigo-200" :loading="loadingMatch" @click="runJob('match')">
            Chạy Ngay Lập Tức
          </el-button>
        </div>
      </el-card>

      <el-card shadow="hover" class="rounded-xl border border-red-100 bg-white">
        <div class="text-center py-4">
          <div class="w-16 h-16 mx-auto bg-red-50 text-red-600 rounded-full flex items-center justify-center mb-4">
            <el-icon class="text-3xl"><Timer /></el-icon>
          </div>
          <h3 class="font-bold text-lg text-gray-800 mb-2">Kiểm tra Deadline</h3>
          <p class="text-xs text-gray-500 mb-6 px-4">
            Rà soát các học sinh sắp hết 14 ngày chờ đợi. Tự động kích hoạt luật nới lỏng hoặc hoàn tiền tự động.
          </p>
          <el-button v-permission="'COACHING_POOL_MOVE'" type="danger" class="w-full font-bold shadow-md shadow-red-200" plain disabled>
            (Sắp ra mắt)
          </el-button>
        </div>
      </el-card>

      <el-card shadow="hover" class="rounded-xl border border-green-100 bg-white">
        <div class="text-center py-4">
          <div class="w-16 h-16 mx-auto bg-green-50 text-green-600 rounded-full flex items-center justify-center mb-4">
            <el-icon class="text-3xl"><Money /></el-icon>
          </div>
          <h3 class="font-bold text-lg text-gray-800 mb-2">Đồng bộ VNPay</h3>
          <p class="text-xs text-gray-500 mb-6 px-4">
            Gọi sang VNPay để kiểm tra chéo các giao dịch đang treo (PENDING) xem đã thực sự thanh toán hay chưa.
          </p>
          <el-button v-permission="'COACHING_POOL_MOVE'" type="success" class="w-full font-bold shadow-md shadow-green-200" plain disabled>
            (Sắp ra mắt)
          </el-button>
        </div>
      </el-card>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { Connection, Timer, Money } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import AdminService from '../services/admin.service';

const loadingMatch = ref(false);
const loadingDeadline = ref(false);
const loadingFallback = ref(false);

const runJob = async (jobType: 'match' | 'deadline' | 'fallback') => {
  try {
    let res;
    if (jobType === 'match') {
      loadingMatch.value = true;
      res = await AdminService.runMatchJob();
      loadingMatch.value = false;
    } else if (jobType === 'deadline') {
      loadingDeadline.value = true;
      res = await AdminService.runDeadlineCheckJob();
      loadingDeadline.value = false;
    } else {
      loadingFallback.value = true;
      res = await AdminService.runFallbackJob();
      loadingFallback.value = false;
    }

    if (res?.code === 1000 || res?.code === 200) {
      ElMessage.success(`Kích hoạt Cron Job (${jobType}) thành công!`);
    }
  } catch (e: any) {
    loadingMatch.value = loadingDeadline.value = loadingFallback.value = false;
    ElMessage.error(e.response?.data?.message || 'Lỗi khi kích hoạt Job (Kiểm tra lại Cron Secret)');
  }
};
</script>