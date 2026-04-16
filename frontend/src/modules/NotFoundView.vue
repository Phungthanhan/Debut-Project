<template>
  <div class="min-h-screen flex flex-col items-center justify-center bg-[var(--bg-body)] p-4 text-center">
    
    <div class="w-full max-w-md mb-8 animate-float">
      <svg viewBox="0 0 400 300" fill="none" xmlns="http://www.w3.org/2000/svg">
        <circle cx="200" cy="150" r="120" fill="var(--color-primary-bg)" opacity="0.5"/>
        
        <text x="50%" y="50%" dominant-baseline="middle" text-anchor="middle" 
              font-size="120" font-weight="900" fill="var(--color-royal)" style="font-family: var(--font-family)">
          404
        </text>
        
        <circle cx="80" cy="80" r="10" fill="var(--color-accent)"/>
        <circle cx="320" cy="220" r="15" fill="var(--color-primary)"/>
        
        <path d="M100 250 Q 200 280 300 250" stroke="var(--text-disabled)" stroke-width="2" stroke-dasharray="8 8"/>
      </svg>
    </div>

    <h1 class="text-[var(--text-2xl)] font-[var(--fw-bold)] text-[var(--text-primary)] mb-3">
      Không tìm thấy trang
    </h1>
    
    <p class="text-[var(--text-secondary)] text-[var(--text-base)] max-w-md mb-8">
      Rất tiếc, trang bạn đang tìm kiếm không tồn tại hoặc đã bị di chuyển.
      Hãy kiểm tra lại đường dẫn hoặc quay về trang chủ.
    </p>

    <div class="flex flex-col sm:flex-row gap-4 w-full max-w-xs sm:max-w-md justify-center">
      <BaseButton 
        variant="outline" 
        class="w-full sm:w-auto px-6"
        @click="goBack"
      >
        ← Quay lại
      </BaseButton>

      <BaseButton 
        variant="default" 
        class="w-full sm:w-auto px-6 bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] text-white"
        @click="goHome"
      >
        Về Trang chủ
      </BaseButton>
    </div>

  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const router = useRouter();

const goBack = () => {
  // Quay lại trang liền trước trong lịch sử duyệt
  if (window.history.length > 1) {
    router.back();
  } else {
    router.push('/');
  }
};

const goHome = () => {
  // Về trang Dashboard/Home
  router.push('/');
};
</script>

<style scoped>
/* Hiệu ứng bay nhẹ cho hình ảnh */
.animate-float {
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0% { transform: translateY(0px); }
  50% { transform: translateY(-15px); }
  100% { transform: translateY(0px); }
}
</style>