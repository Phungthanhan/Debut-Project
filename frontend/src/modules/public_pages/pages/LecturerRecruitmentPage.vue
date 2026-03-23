<script setup lang="ts">
import { ref, onMounted, computed, type Component } from 'vue';
import { ElRow, ElCol, ElButton, ElIcon } from 'element-plus';
import { 
  Money, Timer, Star, ArrowRight, Edit, ChatDotRound, 
  Trophy, Reading, User, MapLocation, Connection, QuestionFilled
} from '@element-plus/icons-vue'; 
import { useRouter } from 'vue-router';

// Import Logo cho màn hình Intro
import imgLogo from '@/assets/images/about/Logo.png'; 

const router = useRouter();

// State quản lý hiệu ứng Intro
const introCompleted = ref(false); 
const showLogo = ref(true); 

// ====================================================
// STATE CHO PHẦN "TẠI SAO CHỌN GOALIN"
// ====================================================
interface ReasonType {
  id: number;
  title: string;
  desc: string;
  icon: Component;
  colorClass: string;
  textClass: string;
  glowClass: string;
}

const activeReason = ref(0); 

const reasons: ReasonType[] = [
  {
    id: 0,
    title: 'Thu nhập hấp dẫn',
    desc: 'Cơ chế chia sẻ doanh thu minh bạch, cạnh tranh top đầu thị trường.',
    icon: Money,
    colorClass: 'bg-blue-500',
    textClass: 'text-blue-600',
    glowClass: 'shadow-[0_0_30px_rgba(59,130,246,0.6)]'
  },
  {
    id: 1,
    title: 'Thời gian linh hoạt',
    desc: 'Chủ động đăng ký lịch giảng dạy (Slot) phù hợp với thời gian biểu cá nhân.',
    icon: Timer,
    colorClass: 'bg-orange-500',
    textClass: 'text-orange-500',
    glowClass: 'shadow-[0_0_30px_rgba(249,115,22,0.6)]'
  },
  {
    id: 2,
    title: 'Hỗ trợ chuyên môn',
    desc: 'Được đào tạo bài bản về phương pháp DISC và kỹ năng coaching chuyên nghiệp.',
    icon: Star,
    colorClass: 'bg-green-500',
    textClass: 'text-green-600',
    glowClass: 'shadow-[0_0_30px_rgba(34,197,94,0.6)]'
  }
];

// Computed fix lỗi TypeScript "possibly undefined"
const currentReason = computed<ReasonType>(() => {
  return (reasons[activeReason.value] || reasons[0]) as ReasonType;
});

// ====================================================
// STATE CHO PHẦN "HÀNH TRÌNH GIA NHẬP"
// ====================================================
const steps = [
  {
    id: '01',
    title: 'Đăng ký & Nộp hồ sơ',
    desc: 'Điền form thông tin và upload CV. Đây là bước khởi đầu hành trình.',
    icon: Edit,
    top: '20%',
    left: '15%',
    tooltipPos: 'top' 
  },
  {
    id: '02',
    title: 'Phỏng vấn & Đánh giá',
    desc: 'Trao đổi 1:1 với chuyên gia để đánh giá năng lực sư phạm.',
    icon: ChatDotRound,
    top: '60%', 
    left: '50%',
    tooltipPos: 'bottom'
  },
  {
    id: '03',
    title: 'Đào tạo & Ký hợp đồng',
    desc: 'Tham gia khóa training độc quyền và chính thức nhận lớp.',
    icon: Trophy,
    top: '30%',
    left: '85%',
    tooltipPos: 'top'
  }
];

onMounted(() => { 
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });

  setTimeout(() => {
    showLogo.value = false;
  }, 800);

  setTimeout(() => {
    introCompleted.value = true;
  }, 2000);
});
</script>

