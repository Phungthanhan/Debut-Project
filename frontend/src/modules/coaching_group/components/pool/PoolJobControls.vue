<template>
  <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
    <BaseCard type="default" variant="outline" class="border-indigo-100 hover:border-indigo-300 transition-all">
      <div class="p-4 flex flex-col h-full">
        <div class="flex items-center gap-3 mb-2">
          <div class="w-10 h-10 bg-indigo-50 text-indigo-600 rounded-xl flex items-center justify-center shrink-0">
            <el-icon class="text-xl"><Connection /></el-icon>
          </div>
          <h3 class="font-bold text-base text-gray-800 leading-tight">AI Khớp Lớp</h3>
        </div>
        <p class="text-[11px] text-gray-500 mb-3 flex-1">Gom nhóm tự động dựa trên Lịch & Tag.</p>
        <BaseButton variant="primary" size="sm" class="w-full" :loading="loadingMatch" @click="runJob('match')">Chạy Thuật Toán</BaseButton>
      </div>
    </BaseCard>

    <BaseCard type="default" variant="outline" class="border-emerald-100 hover:border-emerald-300 transition-all">
      <div class="p-4 flex flex-col h-full">
        <div class="flex items-center gap-3 mb-2">
          <div class="w-10 h-10 bg-emerald-50 text-emerald-600 rounded-xl flex items-center justify-center shrink-0">
            <el-icon class="text-xl"><Scissor /></el-icon>
          </div>
          <h3 class="font-bold text-base text-gray-800 leading-tight">Rã Lớp Kế Tiếp</h3>
        </div>
        <p class="text-[11px] text-gray-500 mb-3 flex-1">Rã lớp hiện tại và đẩy xuống Bể chờ chuyên sâu.</p>
        <BaseButton variant="success" size="sm" class="w-full" :loading="loadingSplit" @click="runJob('split')">Kích Hoạt Rã Lớp</BaseButton>
      </div>
    </BaseCard>

    <BaseCard type="default" variant="outline" class="border-orange-100 hover:border-orange-300 transition-all">
      <div class="p-4 flex flex-col h-full">
        <div class="flex items-center gap-3 mb-2">
          <div class="w-10 h-10 bg-orange-50 text-orange-500 rounded-xl flex items-center justify-center shrink-0">
            <el-icon class="text-xl"><MagicStick /></el-icon>
          </div>
          <h3 class="font-bold text-base text-gray-800 leading-tight">Nới Lỏng Sĩ Số</h3>
        </div>
        <p class="text-[11px] text-gray-500 mb-3 flex-1">Ép mở lớp bằng cách giảm yêu cầu sĩ số tối thiểu.</p>
        <BaseButton variant="warning" size="sm" class="w-full" :loading="loadingFallback" @click="runJob('fallback')">Ép Mở Lớp</BaseButton>
      </div>
    </BaseCard>

    <!-- <BaseCard type="default" variant="outline" class="border-rose-100 hover:border-rose-300 transition-all">
      <div class="p-4 flex flex-col h-full">
        <div class="flex items-center gap-3 mb-2">
          <div class="w-10 h-10 bg-rose-50 text-rose-600 rounded-xl flex items-center justify-center shrink-0">
            <el-icon class="text-xl"><Timer /></el-icon>
          </div>
          <h3 class="font-bold text-base text-gray-800 leading-tight">Quét Deadline</h3>
        </div>
        <p class="text-[11px] text-gray-500 mb-3 flex-1">Rà soát phạt chậm thanh toán & làm khảo sát.</p>
        <BaseButton variant="destructive" size="sm" class="w-full" :loading="loadingDeadline" @click="runJob('deadline')">Quét Hạn Chót</BaseButton>
      </div>
    </BaseCard> -->
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import AdminService from '@/modules/coaching_group/services/admin.service';
import { Connection, MagicStick, Timer, Scissor } from '@element-plus/icons-vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import { ElMessage } from 'element-plus';

const emit = defineEmits(['show-report']);
const loadingMatch = ref(false), loadingDeadline = ref(false), loadingFallback = ref(false), loadingSplit = ref(false);

const runJob = async (jobType: 'match' | 'deadline' | 'fallback' | 'split') => {
  try {
    let res: any;
    if (jobType === 'match') { loadingMatch.value = true; res = await AdminService.runMatchJob(); loadingMatch.value = false; } 
    else if (jobType === 'deadline') { loadingDeadline.value = true; res = await AdminService.runDeadlineCheckJob(); loadingDeadline.value = false; } 
    else if (jobType === 'fallback') { loadingFallback.value = true; res = await AdminService.runFallbackJob(); loadingFallback.value = false; }
    else { loadingSplit.value = true; res = await AdminService.runSplitClassJob(); loadingSplit.value = false; }
    
    if (res?.code === 1000 || res?.code === 200) { 
      
      // 🔥 FIX TẠI ĐÂY: Xử lý linh hoạt dữ liệu trả về để render ra Popup
      let displayDetails: string[] = [];
      
      if (res.result) {
        if (Array.isArray(res.result)) {
           // Nếu backend trả về mảng String (như cấu trúc cũ)
           displayDetails = res.result;
        } else if (typeof res.result === 'object') {
           // Nếu backend trả về Object (cấu trúc mới, ví dụ: { total_new_matches: 5 })
           for (const [key, value] of Object.entries(res.result)) {
             // Dịch các key tiếng Anh sang tiếng Việt cho thân thiện
             let label = key;
             if (key === 'total_new_matches' || key === 'totalNewMatches') label = 'Số học viên vừa được ghép mới';
             else if (key === 'classes_upscaled' || key === 'classesUpscaled') label = 'Số lớp được nới lỏng sĩ số';
             else if (key === 'notifications_sent' || key === 'notificationsSent') label = 'Số học viên được cứu vớt';
             else if (key === 'users_kicked' || key === 'usersKicked') label = 'Học viên bị đá khỏi lớp do quá hạn';
             else if (key === 'waitlist_promoted' || key === 'waitlistPromoted') label = 'Học viên bị phạt rớt xuống nhóm chờ';
             
             displayDetails.push(`${label}: ${value}`);
           }
        }
      }

      emit('show-report', {
        type: jobType,
        message: res.message || 'Thuật toán đã thực thi thành công!',
        details: displayDetails // Truyền mảng String đã được dịch thuật lên Modal
      });
    }
  } catch (e: any) {
    loadingMatch.value = loadingDeadline.value = loadingFallback.value = loadingSplit.value = false;
    ElMessage.error(e.response?.data?.message || 'Lỗi khi kích hoạt Job AI');
  }
};
</script>