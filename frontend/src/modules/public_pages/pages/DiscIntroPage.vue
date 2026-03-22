<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { ElRow, ElCol, ElButton } from 'element-plus';
import { useRouter } from 'vue-router';

// Import Logo (Giả định cùng thư mục với trang Contact)
import imgLogo from '@/assets/images/about/Logo.png';

const router = useRouter();
//=============== Holland ======================
// State theo dõi Holland Type đang active
const activeHollandCode = ref<string | null>(null);
// Data Holland RIASEC (Đã xóa Icon, thêm các class màu sắc cho UI tương tác)
const riasecTypes = [
  { code: 'R', name: 'Thực tế (Realistic)', desc: 'Làm việc với công cụ, máy móc. Chú trọng thực hành và kết quả cụ thể.', color: 'text-emerald-600', bg: 'bg-emerald-50', border: 'border-emerald-200', activeBg: 'bg-emerald-600', shadow: 'shadow-emerald-500/30' },
  { code: 'I', name: 'Nghiên cứu (Investigative)', desc: 'Tìm tòi, phân tích. Đam mê khoa học, giải quyết vấn đề logic và học thuật.', color: 'text-cyan-600', bg: 'bg-cyan-50', border: 'border-cyan-200', activeBg: 'bg-cyan-600', shadow: 'shadow-cyan-500/30' },
  { code: 'A', name: 'Nghệ thuật (Artistic)', desc: 'Sáng tạo, tự do, không khuôn mẫu. Thể hiện bản thân qua các hình thức nghệ thuật.', color: 'text-fuchsia-600', bg: 'bg-fuchsia-50', border: 'border-fuchsia-200', activeBg: 'bg-fuchsia-600', shadow: 'shadow-fuchsia-500/30' },
  { code: 'S', name: 'Xã hội (Social)', desc: 'Giúp đỡ, huấn luyện, chăm sóc. Giao tiếp tốt, thân thiện và thấu cảm với con người.', color: 'text-rose-600', bg: 'bg-rose-50', border: 'border-rose-200', activeBg: 'bg-rose-600', shadow: 'shadow-rose-500/30' },
  { code: 'E', name: 'Thuyết phục (Enterprising)', desc: 'Lãnh đạo, kinh doanh. Tham vọng, tự tin, định hướng mục tiêu và gây ảnh hưởng.', color: 'text-amber-600', bg: 'bg-amber-50', border: 'border-amber-200', activeBg: 'bg-amber-600', shadow: 'shadow-amber-500/30' },
  { code: 'C', name: 'Tổ chức (Conventional)', desc: 'Làm việc với dữ liệu, quy trình. Cẩn thận, tỉ mỉ, chi tiết, thích sự ngăn nắp.', color: 'text-violet-600', bg: 'bg-violet-50', border: 'border-violet-200', activeBg: 'bg-violet-600', shadow: 'shadow-violet-500/30' },
];

// Chia mảng làm 2 cho 2 bên trái phải
const leftHollandButtons = riasecTypes.slice(0, 3); // R, I, A
const rightHollandButtons = riasecTypes.slice(3, 6); // S, E, C
// Tính toán item đang được chọn
const activeHolland = computed(() => riasecTypes.find(t => t.code === activeHollandCode.value));
//=====================================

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

  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });


  setTimeout(() => {
    showLogo.value = false;
  }, 600);


  setTimeout(() => {
    introCompleted.value = true;
  }, 1400);
});
</script>

