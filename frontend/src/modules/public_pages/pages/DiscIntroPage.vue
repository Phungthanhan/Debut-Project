<script setup lang="ts">
import { ref, onMounted } from "vue";

// 1. IMPORT CÁI COMPONENT BẠN VỪA TẠO VÀO ĐÂY
import DiscLibraryPage from "@/modules/disc_test/pages/DiscLibraryPage.vue";

// Import Logo
import imgLogo from "@/assets/images/about/Logo.png";

const introCompleted = ref(false);
const showLogo = ref(true);
const activeCode = ref<string | null>(null);

const discTypes = [
  {
    code: "D",
    name: "Dominance (Thống trị)",
    color: "#dc2626",
    bg: "#fef2f2",
    textGradient: "from-red-500 to-red-700",
    dacTinh: "Nhanh + Hướng Công việc.",
    banChat:
      'Đây là nhóm "Người tiên phong". Họ nhìn nhận môi trường là thù địch và tin rằng họ mạnh hơn môi trường đó, nên họ tìm cách kiểm soát nó.',
    dauHieu:
      "Nói to, ngắn gọn, hay ngắt lời, thích đi thẳng vào vấn đề, ít cười, ánh mắt sắc sảo.",
    dongLuc: "Quyền lực, chiến thắng, kết quả tức thì.",
    noiSo: "Bị lợi dụng, mất kiểm soát, thất bại.",
    chuyenGia:
      'Nhóm D giải quyết vấn đề cực tốt nhưng dễ gây "thương tích" cho người khác vì thiếu sự đồng cảm.',
  },
  {
    code: "I",
    name: "Influence (Ảnh hưởng)",
    color: "#eab308",
    bg: "#fefce8",
    textGradient: "from-yellow-400 to-yellow-600",
    dacTinh: "Nhanh + Hướng Con người.",
    banChat:
      'Đây là nhóm "Người truyền cảm hứng". Họ nhìn nhận môi trường là thân thiện và tin rằng họ có thể dùng sức ảnh hưởng xã hội để đạt mục đích.',
    dauHieu:
      "Lạc quan, nói nhiều, biểu cảm khuôn mặt phong phú, thích kể chuyện, ăn mặc có gu hoặc nổi bật.",
    dongLuc: "Sự công nhận xã hội, sự yêu mến, tự do sáng tạo.",
    noiSo: "Bị bỏ rơi, bị phớt lờ, mất vị thế trong đám đông.",
    chuyenGia:
      "Nhóm I là chất keo gắn kết đội ngũ nhưng thường thiếu kỷ luật, hay quên và dễ lan man.",
  },
  {
    code: "S",
    name: "Steadiness (Kiên định)",
    color: "#16a34a",
    bg: "#f0fdf4",
    textGradient: "from-green-500 to-green-700",
    dacTinh: "Chậm + Hướng Con người.",
    banChat:
      'Đây là nhóm "Người gìn giữ hòa bình". Họ nhìn nhận môi trường là thân thiện nhưng họ thích giữ nguyên trạng thái ổn định hơn là thay đổi nó.',
    dauHieu:
      "Lắng nghe nhiều hơn nói, giọng điệu nhẹ nhàng, từ tốn, không thích xung đột, rất kiên nhẫn.",
    dongLuc: "Sự an toàn, ổn định, sự hòa hợp, quy trình quen thuộc.",
    noiSo: "Sự thay đổi đột ngột, mất ổn định, làm mất lòng người khác.",
    chuyenGia:
      "Nhóm S là những nhân viên trung thành và đáng tin cậy nhất, nhưng họ rất khó ra quyết định nhanh và thường giấu cảm xúc tiêu cực cho đến khi bùng nổ.",
  },
  {
    code: "C",
    name: "Compliance (Tuân thủ)",
    color: "#2563eb",
    bg: "#eff6ff",
    textGradient: "from-blue-500 to-blue-700",
    dacTinh: "Chậm + Hướng Công việc.",
    banChat:
      'Đây là nhóm "Nhà phân tích". Họ nhìn nhận môi trường là thù địch (đầy rủi ro) nên họ tuân thủ quy tắc để đảm bảo an toàn và chính xác.',
    dauHieu:
      'Chỉn chu, nghiêm túc, hay hỏi "tại sao" và đòi hỏi dữ liệu chứng minh, ít bộc lộ cảm xúc, làm việc có hệ thống.',
    dongLuc: "Sự chính xác, logic, quy trình chuẩn, chất lượng cao nhất.",
    noiSo: "Bị chỉ trích về năng lực, sai sót, thiếu thông tin.",
    chuyenGia:
      'Nhóm C là "phanh" an toàn cho doanh nghiệp, nhưng dễ bị rơi vào trạng thái "tê liệt do phân tích" (over-analysis) và quá cầu toàn.',
  },
];

