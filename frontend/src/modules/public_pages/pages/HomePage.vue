<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { ElIcon } from 'element-plus';
import { 
  DataAnalysis, Timer, StarFilled, ArrowRight, Right,
  Check, UserFilled, Message, Location,
  Medal, ChatLineSquare, Trophy, Compass, Aim, Lightning,
  MapLocation, Flag, VideoCamera
} from '@element-plus/icons-vue';

// Import Logo & Image
import imgLogo from '@/assets/images/about/Logo.png'; 
import imgHeroBg from '@/assets/images/home/hero-bg.png'; 

import imgLec1 from '@/assets/images/home/lecturer-1.png';
import imgLec2 from '@/assets/images/home/lecturer-2.png';
import imgLec3 from '@/assets/images/home/lecturer-3.png';
import imgLec4 from '@/assets/images/home/lecturer-4.png';
import imgLec5 from '@/assets/images/home/lecturer-5.png';
import imgLec6 from '@/assets/images/home/lecturer-6.png';
import imgLec7 from '@/assets/images/home/lecturer-7.png';
import imgLec8 from '@/assets/images/home/lecturer-8.png';

const router = useRouter();

// State Intro
const introCompleted = ref(false); 
const showLogo = ref(false);
const showText = ref(false);
const dissolveGoalin = ref(false);

const observer = ref<IntersectionObserver | null>(null);
const lecturerTrack = ref<HTMLElement | null>(null);
let animationFrameId: number;
let scrollPos = 0;
const isHoveringSlider = ref(false); 

const studentCount = ref(0);
const targetCount = 5000;

// State Roadmap
const activeRoadmapStep = ref(0);

import imgRoadmap1 from '@/assets/images/home/roadmap-1.png';
import imgRoadmap2 from '@/assets/images/home/roadmap-2.png';
import imgRoadmap3 from '@/assets/images/home/roadmap-3.png';
import imgRoadmap4 from '@/assets/images/home/roadmap-4.png';

const roadmapImages = [
  imgRoadmap1, 
  imgRoadmap2, 
  imgRoadmap3, 
  imgRoadmap4, 
];

const animateCounter = () => {
  let startTimestamp: number | null = null;
  const duration = 2500; 
  const step = (timestamp: number) => {
    if (!startTimestamp) startTimestamp = timestamp;
    const progress = Math.min((timestamp - startTimestamp) / duration, 1);
    const easeOut = 1 - Math.pow(1 - progress, 4);
    studentCount.value = Math.floor(easeOut * targetCount);
    if (progress < 1) {
      window.requestAnimationFrame(step);
    }
  };
  window.requestAnimationFrame(step);
};

onMounted(() => {
  if ('scrollRestoration' in history) {
    history.scrollRestoration = 'manual';
  }
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });
  setTimeout(() => window.scrollTo(0, 0), 50); 

  setTimeout(() => { showLogo.value = true; }, 100);
  setTimeout(() => { showLogo.value = false; showText.value = true; }, 1200);
  setTimeout(() => { dissolveGoalin.value = true; }, 2500);
  setTimeout(() => { 
    introCompleted.value = true; 
    setTimeout(animateCounter, 500);
  }, 3000);

  observer.value = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('animate-in');
        observer.value?.unobserve(entry.target); 
      }
    });
  }, { threshold: 0.1, rootMargin: '0px 0px -50px 0px' });

  document.querySelectorAll('.reveal-on-scroll').forEach((el) => {
    observer.value?.observe(el);
  });

  nextTick(() => {
    startAutoScroll();
  });
});

onUnmounted(() => {
  observer.value?.disconnect();
  cancelAnimationFrame(animationFrameId); 
});

const startAutoScroll = () => {
  if (!lecturerTrack.value) return;
  const scrollStep = () => {
    if (lecturerTrack.value && !isHoveringSlider.value) {
      scrollPos += 0.5; 
      if (scrollPos >= lecturerTrack.value.scrollWidth / 2) {
        scrollPos = 0;
      }
      lecturerTrack.value.scrollLeft = scrollPos;
    }
    animationFrameId = requestAnimationFrame(scrollStep);
  };
  animationFrameId = requestAnimationFrame(scrollStep);
};

const lecturers = [
  { id: 1, name: 'ThS. Nguyễn Cảnh Tường', level: 'Thạc sĩ Tâm lý học', quote: 'Mỗi cá nhân là một viên ngọc thô cần được mài giũa đúng cách.', stars: 5, image: imgLec1 },
  { id: 2, name: 'Chuyên gia Đỗ Tường Minh', level: 'Chuyên gia Hướng nghiệp', quote: 'Định hướng đúng từ sớm giúp bạn tiết kiệm 10 năm thanh xuân.', stars: 5, image: imgLec2 },
  { id: 3, name: 'TS. Lê Hải Yến', level: 'Tiến sĩ Giáo dục học', quote: 'Không có học sinh kém, chỉ có người chưa tìm đúng môi trường.', stars: 5, image: imgLec3 },
  { id: 4, name: 'Coach Trần Quang', level: 'Master Coach ICF', quote: 'Hiểu mình, hiểu người, trăm trận trăm thắng trên đường đời.', stars: 5, image: imgLec4 },
  { id: 5, name: 'ThS. Phạm Mai Anh', level: 'Thạc sĩ Quản trị Nhân sự', quote: 'Nghề nghiệp lý tưởng nằm ở giao điểm của đam mê và năng lực.', stars: 5, image: imgLec5 },
  { id: 6, name: 'TS. Vũ Hoàng Lân', level: 'Chuyên gia Đánh giá DISC', quote: 'Hành vi của bạn hôm nay quyết định vị thế của bạn ngày mai.', stars: 4.9, image: imgLec6 },
  { id: 7, name: 'Mentor Bùi Lan', level: 'Cố vấn Sự nghiệp', quote: 'Hãy tự tin bước đi trên con đường được thiết kế cho riêng bạn.', stars: 5, image: imgLec7 },
  { id: 8, name: 'ThS. Đặng Nhật', level: 'Chuyên gia Khai vấn', quote: 'Sự nghiệp là cuộc chạy marathon, hãy chuẩn bị một đôi giày tốt.', stars: 4.9, image: imgLec8 },
];
</script>

