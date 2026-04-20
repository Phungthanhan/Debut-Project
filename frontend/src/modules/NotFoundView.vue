<template>
  <div class="not-found-container min-h-screen w-full flex flex-col items-center justify-center relative overflow-hidden bg-[#F8FAFC]">
    
    <div class="absolute top-[-10%] left-[-10%] w-96 h-96 bg-blue-400/20 rounded-full blur-3xl mix-blend-multiply animate-blob"></div>
    <div class="absolute top-[20%] right-[-10%] w-96 h-96 bg-indigo-400/20 rounded-full blur-3xl mix-blend-multiply animate-blob animation-delay-2000"></div>
    <div class="absolute bottom-[-20%] left-[20%] w-96 h-96 bg-cyan-400/20 rounded-full blur-3xl mix-blend-multiply animate-blob animation-delay-4000"></div>

    <div class="relative z-10 flex flex-col items-center max-w-2xl px-6 py-12 text-center">
      
      <img src="@/assets/images/about/Logo.png" alt="GoalIn Logo" class="h-14 mb-10 drop-shadow-md animate-fade-in-down" />

      <div class="relative w-full max-w-[400px] mb-8 animate-float">
        <svg viewBox="0 0 400 300" fill="none" xmlns="http://www.w3.org/2000/svg" class="w-full h-auto drop-shadow-2xl">
          <ellipse cx="200" cy="260" rx="140" ry="20" fill="#E2E8F0" />
          
          <text x="50%" y="55%" dominant-baseline="middle" text-anchor="middle" 
                font-size="140" font-weight="900" fill="#1E293B" style="font-family: 'Inter', sans-serif; letter-spacing: -5px;">
            404
          </text>
          
          <text x="50%" y="55%" dominant-baseline="middle" text-anchor="middle" 
                font-size="140" font-weight="900" fill="url(#paint0_linear)" style="font-family: 'Inter', sans-serif; letter-spacing: -5px; opacity: 0.9;">
            404
          </text>

          <circle cx="80" cy="80" r="12" fill="#3B82F6" class="animate-pulse-slow" />
          <rect x="300" y="60" width="16" height="16" rx="4" fill="#6366F1" transform="rotate(45 300 60)" class="animate-float-delayed" />
          <circle cx="340" cy="200" r="8" fill="#06B6D4" class="animate-pulse-slow" />
          <path d="M100 240 Q 200 280 300 240" stroke="#CBD5E1" stroke-width="3" stroke-linecap="round" stroke-dasharray="10 10"/>

          <defs>
            <linearGradient id="paint0_linear" x1="100" y1="50" x2="300" y2="200" gradientUnits="userSpaceOnUse">
              <stop stop-color="#3B82F6" />
              <stop offset="1" stop-color="#6366F1" />
            </linearGradient>
          </defs>
        </svg>
      </div>

      <div class="animate-fade-in-up">
        <h1 class="text-4xl md:text-5xl font-black text-slate-900 mb-4 tracking-tight">
          Không tìm thấy trang
        </h1>
        <p class="text-slate-500 text-base md:text-lg max-w-md mx-auto mb-10 leading-relaxed">
          Rất tiếc, trang bạn đang tìm kiếm không tồn tại, đã bị gỡ bỏ hoặc bạn không có quyền truy cập.
        </p>

        <div class="flex flex-col sm:flex-row gap-4 justify-center items-center w-full">
          <button 
            @click="goBack"
            class="group relative w-full sm:w-auto px-8 py-3.5 bg-white text-slate-700 font-bold rounded-2xl border border-slate-200 hover:border-slate-300 hover:bg-slate-50 hover:shadow-sm transition-all duration-300 flex items-center justify-center gap-2 overflow-hidden"
          >
            <span class="transform group-hover:-translate-x-1 transition-transform duration-300">←</span>
            Quay lại
          </button>

          <button 
            @click="goHome"
            class="group w-full sm:w-auto px-8 py-3.5 bg-gradient-to-r from-blue-600 to-indigo-600 text-white font-bold rounded-2xl shadow-lg shadow-blue-500/30 hover:shadow-blue-500/50 hover:-translate-y-0.5 transition-all duration-300 flex items-center justify-center gap-2"
          >
            Về Trang chủ
            <span class="transform group-hover:translate-x-1 transition-transform duration-300">→</span>
          </button>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';

const router = useRouter();

const goBack = () => {
  if (window.history.length > 1) {
    router.back();
  } else {
    router.push('/');
  }
};

const goHome = () => {
  router.push('/');
};
</script>

<style scoped>
/* Hiệu ứng trôi nổi cho khối hình chính */
.animate-float {
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-15px); }
}

/* Hiệu ứng trôi nổi trễ nhịp cho các vật thể nhỏ */
.animate-float-delayed {
  animation: float 5s ease-in-out infinite 2s;
}

/* Hiệu ứng nhấp nháy chậm */
.animate-pulse-slow {
  animation: pulse 4s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: .5; transform: scale(0.9); }
}

/* Hiệu ứng chuyển động của các khối màu Background (Blobs) */
.animate-blob {
  animation: blob 10s infinite alternate;
}
.animation-delay-2000 {
  animation-delay: 2s;
}
.animation-delay-4000 {
  animation-delay: 4s;
}

@keyframes blob {
  0% { transform: translate(0px, 0px) scale(1); }
  33% { transform: translate(30px, -50px) scale(1.1); }
  66% { transform: translate(-20px, 20px) scale(0.9); }
  100% { transform: translate(0px, 0px) scale(1); }
}

/* Hiệu ứng Fade in cho nội dung khi load trang */
.animate-fade-in-down {
  animation: fadeInDown 0.8s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

.animate-fade-in-up {
  animation: fadeInUp 0.8s cubic-bezier(0.16, 1, 0.3, 1) forwards;
  opacity: 0;
  animation-delay: 0.2s;
}

@keyframes fadeInDown {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>