const activeBenefit = ref(0);
const displayBenefit = ref(0);
const isBenefitMoving = ref(false);

const benefits = [
  {
    icon: "🔍",
    title: "Hiểu rõ bản thân",
    desc: "Khám phá điểm mạnh, điểm yếu cốt lõi mà chính bạn có thể chưa nhận ra.",
    color: "text-blue-600",
    bg: "bg-blue-600",
  },
  {
    icon: "🎯",
    title: "Chọn đúng nghề",
    desc: "Đối chiếu tính cách với các nhóm ngành nghề phù hợp nhất.",
    color: "text-orange-600",
    bg: "bg-orange-500",
  },
  {
    icon: "🤝",
    title: "Cải thiện giao tiếp",
    desc: "Học cách làm việc hiệu quả với những người có tính cách khác biệt.",
    color: "text-indigo-600",
    bg: "bg-indigo-600",
  },
];

const handleBenefitClick = (index: number) => {
  if (activeBenefit.value === index || isBenefitMoving.value) return;
  isBenefitMoving.value = true;
  displayBenefit.value = -1;
  activeBenefit.value = index;
  setTimeout(() => {
    displayBenefit.value = index;
    isBenefitMoving.value = false;
  }, 500);
};

const riasecTypes = [
  {
    code: "R",
    name: "Thực tế (Realistic)",
    desc: "Làm việc với công cụ, máy móc. Chú trọng thực hành và kết quả cụ thể.",
    color: "text-emerald-600",
    bg: "bg-emerald-50",
    border: "border-emerald-200",
    activeBg: "bg-emerald-600",
    shadow: "shadow-emerald-500/30",
  },
  {
    code: "I",
    name: "Nghiên cứu (Investigative)",
    desc: "Tìm tòi, phân tích. Đam mê khoa học, giải quyết vấn đề logic và học thuật.",
    color: "text-cyan-600",
    bg: "bg-cyan-50",
    border: "border-cyan-200",
    activeBg: "bg-cyan-600",
    shadow: "shadow-cyan-500/30",
  },
  {
    code: "A",
    name: "Nghệ thuật (Artistic)",
    desc: "Sáng tạo, tự do, không khuôn mẫu. Thể hiện bản thân qua các hình thức nghệ thuật.",
    color: "text-fuchsia-600",
    bg: "bg-fuchsia-50",
    border: "border-fuchsia-200",
    activeBg: "bg-fuchsia-600",
    shadow: "shadow-fuchsia-500/30",
  },
  {
    code: "S",
    name: "Xã hội (Social)",
    desc: "Giúp đỡ, huấn luyện, chăm sóc. Giao tiếp tốt, thân thiện và thấu cảm với con người.",
    color: "text-rose-600",
    bg: "bg-rose-50",
    border: "border-rose-200",
    activeBg: "bg-rose-600",
    shadow: "shadow-rose-500/30",
  },
  {
    code: "E",
    name: "Thuyết phục (Enterprising)",
    desc: "Lãnh đạo, kinh doanh. Tham vọng, tự tin, định hướng mục tiêu và gây ảnh hưởng.",
    color: "text-amber-600",
    bg: "bg-amber-50",
    border: "border-amber-200",
    activeBg: "bg-amber-600",
    shadow: "shadow-amber-500/30",
  },
  {
    code: "C",
    name: "Tổ chức (Conventional)",
    desc: "Làm việc với dữ liệu, quy trình. Cẩn thận, tỉ mỉ, chi tiết, thích sự ngăn nắp.",
    color: "text-violet-600",
    bg: "bg-violet-50",
    border: "border-violet-200",
    activeBg: "bg-violet-600",
    shadow: "shadow-violet-500/30",
  },
];