<template>
  <div class="home-page font-sans text-slate-800 bg-white overflow-x-hidden relative">
    
    <div 
      v-if="!introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-[800ms] ease-in-out"
      :class="{'opacity-0 pointer-events-none': introCompleted}"
    >
      <transition name="fade">
        <div v-if="showLogo" class="w-48 h-48 sm:w-56 sm:h-56 md:w-64 md:h-64 rounded-full bg-white border border-slate-100 flex items-center justify-center p-8 shadow-[0_20px_50px_rgba(0,0,0,0.05)]">
          <img :src="imgLogo" alt="Goalin Logo" class="w-full h-auto object-contain" />
        </div>
      </transition>

      <transition name="fade">
        <div v-if="showText" class="absolute text-center px-4 flex flex-col items-center justify-center">
          <span class="text-2xl sm:text-4xl md:text-5xl font-black text-slate-800 tracking-tight leading-tight mb-1 md:mb-2 transition-all duration-700" :class="{'opacity-0 -translate-y-4': dissolveGoalin}">
            Chào mừng đến với
          </span>
          <span 
            class="inline-block text-transparent bg-clip-text bg-gradient-to-r from-blue-600 via-indigo-500 to-blue-400 font-black tracking-tighter drop-shadow-xl"
            style="line-height: 1.1;"
            :class="[
              'text-7xl sm:text-8xl md:text-[160px]',
              'transition-all duration-[1200ms] ease-[cubic-bezier(0.25,1,0.5,1)] origin-center', 
              dissolveGoalin ? 'scale-[3] md:scale-[4] opacity-0 blur-[15px]' : 'scale-100 opacity-100 blur-0'
            ]"
          >
            Goalin
          </span>
        </div>
      </transition>
    </div>

    <div class="transition-opacity duration-1000 delay-300" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      
      <section class="relative pt-16 pb-16 md:pt-24 md:pb-24 overflow-hidden bg-gradient-to-br from-[#001f4d] via-[#003380] to-[#0047AB] min-h-[85vh] flex items-center">
        <div class="absolute top-0 left-0 w-full h-full overflow-hidden pointer-events-none z-0">
           <div class="absolute top-[-10%] left-[-5%] w-[500px] h-[500px] rounded-full bg-blue-400/20 blur-[100px] mix-blend-screen animate-pulse"></div>
           <div class="absolute bottom-[-10%] right-[-10%] w-[600px] h-[600px] rounded-full bg-orange-400/10 blur-[120px] mix-blend-screen"></div>
        </div>

        <div class="container mx-auto px-4 md:px-6 relative z-20">
          <div class="flex flex-col-reverse lg:flex-row items-center gap-12 lg:gap-8">
            <div class="lg:w-1/2 w-full text-white text-center lg:text-left mt-8 lg:mt-0">
              <div class="hero-fade-up" style="animation-delay: 0.1s;">
                <div class="inline-flex items-center gap-2 px-4 py-2 bg-white/10 backdrop-blur-md rounded-full text-blue-100 text-xs md:text-sm font-bold border border-white/20 hover:bg-white/20 transition-colors cursor-default shadow-sm mb-6">
                  <span class="w-2 h-2 rounded-full bg-orange-400 animate-pulse"></span> Nền tảng EdTech hàng đầu
                </div>
              </div>
              <div class="hero-fade-up" style="animation-delay: 0.3s;">
                <h1 class="text-4xl sm:text-5xl md:text-6xl lg:text-7xl font-black leading-[1.1] tracking-tight drop-shadow-lg mb-6">
                  Thấu hiểu bản thân.<br class="hidden lg:block">
                  <span class="text-transparent bg-clip-text bg-gradient-to-r from-orange-400 to-yellow-300">Định vị tương lai.</span>
                </h1>
              </div>
              <div class="hero-fade-up" style="animation-delay: 0.5s;">
                <p class="text-base sm:text-lg md:text-xl font-medium text-blue-50 leading-relaxed max-w-xl mx-auto lg:mx-0 drop-shadow-sm mb-10">
                  Khám phá điểm mạnh bẩm sinh qua bài Test DISC chuẩn quốc tế và kết nối ngay với chuyên gia định hướng sự nghiệp dành riêng cho bạn chỉ sau 15 phút.
                </p>
              </div>
              <div class="hero-fade-up flex justify-center lg:justify-start mb-12" style="animation-delay: 0.7s;">
                <button @click="router.push('/test-disc')" class="group relative px-8 py-4 md:px-10 md:py-5 bg-orange-500 hover:bg-orange-400 text-white font-black text-lg md:text-xl rounded-full shadow-[0_10px_30px_rgba(249,115,22,0.4)] hover:shadow-[0_15px_40px_rgba(249,115,22,0.6)] hover:-translate-y-1 transition-all duration-300 flex items-center justify-center gap-3 overflow-hidden w-full sm:w-auto">
                  <span class="relative z-10 flex items-center gap-2">Làm bài Test Miễn Phí <el-icon class="group-hover:translate-x-2 transition-transform duration-300"><ArrowRight /></el-icon></span>
                  <div class="absolute inset-0 h-full w-0 bg-white/20 transition-all duration-300 ease-out group-hover:w-full z-0"></div>
                </button>
              </div>

              <div class="hero-fade-up flex justify-center lg:justify-start" style="animation-delay: 0.9s;">
                <div class="flex items-center gap-4 text-blue-100">
                  <div class="flex -space-x-3 hover:scale-105 transition-transform duration-300 cursor-default">
                    <div class="w-10 h-10 md:w-12 md:h-12 rounded-full border-2 border-[#003380] bg-slate-300 bg-cover bg-center shadow-lg" style="background-image: url('https://i.pravatar.cc/100?img=1')"></div>
                    <div class="w-10 h-10 md:w-12 md:h-12 rounded-full border-2 border-[#003380] bg-slate-300 bg-cover bg-center shadow-lg" style="background-image: url('https://i.pravatar.cc/100?img=2')"></div>
                    <div class="w-10 h-10 md:w-12 md:h-12 rounded-full border-2 border-[#003380] bg-slate-300 bg-cover bg-center shadow-lg" style="background-image: url('https://i.pravatar.cc/100?img=3')"></div>
                  </div>
                  <div class="text-left">
                    <div class="flex items-end gap-2 mb-0.5">
                      <span class="text-3xl md:text-4xl font-black text-white drop-shadow-md leading-none">{{ studentCount.toLocaleString() }}+</span>
                      <div class="flex text-yellow-400 text-xs mb-1">
                        <el-icon v-for="i in 5" :key="i"><StarFilled /></el-icon>
                      </div>
                    </div>
                    <p class="text-xs md:text-sm font-medium opacity-90">học sinh đã tìm thấy định hướng.</p>
                  </div>
                </div>
              </div>
            </div>

            <div class="lg:w-1/2 w-full hero-fade-up flex justify-center lg:justify-end relative" style="animation-delay: 0.5s;">
              <div class="relative w-[90%] md:w-[80%] aspect-[4/3] rounded-[2rem] md:rounded-[3rem] overflow-hidden shadow-[0_20px_60px_rgba(0,0,0,0.4)] border-4 border-white/10 animate-float">
                <img :src="imgHeroBg" alt="Goalin Roadmap" class="w-full h-full object-cover">
                <div class="absolute inset-0 bg-gradient-to-t from-[#001f4d]/50 to-transparent"></div>
              </div>
              <div class="absolute top-4 right-0 lg:-right-6 bg-white p-3 rounded-2xl shadow-xl animate-bounce" style="animation-duration: 3s;">
                <el-icon class="text-[#0047AB] text-3xl"><Lightning /></el-icon>
              </div>
              <div class="absolute -bottom-6 left-4 lg:left-10 bg-orange-500 p-4 rounded-full shadow-xl animate-bounce" style="animation-duration: 4s;">
                <el-icon class="text-white text-2xl"><Aim /></el-icon>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="py-20 md:py-32 bg-slate-50 relative overflow-hidden">
        <div class="container mx-auto px-4 md:px-6">
          
          <div class="text-center max-w-4xl mx-auto mb-6 md:mb-10 reveal-on-scroll relative z-30 pb-12">
            <h2 class="text-4xl md:text-5xl lg:text-6xl font-black text-[#0047AB] mb-4 md:mb-6 tracking-tight leading-tight">
              Hành trình định hướng <br class="hidden md:block"> bắt đầu từ đâu?
            </h2>
            <p class="text-base md:text-xl text-slate-500 font-medium px-4">Lộ trình 4 bước bứt phá được thiết kế đơn giản, khoa học và tối ưu nhất cho bạn.</p>
            
          </div>

          <div class="flex flex-col lg:flex-row gap-12 lg:gap-16 relative">
            
            <div class="lg:w-1/2 relative min-h-[750px] md:min-h-[850px] flex flex-col py-10 reveal-on-scroll">
              
              <svg class="absolute inset-0 w-full h-full pointer-events-none hidden md:block z-0 overflow-visible" viewBox="0 0 100 100" preserveAspectRatio="none">
                <path d="M 80 -15 C 50 5, 25 5, 25 15 C 25 25, 70 25, 70 35 C 70 45, 30 50, 30 60 C 30 70, 70 70, 70 95" fill="none" stroke="#bfdbfe" stroke-width="2" stroke-dasharray="6 6" vector-effect="non-scaling-stroke"/>
                <path d="M 80 -15 C 50 5, 25 5, 25 15 C 25 25, 70 25, 70 35 C 70 45, 30 50, 30 60 C 30 70, 70 70, 70 95" fill="none" stroke="#e0e7ff" stroke-width="8" opacity="0.3" vector-effect="non-scaling-stroke"/>
              </svg>

              <div class="absolute top-0 bottom-0 left-8 w-0.5 border-l-2 border-dashed border-blue-200 block md:hidden"></div>

              <div class="roadmap-node absolute transform-gpu left-8 md:left-[25%] top-[5%] md:top-[15%] z-20 w-full md:w-auto" @mouseenter="activeRoadmapStep = 0">
                <div class="group cursor-pointer">
                  <div class="absolute left-0 md:left-auto top-1/2 -translate-y-1/2 md:-translate-x-1/2 w-14 h-14 md:w-16 md:h-16 rounded-full border-[4px] md:border-[6px] border-white flex items-center justify-center shadow-lg transition-all duration-300 z-10"
                       :class="activeRoadmapStep === 0 ? 'bg-[#0047AB] text-white scale-110 shadow-[0_0_20px_rgba(0,71,171,0.4)]' : 'bg-blue-50 text-[#0047AB]'">
                    <el-icon class="text-xl md:text-2xl"><DataAnalysis /></el-icon>
                  </div>
                  <div class="bg-white p-4 md:p-5 rounded-2xl shadow-md border border-slate-100 transition-all duration-300 absolute left-[calc(4rem)] md:left-[calc(50%+2rem)] top-1/2 -translate-y-1/2 w-[calc(100%-5rem)] md:w-64"
                       :class="activeRoadmapStep === 0 ? 'border-blue-200 opacity-100' : 'opacity-60'">
                    <h4 class="font-black text-lg md:text-xl text-[#0047AB] mb-1">1. Giải mã tính cách</h4>
                    <p class="text-sm font-medium text-slate-500 leading-relaxed hidden sm:block">Làm bài test DISC chuẩn quốc tế để tìm ra nhóm tính cách.</p>
                  </div>
                </div>
              </div>

              <div class="roadmap-node absolute transform-gpu left-8 md:left-[70%] top-[25%] md:top-[35%] z-20 w-full md:w-auto" @mouseenter="activeRoadmapStep = 1">
                <div class="group cursor-pointer md:text-right">
                  <div class="absolute left-0 md:left-auto md:right-0 top-1/2 -translate-y-1/2 md:translate-x-1/2 w-14 h-14 md:w-16 md:h-16 rounded-full border-[4px] md:border-[6px] border-white flex items-center justify-center shadow-lg transition-all duration-300 z-10"
                       :class="activeRoadmapStep === 1 ? 'bg-indigo-500 text-white scale-110 shadow-[0_0_20px_rgba(99,102,241,0.4)]' : 'bg-indigo-50 text-indigo-500'">
                    <el-icon class="text-xl md:text-2xl"><MapLocation /></el-icon>
                  </div>
                  <div class="bg-white p-4 md:p-5 rounded-2xl shadow-md border border-slate-100 transition-all duration-300 absolute left-[calc(4rem)] md:left-auto md:right-[calc(50%+2rem)] top-1/2 -translate-y-1/2 w-[calc(100%-5rem)] md:w-64 text-left md:text-right"
                       :class="activeRoadmapStep === 1 ? 'border-indigo-200 opacity-100' : 'opacity-60'">
                    <h4 class="font-black text-lg md:text-xl text-indigo-600 mb-1">2. Chọn đường</h4>
                    <p class="text-sm font-medium text-slate-500 leading-relaxed hidden sm:block">Hệ thống gợi ý lộ trình nghề nghiệp phù hợp nhất.</p>
                  </div>
                </div>
              </div>

              <div class="roadmap-node absolute transform-gpu left-8 md:left-[30%] top-[45%] md:top-[60%] z-20 w-full md:w-auto" @mouseenter="activeRoadmapStep = 2">
                <div class="group cursor-pointer">
                  <div class="absolute left-0 md:left-auto top-1/2 -translate-y-1/2 md:-translate-x-1/2 w-14 h-14 md:w-16 md:h-16 rounded-full border-[4px] md:border-[6px] border-white flex items-center justify-center shadow-lg transition-all duration-300 z-10"
                       :class="activeRoadmapStep === 2 ? 'bg-orange-500 text-white scale-110 shadow-[0_0_20px_rgba(249,115,22,0.4)]' : 'bg-orange-50 text-orange-500'">
                    <el-icon class="text-xl md:text-2xl"><Timer /></el-icon>
                  </div>
                  <div class="bg-white p-4 md:p-5 rounded-2xl shadow-md border border-slate-100 transition-all duration-300 absolute left-[calc(4rem)] md:left-[calc(50%+2rem)] top-1/2 -translate-y-1/2 w-[calc(100%-5rem)] md:w-64"
                       :class="activeRoadmapStep === 2 ? 'border-orange-200 opacity-100' : 'opacity-60'">
                    <h4 class="font-black text-lg md:text-xl text-orange-500 mb-1">3. Khóa chỗ</h4>
                    <p class="text-sm font-medium text-slate-500 leading-relaxed hidden sm:block">Đăng ký lớp và trải nghiệm giữ chỗ độc quyền 5 phút.</p>
                  </div>
                </div>
              </div>

              <div class="roadmap-node absolute transform-gpu left-8 md:left-[70%] top-[65%] md:top-[80%] z-20 w-full md:w-auto" @mouseenter="activeRoadmapStep = 3">
                <div class="group cursor-pointer md:text-right">
                  <div class="absolute left-0 md:left-auto md:right-0 top-1/2 -translate-y-1/2 md:translate-x-1/2 w-14 h-14 md:w-16 md:h-16 rounded-full border-[4px] md:border-[6px] border-white flex items-center justify-center shadow-lg transition-all duration-300 z-10"
                       :class="activeRoadmapStep === 3 ? 'bg-teal-500 text-white scale-110 shadow-[0_0_20px_rgba(20,184,166,0.4)]' : 'bg-teal-50 text-teal-600'">
                    <el-icon class="text-xl md:text-2xl"><VideoCamera /></el-icon>
                  </div>
                  <div class="bg-white p-4 md:p-5 rounded-2xl shadow-md border border-slate-100 transition-all duration-300 absolute left-[calc(4rem)] md:left-auto md:right-[calc(50%+2rem)] top-1/2 -translate-y-1/2 w-[calc(100%-5rem)] md:w-64 text-left md:text-right"
                       :class="activeRoadmapStep === 3 ? 'border-teal-200 opacity-100' : 'opacity-60'">
                    <h4 class="font-black text-lg md:text-xl text-teal-600 mb-1">4. Lớp học 1:1</h4>
                    <p class="text-sm font-medium text-slate-500 leading-relaxed hidden sm:block">Học hỏi từ chuyên gia, định hướng nghề nghiệp.</p>
                  </div>
                </div>
              </div>

              <div class="roadmap-node absolute transform-gpu left-8 md:left-[45%] md:-translate-x-1/2 top-[80%] md:top-[97%] z-30 flex flex-col items-start md:items-center w-[calc(100%-2rem)] md:w-auto pb-4">
                <div class="absolute left-0 md:left-1/2 top-0 md:-top-10 -translate-y-1/2 md:-translate-x-1/2 w-14 h-14 md:w-20 md:h-20 rounded-full border-[6px] md:border-[8px] border-white bg-green-500 flex items-center justify-center shadow-xl z-20 animate-pulse-slow">
                  <el-icon class="text-2xl md:text-3xl text-white"><Flag/></el-icon>
                </div>
                <div class="bg-gradient-to-r from-green-50 to-emerald-50 px-5 md:px-6 py-3 md:py-4 rounded-2xl shadow-xl border border-green-200 mt-2 md:mt-12 text-left md:text-center ml-[4rem] md:ml-0 w-[calc(100%-4rem)] md:w-[320px]">
                  <h4 class="font-black text-xl md:text-2xl text-green-600 mb-1 uppercase tracking-wider drop-shadow-sm">Thành công</h4>
                  <p class="text-xs md:text-sm font-bold text-slate-700 leading-relaxed">Tự tin bứt phá tương lai của bạn.</p>
                </div>
              </div>

            </div>

            <div class="lg:w-1/2 flex items-center justify-center reveal-on-scroll h-[350px] sm:h-[450px] lg:h-auto relative mt-10 lg:mt-0 z-10 sticky top-32">
               <div class="w-full h-full max-h-[600px] relative rounded-[2rem] p-2 bg-white shadow-2xl border border-slate-100 overflow-hidden group flex items-center justify-center">
                  <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-3/4 h-3/4 bg-blue-50 rounded-full blur-[60px] opacity-70"></div>
                  
                  <transition-group name="fade-delay" tag="div" class="relative w-full h-full flex items-center justify-center p-4">
                    <img 
                      v-for="(img, index) in roadmapImages" 
                      :key="index"
                      v-show="activeRoadmapStep === index"
                      :src="img" 
                      class="absolute max-w-full max-h-full object-contain drop-shadow-xl z-10 transform transition-transform duration-700 hover:scale-105"
                      alt="Roadmap Step Visualization"
                    >
                  </transition-group>
               </div>
            </div>

          </div>
        </div>
      </section>

      <section class="py-20 md:py-320 bg-white">
        <div class="container mx-auto px-4 md:px-6">
          
          <div class="text-center mb-20 md:mb-28 reveal-on-scroll">
            <h2 class="text-4xl md:text-5xl lg:text-6xl font-black text-[#0047AB] tracking-tight leading-tight">Công nghệ hỗ trợ <br class="sm:hidden"> định hướng toàn diện</h2>
          </div>

          <div class="flex flex-col lg:flex-row items-center gap-12 md:gap-16 lg:gap-24 mb-24 md:mb-32 reveal-on-scroll group/feature">
            <div class="lg:w-1/2">
              <div class="w-16 h-16 md:w-20 md:h-20 bg-blue-100 text-[#0047AB] rounded-2xl md:rounded-3xl flex items-center justify-center mb-6 md:mb-8 transition-transform duration-500 group-hover/feature:scale-110 group-hover/feature:rotate-6">
                <el-icon :size="36" class="md:text-[40px]"><DataAnalysis/></el-icon>
              </div>
              <h3 class="text-3xl sm:text-4xl md:text-5xl font-black text-slate-800 mb-4 md:mb-6 leading-tight">Báo cáo DISC chuyên sâu</h3>
              <p class="text-lg md:text-xl text-slate-600 mb-8 leading-relaxed font-medium">Không chỉ dừng lại ở 4 chữ D, I, S, C. Chúng tôi cung cấp bản đồ chi tiết về điểm mạnh ẩn sâu, rủi ro khi gặp áp lực và gợi ý môi trường làm việc lý tưởng nhất.</p>
              <ul class="space-y-4 md:space-y-5 text-base md:text-lg text-slate-700 font-bold mb-10">
                <li class="flex items-center gap-4"><el-icon class="text-green-500 text-2xl"><Check/></el-icon> Lưu nháp thông minh tự động</li>
                <li class="flex items-center gap-4"><el-icon class="text-green-500 text-2xl"><Check/></el-icon> Đồ thị trực quan, dễ hiểu</li>
                <li class="flex items-center gap-4"><el-icon class="text-green-500 text-2xl"><Check/></el-icon> Xuất báo cáo PDF chuyên nghiệp</li>
              </ul>
              
              <button @click="router.push('/disc-method')" class="group inline-flex items-center gap-2 px-8 py-4 rounded-full border-2 border-blue-200 text-[#0047AB] font-black text-base md:text-lg hover:bg-blue-50 hover:border-[#0047AB] hover:shadow-md transition-all duration-300">
                Chi tiết phương pháp DISC <el-icon class="group-hover:translate-x-1.5 transition-transform"><Right /></el-icon>
              </button>
            </div>
            <div class="lg:w-1/2 relative w-full px-4 sm:px-8 lg:px-0 mt-10 lg:mt-0">
              <div class="absolute inset-0 bg-blue-100 rounded-[2rem] transform rotate-3 scale-105 transition-transform duration-700 group-hover/feature:rotate-6"></div>
              <img src="@/assets/images/home/mockup-disc-chart.png" alt="DISC Chart Mockup" class="relative rounded-[2rem] shadow-2xl w-full object-cover z-10 border border-slate-100 transform transition-transform duration-700 group-hover/feature:-translate-y-2">
            </div>
          </div>

          <div class="flex flex-col lg:flex-row-reverse items-center gap-12 md:gap-16 lg:gap-24 reveal-on-scroll group/feature2">
            <div class="lg:w-1/2">
              <div class="w-16 h-16 md:w-20 md:h-20 bg-orange-100 text-orange-500 rounded-2xl md:rounded-3xl flex items-center justify-center mb-6 md:mb-8 transition-transform duration-500 group-hover/feature2:scale-110 group-hover/feature2:-rotate-6">
                <el-icon :size="36" class="md:text-[40px]"><Timer/></el-icon>
              </div>
              <h3 class="text-3xl sm:text-4xl md:text-5xl font-black text-slate-800 mb-4 md:mb-6 leading-tight">Thanh toán an toàn - Giữ chỗ công bằng</h3>
              <p class="text-lg md:text-xl text-slate-600 mb-8 leading-relaxed font-medium">Tích hợp cổng thanh toán quốc gia VnPAY. Cơ chế Lock-seat 5 phút giúp loại bỏ hoàn toàn tình trạng tranh giành suất học tại các khung giờ vàng.</p>
              <ul class="space-y-4 md:space-y-5 text-base md:text-lg text-slate-700 font-bold">
                <li class="flex items-center gap-4"><el-icon class="text-orange-500 text-2xl"><Check/></el-icon> Giữ chỗ độc quyền 05 phút</li>
                <li class="flex items-center gap-4"><el-icon class="text-orange-500 text-2xl"><Check/></el-icon> Đa dạng phương thức (QR, ATM, Visa)</li>
                <li class="flex items-center gap-4"><el-icon class="text-orange-500 text-2xl"><Check/></el-icon> Hoàn tiền tự động nếu lỗi mạng</li>
              </ul>
            </div>
            <div class="lg:w-1/2 relative w-full px-4 sm:px-8 lg:px-0 mt-10 lg:mt-0">
              <div class="absolute inset-0 bg-orange-100 rounded-[2rem] transform -rotate-3 scale-105 transition-transform duration-700 group-hover/feature2:-rotate-6"></div>
              <img src="@/assets/images/home/mockup-payment-lock.png" alt="Payment Lock Mockup" class="relative rounded-[2rem] shadow-2xl w-full object-cover z-10 border border-slate-100 transform transition-transform duration-700 group-hover/feature2:-translate-y-2">
            </div>
          </div>

        </div>
      </section>

      <section class="py-20 md:py-32 lg:py-40 bg-slate-50 border-y border-slate-200 overflow-hidden relative">
        <div class="absolute top-0 right-0 w-[40px] h-[40px] md:w-[60px] md:h-[60px] bg-blue-200 rounded-full mix-blend-multiply filter blur-[150px] opacity-40"></div>
        
        <div class="container mx-auto px-4 md:px-6 relative z-10">
          <div class="max-w-4xl mx-auto text-center mb-16 md:mb-20 reveal-on-scroll">
            <div class="inline-flex items-center justify-center w-16 h-16 md:w-20 md:h-20 bg-blue-100 text-[#0047AB] rounded-2xl md:rounded-[2rem] mb-6 md:mb-8 shadow-sm transform hover:rotate-12 transition-transform duration-300">
              <el-icon :size="36" class="md:text-[40px]"><UserFilled/></el-icon>
            </div>
            <h2 class="text-4xl md:text-5xl lg:text-6xl font-black text-slate-800 mb-6 md:mb-8 leading-tight tracking-tight">Hệ sinh thái <span class="text-[#0047AB]">Giảng viên tinh hoa</span></h2>
            <p class="text-lg md:text-xl lg:text-2xl text-slate-600 leading-relaxed mb-10 px-2 font-medium">
              Bạn không cần lo lắng về việc chọn thầy cô. Goalin sở hữu mạng lưới chuyên gia được đánh giá và chuẩn hóa đồng đều. Hệ thống AI tự động sắp xếp, đảm bảo chất lượng lớp học.
            </p>
            
            <div class="flex flex-col sm:flex-row flex-wrap justify-center gap-4 md:gap-6 text-sm sm:text-base md:text-lg font-black text-slate-700 px-4">
              <div class="bg-white px-6 md:px-8 py-3 md:py-4 rounded-full shadow-sm border border-slate-100 flex items-center justify-center gap-3 hover:shadow-lg hover:-translate-y-1 transition-all cursor-default">
                <el-icon class="text-green-500 text-xl md:text-2xl"><Check/></el-icon> Cam kết 100% không hủy lớp
              </div>
              <div class="bg-white px-6 md:px-8 py-3 md:py-4 rounded-full shadow-sm border border-slate-100 flex items-center justify-center gap-3 hover:shadow-lg hover:-translate-y-1 transition-all cursor-default">
                <el-icon class="text-green-500 text-xl md:text-2xl"><Check/></el-icon> Quy trình tuyển chọn khắt khe
              </div>
              <div class="bg-white px-6 md:px-8 py-3 md:py-4 rounded-full shadow-sm border border-slate-100 flex items-center justify-center gap-3 hover:shadow-lg hover:-translate-y-1 transition-all cursor-default">
                <el-icon class="text-green-500 text-xl md:text-2xl"><Check/></el-icon> Tự động thay thế khi có sự cố
              </div>
            </div>
          </div>

          <div 
            class="relative w-[100vw] left-1/2 right-1/2 -mx-[50vw] overflow-hidden py-6 reveal-on-scroll"
            @mouseenter="isHoveringSlider = true"
            @mouseleave="isHoveringSlider = false"
            @touchstart="isHoveringSlider = true"
            @touchend="isHoveringSlider = false"
          >
             <div class="absolute top-0 bottom-0 left-0 w-12 md:w-40 bg-gradient-to-r from-slate-50 to-transparent z-20 pointer-events-none"></div>
             <div class="absolute top-0 bottom-0 right-0 w-12 md:w-40 bg-gradient-to-l from-slate-50 to-transparent z-20 pointer-events-none"></div>

             <div ref="lecturerTrack" class="flex overflow-x-auto gap-6 md:gap-8 px-[5vw] hide-scrollbar" style="scroll-behavior: auto;">
                <div 
                  v-for="(lec, index) in [...lecturers, ...lecturers]" :key="index"
                  class="flex-shrink-0 w-[300px] sm:w-[320px] md:w-[360px] bg-white rounded-[2rem] md:rounded-[2.5rem] shadow-md hover:shadow-2xl border border-slate-100 transition-all duration-500 group relative overflow-hidden transform hover:-translate-y-3 cursor-pointer flex flex-col"
                >
                  <div class="h-[280px] md:h-[320px] w-full relative overflow-hidden bg-slate-200">
                    <div class="absolute inset-0 bg-[#0047AB]/20 opacity-0 group-hover:opacity-100 transition-opacity duration-500 z-10"></div>
                    <img :src="lec.image" :alt="lec.name" class="w-full h-full object-cover transform scale-100 group-hover:scale-110 transition-transform duration-700">
                    
                    <div class="absolute top-4 right-4 md:top-5 md:right-5 bg-white/95 backdrop-blur shadow-md px-4 py-2 rounded-full flex items-center gap-1.5 z-20 transform group-hover:scale-110 transition-transform">
                      <span class="font-black text-slate-800 text-sm md:text-base">{{ lec.stars }}</span>
                      <el-icon class="text-yellow-400 text-base md:text-lg"><StarFilled/></el-icon>
                    </div>
                  </div>

                  <div class="p-6 md:p-8 flex flex-col flex-grow bg-white relative z-20">
                    <div class="inline-flex items-center gap-2 text-[#0047AB] bg-blue-50 px-4 py-1.5 rounded-full text-xs md:text-sm font-black w-fit mb-3 md:mb-4">
                      <el-icon class="text-base"><Medal/></el-icon> {{ lec.level }}
                    </div>
                    <h3 class="text-xl md:text-2xl font-black text-slate-800 mb-4 group-hover:text-[#0047AB] transition-colors">{{ lec.name }}</h3>
                    
                    <div class="flex-grow">
                      <p class="text-slate-600 italic font-medium leading-relaxed text-sm md:text-base flex items-start gap-3">
                        <el-icon class="text-slate-300 text-xl md:text-2xl shrink-0 mt-0.5"><ChatLineSquare/></el-icon>
                        "{{ lec.quote }}"
                      </p>
                    </div>
                  </div>
                </div>
             </div>
          </div>
        </div>
      </section>

      <section class="py-16 md:py-20 bg-[#0a192f] text-white relative overflow-hidden">
        <div class="absolute top-0 right-0 w-[300px] h-[300px] bg-blue-600 rounded-full mix-blend-screen filter blur-[100px] opacity-20 animate-pulse"></div>
        <div class="container mx-auto px-4 md:px-6 relative z-10 reveal-on-scroll flex flex-col md:flex-row items-center justify-between gap-8 md:gap-12">
          <div class="md:w-2/3 text-center md:text-left">
            <div class="inline-flex items-center gap-2 px-3 py-1.5 bg-white/10 rounded-full text-orange-400 text-xs font-bold uppercase tracking-widest mb-4 border border-white/10">
              Dành riêng cho chuyên gia
            </div>
            <h2 class="text-3xl sm:text-4xl md:text-5xl font-black mb-4 leading-tight">
              Bạn là chuyên gia? <br>Hãy trở thành <span class="text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-blue-400">người dẫn đường</span> cùng Goalin.
            </h2>
            <p class="text-base sm:text-lg text-slate-400 font-medium mb-0 md:max-w-2xl leading-relaxed">
              Gia nhập mạng lưới giảng viên tinh hoa. Quy trình xét duyệt minh bạch, hỗ trợ lịch giảng dạy linh hoạt và hệ thống tự động phân bổ học sinh. Thu nhập hấp dẫn dựa trên năng lực.
            </p>
          </div>
          <div class="md:w-1/3 text-center md:text-right w-full sm:w-auto mt-6 md:mt-0">
            <button @click="router.push('/recruitment')" class="group px-8 md:px-10 py-4 bg-white text-[#0a192f] hover:bg-slate-200 font-black text-lg rounded-full shadow-[0_10px_30px_rgba(255,255,255,0.15)] hover:shadow-[0_15px_40px_rgba(255,255,255,0.25)] hover:-translate-y-1 transition-all duration-300 w-full sm:w-auto flex items-center justify-center gap-3 mx-auto md:ml-auto md:mr-0">
              Nộp Hồ Sơ Giảng Viên <el-icon class="group-hover:translate-x-1.5 transition-transform"><ArrowRight/></el-icon>
            </button>
          </div>
        </div>
      </section>

      <section class="py-24 md:py-32 bg-gradient-to-b from-white to-blue-50 relative overflow-hidden text-center px-4 border-t border-slate-200 pt-32">
        <div class="absolute top-0 left-0 w-[400px] h-[400px] bg-blue-100 rounded-full mix-blend-multiply filter blur-[100px] opacity-40 animate-pulse"></div>
        
        <div class="container mx-auto px-4 md:px-6 relative z-10 reveal-on-scroll">
          <h2 class="text-4xl sm:text-5xl md:text-6xl lg:text-7xl font-black text-slate-900 mb-6 md:mb-8 tracking-tight leading-tight">
            Đừng để sự nghiệp của bạn <br class="hidden sm:block"> là một
            <span class="relative inline-block px-3 py-1 mx-2 mt-2 md:mt-0">
              <span class="absolute inset-0 bg-[#E3342F] transform -skew-x-12 -rotate-2 rounded-lg shadow-md"></span>
              <span class="relative text-white italic drop-shadow-md">phép thử</span>
            </span>.
          </h2>
          
          <p class="text-lg sm:text-xl md:text-2xl text-slate-600 font-medium mb-10 md:mb-14 max-w-3xl mx-auto px-4 leading-relaxed">
            Hàng ngàn học sinh đã tìm thấy hướng đi đúng đắn chỉ sau một bài đánh giá 15 phút. Bạn đã sẵn sàng để bứt phá chưa?
          </p>
          
          <button @click="router.push('/test-disc')" class="group px-8 sm:px-10 md:px-12 py-4 md:py-6 bg-[#0047AB] hover:bg-[#003380] text-white font-black text-xl md:text-2xl rounded-full shadow-[0_15px_30px_rgba(0,71,171,0.3)] hover:shadow-[0_20px_40px_rgba(0,71,171,0.5)] hover:-translate-y-2 transition-all duration-300 flex items-center justify-center gap-3 mx-auto w-full sm:w-auto">
            Bắt Đầu Làm Bài Test Ngay
            <el-icon class="group-hover:translate-x-2 transition-transform duration-300 text-xl md:text-3xl"><ArrowRight/></el-icon>
          </button>
        </div>
      </section>

    </div> 
  </div>