<template>
  <div class="hiring-page font-sans text-slate-700 overflow-x-hidden bg-slate-50 relative min-h-screen">
    
    <div 
      v-if="!introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out"
      :class="{'opacity-0 pointer-events-none': introCompleted}"
    >
      <div 
        class="relative w-64 h-64 md:w-80 md:h-80 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,0,0,0.05)] transition-all duration-500"
        :class="showLogo ? 'opacity-100 scale-100' : 'opacity-100 scale-105'"
      >
        <transition name="fade-fast">
          <img v-if="showLogo" :src="imgLogo" alt="Goalin Logo" class="absolute w-32 sm:w-40 md:w-56 h-auto object-contain" />
        </transition>

        <transition name="fade-fast">
          <div v-if="!showLogo" class="absolute text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-purple-600 text-3xl sm:text-4xl md:text-5xl font-black tracking-tight drop-shadow-md text-center px-4 leading-tight">
            Chào mừng <br> giảng viên <span class="text-transparent bg-clip-text bg-gradient-to-r from-amber-500 to-orange-500">mới !!</span>
          </div>
        </transition>
      </div>
    </div>

    <div class="transition-opacity duration-700 delay-200" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      
      <div class="relative bg-gradient-to-b from-[#0047AB] to-[#003380] text-white py-16 md:py-24 lg:py-32 px-4 overflow-hidden rounded-b-[2rem] md:rounded-b-[3rem] shadow-xl z-20">
        <div class="hidden md:block absolute top-0 right-0 w-[400px] h-[400px] lg:w-[600px] lg:h-[600px] bg-blue-400 rounded-full mix-blend-overlay filter blur-[100px] lg:blur-[150px] opacity-20 animate-pulse"></div>
        
        <el-icon class="absolute top-[15%] left-[10%] text-6xl md:text-8xl opacity-20 transform -rotate-12 animate-float-slow"><Reading /></el-icon>
        <el-icon class="absolute bottom-[20%] left-[20%] text-5xl md:text-7xl opacity-30 transform rotate-12 animate-pulse-slow"><User /></el-icon>
        <el-icon class="absolute top-[25%] right-[15%] text-7xl md:text-9xl opacity-[0.15] transform rotate-12 animate-float-fast"><MapLocation /></el-icon>
        <el-icon class="absolute bottom-[15%] right-[25%] text-4xl md:text-6xl opacity-40 transform -rotate-6 animate-pulse-slow delay-1000"><Connection /></el-icon>
        
        <div class="container mx-auto relative z-10 text-center">
          <h1 class="text-4xl md:text-5xl lg:text-6xl font-black mb-4 md:mb-6 leading-tight drop-shadow-lg tracking-tight relative inline-block">
            Trở thành Đối tác Giảng dạy <br class="hidden md:block"> tại Goalin
            <el-icon class="absolute -top-6 -right-8 text-yellow-400 text-3xl md:text-5xl opacity-80 transform rotate-12 animate-bounce"><Trophy /></el-icon>
          </h1>
          
          <p class="text-lg md:text-xl lg:text-2xl opacity-90 mb-10 md:mb-12 max-w-3xl mx-auto leading-relaxed font-medium px-2">
            Chia sẻ kiến thức, định hướng tương lai cho thế hệ trẻ và gia tăng thu nhập linh hoạt.
          </p>
          
          <div class="flex justify-center">
            <button 
              class="group relative w-full sm:w-auto px-8 md:px-12 py-4 md:py-5 bg-yellow-400 hover:bg-yellow-300 text-[#0047AB] font-black text-lg md:text-xl rounded-full shadow-xl hover:shadow-2xl hover:-translate-y-1 transition-all duration-300 flex items-center justify-center gap-3"
              @click="router.push('/auth/register-lecturer')"
            >
              Đăng ký ngay
              <el-icon class="group-hover:translate-x-1 transition-transform duration-300 text-xl"><ArrowRight /></el-icon>
            </button>
          </div>
        </div>
      </div>

      <div class="container mx-auto py-20 md:py-28 px-4 relative z-10">
        
        <div class="text-center mb-16 md:mb-24">
          <h2 class="text-4xl md:text-5xl lg:text-6xl font-black mb-4 text-slate-900 tracking-tight">
            Tại sao chọn <span class="text-[#0047AB] drop-shadow-sm">Goalin</span>?
          </h2>
          <p class="text-slate-500 text-lg md:text-xl font-medium px-4">Click vào các biểu tượng để khám phá đặc quyền dành riêng cho đối tác.</p>
        </div>
        
        <div class="flex flex-col md:flex-row items-center justify-center gap-12 md:gap-20 lg:gap-32 max-w-6xl mx-auto">
          
          <div class="relative w-[300px] h-[300px] sm:w-[350px] sm:h-[350px] md:w-[450px] md:h-[450px] shrink-0">
            <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-24 h-24 md:w-32 md:h-32 bg-white rounded-full shadow-inner border-4 border-slate-50 flex items-center justify-center z-10">
              <img :src="imgLogo" alt="Goalin Hub" class="w-16 md:w-20 opacity-50">
            </div>

            <div class="absolute inset-0 animate-[spin_25s_linear_infinite] z-0 pointer-events-none">
                
                <div class="absolute inset-8 md:inset-10 rounded-full border-2 border-dashed border-slate-300 z-0"></div>

                <div v-for="(reason, index) in reasons" :key="reason.id"
                     class="absolute inset-8 md:inset-10 z-20"
                     :style="{ transform: `rotate(${index * 120}deg)` }">
                  
                  <div 
                    class="absolute top-0 left-1/2 -translate-x-1/2 -translate-y-1/2 pointer-events-auto cursor-pointer flex items-center justify-center rounded-full transition-all duration-500"
                    :class="[
                      reason.colorClass,
                      activeReason === index 
                        ? `w-20 h-20 md:w-24 md:h-24 scale-110 ${reason.glowClass} border-4 border-white z-30` 
                        : 'w-14 h-14 md:w-16 md:h-16 opacity-60 hover:opacity-100 hover:scale-110 border-2 border-white z-20'
                    ]"
                    @click="activeReason = index"
                  >
                    <div class="animate-spin-reverse flex items-center justify-center w-full h-full">
                        <el-icon class="text-white transition-all duration-500" :class="activeReason === index ? 'text-4xl' : 'text-2xl font-black'">
                          <component :is="activeReason === index ? reason.icon : QuestionFilled" />
                        </el-icon>
                    </div>
                  </div>
                </div>
            </div>
          </div>

          <div class="w-full md:w-1/2 min-h-[200px] flex items-center text-center md:text-left">
            <transition name="fade-slide" mode="out-in">
              <div v-if="currentReason" :key="activeReason" class="w-full">
                 <h3 class="text-3xl sm:text-4xl md:text-5xl font-black mb-4 md:mb-6 leading-tight transition-colors duration-300" 
                     :class="currentReason.textClass">
                   {{ currentReason.title }}
                 </h3>
                 <p class="text-lg md:text-xl text-slate-600 font-medium leading-relaxed">
                   {{ currentReason.desc }}
                 </p>
                 
                 <div class="flex items-center justify-center md:justify-start gap-3 mt-10">
                   <div v-for="(reasonItem, idx) in reasons" :key="reasonItem.id" 
                        class="h-2 rounded-full transition-all duration-500 cursor-pointer"
                        :class="activeReason === idx ? `w-10 ${reasonItem.colorClass}` : 'w-2 bg-slate-200'"
                        @click="activeReason = idx">
                   </div>
                 </div>
              </div>
            </transition>
          </div>

        </div>
      </div>

      <div class="container mx-auto py-10 md:py-16 px-4 relative z-10 border-t border-slate-200 pt-20">
        
        <div class="relative py-6 md:py-10 overflow-hidden">
          <h2 class="text-center text-4xl md:text-5xl font-black mb-16 md:mb-24 text-slate-900 tracking-tight">Hành trình gia nhập</h2>
          
          <div class="hidden lg:block relative h-[500px] w-full max-w-6xl mx-auto">
            <svg class="absolute top-0 left-0 w-full h-full pointer-events-none z-0" viewBox="0 0 1000 500" preserveAspectRatio="none">
              <path 
                d="M 150,120 C 400,120 300,320 500,320 C 700,320 600,170 850,170" 
                fill="none" 
                stroke="#0047AB" 
                stroke-width="3" 
                stroke-dasharray="12 12"
                class="opacity-60"
              />
            </svg>

            <div class="absolute group" style="top: 20%; left: 15%; transform: translate(-50%, -50%);">
              <div class="relative w-16 h-16 rounded-full bg-white border-4 border-[#0047AB] flex items-center justify-center shadow-lg z-10 cursor-pointer transition-transform duration-300 group-hover:scale-110">
                <el-icon :size="28" class="text-[#0047AB]"><Edit /></el-icon>
                <div class="absolute -top-2 -right-2 w-8 h-8 bg-[#0047AB] text-white rounded-full flex items-center justify-center font-bold text-sm border-2 border-white">01</div>
              </div>
              <div class="absolute top-20 left-1/2 -translate-x-1/2 w-[350px] bg-white p-6 rounded-2xl shadow-2xl border border-slate-100 opacity-0 invisible group-hover:opacity-100 group-hover:visible translate-y-4 group-hover:translate-y-0 transition-all duration-500 z-50 text-center">
                <div class="absolute -top-3 left-1/2 -translate-x-1/2 w-6 h-6 bg-white rotate-45 border-t border-l border-slate-100"></div>
                <h3 class="text-2xl font-black text-[#0047AB] mb-3 leading-tight">Đăng ký & Nộp hồ sơ</h3>
                <p class="text-lg font-bold text-slate-600 leading-relaxed">
                  Điền form thông tin và upload CV. Đây là bước khởi đầu hành trình của bạn.
                </p>
              </div>
            </div>

            <div class="absolute group" style="top: 64%; left: 50%; transform: translate(-50%, -50%);">
              <div class="relative w-16 h-16 rounded-full bg-white border-4 border-orange-500 flex items-center justify-center shadow-lg z-10 cursor-pointer transition-transform duration-300 group-hover:scale-110">
                <el-icon :size="28" class="text-orange-500"><ChatDotRound /></el-icon>
                <div class="absolute -top-2 -right-2 w-8 h-8 bg-orange-500 text-white rounded-full flex items-center justify-center font-bold text-sm border-2 border-white">02</div>
              </div>
              <div class="absolute bottom-24 left-1/2 -translate-x-1/2 w-[350px] bg-white p-6 rounded-2xl shadow-2xl border border-slate-100 opacity-0 invisible group-hover:opacity-100 group-hover:visible translate-y-4 group-hover:translate-y-0 transition-all duration-500 z-50 text-center">
                <div class="absolute -bottom-3 left-1/2 -translate-x-1/2 w-6 h-6 bg-white rotate-45 border-b border-r border-slate-100"></div>
                <h3 class="text-2xl font-black text-orange-500 mb-3 leading-tight">Phỏng vấn & Đánh giá</h3>
                <p class="text-lg font-bold text-slate-600 leading-relaxed">
                  Trao đổi 1:1 với chuyên gia để đánh giá năng lực sư phạm và sự phù hợp.
                </p>
              </div>
            </div>

            <div class="absolute group" style="top: 34%; left: 85%; transform: translate(-50%, -50%);">
              <div class="relative w-20 h-20 rounded-full bg-white border-4 border-green-600 flex items-center justify-center shadow-lg z-10 cursor-pointer transition-transform duration-300 group-hover:scale-110">
                <el-icon :size="36" class="text-green-600"><Trophy /></el-icon>
                <div class="absolute -top-2 -right-2 w-8 h-8 bg-green-600 text-white rounded-full flex items-center justify-center font-bold text-sm border-2 border-white">03</div>
              </div>
              <div class="absolute top-24 left-1/2 -translate-x-1/2 w-[350px] bg-white p-6 rounded-2xl shadow-2xl border border-slate-100 opacity-0 invisible group-hover:opacity-100 group-hover:visible translate-y-4 group-hover:translate-y-0 transition-all duration-500 z-50 text-center">
                <div class="absolute -top-3 left-1/2 -translate-x-1/2 w-6 h-6 bg-white rotate-45 border-t border-l border-slate-100"></div>
                <h3 class="text-2xl font-black text-green-600 mb-3 leading-tight">Đào tạo & Ký hợp đồng</h3>
                <p class="text-lg font-bold text-slate-600 leading-relaxed">
                  Tham gia khóa training độc quyền, ký hợp đồng và chính thức nhận lớp.
                </p>
              </div>
            </div>
          </div>

          <div class="lg:hidden relative ml-4 md:ml-10 space-y-12 pb-10 mx-4">
            <div class="absolute left-[13px] top-4 bottom-4 w-0.5 border-l-2 border-dashed border-slate-300 -z-10"></div>

            <div class="relative pl-12 md:pl-16">
              <div class="absolute left-0 top-0 w-8 h-8 rounded-full border-4 border-white bg-[#0047AB] shadow-md z-10 flex items-center justify-center text-white text-xs font-bold">1</div>
              <div class="bg-white p-6 rounded-2xl shadow-md border border-slate-100">
                <div class="flex items-center gap-3 mb-2">
                  <el-icon :size="24" class="text-[#0047AB]"><Edit /></el-icon>
                  <h3 class="text-lg md:text-xl font-black text-[#0047AB] leading-tight">Đăng ký & Nộp hồ sơ</h3>
                </div>
                <p class="text-base md:text-lg font-medium text-slate-600">Điền form thông tin và upload CV. Đây là bước khởi đầu hành trình của bạn.</p>
              </div>
            </div>

            <div class="relative pl-12 md:pl-16">
              <div class="absolute left-0 top-0 w-8 h-8 rounded-full border-4 border-white bg-orange-500 shadow-md z-10 flex items-center justify-center text-white text-xs font-bold">2</div>
              <div class="bg-white p-6 rounded-2xl shadow-md border border-slate-100">
                <div class="flex items-center gap-3 mb-2">
                  <el-icon :size="24" class="text-orange-500"><ChatDotRound /></el-icon>
                  <h3 class="text-lg md:text-xl font-black text-orange-500 leading-tight">Phỏng vấn & Đánh giá</h3>
                </div>
                <p class="text-base md:text-lg font-medium text-slate-600">Trao đổi 1:1 với chuyên gia để đánh giá năng lực sư phạm và sự phù hợp.</p>
              </div>
            </div>

            <div class="relative pl-12 md:pl-16">
              <div class="absolute left-0 top-0 w-8 h-8 rounded-full border-4 border-white bg-green-600 shadow-md z-10 flex items-center justify-center text-white text-xs font-bold">3</div>
              <div class="bg-white p-6 rounded-2xl shadow-md border border-slate-100">
                <div class="flex items-center gap-3 mb-2">
                  <el-icon :size="24" class="text-green-600"><Trophy /></el-icon>
                  <h3 class="text-lg md:text-xl font-black text-green-600 leading-tight">Đào tạo & Ký hợp đồng</h3>
                </div>
                <p class="text-base md:text-lg font-medium text-slate-600">Tham gia khóa training độc quyền, ký hợp đồng và chính thức nhận lớp.</p>
              </div>
            </div>
          </div>

        </div>
        
        <div class="text-center mt-10 md:mt-20 mb-10">
          <p class="text-3xl md:text-5xl font-black text-slate-800 mb-8 md:mb-12 px-4 tracking-tight leading-tight">Bạn đã sẵn sàng tạo ra ảnh hưởng tích cực?</p>
          <button 
              class="w-full sm:w-auto px-10 md:px-16 py-4 md:py-6 bg-[#0047AB] hover:bg-[#003380] text-white font-black text-xl md:text-2xl rounded-full shadow-xl hover:shadow-[0_15px_40px_rgba(0,71,171,0.4)] hover:-translate-y-2 transition-all duration-300"
              @click="router.push('/auth/register-lecturer')"
            >
              Nộp hồ sơ ngay
            </button>
        </div>

      </div>

    </div>
  </div>
</template>

<style scoped>
/* Animations Background */
@keyframes floatSlow {
  0% { transform: translateY(0px) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
  100% { transform: translateY(0px) rotate(0deg); }
}
.animate-float-slow { animation: floatSlow 8s ease-in-out infinite; }

@keyframes floatFast {
  0% { transform: translateY(0px) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(-5deg); }
  100% { transform: translateY(0px) rotate(0deg); }
}
.animate-float-fast { animation: floatFast 5s ease-in-out infinite; }

@keyframes pulseSlow {
  0% { opacity: 0.2; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.1); }
  100% { opacity: 0.2; transform: scale(1); }
}
.animate-pulse-slow { animation: pulseSlow 6s ease-in-out infinite; }

/* CSS Xoay ngược để Icon không lộn đầu */
@keyframes spin-reverse {
  from { transform: rotate(0deg); }
  to { transform: rotate(-360deg); }
}
.animate-spin-reverse {
  animation: spin-reverse 25s linear infinite;
}

/* Transition siêu tốc Intro */
.fade-fast-enter-active,
.fade-fast-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.fade-fast-enter-from,
.fade-fast-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

/* Transition Text Slide */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.4s ease;
}
.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(20px);
}
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}
</style>