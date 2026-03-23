<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElIcon } from 'element-plus';
import { 
  Promotion, Compass, DataLine, Lock, UserFilled, CirclePlus, Right
} from '@element-plus/icons-vue';

const router = useRouter();

// --- 1. Timer Logic cho Section [L] Lock-seat ---
const timeRemaining = ref(299); // 4 phút 59 giây
let timerInterval: ReturnType<typeof setInterval>;

const formattedTime = () => {
  const m = Math.floor(timeRemaining.value / 60).toString().padStart(2, '0');
  const s = (timeRemaining.value % 60).toString().padStart(2, '0');
  return `${m}:${s}`;
};

// --- 2. Observer Logic cho Scroll Reveal ---
const observer = ref<IntersectionObserver | null>(null);

onMounted(() => {
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });

  // Bắt đầu đếm ngược
  timerInterval = setInterval(() => {
    if (timeRemaining.value > 0) timeRemaining.value--;
  }, 1000);

  // Scroll Reveal Observer
  observer.value = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('animate-reveal-in');
        observer.value?.unobserve(entry.target);
      }
    });
  }, { threshold: 0.1, rootMargin: '0px 0px -50px 0px' });

  document.querySelectorAll('.scroll-hidden').forEach((el) => {
    observer.value?.observe(el);
  });
});

onUnmounted(() => {
  clearInterval(timerInterval);
  observer.value?.disconnect();
});

// Mock Data Instructors (Đã dịch Role sang tiếng Việt)
const instructors = [
  { name: 'Tiến sĩ Alex Nova', role: 'Chiến Lược Gia Sự Nghiệp', img: 'https://i.pravatar.cc/300?img=11' },
  { name: 'Sarah Jin', role: 'Chuyên Gia Đào Tạo DISC', img: 'https://i.pravatar.cc/300?img=5' },
  { name: 'Marcus Cole', role: 'Cố Vấn Cấp Cao', img: 'https://i.pravatar.cc/300?img=8' },
];
</script>

