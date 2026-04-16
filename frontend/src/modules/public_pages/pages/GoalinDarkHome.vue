<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { ElIcon } from 'element-plus';
import { 
  Promotion, Compass, DataLine, Lock, UserFilled, CirclePlus, Right
} from '@element-plus/icons-vue';

const router = useRouter();

// --- 0. Intro Animation State ---
const showIntro = ref(false); 
const flyActive = ref(false);

// --- 1. Timer & Slideshow Logic (Section Lock-seat) ---
const timeRemaining = ref(50); // Bắt đầu ở 50 giây
const hasTimerExpiredOnce = ref(false); 
let timerInterval: ReturnType<typeof setInterval>;
let slideInterval: ReturnType<typeof setInterval>;

const currentSlide = ref(0);
const slideshowImages = [
  '/src/assets/images/about/hero-bg.png',
  '/src/assets/images/about/HopGoalin.png',
  '/src/assets/images/about/Cuochop.png'
];

const formattedTime = () => {
  const m = Math.floor(timeRemaining.value / 60).toString().padStart(2, '0');
  const s = (timeRemaining.value % 60).toString().padStart(2, '0');
  return `${m}:${s}`;
};

const startSlideshow = () => {
  slideInterval = setInterval(() => {
    currentSlide.value = (currentSlide.value + 1) % slideshowImages.length;
  }, 2000); 
};

// --- 2. Observer Logic cho Scroll Reveal ---
const observer = ref<IntersectionObserver | null>(null);

const initObserver = () => {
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
};

onMounted(() => {
  // 🌟 FIX SCROLL JUMP BUG: Ngăn trình duyệt tự động khôi phục vị trí cuộn cũ
  if ('scrollRestoration' in history) {
    history.scrollRestoration = 'manual';
  }
  document.body.style.overflow = 'hidden'; // Khóa cuộn ngay lập tức
  window.scrollTo({ top: 0, behavior: 'instant' });

  // 🌟 SMART INTRO LOGIC
  // Nhận diện xem có phải là Reload (F5) không
  const navEntries = performance.getEntriesByType("navigation");
  const isReload = navEntries.length > 0 && (navEntries[0] as PerformanceNavigationTiming).type === "reload";
  const hasPlayedIntro = sessionStorage.getItem('intro_played');

  // Nếu ĐÃ chơi intro VÀ KHÔNG PHẢI là reload -> Bỏ qua Intro
  if (hasPlayedIntro === 'true' && !isReload) {
    showIntro.value = false;
    document.body.style.overflow = 'auto';
    nextTick(() => {
      window.scrollTo({ top: 0, behavior: 'instant' });
      initObserver();
    });
  } else {
    // Chạy Intro (Lần đầu truy cập hoặc vừa nhấn F5)
    showIntro.value = true;
    window.scrollTo({ top: 0, behavior: 'instant' });

    // Intro Sequence (1.2s total)
    setTimeout(() => {
      flyActive.value = true; // Chữ bắt đầu bay
    }, 400);

    setTimeout(() => {
      showIntro.value = false;
      sessionStorage.setItem('intro_played', 'true'); // Lưu cờ sau khi hoàn thành
      
      document.body.style.overflow = 'auto'; // Mở khóa cuộn
      
      nextTick(() => {
        window.scrollTo({ top: 0, behavior: 'instant' }); // Ép về đầu trang lần cuối cho chắc chắn
        initObserver(); 
      });
    }, 1200); 
  }

  // --- 3. Timer Logic ---
  timerInterval = setInterval(() => {
    if (timeRemaining.value > 0) {
      timeRemaining.value--;
    } else {
      if (!hasTimerExpiredOnce.value) {
        hasTimerExpiredOnce.value = true;
        startSlideshow(); 
      }
      timeRemaining.value = 50; 
    }
  }, 1000);
});

onUnmounted(() => {
  clearInterval(timerInterval);
  if (slideInterval) clearInterval(slideInterval);
  observer.value?.disconnect();
  document.body.style.overflow = 'auto'; 
});

