<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElRow, ElCol, ElIcon } from 'element-plus';
import { 
  Location, Phone, Message, WarningFilled, 
  UserFilled, Briefcase, OfficeBuilding, Timer, Check 
} from '@element-plus/icons-vue';

// Import hình ảnh
import imgCuocHop from '@/assets/images/about/Cuochop.png';
import imgLogo from '@/assets/images/about/Logo.png'; 

const router = useRouter();

// State Intro & Scroll
const introCompleted = ref(false); 
const showLogo = ref(true); 
const scrollY = ref(0); 
const isScrolled = ref(false); 

let observer: IntersectionObserver | null = null;

const handleScroll = () => {
  window.requestAnimationFrame(() => {
    scrollY.value = window.scrollY;
    isScrolled.value = window.scrollY > 50;
  });
};

onMounted(() => {
  if ('scrollRestoration' in history) {
    history.scrollRestoration = 'manual';
  }
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });
  
  scrollY.value = window.scrollY;
  isScrolled.value = window.scrollY > 50;
  window.addEventListener('scroll', handleScroll, { passive: true });

  // Observer cơ bản cho các phần tử fade-in
  observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('animate-in');
        observer?.unobserve(entry.target);
      }
    });
  }, { threshold: 0.1, rootMargin: "0px 0px -50px 0px" });

  document.querySelectorAll('.reveal-on-scroll').forEach((el) => {
    observer?.observe(el);
  });

  // Animation Intro
  setTimeout(() => { showLogo.value = false; }, 600);
  setTimeout(() => { introCompleted.value = true; }, 1200);
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
  if (observer) observer.disconnect();
});
</script>

