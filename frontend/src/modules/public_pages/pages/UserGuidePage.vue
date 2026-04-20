<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import {
  GraduationCap, Briefcase, MapPin, Compass, Blocks, Sword, Rocket,
  BadgeCheck, CalendarDays, Mic2, Star, Target, Users, BookOpen, Presentation, ArrowRight
} from 'lucide-vue-next';

import imgLogo from '@/assets/images/about/Logo.png';

const router = useRouter();
const activeRole = ref<'student' | 'lecturer'>('student');

// ==============================================================
// LOGIC ĐIỀU KHIỂN INTRO THÔNG MINH (F5, PUSH & BACK)
// ==============================================================
// 1. Lấy vị trí lịch sử hiện tại của Vue Router (mỗi lần push sang trang mới sẽ có position tăng dần)
const currentPosition = window.history.state?.position || 0;

// 2. Khởi tạo bộ nhớ RAM nếu chưa có (Biến này sẽ bị XÓA SẠCH khi người dùng ấn F5)
if (!(window as any).__playedIntros) {
  (window as any).__playedIntros = {};
}

// 3. Kiểm tra xem tại ĐÚNG vị trí lịch sử này, intro đã chạy chưa?
// - Nếu F5: RAM bị xóa sạch -> chạy lại.
// - Nếu bấm button (Push): Tạo position mới -> RAM chưa có -> chạy.
// - Nếu bấm Back/Forward: Quay lại position cũ -> RAM đã lưu -> bỏ qua.
const shouldPlayIntro = !(window as any).__playedIntros[currentPosition];

type IntroPhase = 'orbit' | 'logo' | 'done';
const introPhase = ref<IntroPhase>(shouldPlayIntro ? 'orbit' : 'done');

onMounted(() => {
  // Nếu không cần chạy Intro (Bấm Back/Forward)
  if (!shouldPlayIntro) {
    window.scrollTo({ top: 0, behavior: 'instant' });
    return;
  }

  // Đánh dấu vào RAM là vị trí lịch sử này đã hoàn thành Intro
  (window as any).__playedIntros[currentPosition] = true;

  // Tắt tính năng tự động nhảy cuộn trang của trình duyệt
  if ('scrollRestoration' in history) {
    history.scrollRestoration = 'manual';
  }
  window.scrollTo(0, 0);

  // Chạy chuỗi hoạt ảnh Intro
  setTimeout(() => {
    introPhase.value = 'logo';
  }, 2200);

  setTimeout(() => {
    introPhase.value = 'done';
    setTimeout(() => window.scrollTo(0, 0), 50);
  }, 3800);
});

const handleStartStudent = () => router.push('/auth/login');
const handleStartLecturer = () => router.push('/lecturer-hiring');
</script>

<template>
  <div
    class="relative min-h-screen bg-[var(--bg-body)] font-sans text-[var(--text-primary)] selection:bg-[var(--color-primary)] selection:text-white pb-24 overflow-x-hidden"
    :class="introPhase !== 'done' ? 'h-screen overflow-hidden' : ''">

    <div 
  class="fixed inset-0 z-[9999] bg-[#0B1120] flex items-center justify-center overflow-hidden transition-opacity duration-700 ease-out"
  :class="{'opacity-0 pointer-events-none': introPhase === 'done'}"
