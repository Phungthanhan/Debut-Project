<script setup lang="ts">
import { ref, onMounted, computed, type Component } from 'vue';
import { ElRow, ElCol, ElButton, ElIcon } from 'element-plus';
import { 
  Money, Timer, Star, ArrowRight, Reading, User, MapLocation, Connection, QuestionFilled
} from '@element-plus/icons-vue'; 
import { useRouter } from 'vue-router';

// Import Logo và hình nền
import imgLogo from '@/assets/images/about/Logo.png'; 
import imgCuocHop from '@/assets/images/about/Cuochop.png'; 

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

const currentReason = computed<ReasonType>(() => {
  return (reasons[activeReason.value] || reasons[0]) as ReasonType;
});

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
          </h1>
          
          <p class="text-lg md:text-xl lg:text-2xl opacity-90 mb-10 md:mb-12 max-w-3xl mx-auto leading-relaxed font-medium px-2">
            Chia sẻ kiến thức, định hướng tương lai cho thế hệ trẻ và gia tăng thu nhập linh hoạt.
          </p>
          
          <div class="flex justify-center">
            <button 
              class="group relative w-full sm:w-auto px-8 md:px-12 py-4 md:py-5 bg-yellow-400 hover:bg-yellow-300 text-[#0047AB] font-black text-lg md:text-xl rounded-full shadow-xl hover:shadow-2xl hover:-translate-y-1 transition-all duration-300 flex items-center justify-center gap-3"
              @click="router.push('/auth/login')"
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

      <div class="relative py-20 md:py-32 border-t border-slate-200 bg-cover bg-center bg-fixed"
           :style="{ backgroundImage: `url(${imgCuocHop})` }">
        
        <div class="absolute inset-0 bg-white/85 backdrop-blur-[2px]"></div>
        
        <div class="relative z-10 container mx-auto px-4">
          <h2 class="text-center text-4xl md:text-5xl lg:text-6xl font-black mb-20 md:mb-32 text-slate-900 tracking-tight drop-shadow-sm">
            Hành trình gia nhập
          </h2>
          
          <div class="hidden lg:block relative h-[550px] w-full max-w-[1400px] mx-auto">
            <svg class="absolute top-0 left-0 w-full h-full pointer-events-none z-0" viewBox="0 0 1200 500" preserveAspectRatio="none">
              <path 
                d="M 100,150 C 450,150 350,350 600,350 C 850,350 750,150 1100,150" 
                fill="none" 
                stroke="#0047AB" 
                stroke-width="4" 
                stroke-dasharray="16 16"
                class="opacity-60 animate-dash"
              />
            </svg>

            <div class="absolute group" style="top: 30%; left: 8.3%; transform: translate(-50%, -50%);">
              <div class="relative w-24 h-24 rounded-full bg-white border-[5px] border-[#0047AB] flex items-center justify-center shadow-xl z-10 cursor-pointer transition-transform duration-300 group-hover:scale-110">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" class="w-10 h-10 text-[#0047AB]">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/>
                </svg>
                <div class="absolute -top-2 -right-2 w-10 h-10 bg-[#0047AB] text-white rounded-full flex items-center justify-center font-black text-lg border-[3px] border-white shadow-md">1</div>
              </div>
              <div class="absolute top-28 left-1/2 -translate-x-1/2 w-[380px] bg-white p-8 rounded-3xl shadow-2xl border border-slate-100 opacity-0 invisible group-hover:opacity-100 group-hover:visible translate-y-4 group-hover:translate-y-0 transition-all duration-500 z-50 text-center">
                <div class="absolute -top-3 left-1/2 -translate-x-1/2 w-6 h-6 bg-white rotate-45 border-t border-l border-slate-100"></div>
                <h3 class="text-2xl font-black text-[#0047AB] mb-4 leading-tight">Đăng ký & Nộp hồ sơ</h3>
                <p class="text-lg font-bold text-slate-600 leading-relaxed">
                  Điền form thông tin và upload CV. Đây là bước khởi đầu hành trình của bạn.
                </p>
              </div>
            </div>

            <div class="absolute group" style="top: 70%; left: 50%; transform: translate(-50%, -50%);">
              <div class="relative w-24 h-24 rounded-full bg-white border-[5px] border-orange-500 flex items-center justify-center shadow-xl z-10 cursor-pointer transition-transform duration-300 group-hover:scale-110">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" class="w-11 h-11 text-orange-500">
                  <path d="M14 9a2 2 0 0 1-2 2H6l-4 4V4c0-1.1.9-2 2-2h8a2 2 0 0 1 2 2v5Z"/><path d="M18 9h2a2 2 0 0 1 2 2v11l-4-4h-6a2 2 0 0 1-2-2v-1"/>
                </svg>
                <div class="absolute -top-2 -right-2 w-10 h-10 bg-orange-500 text-white rounded-full flex items-center justify-center font-black text-lg border-[3px] border-white shadow-md">2</div>
              </div>
              <div class="absolute bottom-28 left-1/2 -translate-x-1/2 w-[380px] bg-white p-8 rounded-3xl shadow-2xl border border-slate-100 opacity-0 invisible group-hover:opacity-100 group-hover:visible translate-y-4 group-hover:translate-y-0 transition-all duration-500 z-50 text-center">
                <div class="absolute -bottom-3 left-1/2 -translate-x-1/2 w-6 h-6 bg-white rotate-45 border-b border-r border-slate-100"></div>
                <h3 class="text-2xl font-black text-orange-500 mb-4 leading-tight">Phỏng vấn & Đánh giá</h3>
                <p class="text-lg font-bold text-slate-600 leading-relaxed">
                  Trao đổi 1:1 với chuyên gia để đánh giá năng lực sư phạm và sự phù hợp.
                </p>
              </div>
            </div>

            <div class="absolute group" style="top: 30%; left: 91.6%; transform: translate(-50%, -50%);">
              <div class="relative w-28 h-28 rounded-full bg-white border-[5px] border-green-600 flex items-center justify-center shadow-xl z-10 cursor-pointer transition-transform duration-300 group-hover:scale-110">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" class="w-14 h-14 text-green-600">
                  <path d="M8 21h8"/><path d="M12 17v4"/><path d="M7 4h10"/><path d="M12 15a5 5 0 0 0 5-5V4H7v6a5 5 0 0 0 5 5z"/><path d="M7 8H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h3"/><path d="M17 8h3a2 2 0 0 0 2-2V4a2 2 0 0 0-2-2h-3"/>
                </svg>
                <div class="absolute -top-2 -right-2 w-10 h-10 bg-green-600 text-white rounded-full flex items-center justify-center font-black text-lg border-[3px] border-white shadow-md">3</div>
              </div>
              <div class="absolute top-32 left-1/2 -translate-x-1/2 w-[380px] bg-white p-8 rounded-3xl shadow-2xl border border-slate-100 opacity-0 invisible group-hover:opacity-100 group-hover:visible translate-y-4 group-hover:translate-y-0 transition-all duration-500 z-50 text-center">
                <div class="absolute -top-3 left-1/2 -translate-x-1/2 w-6 h-6 bg-white rotate-45 border-t border-l border-slate-100"></div>
                <h3 class="text-2xl font-black text-green-600 mb-4 leading-tight">Đào tạo & Ký hợp đồng</h3>
                <p class="text-lg font-bold text-slate-600 leading-relaxed">
                  Tham gia khóa training độc quyền, ký hợp đồng và chính thức nhận lớp.
                </p>
              </div>
            </div>
          </div>

          <div class="lg:hidden relative ml-4 md:ml-10 space-y-16 pb-10 mx-4">
            <div class="absolute left-[27px] top-4 bottom-4 w-1 border-l-[3px] border-dashed border-[#0047AB]/30 -z-10"></div>

            <div class="relative pl-20 md:pl-24">
              <div class="absolute left-0 top-0 w-14 h-14 rounded-full border-[4px] border-white bg-[#0047AB] shadow-lg z-10 flex items-center justify-center">
                <svg viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="w-6 h-6"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>
              </div>
              <div class="bg-white/95 backdrop-blur p-6 md:p-8 rounded-3xl shadow-xl border border-slate-100">
                <h3 class="text-xl md:text-2xl font-black text-[#0047AB] leading-tight mb-3">Đăng ký & Nộp hồ sơ</h3>
                <p class="text-base md:text-lg font-medium text-slate-600 leading-relaxed">Điền form thông tin và upload CV. Đây là bước khởi đầu hành trình của bạn.</p>
              </div>
            </div>

            <div class="relative pl-20 md:pl-24">
              <div class="absolute left-0 top-0 w-14 h-14 rounded-full border-[4px] border-white bg-orange-500 shadow-lg z-10 flex items-center justify-center">
                <svg viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="w-6 h-6"><path d="M14 9a2 2 0 0 1-2 2H6l-4 4V4c0-1.1.9-2 2-2h8a2 2 0 0 1 2 2v5Z"/><path d="M18 9h2a2 2 0 0 1 2 2v11l-4-4h-6a2 2 0 0 1-2-2v-1"/></svg>
              </div>
              <div class="bg-white/95 backdrop-blur p-6 md:p-8 rounded-3xl shadow-xl border border-slate-100">
                <h3 class="text-xl md:text-2xl font-black text-orange-500 leading-tight mb-3">Phỏng vấn & Đánh giá</h3>
                <p class="text-base md:text-lg font-medium text-slate-600 leading-relaxed">Trao đổi 1:1 với chuyên gia để đánh giá năng lực sư phạm và sự phù hợp.</p>
              </div>
            </div>

            <div class="relative pl-20 md:pl-24">
              <div class="absolute left-0 top-0 w-14 h-14 rounded-full border-[4px] border-white bg-green-600 shadow-lg z-10 flex items-center justify-center">
                <svg viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="w-7 h-7"><path d="M8 21h8"/><path d="M12 17v4"/><path d="M7 4h10"/><path d="M12 15a5 5 0 0 0 5-5V4H7v6a5 5 0 0 0 5 5z"/><path d="M7 8H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h3"/><path d="M17 8h3a2 2 0 0 0 2-2V4a2 2 0 0 0-2-2h-3"/></svg>
              </div>
              <div class="bg-white/95 backdrop-blur p-6 md:p-8 rounded-3xl shadow-xl border border-slate-100">
                <h3 class="text-xl md:text-2xl font-black text-green-600 leading-tight mb-3">Đào tạo & Ký hợp đồng</h3>
                <p class="text-base md:text-lg font-medium text-slate-600 leading-relaxed">Tham gia khóa training độc quyền, ký hợp đồng và chính thức nhận lớp.</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="container mx-auto px-4 pb-20">
        <div class="relative py-16 md:py-24 px-6 md:px-12 mt-16 md:mt-24 rounded-[3rem] overflow-hidden shadow-2xl group/cta border border-slate-100/20">
          
          <div class="absolute inset-0 bg-gradient-to-br from-[#003380] via-[#0047AB] to-indigo-800 z-0 transition-transform duration-1000 group-hover/cta:scale-105"></div>
          
          <div class="absolute top-0 right-0 w-[500px] h-[500px] bg-blue-400 rounded-full mix-blend-screen filter blur-[120px] opacity-30 animate-pulse z-0"></div>
          <div class="absolute bottom-0 left-0 w-[400px] h-[400px] bg-purple-500 rounded-full mix-blend-screen filter blur-[120px] opacity-20 z-0"></div>
          
          <div class="relative z-10 text-center flex flex-col items-center">
            <h3 class="text-4xl md:text-5xl lg:text-6xl font-black text-white mb-6 md:mb-10 tracking-tight leading-tight drop-shadow-lg">
              Bạn đã sẵn sàng tạo ra <br class="hidden md:block">
              <span class="text-transparent bg-clip-text bg-gradient-to-r from-yellow-300 to-amber-400 drop-shadow-md">ảnh hưởng tích cực?</span>
            </h3>
            
            <p class="text-blue-100 text-lg md:text-2xl font-medium max-w-2xl mx-auto mb-12">
              Hàng ngàn học viên đang chờ đón những bài giảng đầy tâm huyết từ bạn.
            </p>
            
            <div class="relative inline-block w-full sm:w-auto">
              <div class="absolute -inset-2 bg-gradient-to-r from-yellow-400 to-amber-600 rounded-full blur-lg opacity-60 group-hover/cta:opacity-100 group-hover/cta:blur-xl transition-all duration-500 animate-pulse"></div>
              
              <button 
                class="relative w-full sm:w-auto px-10 md:px-16 py-5 md:py-6 bg-white hover:bg-slate-50 text-[#0047AB] font-black text-xl md:text-2xl rounded-full shadow-2xl hover:scale-105 transition-all duration-300 flex items-center justify-center gap-4 border border-white/50"
                @click="router.push('/auth/login')"
              >
                <span>Nộp hồ sơ ngay</span>
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" class="w-6 h-6"><path d="M5 12h14"/><path d="m12 5 7 7-7 7"/></svg>
              </button>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
/* Trôi đường kẻ SVG */
@keyframes dash {
  to {
    stroke-dashoffset: -32;
  }
}
.animate-dash {
  animation: dash 2s linear infinite;
}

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