const leftHollandButtons = riasecTypes.slice(0, 3);
const rightHollandButtons = riasecTypes.slice(3, 6);
const selectedHollandBtn = ref<string | null>(null);
const displayHollandData = ref<any>(null);
const flyingCode = ref<string | null>(null);
const flyDirection = ref<"left" | "right">("left");

const handleHollandSelect = (type: any, side: "left" | "right") => {
  if (selectedHollandBtn.value === type.code || flyingCode.value !== null)
    return;
  selectedHollandBtn.value = type.code;
  displayHollandData.value = null;
  flyingCode.value = type.code;
  flyDirection.value = side;
  setTimeout(() => {
    flyingCode.value = null;
    displayHollandData.value = type;
  }, 800);
};

const getFlyingColor = (code: string) => {
  const type = riasecTypes.find((t) => t.code === code);
  return type ? type.color : "text-slate-500";
};

const mouseX = ref(0);
const mouseY = ref(0);
const isHoveringTimeline = ref(false);
const updateTooltip = (e: MouseEvent) => {
  mouseX.value = e.clientX;
  mouseY.value = e.clientY;
};

// Hàm cuộn xuống dưới
const scrollToLibrary = () => {
  const librarySection = document.getElementById("test-library-section");
  if (librarySection) {
    librarySection.scrollIntoView({ behavior: "smooth" });
  }
};