>
  <div class="absolute inset-0 bg-[url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAiIGhlaWdodD0iMjAiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PGNpcmNsZSBjeD0iMSIgY3k9IjEiIHI9IjAuNSIgZmlsbD0icmdiYSgyNTUsMjU1LDI1NSwwLjEpIi8+PC9zdmc+')]"></div>

      <transition name="fade-fast">
        <div v-if="introPhase === 'orbit'" class="relative flex items-center justify-center">
          <div class="absolute w-48 h-48 bg-blue-500/30 blur-[40px] rounded-full animate-pulse-fast"></div>

          <div
            class="relative w-32 h-32 rounded-full bg-gradient-to-br from-cyan-300 via-blue-600 to-indigo-900 shadow-[inset_-10px_-10px_20px_rgba(0,0,0,0.5),_0_0_30px_rgba(37,99,235,0.6)] flex items-center justify-center overflow-hidden">
            <div class="absolute top-4 left-4 w-16 h-10 bg-green-400/30 rounded-full blur-md"></div>
            <div class="absolute bottom-4 right-2 w-12 h-14 bg-green-500/20 rounded-full blur-md"></div>
          </div>

          <div class="absolute inset-[-80px] animate-orbit">
            <div
              class="absolute top-0 left-1/2 -translate-x-1/2 w-48 h-1.5 bg-gradient-to-r from-transparent via-cyan-400 to-blue-600 blur-[3px] opacity-90 origin-left">
            </div>
            <div
              class="absolute top-0 left-1/2 -translate-x-1/2 w-32 h-3 bg-gradient-to-r from-transparent via-white to-transparent blur-[6px] opacity-80 origin-left">
            </div>
            <Rocket
              class="absolute -top-4 left-[calc(50%+2.5rem)] w-8 h-8 text-cyan-100 drop-shadow-[0_0_15px_rgba(34,211,238,1)] transform rotate-45" />
          </div>
        </div>
      </transition>

      <transition name="fade-fast">
        <div v-if="introPhase === 'logo'" class="relative flex items-center justify-center">
          <div class="absolute w-0 h-0 border-[10px] border-blue-500/50 rounded-full animate-shockwave"></div>
          <img :src="imgLogo" alt="Goalin Logo"
            class="relative z-10 w-56 sm:w-72 md:w-80 h-auto object-contain animate-logo-crash drop-shadow-[0_0_30px_rgba(255,255,255,0.4)]" />
        </div>
      </transition>
    </div>

    <div class="transition-all duration-1000 ease-out"
      :class="introPhase === 'done' ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-10'">

      <div class="relative pt-20 pb-16 px-4 text-center z-10">
        <div
          class="absolute top-0 left-1/2 -translate-x-1/2 w-[800px] h-[400px] bg-blue-500/10 blur-[100px] rounded-full pointer-events-none">
        </div>

        <transition name="fade-slide-up" mode="out-in">
          <div :key="activeRole">
            <h1 v-if="activeRole === 'student'"
              class="relative text-4xl md:text-5xl lg:text-6xl font-black tracking-tight mb-4 text-slate-900">
              Khám phá Bản thân. <br class="md:hidden" />Kiến tạo Sự nghiệp.
            </h1>
            <h1 v-else class="relative text-4xl md:text-5xl lg:text-6xl font-black tracking-tight mb-4 text-slate-900">
              Lan tỏa Tri thức. <br class="md:hidden" />Khẳng định Vị thế.
            </h1>
            <p class="relative text-lg md:text-xl text-slate-500 max-w-2xl mx-auto mb-10 font-medium px-4">
              {{ activeRole === 'student' ? 'Hành trình được số hóa và cá nhân hóa, giúp bạn đi từ sự mơ hồ đến một tương lai vững chắc.' : 'Mạng lưới tinh hoa giúp bạn tự do cống hiến, xây dựng cộng đồng và gia tăng thu nhập đột phá.' }}
            </p>
          </div>
        </transition>

        <div class="relative inline-flex bg-white p-1.5 rounded-2xl shadow-sm border border-slate-200 mx-auto">
          <button @click="activeRole = 'student'"
            class="relative w-40 sm:w-56 py-3.5 px-2 sm:px-4 rounded-xl text-sm sm:text-base font-bold transition-all duration-500 z-10 flex items-center justify-center gap-2"
            :class="activeRole === 'student' ? 'text-slate-900' : 'text-slate-500 hover:text-slate-700'">
            <GraduationCap class="w-5 h-5" /> Học viên
          </button>
          <button @click="activeRole = 'lecturer'"
            class="relative w-40 sm:w-56 py-3.5 px-2 sm:px-4 rounded-xl text-sm sm:text-base font-bold transition-all duration-500 z-10 flex items-center justify-center gap-2"
            :class="activeRole === 'lecturer' ? 'text-slate-900' : 'text-slate-500 hover:text-slate-700'">
            <Briefcase class="w-5 h-5" /> Giảng viên
          </button>
          <div
            class="absolute top-1.5 bottom-1.5 w-[calc(50%-6px)] bg-slate-100 rounded-xl shadow-[inset_0_2px_4px_rgba(0,0,0,0.02)] border border-slate-200/50 transition-transform duration-500 ease-[cubic-bezier(0.2,0.9,0.2,1)]"
            :class="activeRole === 'student' ? 'translate-x-0' : 'translate-x-[calc(100%+6px)]'"></div>
        </div>
      </div>

      <div class="container max-w-6xl mx-auto relative z-10 px-4 sm:px-6">
        <transition name="fade-slide" mode="out-in">

          <div v-if="activeRole === 'student'" key="student" class="space-y-16 md:space-y-20">
            <div class="relative py-10">
              <div
                class="absolute left-6 md:left-1/2 top-4 bottom-0 w-1 bg-gradient-to-b from-blue-100 via-blue-300 to-emerald-200 -translate-x-1/2 rounded-full">
              </div>

              <div class="space-y-12 md:space-y-24">
                <div
                  class="relative flex flex-col md:flex-row items-start md:items-center w-full group cursor-pointer hover:-translate-y-1 transition-transform duration-300">
                  <div class="w-full md:w-1/2 pr-0 md:pr-16 pl-16 md:pl-0 text-left md:text-right pt-2 md:pt-0">
                    <h3
                      class="text-xl md:text-2xl font-bold text-slate-900 mb-2 transition-colors group-hover:text-blue-600">
                      Tọa độ Hiện tại</h3>
                    <p class="text-slate-500 text-base md:text-lg">Bạn đang đứng giữa hàng vạn ngã rẽ. Hãy cùng Goalin
                      thiết lập "Tọa độ 0" – điểm bắt đầu của sự rõ ràng.</p>
                  </div>
                  <div
                    class="absolute left-6 md:left-1/2 top-0 md:top-1/2 -translate-y-0 md:-translate-y-1/2 w-12 h-12 bg-white border-4 border-slate-200 rounded-full flex items-center justify-center shadow-lg z-10 -translate-x-1/2 text-slate-400 group-hover:border-blue-100 transition-colors duration-300">
                    <MapPin class="w-5 h-5 icon-pin-jump transition-all duration-300 group-hover:text-blue-600" />
                  </div>
                  <div class="hidden md:block md:w-1/2"></div>
                </div>

                <div
                  class="relative flex flex-col md:flex-row-reverse items-start md:items-center w-full group cursor-pointer hover:-translate-y-1 transition-transform duration-300">
                  <div class="w-full md:w-1/2 pl-16 text-left pt-2 md:pt-0">
                    <h3
                      class="text-xl md:text-2xl font-bold text-slate-900 mb-2 transition-colors group-hover:text-blue-600">
                      Giải Mã "Mã Gen" Bẩm Sinh</h3>
                    <p class="text-slate-500 text-base md:text-lg">Hệ thống DISC chuẩn quốc tế sẽ đọc vị thế mạnh và
                      điểm mù của bạn. Chiếc la bàn giúp bạn không còn đi lạc.</p>
                  </div>
                  <div
                    class="absolute left-6 md:left-1/2 top-0 md:top-1/2 -translate-y-0 md:-translate-y-1/2 w-12 h-12 bg-blue-500 border-4 border-white rounded-full flex items-center justify-center shadow-lg shadow-blue-500/30 z-10 -translate-x-1/2 text-white">
                    <Compass class="w-5 h-5 icon-compass-wobble" />
                  </div>
                  <div class="hidden md:block md:w-1/2"></div>
                </div>

                <div class="relative flex flex-col items-center w-full group">
                  <div
                    class="absolute left-6 md:left-1/2 top-0 w-12 h-12 bg-indigo-500 border-4 border-white rounded-full flex items-center justify-center shadow-lg shadow-indigo-500/30 z-10 -translate-x-1/2 text-white">
                    <Blocks class="w-5 h-5 icon-blocks-flip" />
                  </div>
                  <div class="w-full pl-16 md:pl-0 pt-2 md:pt-16">
                    <div class="text-left md:text-center mb-8">
                      <h3
                        class="text-2xl md:text-3xl font-black text-slate-900 mb-2 md:mb-4 transition-colors group-hover:text-indigo-600">
                        Hệ Sinh Thái Tri Thức</h3>
                      <p class="text-slate-500 text-base md:text-lg max-w-2xl mx-auto">4 không gian học tập được "may
                        đo" theo độ sâu bạn muốn khám phá.</p>
                    </div>

                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4 md:gap-6 w-full">
                      <div
                        class="hover-card-blocks bg-white rounded-3xl overflow-hidden shadow-sm hover:shadow-xl transition-all duration-300 border border-slate-100 flex flex-col">
                        <div class="h-40 md:h-48 bg-slate-100 overflow-hidden relative">
                          <img src="@/assets/images/journey/class-1-1.png"
                            class="w-full h-full object-cover hover-card-img transition-transform duration-700" />
                          <div class="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent"></div>
                          <div class="absolute bottom-4 left-4 flex items-center gap-2 text-white">
                            <div class="p-2 bg-orange-500 rounded-lg">
                              <Target class="w-5 h-5" />
                            </div>
                            <h4 class="text-lg md:text-xl font-bold">Coaching 1:1</h4>
                          </div>
                        </div>
                        <div class="p-5 md:p-6">
                          <p class="text-sm md:text-base text-slate-500">Đối thoại sâu thẳm cùng Mentor. Mọi chiến lược
                            sự nghiệp được xây dựng riêng cho bạn.</p>
                        </div>
                      </div>

                      <div
                        class="hover-card-blocks bg-white rounded-3xl overflow-hidden shadow-sm hover:shadow-xl transition-all duration-300 border border-slate-100 flex flex-col">
                        <div class="h-40 md:h-48 bg-slate-100 overflow-hidden relative">
                          <img src="@/assets/images/journey/class-group.png"
                            class="w-full h-full object-cover hover-card-img transition-transform duration-700" />
                          <div class="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent"></div>
                          <div class="absolute bottom-4 left-4 flex items-center gap-2 text-white">
                            <div class="p-2 bg-blue-500 rounded-lg">
                              <Users class="w-5 h-5" />
                            </div>
                            <h4 class="text-lg md:text-xl font-bold">Coaching Group</h4>
                          </div>
                        </div>
                        <div class="p-5 md:p-6">
                          <p class="text-sm md:text-base text-slate-500">Giải quyết case-study thực tế dưới sự dẫn dắt
                            của chuyên gia và bạn bè đồng điệu.</p>
                        </div>
                      </div>

                      <div
                        class="hover-card-blocks bg-white rounded-3xl overflow-hidden shadow-sm hover:shadow-xl transition-all duration-300 border border-slate-100 flex flex-col">
                        <div class="h-40 md:h-48 bg-slate-100 overflow-hidden relative">
                          <img src="@/assets/images/journey/class-public.png"
                            class="w-full h-full object-cover hover-card-img transition-transform duration-700" />
                          <div class="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent"></div>
                          <div class="absolute bottom-4 left-4 flex items-center gap-2 text-white">
                            <div class="p-2 bg-emerald-500 rounded-lg">
                              <BookOpen class="w-5 h-5" />
                            </div>
                            <h4 class="text-lg md:text-xl font-bold">Lớp Public</h4>
                          </div>
                        </div>
                        <div class="p-5 md:p-6">
                          <p class="text-sm md:text-base text-slate-500">Nơi xây dựng những viên gạch nền móng đầu tiên
                            về tư duy và kỹ năng ngành nghề.</p>
                        </div>
                      </div>

                      <div
                        class="hover-card-blocks bg-white rounded-3xl overflow-hidden shadow-sm hover:shadow-xl transition-all duration-300 border border-slate-100 flex flex-col">
                        <div class="h-40 md:h-48 bg-slate-100 overflow-hidden relative">
                          <img src="@/assets/images/journey/class-workshop.png"
                            class="w-full h-full object-cover hover-card-img transition-transform duration-700" />
                          <div class="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent"></div>
                          <div class="absolute bottom-4 left-4 flex items-center gap-2 text-white">
                            <div class="p-2 bg-purple-500 rounded-lg">
                              <Presentation class="w-5 h-5" />
                            </div>
                            <h4 class="text-lg md:text-xl font-bold">Workshop Thực Chiến</h4>
                          </div>
                        </div>
                        <div class="p-5 md:p-6">
                          <p class="text-sm md:text-base text-slate-500">Bắt nhịp xu hướng nóng nhất. Sự kiện chuyên đề
                            mang lại kiến thức thực tế cực cao.</p>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                <div
                  class="relative flex flex-col md:flex-row items-start md:items-center w-full group cursor-pointer hover:-translate-y-1 transition-transform duration-300">
                  <div class="w-full md:w-1/2 pr-0 md:pr-16 pl-16 md:pl-0 text-left md:text-right pt-2 md:pt-0">
                    <h3
                      class="text-xl md:text-2xl font-bold text-slate-900 mb-2 transition-colors group-hover:text-amber-600">
                      Tích Lũy Kỹ Năng Cốt Lõi</h3>
                    <p class="text-slate-500 text-base md:text-lg">Chuyển hóa kiến thức thành vũ khí. Xây dựng tư duy
                      giải quyết vấn đề để vững vàng trước mọi biến động.</p>
                  </div>
                  <div
                    class="absolute left-6 md:left-1/2 top-0 md:top-1/2 -translate-y-0 md:-translate-y-1/2 w-12 h-12 bg-amber-500 border-4 border-white rounded-full flex items-center justify-center shadow-lg shadow-amber-500/30 z-10 -translate-x-1/2 text-white">
                    <Sword class="w-5 h-5 icon-sword-slash" />
                  </div>
                  <div class="hidden md:block md:w-1/2"></div>
                </div>

                <div
                  class="relative flex flex-col md:flex-row-reverse items-start md:items-center w-full group cursor-pointer hover:-translate-y-1 transition-transform duration-300">
                  <div class="w-full md:w-1/2 pl-20 md:pl-16 text-left pt-3 md:pt-0">
                    <h3
                      class="text-xl md:text-2xl font-bold text-slate-900 mb-2 transition-colors group-hover:text-emerald-600">
                      Sẵn Sàng Đón Đầu Tương Lai</h3>
                    <p class="text-slate-500 text-base md:text-lg">Sự tự tin đã đầy. Bạn không còn là người đi tìm việc,
                      bạn là người kiến tạo sự nghiệp xuất sắc nhất.</p>
                  </div>
                  <div
                    class="absolute left-6 md:left-1/2 top-0 md:top-1/2 -translate-y-0 md:-translate-y-1/2 w-16 h-16 bg-emerald-500 border-4 border-white rounded-full flex items-center justify-center shadow-2xl shadow-emerald-500/40 z-10 -translate-x-1/2 text-white">
                    <Rocket class="w-8 h-8 icon-rocket-main" />
                    <Rocket class="absolute w-6 h-6 text-emerald-100 opacity-0 icon-rocket-mini pointer-events-none" />
                  </div>
                  <div class="hidden md:block md:w-1/2"></div>
                </div>
              </div>
            </div>

            <div class="py-12 border-t border-slate-200">
              <h2 class="text-2xl md:text-3xl font-black text-center text-slate-900 mb-8 md:mb-12">Giá trị bạn nhận được
              </h2>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-6 md:gap-8">

                <div
                  class="group relative h-72 md:h-80 bg-slate-900 rounded-3xl overflow-hidden flex shadow-lg hover:shadow-2xl transition-all duration-500">
                  <img src="@/assets/images/journey/stu-benefit-1.png"
                    class="absolute inset-y-0 left-0 w-3/4 h-full object-cover transition-all duration-[800ms] ease-[cubic-bezier(0.175,0.885,0.32,1.275)] -translate-x-[100px] group-hover:translate-x-0 opacity-50 group-hover:opacity-80" />
                  <div class="absolute inset-0 bg-gradient-to-r from-transparent via-slate-900/80 to-slate-900"></div>

                  <div
                    class="relative z-10 flex flex-col justify-center w-full sm:w-[80%] md:w-[75%] ml-auto p-6 md:p-10 text-right">
                    <div class="group-hover:animate-text-bounce origin-right">
                      <h4 class="text-xl md:text-2xl font-bold text-white mb-3 drop-shadow-md">Thấu hiểu bản thân 100%
                      </h4>
                      <p class="text-sm md:text-base text-slate-300 drop-shadow">Khám phá tiềm năng ẩn giấu qua dữ liệu
                        khoa học, không còn phải dò dẫm trong vô định.</p>
                    </div>
                  </div>
                </div>

                <div
                  class="group relative h-72 md:h-80 bg-slate-900 rounded-3xl overflow-hidden flex shadow-lg hover:shadow-2xl transition-all duration-500">
                  <img src="@/assets/images/journey/stu-benefit-2.png"
                    class="absolute inset-y-0 right-0 w-3/4 h-full object-cover transition-all duration-[800ms] ease-[cubic-bezier(0.175,0.885,0.32,1.275)] translate-x-[100px] group-hover:translate-x-0 opacity-50 group-hover:opacity-80" />
                  <div class="absolute inset-0 bg-gradient-to-l from-transparent via-slate-900/80 to-slate-900"></div>

                  <div
                    class="relative z-10 flex flex-col justify-center w-full sm:w-[80%] md:w-[75%] mr-auto p-6 md:p-10 text-left">
                    <div class="group-hover:animate-text-bounce origin-left">
                      <h4 class="text-xl md:text-2xl font-bold text-white mb-3 drop-shadow-md">Lộ trình được "may đo"
                      </h4>
                      <p class="text-sm md:text-base text-slate-300 drop-shadow">Mỗi cá nhân là một giáo án riêng biệt.
                        Học đúng trọng tâm, tiết kiệm thời gian và tiền bạc.</p>
                    </div>
                  </div>
                </div>

              </div>
            </div>

            <div
              class="relative bg-slate-900 rounded-[2rem] p-6 md:p-14 overflow-hidden flex flex-col md:flex-row items-center justify-between gap-8 md:gap-10 shadow-2xl">
              <div class="absolute inset-0 bg-gradient-to-r from-blue-900/50 to-transparent pointer-events-none"></div>

              <div class="relative z-10 md:w-1/2 space-y-4 md:space-y-6 text-center md:text-left">
                <h3 class="text-2xl md:text-4xl font-black text-white leading-tight">Bạn có muốn khám phá bản thân?</h3>
                <p class="text-slate-300 text-base md:text-lg">Đừng để tuổi trẻ trôi qua trong mơ hồ. Hãy để hệ thống dữ
                  liệu của chúng tôi cho bạn câu trả lời ngay bây giờ.</p>
              </div>

              <div
                class="relative z-10 md:w-1/2 flex items-center justify-center p-6 md:p-14 overflow-hidden rounded-[2rem] shadow-2xl">

                <img src="@/assets/images/journey/cta-students.png"
                  class="w-full max-w-[250px] md:max-w-md object-contain drop-shadow-2xl hover:-translate-y-2 transition-transform duration-500 z-0" />

                <button @click="handleStartStudent"
                  class="absolute bottom-6 sm:bottom-8 md:bottom-100 inline-flex items-center justify-center w-full sm:w-auto gap-2 bg-blue-500 text-white px-1 md:px-8 py-3.5 md:py-4 rounded-xl font-bold text-base md:text-lg hover:bg-blue-400 hover:scale-105 hover:shadow-[0_0_30px_rgba(59,130,246,0.4)] transition-all duration-300 z-10">
                  Bắt đầu làm bài test DISC
                  <ArrowRight class="w-5 h-5" />
                </button>
              </div>
            </div>
          </div>

          <div v-else key="lecturer" class="space-y-16 md:space-y-20">
            <div class="relative py-10">
              <div
                class="absolute left-6 md:left-1/2 top-4 bottom-0 w-1 bg-gradient-to-b from-slate-200 via-blue-300 to-indigo-500 -translate-x-1/2 rounded-full">
              </div>

              <div class="space-y-12 md:space-y-24">

                <div
                  class="relative flex flex-col md:flex-row items-start md:items-center w-full group cursor-pointer hover:-translate-y-1 transition-transform duration-300">
                  <div class="w-full md:w-1/2 pr-0 md:pr-16 pl-16 md:pl-0 text-left md:text-right pt-2 md:pt-0">
                    <h3
                      class="text-xl md:text-2xl font-bold text-slate-900 mb-2 transition-colors group-hover:text-blue-600">
                      Vị Thế Chuyên Gia</h3>
                    <p class="text-slate-500 text-base md:text-lg">Bạn đã có chuyên môn vững vàng. Giờ là lúc biến tri
                      thức thành di sản và truyền lửa cho thế hệ kế cận.</p>
                  </div>
                  <div
                    class="absolute left-6 md:left-1/2 top-0 md:top-1/2 -translate-y-0 md:-translate-y-1/2 w-12 h-12 bg-white border-4 border-slate-200 rounded-full flex items-center justify-center shadow-lg z-10 -translate-x-1/2 text-slate-400 group-hover:border-blue-100 transition-colors duration-300">
                    <MapPin class="w-5 h-5 icon-pin-jump transition-all duration-300 group-hover:text-blue-600" />
                  </div>
                  <div class="hidden md:block md:w-1/2"></div>
                </div>

                <div
                  class="relative flex flex-col md:flex-row-reverse items-start md:items-center w-full group cursor-pointer hover:-translate-y-1 transition-transform duration-300">
                  <div class="w-full md:w-1/2 pl-16 text-left pt-2 md:pt-0">
                    <h3
                      class="text-xl md:text-2xl font-bold text-slate-900 mb-2 transition-colors group-hover:text-blue-600">
                      Gia Nhập Mạng Lưới Tinh Hoa</h3>
                    <p class="text-slate-500 text-base md:text-lg">Xác thực hồ sơ năng lực cực kỳ tinh gọn. Trở thành
                      "người dẫn đường" mà không bị bó buộc bởi thủ tục rườm rà.</p>
                  </div>
                  <div
                    class="absolute left-6 md:left-1/2 top-0 md:top-1/2 -translate-y-0 md:-translate-y-1/2 w-12 h-12 bg-blue-500 border-4 border-white rounded-full flex items-center justify-center shadow-lg shadow-blue-500/30 z-10 -translate-x-1/2 text-white">
                    <BadgeCheck class="w-5 h-5 icon-stamp" />
                  </div>
                  <div class="hidden md:block md:w-1/2"></div>
                </div>

                <div
                  class="relative flex flex-col md:flex-row items-start md:items-center w-full group cursor-pointer hover:-translate-y-1 transition-transform duration-300">
                  <div class="w-full md:w-1/2 pr-0 md:pr-16 pl-16 md:pl-0 text-left md:text-right pt-2 md:pt-0">
                    <h3
                      class="text-xl md:text-2xl font-bold text-slate-900 mb-2 transition-colors group-hover:text-indigo-600">
                      Linh Hoạt Lịch Trình</h3>
                    <p class="text-slate-500 text-base md:text-lg">Chỉ cần đăng ký khung giờ rảnh rỗi. Trợ lý thông minh
                      Goalin sẽ tự động sắp xếp và kết nối bạn với học viên.</p>
                  </div>
                  <div
                    class="absolute left-6 md:left-1/2 top-0 md:top-1/2 -translate-y-0 md:-translate-y-1/2 w-12 h-12 bg-indigo-500 border-4 border-white rounded-full flex items-center justify-center shadow-lg shadow-indigo-500/30 z-10 -translate-x-1/2 text-white">
                    <CalendarDays class="w-5 h-5 icon-calendar-flip" />
                  </div>
                  <div class="hidden md:block md:w-1/2"></div>
                </div>

                <div
                  class="relative flex flex-col md:flex-row-reverse items-start md:items-center w-full group cursor-pointer hover:-translate-y-1 transition-transform duration-300">
                  <div class="w-full md:w-1/2 pl-16 text-left pt-2 md:pt-0">
                    <h3
                      class="text-xl md:text-2xl font-bold text-slate-900 mb-2 transition-colors group-hover:text-amber-600">
                      Khởi Tạo Sân Chơi Chuyên Môn</h3>
                    <p class="text-slate-500 text-base md:text-lg">Thỏa sức đứng lớp 1:1, Group hoặc đệ trình Workshop
                      chuyên đề để chia sẻ kiến thức sâu rộng của riêng bạn.</p>
                  </div>
                  <div
                    class="absolute left-6 md:left-1/2 top-0 md:top-1/2 -translate-y-0 md:-translate-y-1/2 w-12 h-12 bg-amber-500 border-4 border-white rounded-full flex items-center justify-center shadow-lg shadow-amber-500/30 z-10 -translate-x-1/2 text-white">
                    <Mic2 class="w-5 h-5 icon-mic-tilt" />
                  </div>
                  <div class="hidden md:block md:w-1/2"></div>
                </div>

                <div
                  class="relative flex flex-col md:flex-row items-start md:items-center w-full group cursor-pointer hover:-translate-y-1 transition-transform duration-300">
                  <div class="w-full md:w-1/2 pr-0 md:pr-16 pl-20 md:pl-0 text-left md:text-right pt-3 md:pt-0">
                    <h3
                      class="text-xl md:text-2xl font-bold text-slate-900 mb-2 transition-colors group-hover:text-purple-600">
                      Định Vị Thương Hiệu Cá Nhân</h3>
                    <p class="text-slate-500 text-base md:text-lg">Xây dựng cộng đồng người theo dõi, nâng tầm uy tín
                      trong ngành và gia tăng thu nhập hoàn toàn thụ động.</p>
                  </div>
                  <div
                    class="absolute left-6 md:left-1/2 top-0 md:top-1/2 -translate-y-0 md:-translate-y-1/2 w-16 h-16 bg-purple-600 border-4 border-white rounded-full flex items-center justify-center shadow-2xl shadow-purple-500/40 z-10 -translate-x-1/2 text-white">
                    <Star class="w-8 h-8 icon-star-spin" />
                  </div>
                  <div class="hidden md:block md:w-1/2"></div>
                </div>
              </div>
            </div>

            <div class="py-12 border-t border-slate-200">
              <h2 class="text-2xl md:text-3xl font-black text-center text-slate-900 mb-8 md:mb-12">Đặc quyền Đối tác
              </h2>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-6 md:gap-8">

                <div
                  class="group relative h-72 md:h-80 bg-slate-900 rounded-3xl overflow-hidden flex shadow-lg hover:shadow-2xl transition-all duration-500">
                  <img src="@/assets/images/journey/lec-benefit-1.png"
                    class="absolute inset-y-0 left-0 w-3/4 h-full object-cover transition-all duration-[800ms] ease-[cubic-bezier(0.175,0.885,0.32,1.275)] -translate-x-[100px] group-hover:translate-x-0 opacity-50 group-hover:opacity-80" />
                  <div class="absolute inset-0 bg-gradient-to-r from-transparent via-slate-900/80 to-slate-900"></div>

                  <div
                    class="relative z-10 flex flex-col justify-center w-full sm:w-[80%] md:w-[75%] ml-auto p-6 md:p-10 text-right">
                    <div class="group-hover:animate-text-bounce origin-right">
                      <h4 class="text-xl md:text-2xl font-bold text-white mb-3 drop-shadow-md">Nguồn học viên khổng lồ
                      </h4>
                      <p class="text-sm md:text-base text-slate-300 drop-shadow">Tiếp cận trực tiếp hơn 5000+ học viên
                        sẵn có trên nền tảng mà không tốn công sức Marketing.</p>
                    </div>
                  </div>
                </div>

                <div
                  class="group relative h-72 md:h-80 bg-slate-900 rounded-3xl overflow-hidden flex shadow-lg hover:shadow-2xl transition-all duration-500">
                  <img src="@/assets/images/journey/lec-benefit-2.png"
                    class="absolute inset-y-0 right-0 w-3/4 h-full object-cover transition-all duration-[800ms] ease-[cubic-bezier(0.175,0.885,0.32,1.275)] translate-x-[100px] group-hover:translate-x-0 opacity-50 group-hover:opacity-80" />
                  <div class="absolute inset-0 bg-gradient-to-l from-transparent via-slate-900/80 to-slate-900"></div>

                  <div
                    class="relative z-10 flex flex-col justify-center w-full sm:w-[80%] md:w-[75%] mr-auto p-6 md:p-10 text-left">
                    <div class="group-hover:animate-text-bounce origin-left">
                      <h4 class="text-xl md:text-2xl font-bold text-white mb-3 drop-shadow-md">Nâng tầm Personal
                        Branding</h4>
                      <p class="text-sm md:text-base text-slate-300 drop-shadow">Khẳng định vị thế chuyên gia, nhận đánh
                        giá minh bạch và có cơ hội "săn" tài năng trẻ.</p>
                    </div>
                  </div>
                </div>

              </div>
            </div>

            <div class="relative bg-gradient-to-br from-blue-600 to-indigo-700 rounded-[2rem] p-6 md:p-14 overflow-hidden flex flex-col md:flex-row items-center justify-between gap-8 md:gap-10 shadow-2xl">
  <div class="absolute inset-0 bg-[url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAiIGhlaWdodD0iMjAiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PGNpcmNsZSBjeD0iMiIgY3k9IjIiIHI9IjEiIGZpbGw9InJnYmEoMjU1LDI1NSwyNTUsMC4xNSkiLz48L3N2Zz4=')]"></div>
  
  <div class="relative z-10 md:w-1/2 space-y-4 md:space-y-6 text-center md:text-left">
    <h3 class="text-2xl md:text-4xl font-black text-white leading-tight">Bạn đã sẵn sàng truyền lửa?</h3>
    <p class="text-blue-100 text-base md:text-lg">Chia sẻ tri thức, xây dựng di sản và nhận về những giá trị xứng đáng. Tham gia vào mạng lưới chuyên gia của chúng tôi.</p>
  </div>
  
