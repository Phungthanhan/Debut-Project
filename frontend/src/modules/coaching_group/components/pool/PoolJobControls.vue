<template>
  <div class="grid grid-cols-1 md:grid-cols-3 gap-5 mb-8">
    <BaseCard type="default" variant="outline" class="border-indigo-100 hover:border-indigo-300 transition-all">
      <div class="p-5 flex items-start gap-4">
        <div class="w-14 h-14 bg-indigo-50 text-indigo-600 rounded-2xl flex items-center justify-center shrink-0">
          <el-icon class="text-2xl"><Connection /></el-icon>
        </div>
        <div class="flex-1">
          <h3 class="font-bold text-lg text-gray-800 leading-tight">AI Quét & Khớp Lớp</h3>
          <p class="text-xs text-gray-500 mt-1 mb-3 line-clamp-2">Thuật toán tự động tìm Mentor và gom học sinh đủ điều kiện thành lớp mới.</p>
          <BaseButton variant="primary" class="w-full" :loading="loadingMatch" @click="runJob('match')">
            Chạy Thuật Toán
          </BaseButton>
        </div>
      </div>
    </BaseCard>

    <BaseCard type="default" variant="outline" class="border-orange-100 hover:border-orange-300 transition-all">
      <div class="p-5 flex items-start gap-4">
        <div class="w-14 h-14 bg-orange-50 text-orange-500 rounded-2xl flex items-center justify-center shrink-0">
          <el-icon class="text-2xl"><MagicStick /></el-icon>
        </div>
        <div class="flex-1">
          <h3 class="font-bold text-lg text-gray-800 leading-tight">Cơ Chế Nới Lỏng</h3>
          <p class="text-xs text-gray-500 mt-1 mb-3 line-clamp-2">Ép mở lớp cho học sinh chờ quá lâu bằng cách giảm sĩ số tối thiểu.</p>
          <BaseButton variant="warning" class="w-full" :loading="loadingFallback" @click="runJob('fallback')">
            Ép Mở Lớp
          </BaseButton>
        </div>
      </div>
    </BaseCard>

    <BaseCard type="default" variant="outline" class="border-rose-100 hover:border-rose-300 transition-all">
      <div class="p-5 flex items-start gap-4">
        <div class="w-14 h-14 bg-rose-50 text-rose-600 rounded-2xl flex items-center justify-center shrink-0">
          <el-icon class="text-2xl"><Timer /></el-icon>
        </div>
        <div class="flex-1">
          <h3 class="font-bold text-lg text-gray-800 leading-tight">Kiểm tra Deadline</h3>
          <p class="text-xs text-gray-500 mt-1 mb-3 line-clamp-2">Rà soát phạt học sinh quá hạn thanh toán hoặc không nộp bài khảo sát.</p>
          <BaseButton variant="destructive" class="w-full" :loading="loadingDeadline" @click="runJob('deadline')">
            Quét Hạn Chót
          </BaseButton>
        </div>
      </div>
    </BaseCard>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import AdminService from '@/modules/coaching_group/services/admin.service';
import { Connection, MagicStick, Timer } from '@element-plus/icons-vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import { ElMessage } from 'element-plus';

const emit = defineEmits(['show-report']);

const loadingMatch = ref(false), loadingDeadline = ref(false), loadingFallback = ref(false);

const runJob = async (jobType: 'match' | 'deadline' | 'fallback') => {
  try {
    let res;
    if (jobType === 'match') { loadingMatch.value = true; res = await AdminService.runMatchJob(); loadingMatch.value = false; } 
    else if (jobType === 'deadline') { loadingDeadline.value = true; res = await AdminService.runDeadlineCheckJob(); loadingDeadline.value = false; } 
    else { loadingFallback.value = true; res = await AdminService.runFallbackJob(); loadingFallback.value = false; }
    
    if (res?.code === 1000 || res?.code === 200) { 
      // Kích hoạt Modal Báo cáo thay vì chỉ hiện Toast
      emit('show-report', {
        type: jobType,
        message: res.message || 'Thuật toán đã thực thi thành công!',
        details: res.result || [] // Gửi kèm log chi tiết từ backend nếu có
      });
    }
  } catch (e: any) {
    loadingMatch.value = loadingDeadline.value = loadingFallback.value = false;
    ElMessage.error(e.response?.data?.message || 'Lỗi khi kích hoạt Job AI');
  }
};
</script>