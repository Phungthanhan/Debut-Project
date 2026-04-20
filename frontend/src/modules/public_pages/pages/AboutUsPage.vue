<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue';
import { ElRow, ElCol, ElCarousel, ElCarouselItem, ElAvatar, ElButton, ElCollapseTransition } from 'element-plus';
import { ArrowDown, ArrowUp } from '@element-plus/icons-vue';
import { useSmartIntro } from '@/composables/useSmartIntro';



// --- IMPORT HÌNH ẢNH ---
import imgMember1 from '@/assets/images/about/team/member-1.png';
import imgMember2 from '@/assets/images/about/team/member-2.png';
import imgMember3 from '@/assets/images/about/team/member-3.png';
import imgMember4 from '@/assets/images/about/team/member-4.png';
import imgMember5 from '@/assets/images/about/team/member-5.png';

import imgHopGoalin from '@/assets/images/about/HopGoalin.png';
import imgHeroBg from '@/assets/images/about/hero-bg.png';
import imgLogo from '@/assets/images/about/Logo.png'; 

const { shouldPlayIntro, introCompleted, showLogo, playIntroSequence } = useSmartIntro();

// ==============================================================
// 🌟 LOGIC ĐIỀU KHIỂN INTRO (CHỈ CHẠY KHI F5 HOẶC MỞ WEB MỚI)
// ==============================================================
// Nếu biến này chưa tồn tại, nghĩa là ứng dụng vừa được nạp mới (F5)
const isFirstAppLoad = typeof (window as any).__GLOBAL_APP_LOADED === 'undefined';

// Ngay lập tức đánh dấu là đã nạp để các trang khác (hoặc lúc chuyển trang lại) không bị chạy Intro
if (isFirstAppLoad) {
  (window as any).__GLOBAL_APP_LOADED = true;
}



// --- State ---
const isTextHovered = ref(false);
const isStoryHovered = ref(false); 
const windowWidth = ref(typeof window !== 'undefined' ? window.innerWidth : 1200);
const showAllPartners = ref(false);
const marqueeContainer = ref<HTMLElement | null>(null);
const scrollPosition = ref(0);
let animationFrameId: number;

// --- DATA CÂU CHUYỆN ---
const storyRawText = "Xuất phát từ trăn trở của hàng triệu học sinh Việt Nam khi đứng trước ngưỡng cửa chọn nghề, Goalin ra đời với sứ mệnh kết nối người học với những người dẫn đường tận tâm nhất. Chúng tôi tin rằng, mỗi cá nhân là một bản thể độc nhất với lộ trình riêng biệt.";
const storyWords = storyRawText.split(' ');

const isBrandName = (word: string) => {
  const cleanWord = word.replace(/[.,;!?]/g, '').toLowerCase();
  return cleanWord === 'goalin';
};

// Dữ liệu Đội ngũ
const founders = [
  { name: 'Đỗ Tường Minh', role: 'CEO & Founder', quote: 'Tầm nhìn là kim chỉ nam', img: imgMember1 },
  { name: 'Tống An Khang', role: 'CPO', quote: 'Sản phẩm chạm đến trái tim', img: imgMember2 },
  { name: 'Nguyễn Hữu Cảnh Tường', role: 'Head of Edu', quote: 'Giáo dục khai phóng tiềm năng', img: imgMember3 },
  { name: 'Phùng Thành An', role: 'CTO', quote: 'Công nghệ phục vụ con người', img: imgMember4 },
  { name: 'Đào Nhật Tôn', role: 'CMO', quote: 'Lan tỏa giá trị thực', img: imgMember5 },
];

// DỮ LIỆU ĐỐI TÁC
const partnerBrands = [
  { name: 'VnPay', slug: 'vnpay', color: '005BAA', fallbackText: 'VnPay' },
  { name: 'GitHub', slug: 'github', color: '181717' },
  { name: 'Brevo', slug: 'brevo', color: '0092FF' },
  { name: 'Google Meet', slug: 'googlemeet', color: '00897B' },
  { name: 'Gemini', slug: 'googlegemini', color: '8E41F4' },
  { name: 'ChatGPT', slug: 'openai', color: '412991' },
  { name: 'Trello', slug: 'trello', color: '0052CC' },
  { name: 'Zalo', slug: 'zalo', color: '0068FF' },
  { name: 'Gmail', slug: 'gmail', color: 'EA4335' },
  { name: 'Canva', slug: 'canva', color: '00C4CC' },
  { name: 'Google Sheets', slug: 'googlesheets', color: '34A853' },
  { name: 'Google Drive', slug: 'googledrive', color: '4285F4' },
  { name: 'Google Docs', slug: 'googledocs', color: '4285F4' },
  { name: 'Cursor', slug: 'cursor', color: '000000' },
];

