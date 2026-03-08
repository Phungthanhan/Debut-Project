<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import DiscClientService from '../services/disc.service';

const route = useRoute();
const router = useRouter();
const attemptId = Number(route.params.id);

const progress = ref(0);
const messages = [
  'Đang tổng hợp điểm DISC...', 
  'Đang giải mã ma trận Holland...', 
  'Đang phân tích thông tin khảo sát...', 
  'AI đang thiết kế lộ trình dành riêng cho bạn...'
];
const currentMessage = ref(messages[0]);
let pollInterval: any = null;
let fakeProgressInterval: any = null;

onMounted(() => {
  // 1. Tạo thanh tiến trình giả lập (UX cho người dùng đỡ chán)
  fakeProgressInterval = setInterval(() => {
    if (progress.value < 95) progress.value += 3;
    const msgIndex = Math.floor((progress.value / 100) * messages.length);
    currentMessage.value = messages[msgIndex] || messages[messages.length - 1];
  }, 1000);

  // 2. Polling API (Mỗi 3 giây hỏi Server 1 lần xem có chưa)
  // 2. Polling API (Mỗi 3 giây hỏi Server 1 lần xem có chưa)
  pollInterval = setInterval(async () => {
    try {
      const res = await DiscClientService.getResultDetail(attemptId);
      if (res.code === 1000) {
         
         const currentStatus = res.result.status || '';
         // Bỏ dòng console.log cũ đi, thay bằng dòng này:
         console.log("📦 Toàn bộ data Backend trả về là:", res.result.status);
         
         // 1. IF SUCCESS (AI is done or Attempt is scored/completed)
         if (['PUBLISHED', 'PENDING_REVIEW', 'SCORED', 'COMPLETED'].includes(currentStatus)) {
            clearInterval(pollInterval);
            clearInterval(fakeProgressInterval);
            progress.value = 100;
            currentMessage.value = 'Hoàn tất! Đang chuyển hướng...';
            
            setTimeout(() => {
               router.push({ name: 'DiscResult', params: { id: attemptId } });
            }, 1000);
         } 
         // 2. IF AI FAILED (Still let the user see the basic result)
         else if (currentStatus === 'FAILED') {
            clearInterval(pollInterval);
            clearInterval(fakeProgressInterval);
            currentMessage.value = 'Có lỗi khi phân tích AI. Đang chuyển hướng...';
            
            setTimeout(() => {
               router.push({ name: 'DiscResult', params: { id: attemptId } });
            }, 1000);
         }

      }
    } catch (e) {
      // Ignore network errors during polling
    }
  }, 3000);
});

onUnmounted(() => {
  if (pollInterval) clearInterval(pollInterval);
  if (fakeProgressInterval) clearInterval(fakeProgressInterval);
});
</script>

<template>
  <div class="min-h-screen bg-[#002140] flex flex-col items-center justify-center p-4">
    <div class="text-center max-w-md w-full">
      <div class="relative w-32 h-32 mx-auto mb-8">
        <div class="absolute inset-0 bg-blue-500 rounded-full animate-ping opacity-20"></div>
        <div class="absolute inset-2 bg-blue-400 rounded-full animate-ping opacity-40" style="animation-delay: 0.2s"></div>
        <div class="absolute inset-4 bg-white rounded-full flex items-center justify-center shadow-[0_0_30px_rgba(59,130,246,0.5)] z-10">
          <span class="text-2xl font-black text-blue-600">{{ progress }}%</span>
        </div>
      </div>

      <h2 class="text-2xl font-bold text-white mb-2">Đang phân tích dữ liệu...</h2>
      <p class="text-blue-200 h-6 transition-all duration-300">{{ currentMessage }}</p>
      
      <div class="w-full bg-blue-900/50 rounded-full h-2 mt-8 overflow-hidden">
        <div class="bg-blue-400 h-2 rounded-full transition-all duration-500" :style="`width: ${progress}%`"></div>
      </div>
      
      <p class="text-xs text-blue-300/50 mt-4">Vui lòng không tắt trình duyệt trong quá trình này.</p>
    </div>
  </div>
</template>