<div class="relative z-10 md:w-1/2 flex justify-center md:justify-end mt-6 md:mt-0">
  <div class="relative flex flex-col items-center justify-center w-full max-w-[280px] md:max-w-[450px]">

    <img src="@/assets/images/journey/cta-lecturer.png"
      class="w-full object-contain relative z-10 drop-shadow-2xl hover:-translate-y-2 transition-transform duration-500" />

    <button @click="handleStartLecturer"
      class="-mt-12 inline-flex items-center justify-center w-[110%] sm:w-max gap-2 bg-white text-blue-600 px-6 md:px-8 py-3.5 md:py-4 rounded-xl font-bold text-base md:text-lg shadow-[0_15px_30px_rgba(0,0,0,0.2)] hover:bg-slate-50 hover:scale-105 transition-all duration-300 relative z-20">
      Ứng tuyển Giảng viên ngay
      <Briefcase class="w-5 h-5" />
    </button>

  </div>
</div>
</div>

          </div>

        </transition>
      </div>
    </div>
  </div>
</template>

<style scoped>
@media (hover: hover) and (pointer: fine) {
  .group:hover .icon-pin-jump {
    animation: pin-jump 0.8s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
  }

  .group:hover .icon-compass-wobble {
    animation: compass-wobble 0.6s ease-in-out forwards;
  }

  .group:hover .icon-blocks-flip {
    animation: blocks-flip 0.6s ease-in-out forwards;
  }

  .group:hover .icon-sword-slash {
    animation: sword-slash 0.5s ease-in-out forwards;
  }

  .group:hover .icon-rocket-main {
    animation: rocket-shake 0.3s ease-in-out infinite alternate;
  }

  .group:hover .icon-rocket-mini {
    animation: rocket-fly-across 1.2s ease-in-out forwards;
  }

  .group:hover .icon-stamp {
    animation: stamp-hit 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
  }

  .group:hover .icon-calendar-flip {
    animation: calendar-tick 0.5s ease-in-out forwards;
  }

  .group:hover .icon-mic-tilt {
    animation: mic-action 0.6s ease-in-out forwards;
  }

  .group:hover .icon-star-spin {
    animation: star-shine 0.8s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
  }

  .hover-card-blocks:hover .hover-card-img {
    transform: scale(1.05);
  }
}