// --- 4. Mock Data Instructors ---
const baseInstructors = [
  { name: 'Tiến sĩ Alex Nova', role: 'Chiến Lược Gia Sự Nghiệp', img: 'https://i.pravatar.cc/300?img=11', quote: '"Thành công không đến từ may mắn, nó đến từ việc bạn chuẩn bị sẵn sàng cho những cơ hội."' },
  { name: 'Sarah Jin', role: 'Chuyên Gia Đào Tạo DISC', img: 'https://i.pravatar.cc/300?img=5', quote: '"Thấu hiểu bản thân là bước đầu tiên để làm chủ mọi kỹ năng giao tiếp và lãnh đạo đội nhóm."' },
  { name: 'Marcus Cole', role: 'Cố Vấn Cấp Cao', img: 'https://i.pravatar.cc/300?img=8', quote: '"Sự nghiệp của bạn là một cuộc chạy marathon. Hãy trang bị đúng hướng để không bị kiệt sức."' },
];

const marqueeInstructors = [...baseInstructors, ...baseInstructors, ...baseInstructors];
</script>

<template>
  <transition name="fade">
    <div v-if="showIntro" class="fixed inset-0 z-[9999] bg-slate-50 flex flex-col items-center justify-center overflow-hidden">
      <div class="flex flex-col items-center justify-center" :class="{ 'fly-active': flyActive }">
        <img src="@/assets/images/about/Logo.png" alt="Goalin Logo" class="w-56 md:w-80 h-auto mb-12 intro-logo drop-shadow-[0_10px_30px_rgba(0,0,0,0.15)]" />
        
        <div class="flex gap-3 md:gap-4 text-7xl md:text-9xl font-black tracking-widest uppercase">
          <span class="fly-letter l-g text-3d-cyan">G</span>
          <span class="fly-letter l-o text-3d-orange">O</span>
          <span class="fly-letter l-a text-3d-blue">A</span>
          <span class="fly-letter l-l text-3d-purple">L</span>
          <span class="fly-letter l-i text-3d-green">I</span>
          <span class="fly-letter l-n text-3d-red">N</span>
        </div>
      </div>
    </div>
  </transition>

  <div 
    class="bg-slate-50 min-h-screen text-slate-700 font-sans overflow-x-hidden selection:bg-cyan-500 selection:text-white transition-opacity duration-800"
    :class="{ 'opacity-0 h-screen overflow-hidden': showIntro, 'opacity-100': !showIntro }"
  >
    <div class="fixed top-0 left-[-10%] w-[50vw] h-[50vw] bg-cyan-400/20 rounded-full blur-[150px] pointer-events-none z-0"></div>
    <div class="fixed bottom-1/2 right-[-10%] w-[40vw] h-[40vw] bg-orange-400/20 rounded-full blur-[150px] pointer-events-none z-0"></div>
    <div class="fixed bottom-0 left-1/4 w-[60vw] h-[40vw] bg-blue-400/15 rounded-full blur-[150px] pointer-events-none z-0"></div>

    <section class="relative min-h-[100vh] flex items-center justify-center pt-20 z-10 overflow-hidden bg-gradient-to-b from-transparent to-cyan-50/80">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[2%] z-0" style="--fill-color: rgba(6, 182, 212, 0.08); --stroke-color: rgba(6, 182, 212, 0.25);">G</div>
      
      <div class="container mx-auto px-6 relative z-10">
        <div class="absolute top-10 left-10 md:left-20 w-56 p-4 rounded-2xl bg-white/80 backdrop-blur-xl shadow-[0_15px_40px_rgba(6,182,212,0.15)] animate-float-slow hidden md:block">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-cyan-100 flex items-center justify-center text-cyan-600"><el-icon><CirclePlus/></el-icon></div>
            <div>
              <p class="text-xs text-slate-500 font-bold uppercase tracking-wider">Tăng Trưởng</p>
              <p class="text-lg font-black text-slate-800">98% Thành Công</p>
            </div>
          </div>
        </div>

        <div class="absolute bottom-10 right-10 md:right-20 w-56 p-4 rounded-2xl bg-white/80 backdrop-blur-xl shadow-[0_15px_40px_rgba(249,115,22,0.15)] animate-float-slow delay-1000 hidden md:block">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-orange-100 flex items-center justify-center text-orange-600"><el-icon><Promotion/></el-icon></div>
            <div>
              <p class="text-xs text-slate-500 font-bold uppercase tracking-wider">Cộng Đồng</p>
              <p class="text-lg font-black text-slate-800">5,000+ Học Viên</p>
            </div>
          </div>
        </div>

        <div class="text-center max-w-5xl mx-auto scroll-hidden">
          <h2 class="text-cyan-600 font-black tracking-[0.3em] uppercase text-sm md:text-base mb-6 drop-shadow-[0_0_10px_rgba(6,182,212,0.3)]">
            [GROWTH] Khởi Nguồn Phát Triển
          </h2>
          <h1 class="text-5xl md:text-7xl lg:text-[6.5rem] font-black text-slate-800 leading-tight tracking-tighter mb-8">
            Khai Phá <br/>
            <span class="text-transparent bg-clip-text bg-gradient-to-r from-cyan-500 via-blue-600 to-orange-500 animate-gradient-x drop-shadow-sm">
              Đỉnh Cao Sự Nghiệp
            </span>
          </h1>
          <p class="text-lg md:text-2xl text-slate-600 font-medium max-w-3xl mx-auto mb-12">
            Bước vào kỷ nguyên thấu hiểu bản thân. Hệ thống dữ liệu phân tích chuyên sâu, được thiết kế riêng cho những nhà kiến tạo tương lai.
          </p>
          <button @click="router.push('/auth/login')" class="group relative inline-flex items-center justify-center px-8 py-4 font-black text-white transition-all duration-300 bg-cyan-500 shadow-[0_10px_30px_rgba(6,182,212,0.4)] rounded-full hover:scale-105 hover:bg-cyan-400">
            <span class="relative flex items-center gap-2 text-lg">Bắt Đầu Hành Trình <el-icon class="group-hover:translate-x-1 transition-transform"><Right/></el-icon></span>
          </button>
        </div>
      </div>
    </section>

    <section class="py-32 relative z-10 overflow-hidden bg-gradient-to-b from-cyan-50/80 via-white to-orange-50/80">
      <div class="giant-letter absolute top-1/2 right-[-10%] md:right-[5%] z-0" style="--fill-color: rgba(249, 115, 22, 0.08); --stroke-color: rgba(249, 115, 22, 0.25);">O</div>

      <div class="container mx-auto px-6 relative z-10">
        <div class="text-center mb-20 scroll-hidden">
          <h2 class="text-orange-600 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(249,115,22,0.3)]">[ORIENTATION] Định Hướng</h2>
          <h3 class="text-4xl md:text-5xl font-black text-slate-800">Lộ Trình Cá Nhân Hóa</h3>
        </div>

        <div class="max-w-4xl mx-auto relative">
          <div class="absolute left-[27px] md:left-1/2 top-0 bottom-0 w-1 bg-gradient-to-b from-cyan-400 via-orange-400 to-purple-400 md:-translate-x-1/2 rounded-full shadow-[0_0_20px_rgba(249,115,22,0.4)]"></div>

          <div class="relative flex flex-col gap-16 md:gap-24">
            <div v-for="(step, index) in ['Khám Phá Tính Cách Cốt Lõi', 'Định Vị Ngành Nghề Phù Hợp', 'Tăng Tốc Phát Triển Năng Lực']" :key="index" class="flex flex-col md:flex-row items-center gap-8 md:gap-16 scroll-hidden group">
              <div class="md:w-1/2 flex justify-end order-2 md:order-1 w-full pl-20 md:pl-0">
                <div class="bg-white p-6 md:p-8 rounded-2xl shadow-[0_15px_40px_rgba(0,0,0,0.06)] w-full transition-all duration-500 hover:-translate-y-2 hover:shadow-[0_20px_50px_rgba(249,115,22,0.15)] text-left md:text-right">
                  <h4 class="text-xl font-black text-slate-800 mb-2">Giai đoạn 0{{ index + 1 }}</h4>
                  <p class="text-slate-600 font-medium">{{ step }}</p>
                </div>
              </div>
              
              <div class="absolute left-0 md:left-1/2 w-14 h-14 bg-white rounded-full border-[5px] border-orange-400 md:-translate-x-1/2 flex items-center justify-center shadow-[0_0_25px_rgba(249,115,22,0.4)] z-10 group-hover:scale-125 transition-transform duration-300">
                <div class="w-4 h-4 bg-orange-600 rounded-full animate-ping"></div>
              </div>
              <div class="md:w-1/2 order-3 hidden md:block"></div> 
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="py-32 relative z-10 overflow-hidden bg-gradient-to-b from-orange-50/80 via-blue-50/40 to-blue-50/80">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[2%] z-0" style="--fill-color: rgba(59, 130, 246, 0.08); --stroke-color: rgba(59, 130, 246, 0.25);">A</div>

      <div class="container mx-auto px-6 relative z-10">
        <div class="flex flex-col lg:flex-row items-center gap-16">
          <div class="lg:w-1/2 scroll-hidden">
            <h2 class="text-blue-600 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(59,130,246,0.3)]">[ASSESSMENT] Đánh Giá</h2>
            <h3 class="text-4xl md:text-5xl font-black text-slate-800 mb-6">BÀI TEST TÍNH CÁCH</h3>
            <p class="text-lg text-slate-700 leading-relaxed mb-8">
              Trải nghiệm mô hình DISC ở một tầm cao mới. Thuật toán độc quyền của chúng tôi phân tích câu trả lời của bạn thành một ma trận tâm lý đa chiều, trực quan và chính xác.
            </p>
            <ul class="space-y-4">
              <li class="flex items-center gap-4 text-slate-800 font-bold"><div class="w-3 h-3 rounded-full bg-blue-500 shadow-[0_0_15px_rgba(59,130,246,0.8)]"></div> Phân tích dữ liệu Thời gian thực</li>
              <li class="flex items-center gap-4 text-slate-800 font-bold"><div class="w-3 h-3 rounded-full bg-red-500 shadow-[0_0_15px_rgba(239,68,68,0.8)]"></div> Mô phỏng Môi trường Dự đoán</li>
            </ul>
          </div>
          
          <div class="lg:w-1/2 w-full scroll-hidden">
            <div class="relative w-full aspect-square md:aspect-video rounded-3xl bg-white/60 backdrop-blur-3xl border border-white p-6 shadow-[0_30px_80px_rgba(59,130,246,0.15)] flex items-center justify-center overflow-hidden">
              <div class="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')] opacity-[0.05]"></div>
              
              <div class="relative w-56 h-56 md:w-72 md:h-72 border border-blue-200 rounded-full flex items-center justify-center animate-[spin_20s_linear_infinite] shadow-inner">
                
                <div class="absolute top-6 left-[60%] -translate-x-1/2 -translate-y-1/2 flex items-center justify-center">
                    <div class="w-16 h-16 bg-red-500 rounded-full flex items-center justify-center shadow-[0_15px_30px_rgba(239,68,68,0.7)] text-white font-black text-2xl animate-[reverse-spin_20s_linear_infinite]" title="Thống trị">D</div>
                </div>

                <div class="absolute top-[85%] left-[35%] -translate-x-1/2 translate-y-1/2 flex items-center justify-center">
                    <div class="w-16 h-16 bg-blue-500 rounded-full flex items-center justify-center shadow-[0_15px_30px_rgba(59,130,246,0.7)] text-white font-black text-2xl animate-[reverse-spin_20s_linear_infinite]" title="Tuân thủ">C</div>
                </div>

                <div class="absolute left-[-10px] top-1/2 -translate-y-1/2 -translate-x-1/2 flex items-center justify-center">
                    <div class="w-16 h-16 bg-yellow-500 rounded-full flex items-center justify-center shadow-[0_15px_30px_rgba(234,179,8,0.7)] text-white font-black text-2xl animate-[reverse-spin_20s_linear_infinite]" title="Ảnh hưởng">I</div>
                </div>

                <div class="absolute right-[-15px] top-[70%] -translate-y-1/2 translate-x-1/2 flex items-center justify-center">
                    <div class="w-16 h-16 bg-green-500 rounded-full flex items-center justify-center shadow-[0_15px_30px_rgba(34,197,94,0.7)] text-white font-black text-2xl animate-[reverse-spin_20s_linear_infinite]" title="Kiên định">S</div>
                </div>
                
                <div class="w-full h-full absolute inset-0 border-4 border-blue-400/40 rounded-full scale-50 shadow-[0_0_40px_rgba(59,130,246,0.3)]"></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="py-32 relative z-10 overflow-hidden bg-gradient-to-b from-blue-50/80 via-purple-50/40 to-purple-50/80">
      <div class="giant-letter absolute top-1/2 right-[-10%] md:right-[5%] z-0" style="--fill-color: rgba(168, 85, 247, 0.08); --stroke-color: rgba(168, 85, 247, 0.25);">L</div>

      <div class="container mx-auto px-6 scroll-hidden relative z-10">
        <div class="text-center mb-12">
          <h2 class="text-purple-600 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(168,85,247,0.3)]">[LOCK-SEAT] Cơ Hội Duy Nhất</h2>
          <h3 class="text-4xl md:text-5xl font-black text-slate-800">Bảo Đảm Quyền Lợi Của Bạn</h3>
        </div>
        
        <div class="flex flex-col md:flex-row items-center justify-center gap-12 transition-all duration-1000 w-full max-w-6xl mx-auto">
          
          <div 
            class="flex flex-col items-center justify-center p-8 md:p-12 rounded-[2.5rem] bg-white shadow-[0_20px_60px_rgba(168,85,247,0.15)] transition-all duration-1000"
            :class="hasTimerExpiredOnce ? 'md:w-1/3 scale-95 border border-purple-200' : 'w-full max-w-3xl scale-100 border-2 border-purple-300'"
          >
            <p class="text-slate-500 font-bold mb-4 uppercase tracking-widest text-sm text-center">Suất Đăng Ký Cập Nhật Mới Sau</p>
            <div 
              class="font-black text-transparent bg-clip-text bg-gradient-to-b from-purple-500 to-pink-500 tabular-nums drop-shadow-[0_5px_15px_rgba(168,85,247,0.3)] mb-8 transition-all duration-1000"
              :class="hasTimerExpiredOnce ? 'text-5xl md:text-6xl' : 'text-7xl md:text-8xl'"
            >
              {{ formattedTime() }}
            </div>
            <div class="flex items-center justify-center w-full gap-3 text-slate-700 font-bold bg-slate-50 py-3 px-6 rounded-full border border-slate-200 text-sm md:text-base whitespace-nowrap">
              <el-icon class="text-purple-500 text-xl"><Lock/></el-icon>
              Cổng Đăng Ký Bảo Mật
            </div>
          </div>

          <div v-if="hasTimerExpiredOnce" class="md:w-2/3 flex flex-col items-center md:items-start text-center md:text-left animate-fade-in-right">
            <h4 class="text-3xl md:text-5xl font-black text-slate-800 mb-8 leading-tight">
              HÃY BẮT ĐẦU THAM GIA VỚI <span class="text-transparent bg-clip-text bg-gradient-to-r from-purple-600 to-pink-500">GOALIN</span> NGAY THÔI NÀO!
            </h4>
            
            <div class="relative w-full aspect-video rounded-3xl overflow-hidden shadow-[0_20px_50px_rgba(0,0,0,0.1)] bg-white border border-slate-100">
              <transition-group name="slide-fade">
                <img 
                  v-for="(img, idx) in slideshowImages" 
                  :key="img"
                  v-show="currentSlide === idx"
                  :src="img" 
                  class="absolute inset-0 w-full h-full object-cover"
                />
              </transition-group>
            </div>
          </div>

        </div>
      </div>
    </section>

    <section class="py-32 relative z-10 overflow-hidden bg-gradient-to-b from-purple-50/80 via-white to-green-50/80">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[2%] z-0" style="--fill-color: rgba(16, 185, 129, 0.08); --stroke-color: rgba(16, 185, 129, 0.25);">I</div>

      <div class="container mx-auto px-6 relative z-10">
        <div class="text-center mb-16 scroll-hidden">
          <h2 class="text-green-600 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(16,185,129,0.3)]">[INSTRUCTORS] Chuyên Gia</h2>
          <h3 class="text-4xl md:text-5xl font-black text-slate-800">Đội Ngũ Dẫn Đường Tinh Hoa</h3>
        </div>

        <div class="marquee-container w-full overflow-hidden relative pb-10">
          <div class="absolute inset-y-0 left-0 w-32 bg-gradient-to-r from-slate-50 to-transparent z-10 pointer-events-none"></div>
          <div class="absolute inset-y-0 right-0 w-32 bg-gradient-to-l from-slate-50 to-transparent z-10 pointer-events-none"></div>

          <div class="marquee-content flex gap-8">
            <div 
              v-for="(ins, idx) in marqueeInstructors" 
              :key="idx" 
              class="flex-shrink-0 w-80 md:w-96"
            >
              <div class="group h-full rounded-3xl bg-white border border-slate-200 overflow-hidden cursor-pointer transition-all duration-500 hover:-translate-y-4 hover:border-green-400 hover:shadow-[0_20px_50px_rgba(16,185,129,0.2)] flex flex-col">
                <div class="relative w-full aspect-[4/3] overflow-hidden">
                  <div class="absolute inset-0 bg-gradient-to-t from-slate-900/80 via-slate-900/20 to-transparent z-10"></div>
                  <img :src="ins.img" alt="Instructor" class="w-full h-full object-cover filter grayscale group-hover:grayscale-0 transition-all duration-700 transform group-hover:scale-110" />
                  
                  <div class="absolute bottom-4 left-6 z-20">
                    <h4 class="text-2xl font-black text-white mb-1 drop-shadow-md">{{ ins.name }}</h4>
                    <p class="text-green-400 font-bold uppercase tracking-wider text-xs drop-shadow-md">{{ ins.role }}</p>
                  </div>
                </div>
                
                <div class="p-6 flex-grow flex items-center bg-white relative overflow-hidden">
                  <div class="absolute top-0 right-0 w-16 h-16 bg-green-100 rounded-bl-full opacity-50"></div>
                  <div class="w-1 h-full bg-green-500 rounded-full mr-4 opacity-50 group-hover:opacity-100 transition-opacity"></div>
                  <p class="text-slate-700 font-medium italic text-sm leading-relaxed relative z-10">
                    {{ ins.quote }}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="py-32 relative z-10 bg-gradient-to-b from-green-50/80 to-pink-50/90 overflow-hidden">
      <div class="giant-letter absolute top-1/2 right-[-10%] md:right-[5%] z-0" style="--fill-color: rgba(239, 68, 68, 0.08); --stroke-color: rgba(239, 68, 68, 0.25);">N</div>

      <div class="container mx-auto px-6 text-center scroll-hidden relative z-10">
        <h2 class="text-red-500 font-black tracking-[0.3em] uppercase text-sm mb-6 drop-shadow-[0_0_10px_rgba(239,68,68,0.3)]">[NOW] Bước Tiếp Theo</h2>
        <h3 class="text-5xl md:text-7xl font-black text-slate-800 mb-12">
          Sẵn Sàng <span class="text-transparent bg-clip-text bg-gradient-to-r from-red-500 to-orange-500 drop-shadow-[0_5px_15px_rgba(239,68,68,0.3)]">Bứt Phá?</span>
        </h3>
        
        <button @click="router.push('/auth/login')" class="relative inline-flex group">
          <div class="absolute transition-all duration-1000 opacity-60 -inset-px bg-gradient-to-r from-red-500 via-purple-500 to-orange-500 rounded-full blur-xl group-hover:opacity-100 group-hover:-inset-2 group-hover:duration-200 animate-tilt"></div>
          <div class="relative inline-flex items-center justify-center px-12 py-6 text-xl font-black text-white transition-all duration-200 bg-slate-900 border border-slate-800 rounded-full shadow-2xl hover:bg-slate-800 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 uppercase tracking-wide">
            Đăng Nhập Ngay
          </div>
        </button>
      </div>
    </section>

  </div>

  <footer class="py-20 relative z-10 bg-slate-900 text-slate-400 border-t border-slate-800 overflow-hidden">
      <div class="giant-letter absolute bottom-[-10%] left-[-5%] z-0" style="--fill-color: rgba(6, 182, 212, 0.03); --stroke-color: rgba(6, 182, 212, 0.1);">G</div>
      
      <div class="container mx-auto px-6 relative z-10 grid grid-cols-1 md:grid-cols-5 gap-12 text-center md:text-left">
        <div class="md:col-span-2 space-y-5 flex flex-col items-center md:items-start">
          <img src="@/assets/images/about/Logo.png" alt="Goalin Logo" class="w-40 md:w-48 h-auto brightness-0 invert" />
          <p class="text-slate-400 font-medium text-sm leading-relaxed max-w-md">
            Goalin Academy - Nền tảng phân tích và định hướng sự nghiệp chuyên sâu dựa trên mô hình DISC tiên tiến. Khai phá tiềm năng, kiến tạo tương lai.
          </p>
          <div class="flex gap-4 pt-3 text-slate-500">
            <a href="#" class="hover:text-cyan-400 transition-colors"><i class="fab fa-facebook text-xl"></i></a>
            <a href="#" class="hover:text-cyan-400 transition-colors"><i class="fab fa-linkedin text-xl"></i></a>
            <a href="#" class="hover:text-cyan-400 transition-colors"><i class="fab fa-youtube text-xl"></i></a>
          </div>
        </div>

        <div class="space-y-4">
          <h5 class="text-white font-black text-lg tracking-wide mb-5">Học Viên</h5>
          <ul class="space-y-3 text-sm font-medium">
            <li><a href="/auth/login" class="hover:text-cyan-400 transition-colors">Đăng nhập Portal</a></li>
            <li><a href="/classes" class="hover:text-cyan-400 transition-colors">Thư viện Lớp học</a></li>
            <li><a href="/enrollment/orders" class="hover:text-cyan-400 transition-colors">Lịch sử thanh toán</a></li>
            <li><a href="/disc/test" class="hover:text-cyan-400 transition-colors">Làm bài Test DISC</a></li>
          </ul>
        </div>

        <div class="space-y-4">
          <h5 class="text-white font-black text-lg tracking-wide mb-5">Giảng Viên</h5>
          <ul class="space-y-3 text-sm font-medium">
            <li><a href="/instructor/dashboard" class="hover:text-orange-400 transition-colors">Dashboard Instructor</a></li>
            <li><a href="/instructor/coaching" class="hover:text-orange-400 transition-colors">Quản lý lớp Coaching</a></li>
            <li><a href="/instructor/classes" class="hover:text-orange-400 transition-colors">Lớp học & Workshop</a></li>
            <li><a href="/instructor/workshop-proposals" class="hover:text-orange-400 transition-colors">Gửi đề xuất Workshop</a></li>
          </ul>
        </div>

        <div class="space-y-4">
          <h5 class="text-white font-black text-lg tracking-wide mb-5">Kết Nối</h5>
          <ul class="space-y-3 text-sm font-medium">
            <li><a href="#" class="hover:text-purple-400 transition-colors">Về Goalin Academy</a></li>
            <li><a href="#" class="hover:text-purple-400 transition-colors">Hỗ trợ kỹ thuật</a></li>
            <li><a href="#" class="hover:text-purple-400 transition-colors">Điều khoản dịch vụ</a></li>
            <li><a href="#" class="hover:text-purple-400 transition-colors">Chính sách bảo mật</a></li>
          </ul>
        </div>
      </div>

      <div class="container mx-auto px-6 mt-16 pt-8 border-t border-slate-800 text-center relative z-10">
        <p class="text-xs text-slate-600 font-medium">
          © 2024 Goalin Academy. All rights reserved. Developed by Goalin Dev Team.
        </p>
      </div>
    </footer>C