<template>
  <div class="contact-page relative min-h-screen bg-slate-50 font-sans selection:bg-[#0047AB] selection:text-white overflow-x-hidden">
    
    <div v-if="!introCompleted" class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out" :class="{'opacity-0 pointer-events-none': introCompleted}">
      <div class="relative w-56 h-56 sm:w-64 sm:h-64 md:w-80 md:h-80 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,71,171,0.1)] transition-all duration-300" :class="showLogo ? 'opacity-100 scale-100' : 'opacity-100 scale-105'">
        <transition name="fade-fast">
          <img v-if="showLogo" :src="imgLogo" alt="Goalin Logo" class="absolute w-28 sm:w-36 md:w-48 h-auto object-contain" />
        </transition>
        <transition name="fade-fast">
          <span v-if="!showLogo" class="absolute text-transparent bg-clip-text bg-gradient-to-r from-[#0211d4] to-[#3b82f6] text-3xl sm:text-4xl md:text-5xl font-black tracking-tight drop-shadow-md">Contact</span>
        </transition>
      </div>
    </div>

    <div class="absolute inset-0 z-0 overflow-hidden pointer-events-none transition-opacity duration-700" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      <div class="sticky top-0 w-full h-[60vh] md:h-screen">
        <div class="absolute inset-0 bg-cover bg-center origin-center transition-all duration-1000 ease-in-out" :class="isScrolled ? 'scale-105 blur-md' : 'scale-100 blur-0'" :style="{ backgroundImage: `url(${imgCuocHop})` }"></div>
        <div class="absolute inset-0 transition-colors duration-1000 ease-in-out" :class="isScrolled ? 'bg-slate-900/80' : 'bg-black/30'"></div>
      </div>
    </div>

    <div class="absolute top-[45vh] md:top-[70vh] left-0 w-full h-[15vh] md:h-[30vh] bg-gradient-to-b from-transparent via-slate-50/90 to-slate-50 z-10 pointer-events-none"></div>

    <div class="relative z-20 flex flex-col transition-opacity duration-700 bg-transparent pb-24" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      
      <div class="flex flex-col items-center justify-center min-h-[50vh] md:min-h-[60vh] px-4 pt-16 md:pt-0 text-center cursor-default">
        <h1 class="inline-block text-5xl sm:text-6xl md:text-7xl lg:text-8xl font-black mb-4 md:mb-6 tracking-tight transition-all duration-500 ease-out hover:scale-105 three-d-text break-words" :class="isScrolled ? 'opacity-20' : 'opacity-100'">
          Liên hệ với Goalin
        </h1>
        <p class="text-xl sm:text-2xl md:text-3xl lg:text-4xl font-black leading-snug md:leading-relaxed mt-2 max-w-4xl mx-auto transition-all duration-500 ease-out hover:scale-105 px-2" :class="isScrolled ? 'opacity-20' : 'opacity-100 delay-100'">
          <span class="inline-block text-transparent bg-clip-text bg-gradient-to-r from-[#3928ff] via-white via-30% to-white" style="filter: drop-shadow(0 2px 4px rgba(0,0,0,0.8));">
            Chúng tôi luôn ở đây để đồng hành và giải quyết mọi vấn đề của bạn.
          </span>
        </p>
      </div>

      <div class="container mx-auto px-4 sm:px-6 max-w-[1200px] relative z-30 mt-[-50px] md:mt-[-100px]">
        
        <el-row :gutter="40" class="mb-16 md:mb-24 reveal-on-scroll">
          <el-col :xs="24" :lg="10" class="mb-8 lg:mb-0 flex flex-col gap-6">
            <div class="bg-white/95 backdrop-blur-md border-l-8 border-red-500 p-6 md:p-8 rounded-2xl md:rounded-3xl shadow-[0_15px_40px_rgba(0,0,0,0.1)] hover:-translate-y-1 transition-all duration-300 border border-white">
              <div class="flex items-center gap-2 md:gap-3 mb-2 md:mb-3 text-red-600">
                <el-icon :size="24" class="animate-bounce md:text-[28px]"><WarningFilled /></el-icon>
                <h3 class="font-black text-xl md:text-2xl">Hỗ trợ Khẩn cấp 24/7</h3>
              </div>
              <p class="text-sm md:text-base text-red-800 font-bold mb-5 leading-relaxed">
                Sự cố giao dịch VnPAY (bị trừ tiền nhưng rớt chỗ), lỗi phòng học trực tuyến.
              </p>
              <a href="tel:19009999" class="group inline-flex items-center gap-2 px-6 py-3 bg-red-100 text-red-600 rounded-full font-black text-lg md:text-2xl hover:bg-red-600 hover:text-white hover:scale-105 transition-all duration-300 shadow-sm w-fit">
                📞 1900 9999
              </a>
            </div>

            <div class="bg-white/95 backdrop-blur-md p-6 md:p-8 rounded-2xl md:rounded-3xl shadow-[0_15px_40px_rgba(0,0,0,0.1)] flex-grow hover:-translate-y-1 transition-all duration-300 border border-white">
              <h3 class="text-2xl md:text-3xl font-black mb-6 md:mb-8 text-slate-900">Trụ sở chính</h3>
              <div class="space-y-6 text-slate-700">
                <div class="flex items-start gap-4">
                  <div class="w-12 h-12 rounded-xl bg-blue-50 flex items-center justify-center shrink-0 border border-blue-100"><el-icon :size="24" class="text-[#0047AB]"><Location /></el-icon></div>
                  <div>
                    <div class="font-black text-slate-900 text-lg mb-1">Địa chỉ văn phòng</div>
                    <span class="text-base font-medium leading-relaxed block">Tầng 5, Tòa nhà Innovation<br>Số 1 Đại Cồ Việt, Hai Bà Trưng, Hà Nội<br><span class="text-slate-400">(Mã bưu chính: 100000)</span></span>
                  </div>
                </div>
                <div class="flex items-start gap-4">
                  <div class="w-12 h-12 rounded-xl bg-blue-50 flex items-center justify-center shrink-0 border border-blue-100"><el-icon :size="24" class="text-[#0047AB]"><Timer /></el-icon></div>
                  <div>
                    <div class="font-black text-slate-900 text-lg mb-1">Giờ làm việc</div>
                    <span class="text-base font-medium">Thứ Hai - Thứ Bảy: 08:30 - 18:00</span>
                  </div>
                </div>
              </div>
            </div>
          </el-col>

          <el-col :xs="24" :lg="14">
             <div class="w-full h-[300px] md:h-[400px] lg:h-full bg-white/90 backdrop-blur-md rounded-2xl md:rounded-3xl overflow-hidden shadow-[0_15px_40px_rgba(0,0,0,0.1)] border-4 border-white relative hover:-translate-y-1 transition-transform duration-300">
               <iframe src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d3724.64654923485!2d105.8407455153135!3d21.00679819390234!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x3135ac76ccab6dd7%3A0x55e92a5b07a97d03!2zxJDhuqFpIGjhu41jIELDoWNoIGtob2EgSMOgIE7hu5lp!5e0!3m2!1svi!2s!4v1680100000000!5m2!1svi!2s" width="100%" height="100%" style="border:0; position: absolute; top:0; left:0;" allowfullscreen loading="lazy" referrerpolicy="no-referrer-when-downgrade"></iframe>
             </div>
          </el-col>
        </el-row>

        <div class="pt-8 pb-10">
          
          <div class="text-center mb-12 md:mb-16 reveal-on-scroll">
            <h3 class="text-3xl md:text-5xl font-black text-slate-900 tracking-tight py-2">Kênh hỗ trợ chuyên trách</h3>
            <p class="text-slate-500 font-medium mt-2 text-base md:text-lg">Hover vào từng mục để xem chi tiết hạng mục hỗ trợ.</p>
          </div>
          
          <div class="flex flex-col gap-8 md:gap-12 w-full max-w-[950px] mx-auto">
            
            <div class="flex justify-center w-full reveal-on-scroll" style="transition-delay: 0ms;">
              <div class="group relative flex w-full max-w-[360px] sm:max-w-[400px] md:max-w-[450px] lg:max-w-none lg:w-[450px] lg:hover:w-[950px] h-[260px] md:h-[280px] transition-all duration-[700ms] ease-[cubic-bezier(0.25,1,0.5,1)] rounded-[2rem] overflow-hidden shadow-lg hover:shadow-2xl hover:-translate-y-1 mx-auto">
                
                <div class="absolute inset-0 bg-slate-200 group-hover:bg-blue-300 transition-colors duration-500 z-0"></div>
                <div class="absolute top-1/2 left-1/2 w-[300%] h-[300%] -translate-x-1/2 -translate-y-1/2 origin-center animate-spin-border bg-[conic-gradient(from_0deg,transparent_0%,#3b82f6_20%,transparent_50%)] z-0 opacity-40 group-hover:opacity-100 transition-opacity duration-500"></div>
                
                <div class="absolute inset-[3px] bg-white rounded-[29px] z-10 flex overflow-hidden">
                  
                  <div class="w-full lg:w-[444px] shrink-0 flex flex-col justify-center items-center text-center p-6 md:p-8 bg-white z-20">
                     <div class="flex items-center gap-3 mb-6 font-black text-3xl md:text-4xl text-[#0047AB]">
                       <el-icon class="p-3 bg-blue-50 rounded-2xl group-hover:scale-110 transition-transform duration-300"><UserFilled /></el-icon> Học viên
                     </div>
                     <a href="mailto:support@goalin.vn" class="font-black text-base md:text-xl text-slate-800 hover:text-[#0047AB] transition-colors mb-3 flex items-center gap-2 break-all">
                        <el-icon class="shrink-0"><Message/></el-icon> support@goalin.vn
                     </a>
                     <a href="#" class="font-black text-base md:text-xl text-slate-800 hover:text-[#0047AB] transition-colors flex items-center gap-2">
                        <el-icon class="shrink-0"><Phone/></el-icon> Zalo OA: Goalin Support
                     </a>
                  </div>

                  <div class="hidden lg:flex flex-grow min-w-[500px] bg-blue-50/40 flex-col justify-center px-12 opacity-0 group-hover:opacity-100 transition-opacity duration-500 delay-150 border-l border-blue-100 z-10">
                     <h4 class="font-black text-xl text-[#0047AB] mb-4 border-b border-blue-100 pb-2">Hỗ trợ các vấn đề:</h4>
                     <ul class="space-y-4 text-slate-700 font-bold text-lg">
                        <li class="flex items-start gap-3"><el-icon class="mt-1 text-[#0047AB] text-xl shrink-0"><Check/></el-icon> Hỗ trợ tạo tài khoản, khôi phục mật khẩu.</li>
                        <li class="flex items-start gap-3"><el-icon class="mt-1 text-[#0047AB] text-xl shrink-0"><Check/></el-icon> Giải đáp chi tiết kết quả bài Test DISC.</li>
                        <li class="flex items-start gap-3"><el-icon class="mt-1 text-[#0047AB] text-xl shrink-0"><Check/></el-icon> Tư vấn lộ trình, hỗ trợ xếp lớp & đổi lịch.</li>
                     </ul>
                  </div>

                </div>
              </div>
            </div>

            <div class="flex justify-center w-full reveal-on-scroll" style="transition-delay: 150ms;">
              <div class="group relative flex w-full max-w-[360px] sm:max-w-[400px] md:max-w-[450px] lg:max-w-none lg:w-[450px] lg:hover:w-[950px] h-[260px] md:h-[280px] transition-all duration-[700ms] ease-[cubic-bezier(0.25,1,0.5,1)] rounded-[2rem] overflow-hidden shadow-lg hover:shadow-2xl hover:-translate-y-1 mx-auto">
                
                <div class="absolute inset-0 bg-slate-200 group-hover:bg-orange-300 transition-colors duration-500 z-0"></div>
                <div class="absolute top-1/2 left-1/2 w-[300%] h-[300%] -translate-x-1/2 -translate-y-1/2 origin-center animate-spin-border bg-[conic-gradient(from_0deg,transparent_0%,#f97316_20%,transparent_50%)] z-0 opacity-40 group-hover:opacity-100 transition-opacity duration-500"></div>
                
                <div class="absolute inset-[3px] bg-white rounded-[29px] z-10 flex overflow-hidden">
                  
                  <div class="w-full lg:w-[444px] shrink-0 flex flex-col justify-center items-center text-center p-6 md:p-8 bg-white z-20">
                     <div class="flex items-center gap-3 mb-6 font-black text-3xl md:text-4xl text-orange-600">
                       <el-icon class="p-3 bg-orange-50 rounded-2xl group-hover:scale-110 transition-transform duration-300"><Briefcase /></el-icon> Giảng viên
                     </div>
                     <a href="mailto:tuyendung@goalin.vn" class="font-black text-base md:text-xl text-slate-800 hover:text-orange-600 transition-colors mb-3 flex items-center gap-2 break-all">
                        <el-icon class="shrink-0"><Message/></el-icon> tuyendung@goalin.vn
                     </a>
                     <a href="tel:0988123456" class="font-black text-base md:text-xl text-slate-800 hover:text-orange-600 transition-colors flex items-center gap-2">
                        <el-icon class="shrink-0"><Phone/></el-icon> Hotline NS: 0988 123 456
                     </a>
                  </div>

                  <div class="hidden lg:flex flex-grow min-w-[500px] bg-orange-50/40 flex-col justify-center px-12 opacity-0 group-hover:opacity-100 transition-opacity duration-500 delay-150 border-l border-orange-100 z-10">
                     <h4 class="font-black text-xl text-orange-600 mb-4 border-b border-orange-100 pb-2">Hỗ trợ các vấn đề:</h4>
                     <ul class="space-y-4 text-slate-700 font-bold text-lg">
                        <li class="flex items-start gap-3"><el-icon class="mt-1 text-orange-500 text-xl shrink-0"><Check/></el-icon> Tư vấn quy trình xét duyệt hồ sơ năng lực.</li>
                        <li class="flex items-start gap-3"><el-icon class="mt-1 text-orange-500 text-xl shrink-0"><Check/></el-icon> Hỗ trợ cung cấp giáo trình & nghiệp vụ sư phạm.</li>
                        <li class="flex items-start gap-3"><el-icon class="mt-1 text-orange-500 text-xl shrink-0"><Check/></el-icon> Phân bổ, điều phối và xử lý sự cố lịch giảng dạy.</li>
                     </ul>
                  </div>

                </div>
              </div>
            </div>

            <div class="flex justify-center w-full reveal-on-scroll" style="transition-delay: 300ms;">
              <div class="group relative flex w-full max-w-[360px] sm:max-w-[400px] md:max-w-[450px] lg:max-w-none lg:w-[450px] lg:hover:w-[950px] h-[260px] md:h-[280px] transition-all duration-[700ms] ease-[cubic-bezier(0.25,1,0.5,1)] rounded-[2rem] overflow-hidden shadow-lg hover:shadow-2xl hover:-translate-y-1 mx-auto">
                
                <div class="absolute inset-0 bg-slate-200 group-hover:bg-green-300 transition-colors duration-500 z-0"></div>
                <div class="absolute top-1/2 left-1/2 w-[300%] h-[300%] -translate-x-1/2 -translate-y-1/2 origin-center animate-spin-border bg-[conic-gradient(from_0deg,transparent_0%,#16a34a_20%,transparent_50%)] z-0 opacity-40 group-hover:opacity-100 transition-opacity duration-500"></div>
                
                <div class="absolute inset-[3px] bg-white rounded-[29px] z-10 flex overflow-hidden">
                  
                  <div class="w-full lg:w-[444px] shrink-0 flex flex-col justify-center items-center text-center p-6 md:p-8 bg-white z-20">
                     <div class="flex items-center gap-3 mb-6 font-black text-3xl md:text-4xl text-green-600">
                       <el-icon class="p-3 bg-green-50 rounded-2xl group-hover:scale-110 transition-transform duration-300"><OfficeBuilding /></el-icon> Đối tác B2B
                     </div>
                     <a href="mailto:contact@goalin.vn" class="font-black text-base md:text-xl text-slate-800 hover:text-green-600 transition-colors mb-3 flex items-center gap-2 break-all">
                        <el-icon class="shrink-0"><Message/></el-icon> contact@goalin.vn
                     </a>
                     <a href="tel:0988899789" class="font-black text-base md:text-xl text-slate-800 hover:text-green-600 transition-colors flex items-center gap-2">
                        <el-icon class="shrink-0"><Phone/></el-icon> 098 8899 789
                     </a>
                  </div>

                  <div class="hidden lg:flex flex-grow min-w-[500px] bg-green-50/40 flex-col justify-center px-12 opacity-0 group-hover:opacity-100 transition-opacity duration-500 delay-150 border-l border-green-100 z-10">
                     <h4 class="font-black text-xl text-green-600 mb-4 border-b border-green-100 pb-2">Hỗ trợ các vấn đề:</h4>
                     <ul class="space-y-4 text-slate-700 font-bold text-lg">
                        <li class="flex items-start gap-3"><el-icon class="mt-1 text-green-600 text-xl shrink-0"><Check/></el-icon> Giải pháp đánh giá năng lực nhân sự doanh nghiệp.</li>
                        <li class="flex items-start gap-3"><el-icon class="mt-1 text-green-600 text-xl shrink-0"><Check/></el-icon> Ký kết đối tác cung ứng tài nguyên giáo dục.</li>
                        <li class="flex items-start gap-3"><el-icon class="mt-1 text-green-600 text-xl shrink-0"><Check/></el-icon> Chăm sóc đại lý, đàm phán hợp đồng & hóa đơn.</li>
                     </ul>
                  </div>

                </div>
              </div>
            </div>

          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
/* Hiệu ứng Phông 3D */
.three-d-text {
  color: white; 
  text-shadow:
    1px 1px 0 #0211d4,
    2px 2px 0 #0211d4,
    3px 3px 0 #010c73,
    4px 4px 0 #010842,
    5px 5px 15px rgba(0,0,0,0.8),
    20px 20px 50px rgba(0,0,0,0.6);
}

/* Hoạt ảnh viền ánh sáng chạy (Spinning Border) */
@keyframes spin-border {
  100% { transform: translate(-50%, -50%) rotate(360deg); }
}
.animate-spin-border {
  animation: spin-border 3s linear infinite;
}

/* Các Animation cơ bản */
.fade-fast-enter-active, .fade-fast-leave-active { transition: opacity 0.2s ease, transform 0.2s ease; }
.fade-fast-enter-from, .fade-fast-leave-to { opacity: 0; transform: scale(0.95); }

.reveal-on-scroll { opacity: 0; transform: translateY(40px); transition: all 0.8s cubic-bezier(0.5, 0, 0, 1); }
.reveal-on-scroll.animate-in { opacity: 1; transform: translateY(0); }
</style>