<template>
  <div
    class="disc-page relative min-h-screen pb-16 bg-slate-50 font-sans selection:bg-[#0047AB] selection:text-white overflow-x-hidden">

    <div v-if="!introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out"
      :class="{ 'opacity-0 pointer-events-none': introCompleted }">
      <div
        class="relative w-56 h-56 sm:w-64 sm:h-64 md:w-80 md:h-80 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,0,0,0.05)] transition-all duration-500"
        :class="showLogo ? 'opacity-100 scale-100' : 'opacity-100 scale-105'">
        <transition name="fade-fast">
          <img v-if="showLogo" :src="imgLogo" alt="Goalin Logo"
            class="absolute w-28 sm:w-36 md:w-48 h-auto object-contain" />
        </transition>

        <transition name="fade-fast">
          <div v-if="!showLogo"
            class="absolute flex gap-1 sm:gap-2 text-5xl sm:text-6xl md:text-7xl font-black tracking-widest drop-shadow-md">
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
          @mouseleave="activeCode = null">
          <div v-for="type in discTypes" :key="type.code"
            class="relative rounded-[1.5rem] md:rounded-[2rem] overflow-hidden cursor-pointer transition-all duration-700 ease-[cubic-bezier(0.25,1,0.5,1)] border-2 group"
            :class="[
              activeCode === type.code ? 'flex-[4] md:flex-[3.5] bg-white' : 'flex-1 md:flex-1',
              activeCode === null ? 'flex-1 md:flex-1' : ''
            ]" :style="{
              backgroundColor: activeCode === type.code ? 'white' : type.bg,
              borderColor: type.color,
              boxShadow: activeCode === type.code ? `0 15px 35px -10px ${type.color}40` : 'none'
            }" @mouseenter="activeCode = type.code" @click="activeCode = activeCode === type.code ? null : type.code">
            <div
              class="absolute -right-5 -bottom-5 md:-right-10 md:-bottom-10 opacity-5 font-black text-[8rem] md:text-[12rem] leading-none transition-transform duration-700 select-none pointer-events-none"
              :class="activeCode === type.code ? 'translate-x-10 translate-y-10 md:translate-x-20 md:translate-y-20' : 'translate-x-0'"
              :style="{ color: type.color }">
              {{ type.code }}
            </div>

            <div class="relative h-full w-full p-4 md:p-8 flex flex-col transition-all duration-500">

              <div
                class="absolute inset-0 flex flex-row md:flex-col items-center justify-center transition-all duration-500 transform"
                :class="activeCode === type.code ? 'opacity-0 scale-75 pointer-events-none' : 'opacity-100 scale-100'">
                <h2
                  class="text-[3rem] md:text-[8rem] lg:text-[10rem] font-black leading-none text-transparent bg-clip-text bg-gradient-to-br drop-shadow-sm"
                  :class="type.textGradient">
                  {{ type.code }}
                </h2>
                <p class="text-xs md:text-xl font-bold uppercase tracking-widest text-center hidden md:block mt-2"
                  :style="{ color: type.color }">
                  {{ type.name.split(' (')[0] }}
                </p>

                <p class="text-sm font-bold uppercase tracking-wider md:hidden ml-3" :style="{ color: type.color }">
                  {{ type.name.split(' (')[1]?.replace(')', '') || type.name }}
                </p>
              </div>

              <div
                class="flex flex-col h-full transition-all duration-700 delay-100 overflow-y-auto custom-scrollbar pr-1 md:pr-2"
                :class="activeCode === type.code ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-10 absolute inset-0 pointer-events-none'">
                <div class="flex items-center gap-3 md:gap-4 mb-4 md:mb-6 shrink-0 border-b pb-3 md:pb-4"
                  :style="{ borderColor: `${type.color}30` }">
                  <div
                    class="w-10 h-10 md:w-14 md:h-14 rounded-lg md:rounded-xl flex items-center justify-center text-white font-bold text-xl md:text-3xl shadow-md transform -rotate-3 shrink-0"
                    :style="{ backgroundColor: type.color }">
                    {{ type.code }}
                  </div>
                  <div>
                    <h3 class="text-lg md:text-2xl font-bold text-slate-800 leading-tight">{{ type.name }}</h3>
                  </div>
                </div>

                <div class="space-y-4 md:space-y-6 text-sm md:text-lg text-slate-700 leading-relaxed font-medium pb-2">

                  <div>
                    <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                      :style="{ color: type.color }">Đặc tính:</span>
                    <span>{{ type.dacTinh }}</span>
                  </div>

                  <div>
                    <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                      :style="{ color: type.color }">Bản chất:</span>
                    <span>{{ type.banChat }}</span>
                  </div>

                  <div>
                    <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                      :style="{ color: type.color }">Dấu hiệu nhận biết:</span>
                    <span>{{ type.dauHieu }}</span>
                  </div>

                  <div class="grid grid-cols-1 md:grid-cols-2 gap-4 md:gap-6">
                    <div>
                      <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                        :style="{ color: type.color }">Động lực:</span>
                      <span>{{ type.dongLuc }}</span>
                    </div>
                    <div>
                      <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                        :style="{ color: type.color }">Nỗi sợ:</span>
                      <span>{{ type.noiSo }}</span>
                    </div>
                  </div>


                  <div class="pt-3 border-t" :style="{ borderColor: `${type.color}20` }">
                    <span class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                      :style="{ color: type.color }">Góc độ chuyên gia:</span>
                    <span class="italic text-slate-800 font-semibold">{{ type.chuyenGia }}</span>
                  </div>

                </div>
              </div>

            </div>
          </div>
        </div>

        <div
          class="bg-white p-8 md:p-14 rounded-[2rem] md:rounded-[2.5rem] shadow-2xl border border-slate-100 text-center relative overflow-hidden group/cta">
          <div
            class="absolute top-0 left-0 w-64 h-64 md:w-80 md:h-80 bg-blue-100 rounded-full mix-blend-multiply filter blur-3xl opacity-60 -translate-x-1/2 -translate-y-1/2 animate-pulse">
          </div>
          <div
            class="absolute bottom-0 right-0 w-64 h-64 md:w-80 md:h-80 bg-purple-100 rounded-full mix-blend-multiply filter blur-3xl opacity-60 translate-x-1/2 translate-y-1/2 animate-pulse"
            style="animation-delay: 1s;"></div>

          <div class="relative z-10 flex flex-col items-center pb-8 md:pb-12">
            <div class="text-center mb-8 md:mb-12 reveal-on-scroll">
              <h2
                class="text-3xl md:text-4xl lg:text-5xl font-black mb-4 md:mb-6 text-slate-900 tracking-tight leading-tight uppercase">
                Tại sao bạn nên làm bài test DISC?</h2>
              <p class="text-slate-500 text-lg md:text-xl font-medium max-w-2xl mx-auto">Hiểu mình là bước đầu tiên để
                chinh phục thành công. Khám phá 3 giá trị cốt lõi bạn sẽ nhận được.</p>
            </div>

            <div class="relative w-full max-w-[550px] h-[320px] mx-auto mb-8 md:mb-10 reveal-on-scroll">
              <svg class="absolute inset-0 w-full h-full pointer-events-none z-0 hidden md:block" viewBox="0 0 100 100"
                preserveAspectRatio="none">
                <polygon points="50,15 15,85 85,85" fill="none" stroke="#e2e8f0" stroke-width="0.5"
                  stroke-dasharray="2 2" class="opacity-70" vector-effect="non-scaling-stroke" />
              </svg>

              <div
                class="absolute top-[0%] left-1/2 -translate-x-1/2 z-10 group w-full md:w-auto flex justify-center cursor-pointer">
                <div
                  class="relative w-16 h-16 md:w-20 md:h-20 bg-white rounded-full border-4 border-blue-100 shadow-[0_10px_25px_rgba(37,99,235,0.25)] flex items-center justify-center text-3xl md:text-4xl group-hover:opacity-0 transition-opacity duration-300 animate-float-super-slow">
                  🔍
                </div>
                <div
                  class="absolute top-0 left-1/2 -translate-x-1/2 w-[90%] md:w-[300px] bg-white p-5 md:p-6 rounded-[2rem] border border-blue-100 shadow-2xl opacity-0 scale-50 group-hover:opacity-100 group-hover:scale-100 transition-all duration-500 origin-top z-30">
                  <div class="w-12 h-12 rounded-2xl bg-blue-50 flex items-center justify-center text-2xl mx-auto mb-3">
                    🔍</div>
                  <h3 class="mb-2 font-black text-blue-600 text-lg md:text-xl text-center">Hiểu rõ bản thân</h3>
                  <p class="text-sm md:text-base text-slate-600 font-medium text-center leading-relaxed">Khám phá điểm
                    mạnh, điểm yếu cốt lõi mà chính bạn có thể chưa nhận ra.</p>
                </div>
              </div>

              <div
                class="absolute top-[45%] md:top-[65%] left-1/2 md:left-[5%] -translate-x-1/2 md:-translate-x-0 z-10 group w-full md:w-auto flex justify-center cursor-pointer">
                <div
                  class="relative w-16 h-16 md:w-20 md:h-20 bg-white rounded-full border-4 border-orange-100 shadow-[0_10px_25px_rgba(249,115,22,0.25)] flex items-center justify-center text-3xl md:text-4xl group-hover:opacity-0 transition-opacity duration-300 animate-float-super-slow"
                  style="animation-delay: 1.5s;">
                  🎯
                </div>
                <div
                  class="absolute bottom-0 md:top-auto left-1/2 md:left-0 -translate-x-1/2 md:translate-x-0 w-[90%] md:w-[300px] bg-white p-5 md:p-6 rounded-[2rem] border border-orange-100 shadow-2xl opacity-0 scale-50 group-hover:opacity-100 group-hover:scale-100 transition-all duration-500 origin-bottom md:origin-bottom-left z-30">
                  <div
                    class="w-12 h-12 rounded-2xl bg-orange-50 flex items-center justify-center text-2xl mb-3 md:mx-0 mx-auto">
                    🎯</div>
                  <h3 class="mb-2 font-black text-orange-600 text-lg md:text-xl text-center md:text-left">Chọn đúng nghề
                  </h3>
                  <p class="text-sm md:text-base text-slate-600 font-medium text-center md:text-left leading-relaxed">
                    Đối chiếu tính cách với các nhóm ngành nghề phù hợp nhất.</p>
                </div>
              </div>

              <div
                class="absolute top-[85%] md:top-[65%] left-1/2 md:left-[95%] -translate-x-1/2 md:-translate-x-full z-10 group w-full md:w-auto flex justify-center cursor-pointer">
                <div
                  class="relative w-16 h-16 md:w-20 md:h-20 bg-white rounded-full border-4 border-indigo-100 shadow-[0_10px_25px_rgba(79,70,229,0.25)] flex items-center justify-center text-3xl md:text-4xl group-hover:opacity-0 transition-opacity duration-300 animate-float-super-slow"
                  style="animation-delay: 3s;">
                  🤝
                </div>
                <div
                  class="absolute bottom-0 md:top-auto left-1/2 md:right-0 md:left-auto -translate-x-1/2 md:translate-x-0 w-[90%] md:w-[300px] bg-white p-5 md:p-6 rounded-[2rem] border border-indigo-100 shadow-2xl opacity-0 scale-50 group-hover:opacity-100 group-hover:scale-100 transition-all duration-500 origin-bottom md:origin-bottom-right z-30">
                  <div
                    class="w-12 h-12 rounded-2xl bg-indigo-50 flex items-center justify-center text-2xl mb-3 md:mx-0 mx-auto md:ml-auto">
                    🤝</div>
                  <h3 class="mb-2 font-black text-indigo-600 text-lg md:text-xl text-center md:text-right">Cải thiện
                    giao tiếp</h3>
                  <p class="text-sm md:text-base text-slate-600 font-medium text-center md:text-right leading-relaxed">
                    Học cách làm việc hiệu quả với những người có tính cách khác biệt.</p>
                </div>
              </div>

              <div
                class="absolute top-[45%] left-1/2 -translate-x-1/2 -translate-y-1/2 z-0 hidden md:flex flex-col items-center justify-center opacity-20 hover:opacity-100 transition-opacity duration-500">
                <div
                  class="w-24 h-24 rounded-full border border-dashed border-slate-300 animate-[spin_12s_linear_infinite] absolute">
                </div>
                <span class="font-black text-slate-300 text-lg tracking-widest uppercase">Goalin</span>
              </div>
            </div>

            <div class="relative inline-block w-full sm:w-auto mt-2 reveal-on-scroll z-0">
              <div
                class="absolute -inset-1 bg-gradient-to-r from-blue-600 to-indigo-600 rounded-full blur opacity-25 hover:opacity-50 transition duration-300">
              </div>

              <button @click="router.push('/auth/register')"
                class="relative w-full sm:w-auto px-8 md:px-12 py-4 md:py-4 bg-gradient-to-r from-blue-600 to-indigo-600 rounded-full text-white text-lg font-black tracking-wide shadow-xl hover:-translate-y-1 hover:shadow-2xl hover:brightness-110 transition-all duration-300 flex items-center justify-center gap-3">
                <span>Làm bài Test ngay</span>
                <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24"
                  stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M14 5l7 7m0 0l-7 7m7-7H3" />
                </svg>
              </button>
            </div>

          </div>
        </div>

        <div class="mt-20 md:mt-28 mb-10 relative">

          <div class="text-center mb-10 md:mb-16 reveal-on-scroll relative z-10">
            <h2
              class="text-3xl md:text-4xl lg:text-5xl font-black mb-4 md:mb-6 text-slate-900 tracking-tight leading-tight uppercase">
              Khám phá Thiên hướng nghề nghiệp với Holland
            </h2>
            <p
              class="text-[#0047AB] text-lg md:text-xl font-bold max-w-3xl mx-auto italic bg-blue-50 py-3 px-6 rounded-full inline-block">
              "Bạn sẽ làm việc tốt nhất và hạnh phúc nhất khi môi trường phù hợp với tính cách."
            </p>
          </div>

          <div
            class="flex flex-col lg:flex-row items-center justify-center gap-8 lg:gap-12 relative z-10 w-full max-w-6xl mx-auto">

            <div
              class="flex flex-row lg:flex-col flex-wrap justify-center gap-4 w-full lg:w-[30%] order-2 lg:order-1 reveal-on-scroll">
              <button v-for="item in leftHollandButtons" :key="item.code" @click="activeHollandCode = item.code"
                class="w-full sm:w-[calc(50%-0.5rem)] lg:w-full text-left px-5 py-4 rounded-2xl border-2 font-bold transition-all duration-300 flex items-center justify-between group outline-none"
                :class="activeHollandCode === item.code ? [item.activeBg, 'text-white', 'border-transparent', 'shadow-lg', item.shadow, 'scale-[1.02]'] : ['bg-white text-slate-700 hover:bg-slate-50', item.border]">
                <span class="text-base md:text-lg">{{ item.name }}</span>
                <div
                  class="w-10 h-10 rounded-full flex items-center justify-center font-black text-xl bg-white shrink-0 transition-transform duration-300"
                  :class="[activeHollandCode === item.code ? item.color : [item.bg, item.color], activeHollandCode === item.code ? 'rotate-[360deg]' : '']">
                  {{ item.code }}
                </div>
              </button>
            </div>

            <div
              class="relative w-[320px] h-[320px] md:w-[460px] md:h-[460px] flex shrink-0 items-center justify-center order-1 lg:order-2 reveal-on-scroll">

              <div
                class="absolute inset-0 rounded-full border-2 border-dashed border-slate-300 animate-spin-super-slow z-0">

                <div v-for="(item, index) in riasecTypes" :key="item.code"
                  class="orbit-item absolute top-1/2 left-1/2 w-14 h-14 md:w-16 md:h-16 -ml-7 -mt-7 md:-ml-8 md:-mt-8 rounded-full border-4 flex items-center justify-center font-black text-2xl md:text-3xl transition-all duration-700 shadow-md bg-white cursor-pointer z-10"
                  :style="{ '--angle': `${index * 60}deg` }"
                  :class="[item.color, item.border, activeHollandCode === item.code ? 'opacity-0 scale-0 pointer-events-none' : 'opacity-100 scale-100 hover:scale-110']"
                  @click="activeHollandCode = item.code">
                  <div
                    class="animate-reverse-spin-super-slow w-full h-full flex items-center justify-center rounded-full">
                    {{ item.code }}
                  </div>
                </div>
              </div>

              <div
                class="absolute inset-8 md:inset-10 bg-white rounded-full shadow-[0_20px_50px_rgba(0,0,0,0.1)] border-4 border-slate-50 flex flex-col items-center justify-center p-6 md:p-12 text-center transition-all duration-500 z-20 overflow-hidden"
                :class="activeHolland ? `shadow-2xl ${activeHolland.shadow}` : ''">
                <div v-if="activeHolland" class="absolute inset-0 opacity-30 transition-colors duration-500"
                  :class="activeHolland.bg"></div>

                <div v-if="!activeHolland" class="relative z-10 flex flex-col items-center animate-pulse">
                  
                  <p class="font-black text-slate-400 text-base md:text-xl uppercase tracking-widest">Chọn chữ cái<br>để
                    khám phá</p>
                </div>

                <transition name="zoom-fall">
                  <div v-if="activeHolland" :key="activeHolland.code"
                    class="relative z-10 flex flex-col items-center w-full">
                    <div
                      class="w-16 h-16 md:w-20 md:h-20 rounded-full flex items-center justify-center text-4xl md:text-5xl font-black text-white shadow-lg mb-3 md:mb-5"
                      :class="activeHolland.activeBg">
                      {{ activeHolland.code }}
                    </div>
                    <h3 class="text-xl md:text-2xl font-black mb-2 md:mb-3 leading-tight" :class="activeHolland.color">
                      {{ activeHolland.name }}
                    </h3>
                    <p class="text-sm md:text-base text-slate-700 font-medium leading-relaxed">
                      {{ activeHolland.desc }}
                    </p>
                  </div>
                </transition>
              </div>
            </div>

            <div
              class="flex flex-row lg:flex-col flex-wrap justify-center gap-4 w-full lg:w-[30%] order-3 reveal-on-scroll">
              <button v-for="item in rightHollandButtons" :key="item.code" @click="activeHollandCode = item.code"
                class="w-full sm:w-[calc(50%-0.5rem)] lg:w-full text-left px-5 py-4 rounded-2xl border-2 font-bold transition-all duration-300 flex items-center justify-between group outline-none"
                :class="activeHollandCode === item.code ? [item.activeBg, 'text-white', 'border-transparent', 'shadow-lg', item.shadow, 'scale-[1.02]'] : ['bg-white text-slate-700 hover:bg-slate-50', item.border]">
                <span class="text-base md:text-lg">{{ item.name }}</span>
                <div
                  class="w-10 h-10 rounded-full flex items-center justify-center font-black text-xl bg-white shrink-0 transition-transform duration-300"
                  :class="[activeHollandCode === item.code ? item.color : [item.bg, item.color], activeHollandCode === item.code ? 'rotate-[360deg]' : '']">
                  {{ item.code }}
                </div>
              </button>
            </div>

          </div>

          <div
            class="mt-16 bg-amber-50 border-l-4 border-amber-500 p-6 md:p-8 rounded-r-2xl shadow-sm reveal-on-scroll max-w-4xl mx-auto flex items-start gap-4 relative z-10 hover:shadow-md transition-shadow">
            <div class="text-amber-500 text-2xl md:text-3xl shrink-0 mt-1 font-black">!</div>
            <div>
              <h4 class="text-amber-800 font-bold text-lg md:text-xl mb-2">Lưu ý quan trọng:</h4>
              <p class="text-amber-700/90 font-medium text-sm md:text-base leading-relaxed">
                Holland đo lường <strong>SỞ THÍCH và THIÊN HƯỚNG</strong> cá nhân, <strong>không</strong> đo lường chỉ
                số thông minh (IQ/EQ) hay kỹ năng hiện tại của bạn. Mục tiêu của nó là giúp bạn tìm ra "môi trường" tạo
                sự hứng thú và phát triển bền vững.
              </p>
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