onMounted(() => {
  window.scrollTo({ top: 0, left: 0, behavior: "instant" });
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
    class="disc-page relative min-h-screen bg-slate-50 font-sans selection:bg-[#0047AB] selection:text-white overflow-x-hidden"
  >
    <div
      v-if="!introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out"
      :class="{ 'opacity-0 pointer-events-none': introCompleted }"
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
            <span
              class="text-red-600 transition-transform duration-300 hover:-translate-y-1"
              >D</span
            >
            <span
              class="text-yellow-500 transition-transform duration-300 hover:-translate-y-1"
              >I</span
            >
            <span
              class="text-green-600 transition-transform duration-300 hover:-translate-y-1"
              >S</span
            >
            <span
              class="text-blue-600 transition-transform duration-300 hover:-translate-y-1"
              >C</span
            >
          </div>
        </transition>
      </div>
    </div>

    <div
      class="transition-opacity duration-700 delay-200"
      :class="introCompleted ? 'opacity-100' : 'opacity-0'"
    >
      <div class="text-center pt-12 pb-10 md:pb-16 px-4">
        <h1
          class="text-4xl md:text-5xl lg:text-6xl font-black text-slate-900 mb-4 md:mb-6 tracking-tight"
        >
          Phương pháp
          <span
            class="text-red-600 inline-block hover:scale-110 transition-transform cursor-default"
            >D</span
          >
          <span
            class="text-yellow-500 inline-block hover:scale-110 transition-transform cursor-default"
            >I</span
          >
          <span
            class="text-green-600 inline-block hover:scale-110 transition-transform cursor-default"
            >S</span
          >
          <span
            class="text-blue-600 inline-block hover:scale-110 transition-transform cursor-default"
            >C</span
          >
          là gì?
        </h1>
        <p
          class="text-slate-500 text-lg md:text-2xl font-bold max-w-4xl mx-auto leading-relaxed px-2"
        >
          Công cụ thấu hiểu bản thân và định hướng nghề nghiệp hàng đầu thế
          giới.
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
              activeCode === type.code
                ? 'flex-[4] md:flex-[3.5] bg-white'
                : 'flex-1 md:flex-1',
              activeCode === null ? 'flex-1 md:flex-1' : '',
            ]"
            :style="{
              backgroundColor: activeCode === type.code ? 'white' : type.bg,
              borderColor: type.color,
              boxShadow:
                activeCode === type.code
                  ? `0 15px 35px -10px ${type.color}40`
                  : 'none',
            }"
            @mouseenter="activeCode = type.code"
            @click="activeCode = activeCode === type.code ? null : type.code"
          >
            <div
              class="absolute -right-5 -bottom-5 md:-right-10 md:-bottom-10 opacity-5 font-black text-[8rem] md:text-[12rem] leading-none transition-transform duration-700 select-none pointer-events-none"
              :class="
                activeCode === type.code
                  ? 'translate-x-10 translate-y-10 md:translate-x-20 md:translate-y-20'
                  : 'translate-x-0'
              "
              :style="{ color: type.color }"
            >
              {{ type.code }}
            </div>
            <div
              class="relative h-full w-full p-4 md:p-8 flex flex-col transition-all duration-500"
            >
              <div
                class="absolute inset-0 flex flex-row md:flex-col items-center justify-center transition-all duration-500 transform"
                :class="
                  activeCode === type.code
                    ? 'opacity-0 scale-75 pointer-events-none'
                    : 'opacity-100 scale-100'
                "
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
                  {{ type.name.split(" (")[0] }}
                </p>
              </div>
              <div
                class="flex flex-col h-full transition-all duration-700 delay-100 overflow-y-auto custom-scrollbar pr-1 md:pr-2"
                :class="
                  activeCode === type.code
                    ? 'opacity-100 translate-y-0'
                    : 'opacity-0 translate-y-10 absolute inset-0 pointer-events-none'
                "
              >
                <div
                  class="flex items-center gap-3 md:gap-4 mb-4 md:mb-6 shrink-0 border-b pb-3 md:pb-4"
                  :style="{ borderColor: `${type.color}30` }"
                >
                  <div
                    class="w-10 h-10 md:w-14 md:h-14 rounded-lg md:rounded-xl flex items-center justify-center text-white font-bold text-xl md:text-3xl shadow-md transform -rotate-3 shrink-0"
                    :style="{ backgroundColor: type.color }"
                  >
                    {{ type.code }}
                  </div>
                  <div>
                    <h3
                      class="text-lg md:text-2xl font-bold text-slate-800 leading-tight"
                    >
                      {{ type.name }}
                    </h3>
                  </div>
                </div>
                <div
                  class="space-y-4 md:space-y-6 text-sm md:text-lg text-slate-700 leading-relaxed font-medium pb-2"
                >
                  <div>
                    <span
                      class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                      :style="{ color: type.color }"
                      >Đặc tính:</span
                    ><span>{{ type.dacTinh }}</span>
                  </div>
                  <div>
                    <span
                      class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                      :style="{ color: type.color }"
                      >Bản chất:</span
                    ><span>{{ type.banChat }}</span>
                  </div>
                  <div>
                    <span
                      class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                      :style="{ color: type.color }"
                      >Dấu hiệu nhận biết:</span
                    ><span>{{ type.dauHieu }}</span>
                  </div>
                  <div class="grid grid-cols-1 md:grid-cols-2 gap-4 md:gap-6">
                    <div>
                      <span
                        class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                        :style="{ color: type.color }"
                        >Động lực:</span
                      ><span>{{ type.dongLuc }}</span>
                    </div>
                    <div>
                      <span
                        class="block text-base md:text-xl font-black mb-1 uppercase tracking-wide"
                        :style="{ color: type.color }"
                        >Nỗi sợ:</span
                      ><span>{{ type.noiSo }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div
          class="bg-white p-8 md:p-14 rounded-[2rem] md:rounded-[2.5rem] shadow-2xl border border-slate-100 text-center relative overflow-hidden group/cta"
        >
          <div
            class="absolute top-0 left-0 w-64 h-64 md:w-80 md:h-80 bg-blue-100 rounded-full mix-blend-multiply filter blur-3xl opacity-60 -translate-x-1/2 -translate-y-1/2 animate-pulse"
          ></div>
          <div
            class="absolute bottom-0 right-0 w-64 h-64 md:w-80 md:h-80 bg-purple-100 rounded-full mix-blend-multiply filter blur-3xl opacity-60 translate-x-1/2 translate-y-1/2 animate-pulse"
            style="animation-delay: 1s"
          ></div>

          <div class="relative z-10 flex flex-col items-center pb-4 md:pb-8">
            <div class="text-center mb-10 md:mb-16">
              <h2
                class="text-3xl md:text-4xl lg:text-5xl font-black mb-4 md:mb-6 text-slate-900 tracking-tight leading-tight uppercase"
              >
                Tại sao bạn nên làm bài test DISC?
              </h2>
              <p
                class="text-slate-500 text-lg md:text-xl font-medium max-w-2xl mx-auto"
              >
                Hiểu mình là bước đầu tiên để chinh phục thành công. Khám phá 3
                giá trị cốt lõi bạn sẽ nhận được.
              </p>
            </div>

            <div class="w-full max-w-3xl mx-auto mb-10">
              <div
                class="relative flex justify-between items-center px-4 md:px-10"
                @mousemove="updateTooltip"
                @mouseenter="isHoveringTimeline = true"
                @mouseleave="isHoveringTimeline = false"
              >
                <div
                  v-if="isHoveringTimeline"
                  class="fixed pointer-events-none z-[100] bg-slate-900/90 text-white text-xs md:text-sm py-2 px-4 rounded-full backdrop-blur-md shadow-2xl transition-opacity duration-300 whitespace-nowrap flex items-center gap-2"
                  :style="{ left: mouseX + 15 + 'px', top: mouseY + 15 + 'px' }"
                >
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    class="w-4 h-4"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="2.5"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  >
                    <path d="m5 15 7-7 7 7" />
                  </svg>
                  <span>Click để xem nội dung</span>
                </div>
                <div
                  class="absolute top-1/2 left-4 right-4 h-1 md:h-1.5 bg-slate-100 -translate-y-1/2 rounded-full z-0"
                ></div>
                <div
                  class="absolute top-1/2 h-20 w-20 md:h-32 md:w-32 rounded-full transition-all duration-700 ease-[cubic-bezier(0.34,1.56,0.64,1)] z-10 -translate-y-1/2 blur-[40px] opacity-40 pointer-events-none"
                  :class="benefits[activeBenefit]?.bg"
                  :style="{
                    left:
                      activeBenefit === 0
                        ? '40px'
                        : activeBenefit === 1
                          ? '50%'
                          : 'calc(100% - 40px)',
                    transform: 'translate(-50%, -50%) scale(1.2)',
                  }"
                ></div>
                <div
                  v-for="(item, index) in benefits"
                  :key="'timeline-btn-' + index"
                  @click="handleBenefitClick(index)"
                  class="relative z-20 w-14 h-14 md:w-20 md:h-20 rounded-full flex items-center justify-center cursor-pointer transition-all duration-300 border-4 bg-white overflow-hidden group/icon"
                  :class="[
                    activeBenefit === index
                      ? 'border-blue-500/20 shadow-2xl scale-110'
                      : 'border-slate-100 hover:border-slate-200',
                  ]"
                >
                  <div
                    class="relative z-30 w-7 h-7 md:w-10 md:h-10 transition-all duration-500"
                    :class="{
                      'scale-110 rotate-[360deg]': activeBenefit === index,
                      'grayscale opacity-40 group-hover/icon:opacity-80':
                        activeBenefit !== index,
                    }"
                  >
                    <svg
                      v-if="index === 0"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="1.8"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      class="text-blue-600"
                    >
                      <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
                      <circle cx="9" cy="7" r="4" />
                      <line x1="19" y1="8" x2="19" y2="14" />
                      <line x1="22" y1="11" x2="16" y2="11" />
                    </svg>
                    <svg
                      v-if="index === 1"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="1.8"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      class="text-purple-600"
                    >
                      <path
                        d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"
                      />
                      <path d="M8 9h8" />
                      <path d="M8 13h6" />
                    </svg>
                    <svg
                      v-if="index === 2"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="1.8"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      class="text-amber-500"
                    >
                      <path
                        d="M4.5 16.5c-1.5 1.26-2 5-2 5s3.74-.5 5-2c.71-.84.7-2.13-.09-2.91a2.18 2.18 0 0 0-2.91-.09z"
                      />
                      <path
                        d="m12 15-3-3a22 22 0 0 1 2-3.95A12.88 12.88 0 0 1 22 2c0 2.72-.78 7.5-6 11a22.35 22.35 0 0 1-4 2z"
                      />
                      <path d="M9 12H4s.55-3.03 2-5c1.62-2.2 5-3 5-3" />
                      <path d="M15 15v5s3.03-.55 5-2c2.2-1.62 3-5 3-5" />
                    </svg>
                  </div>
                </div>
              </div>
            </div>

            <div
              class="w-full max-w-2xl mx-auto min-h-[140px] md:min-h-[160px] flex items-center justify-center relative"
            >
              <transition name="fade-content" mode="out-in">
                <div
                  v-if="
                    displayBenefit !== -1 &&
                    displayBenefit < benefits.length &&
                    benefits[displayBenefit]
                  "
                  :key="'content-' + displayBenefit"
                  class="text-center px-4"
                >
                  <h3
                    class="mb-3 font-black text-2xl md:text-3xl"
                    :class="benefits[displayBenefit]!.color"
                  >
                    {{ benefits[displayBenefit]!.title }}
                  </h3>
                  <p
                    class="text-base md:text-xl text-slate-600 font-medium leading-relaxed"
                  >
                    {{ benefits[displayBenefit]!.desc }}
                  </p>
                </div>
              </transition>
            </div>

            <div class="relative inline-block w-full sm:w-auto mt-10 z-0">
              <div
                class="absolute -inset-1 bg-gradient-to-r from-blue-600 to-indigo-600 rounded-full blur opacity-25 hover:opacity-50 transition duration-300"
              ></div>
              <button
                @click="scrollToLibrary"
                class="relative w-full sm:w-auto px-8 md:px-12 py-4 bg-gradient-to-r from-blue-600 to-indigo-600 rounded-full text-white text-lg font-black tracking-wide shadow-xl hover:-translate-y-1 hover:shadow-2xl hover:brightness-110 transition-all duration-300 flex items-center justify-center gap-3"
              >
                <span>Làm bài Test ngay</span>
                <svg
                  xmlns="http://www.w3.org/2000/svg"
                  class="h-6 w-6"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="3"
                    d="M19 14l-7 7m0 0l-7-7m7 7V3"
                  />
                </svg>
              </button>
            </div>
          </div>
        </div>

        <div class="mt-20 md:mt-28 mb-10 relative">
          <div class="text-center mb-10 md:mb-16 relative z-10">
            <h2
              class="text-3xl md:text-4xl lg:text-5xl font-black mb-4 md:mb-6 text-slate-900 tracking-tight leading-tight uppercase"
            >
              Khám phá Thiên hướng nghề nghiệp với Holland
            </h2>
            <p
              class="text-[#0047AB] text-lg md:text-xl font-bold max-w-3xl mx-auto italic bg-blue-50 py-3 px-6 rounded-full inline-block"
            >
              "Bạn sẽ làm việc tốt nhất và hạnh phúc nhất khi môi trường phù hợp
              với tính cách."
            </p>
          </div>

          <div
            class="flex flex-col lg:flex-row items-center justify-center gap-8 lg:gap-12 relative z-10 w-full max-w-6xl mx-auto"
          >
            <div
              class="flex flex-row lg:flex-col flex-wrap justify-center gap-4 w-full lg:w-[30%] order-2 lg:order-1"
            >
              <button
                v-for="item in leftHollandButtons"
                :key="item.code"
                @click="handleHollandSelect(item, 'left')"
                class="w-full sm:w-[calc(50%-0.5rem)] lg:w-full text-left px-5 py-4 rounded-2xl border-2 font-bold transition-all duration-300 flex items-center justify-between group outline-none"
                :class="
                  selectedHollandBtn === item.code
                    ? [
                        item.activeBg,
                        'text-white',
                        'border-transparent',
                        'shadow-lg',
                        item.shadow,
                        'scale-[1.02]',
                      ]
                    : ['bg-white text-slate-700 hover:bg-slate-50', item.border]
                "
              >
                <span class="text-base md:text-lg">{{ item.name }}</span>
                <div
                  class="w-10 h-10 rounded-full flex items-center justify-center font-black text-xl bg-white shrink-0 transition-transform duration-300"
                  :class="[
                    selectedHollandBtn === item.code
                      ? item.color
                      : [item.bg, item.color],
                    selectedHollandBtn === item.code ? 'rotate-[360deg]' : '',
                  ]"
                >
                  {{ item.code }}
                </div>
              </button>
            </div>

            <div
              class="relative w-[320px] h-[320px] md:w-[460px] md:h-[460px] flex shrink-0 items-center justify-center order-1 lg:order-2 overflow-visible"
            >
              <div
                class="absolute inset-0 rounded-full border-2 border-dashed border-slate-300 animate-spin-super-slow z-0 pointer-events-none"
              >
                <div
                  v-for="(item, index) in riasecTypes"
                  :key="item.code"
                  class="orbit-item absolute top-1/2 left-1/2 w-14 h-14 md:w-16 md:h-16 -ml-7 -mt-7 md:-ml-8 md:-mt-8 rounded-full border-4 flex items-center justify-center font-black text-2xl md:text-3xl transition-all duration-500 shadow-md bg-white z-10"
                  :style="{ '--angle': `${index * 60}deg` }"
                  :class="[
                    item.color,
                    item.border,
                    selectedHollandBtn === item.code || flyingCode === item.code
                      ? 'opacity-0 scale-0'
                      : 'opacity-60 scale-100',
                  ]"
                >
                  <div
                    class="animate-reverse-spin-super-slow w-full h-full flex items-center justify-center rounded-full"
                  >
                    {{ item.code }}
                  </div>
                </div>
              </div>

              <div
                class="absolute inset-8 md:inset-10 bg-white rounded-full shadow-[0_20px_50px_rgba(0,0,0,0.1)] border-4 border-slate-50 flex flex-col items-center justify-center p-6 md:p-12 text-center transition-all duration-500 z-20 overflow-hidden"
                :class="
                  displayHollandData
                    ? `shadow-2xl ${displayHollandData.shadow}`
                    : ''
                "
              >
                <div
                  v-if="displayHollandData"
                  class="absolute inset-0 opacity-30 transition-colors duration-500"
                  :class="displayHollandData.bg"
                ></div>
                <div
                  v-if="flyingCode"
                  class="absolute z-50 font-black text-6xl md:text-8xl drop-shadow-xl"
                  :class="[
                    getFlyingColor(flyingCode),
                    flyDirection === 'left'
                      ? 'animate-fly-in-left'
                      : 'animate-fly-in-right',
                  ]"
                >
                  {{ flyingCode }}
                </div>
                <div
                  v-if="!displayHollandData && !flyingCode"
                  class="relative z-10 flex flex-col items-center animate-pulse"
                >
                  <p
                    class="font-black text-slate-400 text-base md:text-xl uppercase tracking-widest leading-relaxed"
                  >
                    Chọn chữ cái<br />từ hai bên
                  </p>
                </div>
                <transition name="fade-content">
                  <div
                    v-if="displayHollandData && !flyingCode"
                    :key="displayHollandData.code"
                    class="relative z-10 flex flex-col items-center w-full"
                  >
                    <div
                      class="w-16 h-16 md:w-20 md:h-20 rounded-full flex items-center justify-center text-4xl md:text-5xl font-black text-white shadow-lg mb-3 md:mb-5"
                      :class="displayHollandData.activeBg"
                    >
                      {{ displayHollandData.code }}
                    </div>
                    <h3
                      class="text-xl md:text-2xl font-black mb-2 md:mb-3 leading-tight"
                      :class="displayHollandData.color"
                    >
                      {{ displayHollandData.name }}
                    </h3>
                    <p
                      class="text-sm md:text-base text-slate-700 font-medium leading-relaxed"
                    >
                      {{ displayHollandData.desc }}
                    </p>
                  </div>
                </transition>
              </div>
            </div>

            <div
              class="flex flex-row lg:flex-col flex-wrap justify-center gap-4 w-full lg:w-[30%] order-3"
            >
              <button
                v-for="item in rightHollandButtons"
                :key="item.code"
                @click="handleHollandSelect(item, 'right')"
                class="w-full sm:w-[calc(50%-0.5rem)] lg:w-full text-left px-5 py-4 rounded-2xl border-2 font-bold transition-all duration-300 flex items-center justify-between group outline-none"
                :class="
                  selectedHollandBtn === item.code
                    ? [
                        item.activeBg,
                        'text-white',
                        'border-transparent',
                        'shadow-lg',
                        item.shadow,
                        'scale-[1.02]',
                      ]
                    : ['bg-white text-slate-700 hover:bg-slate-50', item.border]
                "
              >
                <span class="text-base md:text-lg">{{ item.name }}</span>
                <div
                  class="w-10 h-10 rounded-full flex items-center justify-center font-black text-xl bg-white shrink-0 transition-transform duration-300"
                  :class="[
                    selectedHollandBtn === item.code
                      ? item.color
                      : [item.bg, item.color],
                    selectedHollandBtn === item.code ? 'rotate-[360deg]' : '',
                  ]"
                >
                  {{ item.code }}
                </div>
              </button>
            </div>
          </div>
        </div>
      </div>

      <div id="test-library-section">
        <DiscLibraryPage />
      </div>
    </div>
  </div>