@keyframes pin-jump {
  0% {
    transform: translateY(0) rotate(0);
  }

  40% {
    transform: translateY(-15px) rotate(180deg);
  }

  100% {
    transform: translateY(0) rotate(360deg);
  }
}

@keyframes compass-wobble {

  0%,
  100% {
    transform: rotate(0deg);
  }

  20% {
    transform: rotate(30deg);
  }

  40% {
    transform: rotate(-20deg);
  }

  60% {
    transform: rotate(10deg);
  }

  80% {
    transform: rotate(-5deg);
  }
}

@keyframes blocks-flip {
  0% {
    transform: perspective(400px) rotateY(0);
  }

  100% {
    transform: perspective(400px) rotateY(180deg);
  }
}

@keyframes sword-slash {
  0% {
    transform: rotate(0deg) scale(1);
  }

  20% {
    transform: rotate(-30deg) scale(1.2);
  }

  40% {
    transform: rotate(60deg) scale(1.1);
  }

  60% {
    transform: rotate(-10deg) scale(1);
  }

  100% {
    transform: rotate(0deg) scale(1);
  }
}

@keyframes rocket-shake {
  0% {
    transform: translate(0, 0) rotate(0deg);
  }

  100% {
    transform: translate(2px, -2px) rotate(5deg);
  }
}

