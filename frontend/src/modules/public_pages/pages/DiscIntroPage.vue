<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElRow, ElCol, ElButton } from 'element-plus';
import { useRouter } from 'vue-router';

// Import Logo (Giả định cùng thư mục với trang Contact)
import imgLogo from '@/assets/images/about/Logo.png';

const router = useRouter();

// State quản lý hiệu ứng Intro
const introCompleted = ref(false); 
const showLogo = ref(true); 

// State theo dõi card đang active
const activeCode = ref<string | null>(null);

const discTypes = [
  { 
    code: 'D', 
    name: 'Dominance (Thống trị)', 
    color: '#dc2626', 
    bg: '#fef2f2', 
    textGradient: 'from-red-500 to-red-700',
    dacTinh: 'Nhanh + Hướng Công việc.',
    banChat: 'Đây là nhóm "Người tiên phong". Họ nhìn nhận môi trường là thù địch và tin rằng họ mạnh hơn môi trường đó, nên họ tìm cách kiểm soát nó.',
    dauHieu: 'Nói to, ngắn gọn, hay ngắt lời, thích đi thẳng vào vấn đề, ít cười, ánh mắt sắc sảo.',
    dongLuc: 'Quyền lực, chiến thắng, kết quả tức thì.',
    noiSo: 'Bị lợi dụng, mất kiểm soát, thất bại.',
    chuyenGia: 'Nhóm D giải quyết vấn đề cực tốt nhưng dễ gây "thương tích" cho người khác vì thiếu sự đồng cảm.'
  },
  { 
    code: 'I', 
    name: 'Influence (Ảnh hưởng)', 
    color: '#eab308', 
    bg: '#fefce8', 
    textGradient: 'from-yellow-400 to-yellow-600',
    dacTinh: 'Nhanh + Hướng Con người.',
    banChat: 'Đây là nhóm "Người truyền cảm hứng". Họ nhìn nhận môi trường là thân thiện và tin rằng họ có thể dùng sức ảnh hưởng xã hội để đạt mục đích.',
    dauHieu: 'Lạc quan, nói nhiều, biểu cảm khuôn mặt phong phú, thích kể chuyện, ăn mặc có gu hoặc nổi bật.',
    dongLuc: 'Sự công nhận xã hội, sự yêu mến, tự do sáng tạo.',
    noiSo: 'Bị bỏ rơi, bị phớt lờ, mất vị thế trong đám đông.',
    chuyenGia: 'Nhóm I là chất keo gắn kết đội ngũ nhưng thường thiếu kỷ luật, hay quên và dễ lan man.'
  },
  { 
    code: 'S', 
    name: 'Steadiness (Kiên định)', 
    color: '#16a34a', 
    bg: '#f0fdf4', 
    textGradient: 'from-green-500 to-green-700',
    dacTinh: 'Chậm + Hướng Con người.',
    banChat: 'Đây là nhóm "Người gìn giữ hòa bình". Họ nhìn nhận môi trường là thân thiện nhưng họ thích giữ nguyên trạng thái ổn định hơn là thay đổi nó.',
    dauHieu: 'Lắng nghe nhiều hơn nói, giọng điệu nhẹ nhàng, từ tốn, không thích xung đột, rất kiên nhẫn.',
    dongLuc: 'Sự an toàn, ổn định, sự hòa hợp, quy trình quen thuộc.',
    noiSo: 'Sự thay đổi đột ngột, mất ổn định, làm mất lòng người khác.',
    chuyenGia: 'Nhóm S là những nhân viên trung thành và đáng tin cậy nhất, nhưng họ rất khó ra quyết định nhanh và thường giấu cảm xúc tiêu cực cho đến khi bùng nổ.'
  },
  { 
    code: 'C', 
    name: 'Compliance (Tuân thủ)', 
    color: '#2563eb', 
    bg: '#eff6ff', 
    textGradient: 'from-blue-500 to-blue-700',
    dacTinh: 'Chậm + Hướng Công việc.',
    banChat: 'Đây là nhóm "Nhà phân tích". Họ nhìn nhận môi trường là thù địch (đầy rủi ro) nên họ tuân thủ quy tắc để đảm bảo an toàn và chính xác.',
    dauHieu: 'Chỉn chu, nghiêm túc, hay hỏi "tại sao" và đòi hỏi dữ liệu chứng minh, ít bộc lộ cảm xúc, làm việc có hệ thống.',
    dongLuc: 'Sự chính xác, logic, quy trình chuẩn, chất lượng cao nhất.',
    noiSo: 'Bị chỉ trích về năng lực, sai sót, thiếu thông tin.',
    chuyenGia: 'Nhóm C là "phanh" an toàn cho doanh nghiệp, nhưng dễ bị rơi vào trạng thái "tê liệt do phân tích" (over-analysis) và quá cầu toàn.'
  },
];