</template>

<style scoped>
.hide-scrollbar::-webkit-scrollbar { display: none; }
.hide-scrollbar { -ms-overflow-style: none; scrollbar-width: none; }

@keyframes heroFadeUp {
  0% { opacity: 0; transform: translateY(30px); }
  100% { opacity: 1; transform: translateY(0); }
}
.hero-fade-up {
  opacity: 0; 
  animation: heroFadeUp 0.8s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

@keyframes float {
  0% { transform: translateY(0px); }
  50% { transform: translateY(-15px); }
  100% { transform: translateY(0px); }
}
.animate-float {
  animation: float 6s ease-in-out infinite;
}

@keyframes pulseSlow {
  0% { box-shadow: 0 0 20px rgba(22,163,74,0.4); transform: translateX(-50%) scale(1); }
  50% { box-shadow: 0 0 40px rgba(22,163,74,0.7); transform: translateX(-50%) scale(1.05); }
  100% { box-shadow: 0 0 20px rgba(22,163,74,0.4); transform: translateX(-50%) scale(1); }
}
.animate-pulse-slow {
  animation: pulseSlow 3s infinite;
}

.reveal-on-scroll { opacity: 0; transform: translateY(40px); transition: all 0.8s cubic-bezier(0.5, 0, 0, 1); }
.reveal-on-scroll.animate-in { opacity: 1; transform: translateY(0); }

.fade-enter-active, .fade-leave-active { transition: opacity 0.4s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

/* ROADMAP DESKTOP: Hiệu ứng chạy lần lượt */
@media (min-width: 768px) {
  .roadmap-node { opacity: 0; transition: all 0.8s cubic-bezier(0.34, 1.56, 0.64, 1); transform: translateY(30px); }
  .animate-in .roadmap-node { opacity: 1; transform: translateY(0); }
  .animate-in .roadmap-node:nth-child(2) { transition-delay: 0.1s; }
  .animate-in .roadmap-node:nth-child(3) { transition-delay: 0.2s; }
  .animate-in .roadmap-node:nth-child(4) { transition-delay: 0.3s; }
  .animate-in .roadmap-node:nth-child(5) { transition-delay: 0.4s; }
  .animate-in .roadmap-node:nth-child(6) { transition-delay: 0.6s; opacity: 1; transform: translateY(0); }
}

/* ROADMAP MOBILE */
@media (max-width: 767px) {
  .roadmap-node { opacity: 0; transform: translateX(-20px); transition: all 0.6s ease; }
  .animate-in .roadmap-node { opacity: 1; transform: translateX(0); }
  .animate-in .roadmap-node:nth-child(2) { transition-delay: 0.1s; }
  .animate-in .roadmap-node:nth-child(3) { transition-delay: 0.2s; }
  .animate-in .roadmap-node:nth-child(4) { transition-delay: 0.3s; }
  .animate-in .roadmap-node:nth-child(5) { transition-delay: 0.4s; }
  .animate-in .roadmap-node:nth-child(6) { transition-delay: 0.6s; opacity: 1; transform: translateX(0); }
}

.fade-delay-enter-active, .fade-delay-leave-active { transition: all 0.5s cubic-bezier(0.25, 1, 0.5, 1); }
.fade-delay-enter-active { transition-delay: 0.1s; }
.fade-delay-enter-from { opacity: 0; transform: scale(0.95); }
.fade-delay-leave-to { opacity: 0; transform: scale(1.05); }
.fade-delay-leave-active { position: absolute; }
</style>