<template>
  <div class="bg-[#050B14] min-h-screen text-slate-200 font-sans overflow-x-hidden selection:bg-cyan-500 selection:text-white">
    
    <div class="fixed top-[-20%] left-[-10%] w-[50vw] h-[50vw] bg-cyan-600/10 rounded-full blur-[120px] pointer-events-none z-0"></div>
    <div class="fixed bottom-[-20%] right-[-10%] w-[40vw] h-[40vw] bg-orange-500/10 rounded-full blur-[120px] pointer-events-none z-0"></div>

    <section class="relative min-h-[90vh] flex items-center justify-center pt-20 z-10 overflow-hidden">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[2%] z-0" style="--glow-color: rgba(34, 211, 238, 0.4);">G</div>
      
      <div class="container mx-auto px-6 relative z-10">
        <div class="absolute top-10 left-10 md:left-20 w-56 p-4 rounded-2xl bg-white/5 backdrop-blur-xl border border-white/10 shadow-[0_0_30px_rgba(34,211,238,0.15)] animate-float-slow hidden md:block">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-cyan-500/20 flex items-center justify-center text-cyan-400"><el-icon><CirclePlus/></el-icon></div>
            <div>
              <p class="text-xs text-slate-400 font-medium uppercase tracking-wider">Tăng Trưởng</p>
              <p class="text-lg font-black text-white">98% Thành Công</p>
            </div>
          </div>
        </div>

        <div class="absolute bottom-10 right-10 md:right-20 w-56 p-4 rounded-2xl bg-white/5 backdrop-blur-xl border border-white/10 shadow-[0_0_30px_rgba(249,115,22,0.15)] animate-float-slow delay-1000 hidden md:block">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-orange-500/20 flex items-center justify-center text-orange-400"><el-icon><Promotion/></el-icon></div>
            <div>
              <p class="text-xs text-slate-400 font-medium uppercase tracking-wider">Cộng Đồng</p>
              <p class="text-lg font-black text-white">5,000+ Học Viên</p>
            </div>
          </div>
        </div>

        <div class="text-center max-w-5xl mx-auto scroll-hidden">
          <h2 class="text-cyan-400 font-black tracking-[0.3em] uppercase text-sm md:text-base mb-6 drop-shadow-[0_0_10px_rgba(34,211,238,0.8)]">
            [G] Khởi Nguồn Phát Triển
          </h2>
          <h1 class="text-5xl md:text-7xl lg:text-[6rem] font-black text-white leading-tight tracking-tighter mb-8">
            Khai Phá <br/>
            <span class="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 via-blue-500 to-orange-500 animate-gradient-x">
              Đỉnh Cao Sự Nghiệp
            </span>
          </h1>
          <p class="text-lg md:text-2xl text-slate-400 font-medium max-w-3xl mx-auto mb-12">
            Bước vào kỷ nguyên thấu hiểu bản thân. Hệ thống dữ liệu phân tích chuyên sâu, được thiết kế riêng cho những nhà kiến tạo tương lai.
          </p>
          <button @click="router.push('/auth/register')" class="group relative inline-flex items-center justify-center px-8 py-4 font-black text-white transition-all duration-300 ease-in-out bg-cyan-600 border border-cyan-400 rounded-full overflow-hidden hover:scale-105 hover:shadow-[0_0_40px_rgba(34,211,238,0.6)]">
            <span class="absolute inset-0 w-full h-full -mt-1 rounded-lg opacity-30 bg-gradient-to-b from-transparent via-transparent to-black"></span>
            <span class="relative flex items-center gap-2 text-lg">Bắt Đầu Hành Trình <el-icon class="group-hover:translate-x-1 transition-transform"><Right/></el-icon></span>
          </button>
        </div>
      </div>
    </section>

    <section class="py-32 relative z-10 border-t border-white/5 bg-[#080D1A] overflow-hidden">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[5%] z-0" style="--glow-color: rgba(249, 115, 22, 0.3);">O</div>

      <div class="container mx-auto px-6 relative z-10">
        <div class="text-center mb-20 scroll-hidden">
          <h2 class="text-orange-500 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(249,115,22,0.8)]">[O] Định Hướng</h2>
          <h3 class="text-4xl md:text-5xl font-black text-white">Lộ Trình Cá Nhân Hóa</h3>
        </div>

        <div class="max-w-4xl mx-auto relative">
          <div class="absolute left-[27px] md:left-1/2 top-0 bottom-0 w-1 bg-gradient-to-b from-cyan-500 via-orange-500 to-transparent md:-translate-x-1/2 rounded-full shadow-[0_0_15px_rgba(34,211,238,0.5)]"></div>

          <div class="relative flex flex-col gap-16 md:gap-24">
            <div v-for="(step, index) in ['Khám Phá Tính Cách Cốt Lõi', 'Định Vị Ngành Nghề Phù Hợp', 'Tăng Tốc Phát Triển Năng Lực']" :key="index" class="flex flex-col md:flex-row items-center gap-8 md:gap-16 scroll-hidden group">
              <div class="md:w-1/2 flex justify-end order-2 md:order-1 w-full pl-20 md:pl-0">
                <div class="bg-white/5 backdrop-blur-md p-6 md:p-8 rounded-2xl border border-white/10 w-full hover:border-cyan-400/50 hover:shadow-[0_0_30px_rgba(34,211,238,0.1)] transition-all duration-500 text-left md:text-right">
                  <h4 class="text-xl font-black text-white mb-2">Giai đoạn 0{{ index + 1 }}</h4>
                  <p class="text-slate-400 font-medium">{{ step }}</p>
                </div>
              </div>
              <div class="absolute left-0 md:left-1/2 w-14 h-14 bg-[#050B14] rounded-full border-4 border-cyan-400 md:-translate-x-1/2 flex items-center justify-center shadow-[0_0_20px_rgba(34,211,238,0.5)] z-10 group-hover:scale-125 transition-transform duration-300">
                <div class="w-4 h-4 bg-orange-500 rounded-full animate-ping"></div>
              </div>
              <div class="md:w-1/2 order-3 hidden md:block"></div> 
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="py-32 relative z-10 overflow-hidden">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[2%] z-0" style="--glow-color: rgba(34, 211, 238, 0.4);">A</div>

      <div class="container mx-auto px-6 relative z-10">
        <div class="flex flex-col lg:flex-row items-center gap-16">
          <div class="lg:w-1/2 scroll-hidden">
            <h2 class="text-cyan-400 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(34,211,238,0.8)]">[A] Đánh Giá</h2>
            <h3 class="text-4xl md:text-5xl font-black text-white mb-6">BÀI TEST TÍNH CÁCH</h3>
            <p class="text-lg text-slate-400 leading-relaxed mb-8">
              Trải nghiệm mô hình DISC ở một tầm cao mới. Thuật toán độc quyền của chúng tôi phân tích câu trả lời của bạn thành một ma trận tâm lý đa chiều, trực quan và chính xác.
            </p>
            <ul class="space-y-4">
              <li class="flex items-center gap-4 text-slate-300 font-medium"><div class="w-2 h-2 rounded-full bg-cyan-400 shadow-[0_0_10px_rgba(34,211,238,1)]"></div> Phân tích dữ liệu Thời gian thực</li>
              <li class="flex items-center gap-4 text-slate-300 font-medium"><div class="w-2 h-2 rounded-full bg-orange-500 shadow-[0_0_10px_rgba(249,115,22,1)]"></div> Mô phỏng Môi trường Dự đoán</li>
            </ul>
          </div>
          
          <div class="lg:w-1/2 w-full scroll-hidden">
            <div class="relative w-full aspect-square md:aspect-video rounded-3xl bg-white/5 backdrop-blur-2xl border border-white/10 p-6 shadow-[0_0_50px_rgba(34,211,238,0.1)] flex items-center justify-center overflow-hidden">
              <div class="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')] opacity-5"></div>
              
              <div class="relative w-48 h-48 md:w-64 md:h-64 border border-white/20 rounded-full flex items-center justify-center animate-[spin_20s_linear_infinite]">
                
                <div class="absolute top-7 left-[60%] -translate-x-1/2 -translate-y-1/2 flex items-center justify-center">
                    <div class="w-14 h-14 bg-red-500/20 border border-red-500 rounded-full flex items-center justify-center shadow-[0_0_20px_rgba(239,68,68,0.8)] text-red-500 font-black animate-[reverse-spin_20s_linear_infinite] tooltip-container" title="Thống trị">D</div>
                </div>

                <div class="absolute top-[85%] left-[35%] -translate-x-1/2 translate-y-1/2 flex items-center justify-center">
                    <div class="w-14 h-14 bg-blue-500/20 border border-blue-500 rounded-full flex items-center justify-center shadow-[0_0_20px_rgba(59,130,246,0.8)] text-blue-500 font-black animate-[reverse-spin_20s_linear_infinite]" title="Tuân thủ">C</div>
                </div>

                <div class="absolute left-0 top-1/2 -translate-y-1/2 -translate-x-1/2 flex items-center justify-center">
                    <div class="w-14 h-14 bg-yellow-500/20 border border-yellow-500 rounded-full flex items-center justify-center shadow-[0_0_20px_rgba(234,179,8,0.8)] text-yellow-500 font-black animate-[reverse-spin_20s_linear_infinite]" title="Ảnh hưởng">I</div>
                </div>

                <div class="absolute right-[-3px] top-[70%] -translate-y-1/2 translate-x-1/2 flex items-center justify-center">
                    <div class="w-14 h-14 bg-green-500/20 border border-green-500 rounded-full flex items-center justify-center shadow-[0_0_20px_rgba(34,197,94,0.8)] text-green-500 font-black animate-[reverse-spin_20s_linear_infinite] tooltip-container" title="Kiên định">S</div>
                </div>
                
                <div class="w-full h-full absolute inset-0 border-2 border-cyan-400/30 rounded-full scale-50"></div>
                <svg class="absolute inset-0 w-full h-full" viewBox="0 0 100 100">
                  <polygon points="50,10 90,50 50,90 10,50" fill="rgba(34,211,238,0.1)" stroke="#22d3ee" stroke-width="1"/>
                </svg>
              </div>
              </div>
          </div>
        </div>
      </div>
    </section>

    <section class="py-24 relative z-10 bg-orange-950/20 border-y border-orange-500/20 overflow-hidden">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[5%] z-0" style="--glow-color: rgba(249, 115, 22, 0.3);">L</div>

      <div class="container mx-auto px-6 text-center scroll-hidden relative z-10">
        <h2 class="text-orange-500 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(249,115,22,0.8)]">[L] Hệ Thống Lock-Seat</h2>
        <h3 class="text-3xl md:text-5xl font-black text-white mb-8">Bảo Đảm Quyền Lợi Của Bạn</h3>
        
        <div class="inline-flex flex-col items-center justify-center p-8 md:p-12 rounded-[2.5rem] bg-black/40 backdrop-blur-xl border border-orange-500/30 shadow-[0_0_60px_rgba(249,115,22,0.15)]">
          <p class="text-slate-400 font-medium mb-4 uppercase tracking-widest text-sm">Suất Đăng Ký Hết Hạn Trong</p>
          <div class="text-6xl md:text-8xl font-black text-transparent bg-clip-text bg-gradient-to-b from-orange-400 to-red-600 tabular-nums drop-shadow-[0_0_20px_rgba(249,115,22,0.5)] mb-8">
            {{ formattedTime() }}
          </div>
          
          <div class="flex items-center gap-4 text-slate-300 font-bold bg-white/5 py-3 px-6 rounded-full border border-white/10">
            <el-icon class="text-cyan-400 text-xl"><Lock/></el-icon>
            Cổng Thanh Toán Bảo Mật Quốc Tế
          </div>
        </div>
      </div>
    </section>

    <section class="py-32 relative z-10 overflow-hidden">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[2%] z-0" style="--glow-color: rgba(34, 211, 238, 0.4);">I</div>

      <div class="container mx-auto px-6 relative z-10">
        <div class="text-center mb-20 scroll-hidden">
          <h2 class="text-cyan-400 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(34,211,238,0.8)]">[I] Chuyên Gia</h2>
          <h3 class="text-4xl md:text-5xl font-black text-white">Đội Ngũ Dẫn Đường Tinh Hoa</h3>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div v-for="(ins, idx) in instructors" :key="idx" class="scroll-hidden">
            <div class="group relative rounded-3xl bg-[#0a0f1c] border border-white/10 overflow-hidden cursor-pointer transition-all duration-500 hover:-translate-y-4 hover:border-cyan-400/50 hover:shadow-[0_0_40px_rgba(34,211,238,0.2)]">
              <div class="absolute inset-0 bg-gradient-to-b from-transparent to-[#050B14] z-10"></div>
              <img :src="ins.img" alt="Instructor" class="w-full aspect-[4/5] object-cover filter grayscale group-hover:grayscale-0 transition-all duration-500 transform group-hover:scale-110" />
              
              <div class="absolute bottom-0 left-0 w-full p-8 z-20 transform translate-y-4 group-hover:translate-y-0 transition-transform duration-500">
                <div class="w-10 h-1 bg-orange-500 mb-4 rounded-full shadow-[0_0_10px_rgba(249,115,22,0.8)]"></div>
                <h4 class="text-2xl font-black text-white mb-1">{{ ins.name }}</h4>
                <p class="text-cyan-400 font-medium uppercase tracking-wider text-sm">{{ ins.role }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="py-32 relative z-10 border-t border-white/10 bg-gradient-to-b from-transparent to-cyan-950/20 overflow-hidden">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[5%] z-0" style="--glow-color: rgba(255, 68, 236, 0.3);">N</div>

      <div class="container mx-auto px-6 text-center scroll-hidden relative z-10">
        <h2 class="text-white font-black tracking-[0.3em] uppercase text-sm mb-6 opacity-50">[N] Bước Tiếp Theo</h2>
        <h3 class="text-5xl md:text-7xl font-black text-white mb-12">
          Sẵn Sàng <span class="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-orange-500 drop-shadow-[0_0_20px_rgba(249,115,22,0.5)]">Bứt Phá?</span>
        </h3>
        
        <button @click="router.push('/auth/register')" class="relative inline-flex group">
          <div class="absolute transition-all duration-1000 opacity-70 -inset-px bg-gradient-to-r from-[#44BCFF] via-[#FF44EC] to-[#FF675E] rounded-full blur-lg group-hover:opacity-100 group-hover:-inset-1 group-hover:duration-200 animate-tilt"></div>
          <div class="relative inline-flex items-center justify-center px-12 py-6 text-xl font-black text-white transition-all duration-200 bg-[#050B14] border border-white/20 rounded-full focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 uppercase tracking-wide">
            Kích Hoạt Tài Khoản Ngay
          </div>
        </button>
      </div>
    </section>

  </div>
</template>

<style scoped>
/* 🌟 CSS CHO CHỮ CÁI KHỔNG LỒ (WATERMARK) 🌟 */
.giant-letter {
  font-size: 18rem;
  line-height: 1;
  font-weight: 900;
  color: transparent;
  -webkit-text-stroke: 3px var(--glow-color);
  pointer-events: none;
  user-select: none;
  animation: breathe 6s infinite alternate ease-in-out;
  transform: translateY(-50%);
}
@media (min-width: 768px) {
  .giant-letter { font-size: 35rem; -webkit-text-stroke: 4px var(--glow-color); }
}
@media (min-width: 1024px) {
  .giant-letter { font-size: 45rem; }
}

@keyframes breathe {
  0% { filter: drop-shadow(0 0 20px var(--glow-color)); opacity: 0.15; }
  100% { filter: drop-shadow(0 0 60px var(--glow-color)); opacity: 0.4; }
}

/* Các Animation phụ trợ */
@keyframes reverse-spin {
  from { transform: translateY(-50%) rotate(360deg); }
  to { transform: translateY(-50%) rotate(0deg); }
}
.animate-\[reverse-spin_20s_linear_infinite\] {
  animation: reverse-spin 20s linear infinite;
}

@keyframes float-slow {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}
.animate-float-slow {
  animation: float-slow 6s ease-in-out infinite;
}

@keyframes gradient-x {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}
.animate-gradient-x {
  background-size: 200% 200%;
  animation: gradient-x 5s ease infinite;
}

@keyframes tilt {
  0%, 50%, 100% { transform: rotate(0deg); }
  25% { transform: rotate(1deg); }
  75% { transform: rotate(-1deg); }
}
.animate-tilt {
  animation: tilt 10s infinite linear;
}

/* Scroll Reveal Logic */
.scroll-hidden {
  opacity: 0;
  transform: translateY(40px);
  transition: opacity 0.8s cubic-bezier(0.25, 1, 0.5, 1), transform 0.8s cubic-bezier(0.25, 1, 0.5, 1);
}
.animate-reveal-in {
  opacity: 1;
  transform: translateY(0);
}
</style>