const getIconUrl = (slug: string, color: string) => `https://cdn.simpleicons.org/${slug}/${color}`;

// --- ANIMATION LOOP MARQUEE ---
const animateMarquee = () => {
  if (!marqueeContainer.value) return;
  scrollPosition.value += 1.0; 
  const contentWidth = marqueeContainer.value.scrollWidth / 3; 
  if (scrollPosition.value >= contentWidth) {
    scrollPosition.value = 0;
  }
  const items = marqueeContainer.value.children;
  const viewportCenter = window.innerWidth / 2;
  
  for (let i = 0; i < items.length; i++) {
    const item = items[i] as HTMLElement;
    const rect = item.getBoundingClientRect();
    const itemCenter = rect.left + rect.width / 2;
    const distance = Math.abs(viewportCenter - itemCenter);
    let scale = 0.85; 
    const influenceRange = 300; 
    if (distance < influenceRange) {
      const ratio = 1 - (distance / influenceRange);
      scale = 0.85 + (ratio * 0.45); 
    }
    item.style.transform = `scale(${scale})`;
  }
  const currentTranslate = -contentWidth + scrollPosition.value;
  marqueeContainer.value.style.transform = `translate3d(${currentTranslate}px, 0, 0)`;
  animationFrameId = requestAnimationFrame(animateMarquee);
};

const updateWidth = () => { windowWidth.value = window.innerWidth; };
const carouselType = computed(() => windowWidth.value < 768 ? '' : 'card');
const carouselHeight = computed(() => windowWidth.value < 768 ? '480px' : '500px');

const handleHeroMouseEnter = () => {
  if (windowWidth.value >= 768) {
    isTextHovered.value = true;
  }
};
const handleHeroMouseLeave = () => {
  isTextHovered.value = false;
};

onMounted(() => { 
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });
  window.addEventListener('resize', updateWidth); 
  nextTick(() => animateMarquee());

  // Nếu không chạy intro thì kết thúc ngay tại đây, nội dung đã hiện sẵn
  if (!shouldPlayIntro) return;

  // Nếu chạy intro thì đếm giờ
  setTimeout(() => {
    showLogo.value = false;
  }, 800);

  setTimeout(() => {
    introCompleted.value = true;
  }, 1800);
});

onUnmounted(() => { 
  // Ép cuộn lên top
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });
  
  // Khởi chạy các animation tĩnh của trang (Marquee, Reveal...)
  // nextTick(() => animateMarquee());

  // 2. Gọi hàm chạy kịch bản Intro (Nó sẽ tự biết lúc nào nên chạy, lúc nào nên bỏ qua)
  playIntroSequence();
  
  window.removeEventListener('resize', updateWidth); 
  cancelAnimationFrame(animationFrameId);
});
</script>