</template>

<style scoped>
/* 🌟 THE FLYING INTRO ANIMATIONS & 3D TEXT 🌟 */
.fade-leave-active { transition: opacity 0.4s ease; }
.fade-leave-to { opacity: 0; }

.intro-logo { transition: all 0.4s cubic-bezier(0.25, 1, 0.5, 1); }
.fly-active .intro-logo { transform: scale(0) rotate(-45deg); opacity: 0; }

.text-3d-cyan { color: #06b6d4; text-shadow: 1px 1px 0 #0891b2, 2px 2px 0 #0891b2, 3px 3px 0 #164e63, 4px 4px 15px rgba(6,182,212,0.6); }
.text-3d-orange { color: #f97316; text-shadow: 1px 1px 0 #ea580c, 2px 2px 0 #ea580c, 3px 3px 0 #9a3412, 4px 4px 15px rgba(249,115,22,0.6); }
.text-3d-blue { color: #3b82f6; text-shadow: 1px 1px 0 #2563eb, 2px 2px 0 #2563eb, 3px 3px 0 #1e3a8a, 4px 4px 15px rgba(59,130,246,0.6); }
.text-3d-purple { color: #a855f7; text-shadow: 1px 1px 0 #9333ea, 2px 2px 0 #9333ea, 3px 3px 0 #581c87, 4px 4px 15px rgba(168,85,247,0.6); }
.text-3d-green { color: #10b981; text-shadow: 1px 1px 0 #059669, 2px 2px 0 #059669, 3px 3px 0 #064e3b, 4px 4px 15px rgba(16,185,129,0.6); }
/* 🌟 Màu N đã được đổi sang RED RỰC RỠ 🌟 */
.text-3d-red { color: #ff2a2a; text-shadow: 1px 1px 0 #cc0000, 2px 2px 0 #cc0000, 3px 3px 0 #990000, 4px 4px 15px rgba(255,42,42,0.8); }

.fly-letter {
  display: inline-block;
  transition: all 0.8s cubic-bezier(0.7, 0, 0.1, 1); /* Thời gian bay giảm để đạt chuẩn 1.2s total */
}

/* Fly out sequences matching section positions */
.fly-active .l-g { transform: translate(-30vw, -30vh) scale(15) rotate(-10deg); opacity: 0; }
.fly-active .l-o { transform: translate(30vw, -10vh) scale(15) rotate(10deg); opacity: 0; }
.fly-active .l-a { transform: translate(-35vw, 15vh) scale(15) rotate(-15deg); opacity: 0; }
.fly-active .l-l { transform: translate(35vw, 40vh) scale(15) rotate(15deg); opacity: 0; }
.fly-active .l-i { transform: translate(-30vw, 60vh) scale(15) rotate(-10deg); opacity: 0; }
.fly-active .l-n { transform: translate(30vw, 80vh) scale(15) rotate(20deg); opacity: 0; }

/* 🌟 WATERMARK GIANT LETTERS 🌟 */
.giant-letter {
  font-size: 18rem;
  line-height: 1;
  font-weight: 900;
  color: var(--fill-color);
  -webkit-text-stroke: 4px var(--stroke-color);
  pointer-events: none;
  user-select: none;
  animation: float-parallax 12s ease-in-out infinite;
  transform: translateY(-50%);
}
@media (min-width: 768px) { .giant-letter { font-size: 35rem; } }
@media (min-width: 1024px) { .giant-letter { font-size: 45rem; } }

@keyframes float-parallax {
  0%, 100% { transform: translateY(-50%) translateX(0); }
  50% { transform: translateY(-53%) translateX(2%); }
}

/* 🌟 SLIDESHOW ANIMATIONS 🌟 */
.slide-fade-enter-active, .slide-fade-leave-active {
  transition: all 0.8s ease;
}
.slide-fade-enter-from { opacity: 0; transform: scale(1.05); }
.slide-fade-leave-to { opacity: 0; transform: scale(0.95); }

/* 🌟 MARQUEE CAROUSEL 🌟 */
.marquee-content {
  display: flex;
  width: max-content;
  animation: scroll-marquee 30s linear infinite;
}
.marquee-container:hover .marquee-content {
  animation-play-state: paused;
}
@keyframes scroll-marquee {
  0% { transform: translateX(0); }
  100% { transform: translateX(calc(-50% - 1rem)); } 
}

/* Các Animations Khác */
@keyframes reverse-spin {
  from { transform: translateY(-50%) rotate(360deg); }
  to { transform: translateY(-50%) rotate(0deg); }
}
.animate-\[reverse-spin_20s_linear_infinite\] {
  animation: reverse-spin 20s linear infinite;
}

@keyframes float-slow {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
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

/* Transitions */
.animate-fade-in-right {
  animation: fadeInRight 1s ease-out forwards;
}
@keyframes fadeInRight {
  from { opacity: 0; transform: translateX(30px); }
  to { opacity: 1; transform: translateX(0); }
}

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