@keyframes rocket-fly-across {
  0% {
    transform: translate(-60px, 60px) scale(0.5);
    opacity: 0;
  }

  20% {
    opacity: 1;
  }

  50% {
    transform: translate(0px, 0px) scale(1.5);
    opacity: 1;
  }

  80% {
    opacity: 1;
  }

  100% {
    transform: translate(60px, -60px) scale(0.5);
    opacity: 0;
  }
}

@keyframes stamp-hit {
  0% {
    transform: scale(1);
    opacity: 1;
  }

  30% {
    transform: scale(1.5) rotate(-10deg);
    opacity: 0.5;
  }

  60% {
    transform: scale(0.9) rotate(0deg);
    opacity: 1;
  }

  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes calendar-tick {

  0%,
  100% {
    transform: rotate(0deg);
  }

  25% {
    transform: rotate(15deg);
  }

  75% {
    transform: rotate(-15deg);
  }
}

@keyframes mic-action {

  0%,
  100% {
    transform: rotate(0deg) scale(1);
  }

  30% {
    transform: rotate(-25deg) scale(1.1);
  }

  70% {
    transform: rotate(15deg) scale(1.1);
  }
}

@keyframes star-shine {
  0% {
    transform: rotate(0deg) scale(1);
  }

  50% {
    transform: rotate(180deg) scale(1.3);
  }

  100% {
    transform: rotate(360deg) scale(1);
  }
}

/* CUSTOM TEXT BOUNCE ANIMATION FOR VALUE CARDS */
@keyframes text-bounce {
  0% {
    transform: translateY(0);
  }

  30% {
    transform: translateY(-10px);
  }

  50% {
    transform: translateY(0);
  }

  70% {
    transform: translateY(-5px);
  }

  100% {
    transform: translateY(0);
  }
}

.animate-text-bounce {
  animation: text-bounce 0.6s cubic-bezier(0.28, 0.84, 0.42, 1) forwards;
}

.animate-orbit {
  animation: orbit 1.5s linear infinite;
}

@keyframes orbit {
  0% {
    transform: rotate(0deg);
  }

  100% {
    transform: rotate(360deg);
  }
}

.animate-pulse-fast {
  animation: pulse-fast 1s ease-in-out infinite alternate;
}

@keyframes pulse-fast {
  0% {
    opacity: 0.6;
    transform: scale(0.95);
  }

  100% {
    opacity: 1;
    transform: scale(1.05);
  }
}

.animate-logo-crash {
  animation: logo-crash 0.8s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
}

@keyframes logo-crash {
  0% {
    opacity: 0;
    transform: scale(0.1);
    filter: blur(20px);
  }

  60% {
    opacity: 1;
    transform: scale(1.15);
    filter: blur(0);
  }

  100% {
    opacity: 1;
    transform: scale(1);
    filter: blur(0);
  }
}

.animate-shockwave {
  animation: shockwave 0.8s ease-out forwards;
}

@keyframes shockwave {
  0% {
    width: 0;
    height: 0;
    opacity: 1;
    border-width: 10px;
  }

  100% {
    width: 600px;
    height: 600px;
    opacity: 0;
    border-width: 1px;
  }
}

.fade-fast-enter-active,
.fade-fast-leave-active {
  transition: opacity 0.3s ease;
}

.fade-fast-enter-from,
.fade-fast-leave-to {
  opacity: 0;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.5s cubic-bezier(0.2, 0.9, 0.2, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.98);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-20px) scale(0.98);
}

.fade-slide-up-enter-active,
.fade-slide-up-leave-active {
  transition: all 0.4s ease-out;
}

.fade-slide-up-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-slide-up-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>