onMounted(() => {
  // Cuộn lên đầu trang mượt mà
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });

  // Hiệu ứng Intro
  // 1. Ẩn Logo sau 0.6s
  setTimeout(() => {
    showLogo.value = false;
  }, 600);

  // 2. Hoàn thành intro sau 1.4s (Cho phép chữ DISC hiển thị 0.8s)
  setTimeout(() => {
    introCompleted.value = true;
  }, 1400);
});
</script>

<template>
  <div class="disc-page relative min-h-screen pb-16 bg-slate-50 font-sans selection:bg-[#0047AB] selection:text-white overflow-x-hidden">
    
    <div 
      v-if="!introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out"
      :class="{'opacity-0 pointer-events-none': introCompleted}"
    >
      <div 
        class="relative w-56 h-56 sm:w-64 sm:h-64 md:w-80 md:h-80 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,0,0,0.05)] transition-all duration-500"
        :class="showLogo ? 'opacity-100 scale-100' : 'opacity-100 scale-105'"
      >
        <transition name="fade-fast">
          <img 
            v-if="showLogo" 
            :src="imgLogo" 
            alt="Goalin Logo" 
            class="absolute w-28 sm:w-36 md:w-48 h-auto object-contain"
          />
        </transition>

        <transition name="fade-fast">
          <div 
            v-if="!showLogo" 
            class="absolute flex gap-1 sm:gap-2 text-5xl sm:text-6xl md:text-7xl font-black tracking-widest drop-shadow-md"
          >
            <span class="text-red-600 transition-transform duration-300 hover:-translate-y-1">D</span>
            <span class="text-yellow-500 transition-transform duration-300 hover:-translate-y-1">I</span>
            <span class="text-green-600 transition-transform duration-300 hover:-translate-y-1">S</span>
            <span class="text-blue-600 transition-transform duration-300 hover:-translate-y-1">C</span>
          </div>
        </transition>
      </div>
    </div>

    <div class="transition-opacity duration-700 delay-200" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      
      <div class="text-center pt-12 pb-10 md:pb-16 px-4">
        <h1 class="text-4xl md:text-5xl lg:text-6xl font-black text-slate-900 mb-4 md:mb-6 tracking-tight">
          Phương pháp 
          <span class="text-red-600 inline-block hover:scale-110 transition-transform cursor-default">D</span>
          <span class="text-yellow-500 inline-block hover:scale-110 transition-transform cursor-default">I</span>
          <span class="text-green-600 inline-block hover:scale-110 transition-transform cursor-default">S</span>
          <span class="text-blue-600 inline-block hover:scale-110 transition-transform cursor-default">C</span>
          là gì?
        </h1>
        <p class="text-slate-500 text-lg md:text-2xl font-bold max-w-4xl mx-auto leading-relaxed px-2">
          Công cụ thấu hiểu bản thân và định hướng nghề nghiệp hàng đầu thế giới.
        </p>
      </div>

      <div class="container mx-auto px-4 max-w-[1400px]">
        
        <div 
          class="flex flex-col md:flex-row gap-3 md:gap-4 h-[650px] sm:h-[600px] md:h-[750px] mb-16 md:mb-20 select-none"
          @mouseleave="activeCode = null"
        >
          <div 
            v-for="type in discTypes" 
            :key="type.code"
            class="relative rounded-[1.5rem] md:rounded-[2rem] overflow-hidden cursor-pointer transition-all duration-700 ease-[cubic-bezier(0.25,1,0.5,1)] border-2 group"
            :class="[
              activeCode === type.code ? 'flex-[4] md:flex-[3.5] bg-white' : 'flex-1 md:flex-1',
              activeCode === null ? 'flex-1 md:flex-1' : '' 
            ]"
            :style="{ 
              backgroundColor: activeCode === type.code ? 'white' : type.bg,
              borderColor: type.color,
              boxShadow: activeCode === type.code ? `0 15px 35px -10px ${type.color}40` : 'none'
            }"
            @mouseenter="activeCode = type.code"
            @click="activeCode = activeCode === type.code ? null : type.code" 
          >
            <div 
              class="absolute -right-5 -bottom-5 md:-right-10 md:-bottom-10 opacity-5 font-black text-[8rem] md:text-[12rem] leading-none transition-transform duration-700 select-none pointer-events-none"
              :class="activeCode === type.code ? 'translate-x-10 translate-y-10 md:translate-x-20 md:translate-y-20' : 'translate-x-0'"
              :style="{ color: type.color }"
            >
              {{ type.code }}
            </div>

            <div class="relative h-full w-full p-4 md:p-8 flex flex-col transition-all duration-500">
              
              <div 
                class="absolute inset-0 flex flex-row md:flex-col items-center justify-center transition-all duration-500 transform"
                :class="activeCode === type.code ? 'opacity-0 scale-75 pointer-events-none' : 'opacity-100 scale-100'"
              >
                <h2 
                  class="text-[3rem] md:text-[8rem] lg:text-[10rem] font-black leading-none text-transparent bg-clip-text bg-gradient-to-br drop-shadow-sm"
                  :class="type.textGradient"
                >
                  {{ type.code }}
                </h2>
                <p 
                  class="text-xs md:text-xl font-bold uppercase tracking-widest text-center hidden md:block mt-2"
                  :style="{ color: type.color }"
                >
                  {{ type.name.split(' (')[0] }}
                </p>
                
                <p 
                  class="text-sm font-bold uppercase tracking-wider md:hidden ml-3"
                  :style="{ color: type.color }"
                >
                  {{ type.name.split(' (')[1]?.replace(')', '') || type.name }}
                </p>
              </div>

              <div 
                class="flex flex-col h-full transition-all duration-700 delay-100 overflow-y-auto custom-scrollbar pr-1 md:pr-2"
                :class="activeCode === type.code ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-10 absolute inset-0 pointer-events-none'"
              >
                <div class="flex items-center gap-3 md:gap-4 mb-4 md:mb-6 shrink-0 border-b pb-3 md:pb-4" :style="{ borderColor: `${type.color}30` }">
                  <div 
                    class="w-10 h-10 md:w-14 md:h-14 rounded-lg md:rounded-xl flex items-center justify-center text-white font-bold text-xl md:text-3xl shadow-md transform -rotate-3 shrink-0"
                    :style="{ backgroundColor: type.color }"
                  >
                    {{ type.code }}
                  </div>
                  <div>
                    <h3 class="text-lg md:text-2xl font-bold text-slate-800 leading-tight">{{ type.name }}</h3>
                  </div>
                </div>

                <div class="space-y-4 md:space-y-6 text-sm md:text-lg text-slate-700 leading-relaxed font-medium pb-2">
                  
                  <div>
                    <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide" :style="{ color: type.color }">
                      ⚡ Đặc tính:
                    </span>
                    <span>{{ type.dacTinh }}</span>
                  </div>

                  <div>
                    <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide" :style="{ color: type.color }">
                      🌱 Bản chất:
                    </span>
                    <span>{{ type.banChat }}</span>
                  </div>

                  <div>
                    <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide" :style="{ color: type.color }">
                      👀 Dấu hiệu nhận biết:
                    </span>
                    <span>{{ type.dauHieu }}</span>
                  </div>

                  <div class="grid grid-cols-1 md:grid-cols-2 gap-4 md:gap-6">
                    <div>
                      <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide" :style="{ color: type.color }">
                        🔥 Động lực:
                      </span>
                      <span>{{ type.dongLuc }}</span>
                    </div>
                    <div>
                      <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide" :style="{ color: type.color }">
                        😨 Nỗi sợ:
                      </span>
                      <span>{{ type.noiSo }}</span>
                    </div>
                  </div>

                  <div class="pt-3 border-t" :style="{ borderColor: `${type.color}20` }">
                    <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide" :style="{ color: type.color }">
                      🎓 Góc độ chuyên gia:
                    </span>
                    <span class="italic text-slate-800 font-semibold">{{ type.chuyenGia }}</span>
                  </div>

                </div>
              </div>

            </div>
          </div>
        </div>

        <div class="bg-white p-8 md:p-14 rounded-[2rem] md:rounded-[2.5rem] shadow-2xl border border-slate-100 text-center relative overflow-hidden group/cta">
          <div class="absolute top-0 left-0 w-64 h-64 md:w-80 md:h-80 bg-blue-100 rounded-full mix-blend-multiply filter blur-3xl opacity-60 -translate-x-1/2 -translate-y-1/2 animate-pulse"></div>
          <div class="absolute bottom-0 right-0 w-64 h-64 md:w-80 md:h-80 bg-purple-100 rounded-full mix-blend-multiply filter blur-3xl opacity-60 translate-x-1/2 translate-y-1/2 animate-pulse" style="animation-delay: 1s;"></div>

          <div class="relative z-10">
            <h2 class="text-3xl md:text-4xl lg:text-5xl font-black mb-4 md:mb-6 text-slate-900 tracking-tight leading-tight">Tại sao bạn nên làm bài Test DISC?</h2>
            <p class="text-slate-500 mb-8 md:mb-12 text-lg md:text-xl font-medium">Hiểu mình là bước đầu tiên để chinh phục thành công.</p>
            
            <el-row :gutter="24" class="text-left mb-10 md:mb-14 justify-center">
              <el-col :xs="24" :sm="12" :md="8" class="mb-6 md:mb-0">
                <div class="flex flex-col items-center text-center h-full p-6 md:p-8 rounded-2xl md:rounded-3xl bg-white border border-slate-100 shadow-sm hover:shadow-xl hover:scale-[1.03] transition-all duration-300 cursor-pointer">
                  <div class="w-14 h-14 md:w-16 md:h-16 rounded-xl md:rounded-2xl bg-blue-50 flex items-center justify-center text-3xl md:text-4xl mb-4 md:mb-6">🔍</div>
                  <div class="mb-2 md:mb-3 font-bold text-blue-600 text-xl md:text-2xl">Hiểu rõ bản thân</div>
                  <p class="text-sm md:text-base text-slate-600 font-medium">Khám phá điểm mạnh, điểm yếu cốt lõi mà chính bạn có thể chưa nhận ra.</p>
                </div>
              </el-col>
              <el-col :xs="24" :sm="12" :md="8" class="mb-6 md:mb-0">
                <div class="flex flex-col items-center text-center h-full p-6 md:p-8 rounded-2xl md:rounded-3xl bg-white border border-slate-100 shadow-sm hover:shadow-xl hover:scale-[1.03] transition-all duration-300 cursor-pointer">
                  <div class="w-14 h-14 md:w-16 md:h-16 rounded-xl md:rounded-2xl bg-orange-50 flex items-center justify-center text-3xl md:text-4xl mb-4 md:mb-6">🎯</div>
                  <div class="mb-2 md:mb-3 font-bold text-orange-600 text-xl md:text-2xl">Chọn đúng nghề</div>
                  <p class="text-sm md:text-base text-slate-600 font-medium">Đối chiếu tính cách với các nhóm ngành nghề phù hợp nhất để tránh lãng phí thời gian.</p>
                </div>
              </el-col>
              <el-col :xs="24" :sm="12" :md="8" class="mb-6 md:mb-0">
                <div class="flex flex-col items-center text-center h-full p-6 md:p-8 rounded-2xl md:rounded-3xl bg-white border border-slate-100 shadow-sm hover:shadow-xl hover:scale-[1.03] transition-all duration-300 cursor-pointer">
                  <div class="w-14 h-14 md:w-16 md:h-16 rounded-xl md:rounded-2xl bg-indigo-50 flex items-center justify-center text-3xl md:text-4xl mb-4 md:mb-6">🤝</div>
                  <div class="mb-2 md:mb-3 font-bold text-indigo-600 text-xl md:text-2xl">Cải thiện giao tiếp</div>
                  <p class="text-sm md:text-base text-slate-600 font-medium">Học cách làm việc hiệu quả với những người có tính cách khác biệt.</p>
                </div>
              </el-col>
            </el-row>
            
            <div class="relative inline-block w-full sm:w-auto">
              <div class="absolute -inset-1 bg-gradient-to-r from-blue-600 to-indigo-600 rounded-full blur opacity-25 hover:opacity-50 transition duration-300"></div>
              
              <button 
                @click="router.push('/auth/register')"
                class="relative w-full sm:w-auto px-8 md:px-12 py-4 md:py-5 bg-gradient-to-r from-blue-600 to-indigo-600 rounded-full text-white text-lg md:text-xl font-black tracking-wide shadow-xl hover:-translate-y-1 hover:shadow-2xl hover:brightness-110 transition-all duration-300 flex items-center justify-center gap-3"
              >
                <span>Làm bài Test ngay</span>
                <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M14 5l7 7m0 0l-7 7m7-7H3" />
                </svg>
              </button>
            </div>

          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* CSS Custom Scrollbar */
.custom-scrollbar::-webkit-scrollbar {
  width: 5px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 20px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background-color: #94a3b8;
}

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