</template>

<style scoped>
/* CSS Animations cho trang Intro giữ nguyên */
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

.fade-fast-enter-active,
.fade-fast-leave-active {
  transition:
    opacity 0.3s ease,
    transform 0.3s ease;
}
.fade-fast-enter-from,
.fade-fast-leave-to {
  opacity: 0;
  transform: scale(0.95);
}
.fade-content-enter-active,
.fade-content-leave-active {
  transition:
    opacity 0.4s ease,
    transform 0.4s ease;
}
.fade-content-enter-from,
.fade-content-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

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
.orbit-item {
  transform: rotate(var(--angle)) translateY(-160px)
    rotate(calc(-1 * var(--angle)));
}
@media (min-width: 768px) {
  .orbit-item {
    transform: rotate(var(--angle)) translateY(-230px)
      rotate(calc(-1 * var(--angle)));
  }
}

@keyframes flyInLeft {
  0% {
    transform: translate(-150px, 0) scale(0.5);
    opacity: 0;
  }
  20% {
    opacity: 1;
  }
  60% {
    transform: translate(0, 0) scale(1.5);
    opacity: 1;
  }
  100% {
    transform: translate(0, 0) scale(2.5);
    opacity: 0;
  }
}
@keyframes flyInRight {
  0% {
    transform: translate(150px, 0) scale(0.5);
    opacity: 0;
  }
  20% {
    opacity: 1;
  }
  60% {
    transform: translate(0, 0) scale(1.5);
    opacity: 1;
  }
  100% {
    transform: translate(0, 0) scale(2.5);
    opacity: 0;
  }
}
.animate-fly-in-left {
  animation: flyInLeft 0.8s cubic-bezier(0.25, 1, 0.5, 1) forwards;
}
.animate-fly-in-right {
  animation: flyInRight 0.8s cubic-bezier(0.25, 1, 0.5, 1) forwards;
}

@media (min-width: 768px) {
  div[style*="calc(50% - 28px)"] {
    left: calc(50% - 40px) !important;
  }
  div[style*="calc(100% - 72px)"] {
    left: calc(100% - 96px) !important;
  }
}

.blur-xl {
  animation: pulse-glow 2s infinite ease-in-out;
}
@keyframes pulse-glow {
  0%,
  100% {
    transform: translate(var(--tw-translate-x), -50%) scale(1);
    opacity: 0.4;
  }
  50% {
    transform: translate(var(--tw-translate-x), -50%) scale(1.15);
    opacity: 0.6;
  }
}
.blur-3xl {
  filter: blur(40px);
  animation: glow-pulse 3s infinite ease-in-out;
}
@keyframes glow-pulse {
  0%,
  100% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 0.4;
  }
  50% {
    transform: translate(-50%, -50%) scale(1.2);
    opacity: 0.6;
  }
}
.grayscale {
  filter: grayscale(1) opacity(0.4);
}
</style>