/* Hiệu ứng Transition lúc nạp trang */
.fade-fast-enter-active,
.fade-fast-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-fast-enter-from,
.fade-fast-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

/* ĐÃ SỬA: Hiệu ứng nổi siêu chậm (8 Giây), khoảng cách di chuyển cực ngắn (6px) để tránh nhức mắt */
@keyframes float-super-slow {
  0% {
    transform: translateY(0px);
  }

  50% {
    transform: translateY(-6px);
  }

  100% {
    transform: translateY(0px);
  }
}

.animate-float-super-slow {
  animation: float-super-slow 8s ease-in-out infinite;
}

/* Holland */
/* CSS cho quỹ đạo xoay siêu chậm (40 giây 1 vòng) */
@keyframes spin-super-slow {
  from {
    transform: rotate(0deg);
  }

  to {
    transform: rotate(360deg);
  }
}

@keyframes reverse-spin-super-slow {
  from {
    transform: rotate(360deg);
  }

  to {
    transform: rotate(0deg);
  }
}

.animate-spin-super-slow {
  animation: spin-super-slow 40s linear infinite;
}

.animate-reverse-spin-super-slow {
  animation: reverse-spin-super-slow 40s linear infinite;
}

/* Tính toán vị trí các hành tinh trên quỹ đạo bằng biến CSS --angle */
.orbit-item {
  /* Mặc định trên Mobile (Bán kính nhỏ hơn) */
  transform: rotate(var(--angle)) translateY(-160px) rotate(calc(-1 * var(--angle)));
}

@media (min-width: 768px) {
  .orbit-item {
    /* Trên Desktop (Bán kính quỹ đạo lớn hơn) */
    transform: rotate(var(--angle)) translateY(-230px) rotate(calc(-1 * var(--angle)));
  }
}

/* Hiệu ứng Rơi xuống tâm (Morphing) khi bấm vào nút */
.zoom-fall-enter-active,
.zoom-fall-leave-active {
  transition: all 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
  /* Cảm giác nảy nẩy vật lý */
}

.zoom-fall-enter-from {
  opacity: 0;
  transform: scale(2) translateY(-20px);
  /* Từ trên cao to rơi xuống */
}

.zoom-fall-leave-to {
  opacity: 0;
  transform: scale(0.5);
  /* Thu nhỏ dần và biến mất */
}
</style>