<template>
  <div class="about-page font-sans text-gray-800 overflow-x-hidden relative bg-slate-50 min-h-screen">
    
    <div 
      v-if="shouldPlayIntro && !introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out"
      :class="{'opacity-0 pointer-events-none': introCompleted}"
    >
      <div 
        class="relative w-64 h-64 sm:w-72 sm:h-72 md:w-96 md:h-96 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,0,0,0.05)] transition-all duration-500"
        :class="showLogo ? 'opacity-100 scale-100' : 'opacity-100 scale-105'"
      >
        <transition name="fade-fast">
          <img 
            v-if="showLogo" 
            :src="imgLogo" 
            alt="Goalin Logo" 
            class="absolute w-32 sm:w-40 md:w-56 h-auto object-contain"
          />
        </transition>

        <transition name="fade-fast">
          <div 
            v-if="!showLogo" 
            class="absolute text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-purple-600 text-3xl sm:text-4xl md:text-5xl font-black tracking-tight drop-shadow-md text-center px-4 leading-tight"
          >
            Câu chuyện <br>
            của <span class="text-transparent bg-clip-text bg-gradient-to-r from-amber-500 to-orange-500">Goalin</span>
          </div>
        </transition>
      </div>
    </div>

    <div :class="shouldPlayIntro ? ('transition-opacity duration-700 ' + (introCompleted ? 'opacity-100' : 'opacity-0')) : ''">
      
      <div class="relative w-full h-[40vh] min-h-[350px] md:h-[calc(100vh-60px)] md:min-h-[600px] flex items-center justify-center overflow-hidden">
        
        <div 
          class="absolute inset-0 bg-cover bg-center transition-all duration-1000 ease-in-out transform will-change-transform"
          :style="{ backgroundImage: `url(${imgHeroBg})` }"
          :class="{ 'md:blur-md md:scale-110 md:brightness-75': isTextHovered && windowWidth >= 768, 'brightness-90': !isTextHovered || windowWidth < 768 }"
        ></div>
        <div class="absolute inset-0 bg-gradient-to-b from-black/30 via-transparent to-black/60 z-10 pointer-events-none"></div>
        
        <div 
          class="container mx-auto px-4 relative z-20 text-center text-white cursor-default select-none"
          @mouseenter="handleHeroMouseEnter"
          @mouseleave="handleHeroMouseLeave"
        >
          <h1 
            class="text-4xl sm:text-6xl md:text-8xl font-black mb-4 md:mb-6 tracking-tight drop-shadow-2xl transition-all duration-700 ease-[cubic-bezier(0.34,1.56,0.64,1)]"
            :class="{ 'md:scale-110 md:tracking-wide text-transparent bg-clip-text bg-gradient-to-r from-blue-200 to-white': isTextHovered && windowWidth >= 768 }"
          >
            Goalin Education
          </h1>
          <p 
            class="text-lg sm:text-xl md:text-3xl font-light opacity-95 max-w-4xl mx-auto drop-shadow-lg transition-all duration-700 ease-out delay-75"
            :class="{ 'md:scale-105 md:opacity-100 md:translate-y-2': isTextHovered && windowWidth >= 768 }"
          >
            Người bạn đồng hành <span class="font-bold md:font-semibold text-blue-200">định hướng tương lai</span> vững chắc
          </p>
          <div class="absolute -bottom-24 md:-bottom-32 left-1/2 transform -translate-x-1/2 opacity-70 animate-bounce hidden md:block">
             <span class="text-xs tracking-[0.3em] uppercase mb-2 block">Khám phá</span>
             <svg class="w-6 h-6 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M19 14l-7 7m0 0l-7-7m7 7V3"></path></svg>
          </div>
        </div>
      </div>

      <div class="relative bg-white py-16 md:py-32">
        <div class="absolute top-0 left-0 w-64 md:w-96 h-64 md:h-96 bg-blue-100 rounded-full mix-blend-multiply filter blur-3xl opacity-30 animate-blob"></div>
        <div class="absolute top-0 right-0 w-64 md:w-96 h-64 md:h-96 bg-purple-100 rounded-full mix-blend-multiply filter blur-3xl opacity-30 animate-blob animation-delay-2000"></div>

        <div class="container mx-auto px-6 relative z-10">
          <el-row :gutter="80" align="middle">
            <el-col :xs="24" :md="12" class="mb-16 md:mb-0">
              <div class="inline-flex items-center gap-2 px-4 py-2 bg-blue-50 text-blue-600 rounded-full text-xs font-bold tracking-widest uppercase mb-6 md:mb-8 shadow-sm">
                <span class="w-2 h-2 rounded-full bg-blue-600 animate-pulse"></span>
                Về chúng tôi
              </div>
              <h2 class="text-3xl md:text-5xl font-bold mb-8 text-slate-900 leading-tight">
                Câu chuyện <br/><span class="text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-purple-600">Khởi Nguồn</span>
              </h2>
              
              <div 
                class="relative mb-12 cursor-pointer group"
                @mouseenter="isStoryHovered = true"
                @mouseleave="isStoryHovered = false"
              >
                  <p class="text-base md:text-lg leading-loose text-justify font-light text-slate-600 transition-opacity duration-300" :class="{'opacity-20': isStoryHovered}">
                      <span 
                          v-for="(word, index) in storyWords" 
                          :key="index"
                          class="inline-block mr-1.5"
                          :class="{'font-black text-slate-900': isBrandName(word)}"
                      >
                          {{ word }}
                      </span>
                  </p>

                  <div 
                      class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[115%] h-auto min-h-full
                             bg-white/95 backdrop-blur-md rounded-2xl shadow-2xl border border-white/50
                             p-4 md:p-8 z-50 flex items-center flex-wrap content-center
                             transition-all duration-500 ease-out origin-center"
                      :class="[
                          isStoryHovered ? 'opacity-100 scale-100 visible' : 'opacity-0 scale-95 invisible'
                      ]"
                  >
                      <p class="text-lg md:text-2xl leading-relaxed text-left font-medium w-full">
                          <span 
                              v-for="(word, index) in storyWords" 
                              :key="index"
                              class="inline-block mb-1 transition-all ease-out"
                              :class="{
                                  'text-transparent bg-clip-text bg-gradient-to-r from-amber-500 to-orange-600 scale-125 font-black drop-shadow-md z-10 relative mx-2 md:mx-3': isStoryHovered && isBrandName(word),
                                  'text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-purple-600 scale-110 drop-shadow-sm mr-2 md:mr-2.5': isStoryHovered && !isBrandName(word),
                                  'text-slate-400 scale-100 mr-1 md:mr-2': !isStoryHovered
                              }"
                              :style="{ 
                                  transitionDelay: isStoryHovered ? `${index * 30}ms` : '0ms', 
                                  transitionDuration: isStoryHovered ? '200ms' : '1500ms' 
                              }"
                          >
                              {{ word }}
                          </span>
                      </p>
                  </div>
              </div>
              
              <div class="flex flex-col gap-6 md:gap-8">
                <div class="group relative h-20 md:h-24 w-full cursor-pointer perspective-1000">
                  <div class="absolute left-0 top-0 h-full w-20 md:w-24 group-hover:w-full bg-gradient-to-r from-blue-600 to-cyan-500 rounded-[50px] transition-all duration-700 cubic-bezier z-10 shadow-lg group-hover:shadow-blue-200/50 flex items-center overflow-hidden">
                     <div class="w-20 md:w-24 h-full flex items-center justify-center flex-shrink-0 relative z-20">
                        <span class="text-white font-black text-xl md:text-2xl transition-all duration-500 group-hover:scale-0 group-hover:opacity-0 absolute">SM</span>
                        <svg class="w-6 h-6 md:w-8 md:h-8 text-white opacity-0 group-hover:opacity-100 group-hover:scale-100 scale-50 transition-all duration-500 absolute" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M14 5l7 7m0 0l-7-7m7-7H3"></path></svg>
                     </div>
                     <div class="flex flex-col justify-center pl-2 md:pl-4 pr-6 md:pr-10 opacity-0 group-hover:opacity-100 transition-all duration-500 delay-100 min-w-[250px]">
                        <h4 class="text-white/80 text-[10px] md:text-xs font-bold tracking-widest uppercase mb-1">Sứ mệnh của chúng tôi</h4>
                        <p class="text-white text-base md:text-xl font-medium leading-tight whitespace-nowrap">Khai phá tiềm năng con người</p>
                     </div>
                  </div>
                  <div class="absolute left-24 md:left-28 top-0 h-full flex items-center transition-all duration-500 group-hover:translate-x-5 md:group-hover:translate-x-10 group-hover:opacity-0">
                    <span class="text-xl md:text-3xl font-black text-slate-200 tracking-widest">SỨ MỆNH</span>
                  </div>
                </div>

                <div class="group relative h-20 md:h-24 w-full cursor-pointer perspective-1000">
                  <div class="absolute left-0 top-0 h-full w-20 md:w-24 group-hover:w-full bg-gradient-to-r from-orange-500 to-pink-500 rounded-[50px] transition-all duration-700 cubic-bezier z-10 shadow-lg group-hover:shadow-orange-200/50 flex items-center overflow-hidden">
                     <div class="w-20 md:w-24 h-full flex items-center justify-center flex-shrink-0 relative z-20">
                        <span class="text-white font-black text-xl md:text-2xl transition-all duration-500 group-hover:scale-0 group-hover:opacity-0 absolute">TN</span>
                        <svg class="w-6 h-6 md:w-8 md:h-8 text-white opacity-0 group-hover:opacity-100 group-hover:scale-100 scale-50 transition-all duration-500 absolute" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" /></svg>
                     </div>
                     <div class="flex flex-col justify-center pl-2 md:pl-4 pr-6 md:pr-10 opacity-0 group-hover:opacity-100 transition-all duration-500 delay-100 min-w-[250px]">
                        <h4 class="text-white/80 text-[10px] md:text-xs font-bold tracking-widest uppercase mb-1">Tầm nhìn 2030</h4>
                        <p class="text-white text-base md:text-xl font-medium leading-tight whitespace-nowrap">Định hướng nghề nghiệp số 1 ĐNA</p>
                     </div>
                  </div>
                  <div class="absolute left-24 md:left-28 top-0 h-full flex items-center transition-all duration-500 group-hover:translate-x-5 md:group-hover:translate-x-10 group-hover:opacity-0">
                    <span class="text-xl md:text-3xl font-black text-slate-200 tracking-widest">TẦM NHÌN</span>
                  </div>
                </div>
              </div>
            </el-col>
            
            <el-col :xs="24" :md="12" class="mt-8 md:mt-0">
               <div class="relative group mx-4 md:mx-0">
                  <div class="absolute -inset-2 md:-inset-4 border-2 border-slate-100 rounded-2xl md:rounded-[2rem] transform rotate-2 transition-transform duration-700 group-hover:rotate-0"></div>
                  <div class="absolute -inset-2 md:-inset-4 border-2 border-slate-100 rounded-2xl md:rounded-[2rem] transform -rotate-2 transition-transform duration-700 group-hover:rotate-0"></div>
                  <div class="relative rounded-xl md:rounded-2xl overflow-hidden shadow-2xl transform transition-transform duration-700 group-hover:-translate-y-2">
                    <div class="absolute inset-0 bg-blue-900/10 group-hover:bg-transparent transition-colors duration-500 z-10"></div>
                    <img 
                      :src="imgHopGoalin" 
                      alt="Team working" 
                      class="w-full h-auto object-cover transform scale-100 group-hover:scale-105 transition-transform duration-1000 ease-out" 
                    />
                  </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <div class="relative py-16 md:py-24 bg-slate-50 overflow-hidden">
        <div class="absolute top-1/2 left-1/4 w-[300px] md:w-[500px] h-[300px] md:h-[500px] bg-gradient-to-r from-blue-200 to-cyan-200 rounded-full mix-blend-multiply filter blur-[80px] opacity-40 animate-blob"></div>
        
        <div class="container mx-auto px-4 relative z-10">
          <div class="text-center mb-10 md:mb-16">
            <h2 class="text-3xl md:text-4xl font-bold mb-3 md:mb-4 text-slate-900">Người Dẫn Đường</h2>
            <p class="text-slate-500 max-w-2xl mx-auto text-base md:text-lg font-light">
              Những chuyên gia tâm huyết kiến tạo tương lai
            </p>
          </div>

          <el-carousel 
            :interval="4000" 
            :type="carouselType" 
            :height="carouselHeight"
            indicator-position="outside"
            arrow="always"
            class="team-carousel"
          >
            <el-carousel-item v-for="(person, index) in founders" :key="index">
              <div class="glass-card relative w-full h-[90%] md:h-full mt-[5%] md:mt-0 rounded-[2rem] md:rounded-3xl p-4 md:p-6 flex flex-col items-center justify-center text-center transition-all duration-500 mx-auto max-w-[85%] md:max-w-[400px]">
                  <div class="relative mb-4 md:mb-6 mt-4">
                    <div class="absolute inset-0 bg-gradient-to-tr from-blue-400 to-purple-400 rounded-full blur opacity-40 transition-opacity duration-500"></div>
                    <el-avatar 
                      :size="150" 
                      :src="person.img" 
                      class="relative ring-4 ring-white shadow-xl object-cover md:!w-[180px] md:!h-[180px]" 
                    />
                  </div>
                  <h3 class="text-xl md:text-2xl font-bold text-slate-800 mb-2">{{ person.name }}</h3>
                  <div class="inline-block px-3 py-1 rounded-full bg-white/50 border border-white/50 shadow-sm backdrop-blur-sm mb-3 md:mb-4">
                    <span class="text-xs md:text-sm font-bold text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-purple-600 uppercase tracking-wider">
                      {{ person.role }}
                    </span>
                  </div>
                  <p class="text-slate-600 italic font-light text-base md:text-lg px-2">"{{ person.quote }}"</p>
              </div>
            </el-carousel-item>
          </el-carousel>
        </div>
      </div>

      <div class="py-16 md:py-20 bg-white border-t border-slate-100 overflow-hidden relative">
        <div class="container mx-auto text-center mb-8 md:mb-10">
          <p class="text-[10px] md:text-xs font-bold text-slate-400 uppercase tracking-[0.5em] mb-2 md:mb-4">Hệ sinh thái kết nối</p>
          <h2 class="text-2xl md:text-3xl font-bold text-slate-900">Trusted by Partners</h2>
        </div>

        <div class="relative w-full h-32 md:h-48 flex items-center mb-8 md:mb-10 overflow-hidden">
          <div class="absolute left-0 top-0 h-full w-16 md:w-48 bg-gradient-to-r from-white to-transparent z-20 pointer-events-none"></div>
          <div class="absolute right-0 top-0 h-full w-16 md:w-48 bg-gradient-to-l from-white to-transparent z-20 pointer-events-none"></div>

          <div ref="marqueeContainer" class="flex items-center gap-8 md:gap-12 absolute left-0 top-1/2 -translate-y-1/2 will-change-transform">
            <div 
              v-for="(partner, index) in [...partnerBrands, ...partnerBrands, ...partnerBrands]" 
              :key="index"
              class="flex-shrink-0 flex items-center justify-center transition-transform duration-100 mx-4 md:mx-6"
              style="width: 100px;"
            >
              <img 
                v-if="partner.slug !== 'vnpay'"
                :src="getIconUrl(partner.slug, partner.color)" 
                :alt="partner.name"
                class="w-full h-auto max-h-12 md:max-h-20 object-contain"
              />
              <span v-else class="text-xl md:text-2xl font-black text-[#005BAA] whitespace-nowrap">{{ partner.fallbackText }}</span>
            </div>
          </div>
        </div>

        <div class="container mx-auto text-center relative z-30 px-4">
          <el-button 
            type="primary" 
            size="large" 
            round 
            class="!px-6 md:!px-8 !font-bold shadow-lg shadow-blue-200"
            @click="showAllPartners = !showAllPartners"
          >
            {{ showAllPartners ? 'Thu gọn' : 'Xem chi tiết' }}
            <el-icon class="ml-2">
              <component :is="showAllPartners ? ArrowUp : ArrowDown" />
            </el-icon>
          </el-button>

          <el-collapse-transition>
            <div v-show="showAllPartners" class="mt-8 md:mt-12 bg-slate-50 rounded-3xl p-6 md:p-12 border border-slate-200 shadow-inner mx-4 md:mx-0">
              <div class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-5 gap-6 md:gap-12 items-center">
                <div 
                  v-for="partner in partnerBrands" 
                  :key="partner.name"
                  class="flex flex-col items-center justify-center group"
                >
                  <div class="w-20 h-20 md:w-24 md:h-24 bg-white rounded-2xl shadow-sm border border-slate-100 flex items-center justify-center p-4 md:p-5 mb-2 md:mb-3 transition-all duration-300 group-hover:scale-110 group-hover:shadow-md">
                     <img 
                      v-if="partner.slug !== 'vnpay'"
                      :src="getIconUrl(partner.slug, partner.color)" 
                      :alt="partner.name"
                      class="w-full h-full object-contain transition-all duration-300"
                    />
                    <span v-else class="text-xs md:text-sm font-black text-[#005BAA]">{{ partner.fallbackText }}</span>
                  </div>
                  <span class="text-xs md:text-sm font-medium text-slate-500 group-hover:text-slate-900">{{ partner.name }}</span>
                </div>
              </div>
            </div>
          </el-collapse-transition>
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
.cubic-bezier { transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1); }

.glass-card {
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.05);
}

@keyframes blob {
  0% { transform: translate(0px, 0px) scale(1); }
  33% { transform: translate(30px, -50px) scale(1.1); }
  66% { transform: translate(-20px, 20px) scale(0.9); }
  100% { transform: translate(0px, 0px) scale(1); }
}
.animate-blob { animation: blob 7s infinite; }
.animation-delay-2000 { animation-delay: 2s; }

:deep(.el-carousel__mask) { background-color: transparent !important; }
:deep(.el-carousel__item--card:not(.is-active)) .glass-card {
  transform: scale(0.9);
  opacity: 0.6;
  filter: blur(1px) grayscale(30%);
}
:deep(.el-carousel__item--card.is-active) { z-index: 20; }
:deep(.el-carousel__indicators--outside button) { background-color: #cbd5e1; opacity: 1; }
:deep(.el-carousel__indicators--outside .is-active button) { background-color: #2563eb; }

/* CSS Cho hiệu ứng Transition siêu tốc lúc nạp trang */
.fade-fast-enter-active,
.fade-fast-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.fade-fast-enter-from,
.fade-fast-leave-to {
  opacity: 0;
  transform: scale(0.95);
}
</style>