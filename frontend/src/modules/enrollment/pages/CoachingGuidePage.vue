<template>
  <div class="min-h-screen bg-slate-50 font-sans text-slate-900 selection:bg-blue-200 overflow-x-hidden">
    
    <div class="fixed inset-0 z-0 pointer-events-none overflow-hidden">
      <div class="absolute top-[-20%] left-[-10%] w-[70vw] h-[70vw] bg-blue-200/40 rounded-full mix-blend-multiply filter blur-[120px] animate-pulse-slow"></div>
      <div class="absolute bottom-[-20%] right-[-10%] w-[60vw] h-[60vw] bg-cyan-200/40 rounded-full mix-blend-multiply filter blur-[150px] animate-pulse-slow animation-delay-2000"></div>
      <div class="absolute inset-0 bg-[url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAiIGhlaWdodD0iNDAiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PGRlZnM+PHBhdHRlcm4gaWQ9ImdyaWQiIHdpZHRoPSI0MCIgaGVpZ2h0PSI0MCIgcGF0dGVyblVuaXRzPSJ1c2VyU3BhY2VPblVzZSI+PHBhdGggZD0iTSAwIDEwIEwgNDAgMTAgTSAxMCAwIEwgMTAgNDAiIGZpbGw9Im5vbmUiIHN0cm9rZT0icmdiYSgxNSwgMjMsIDQyLCAwLjAzKSIgc3Ryb2tlLXdpZHRoPSIxIi8+PC9wYXR0ZXJuPjwvZGVmcz48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSJ1cmwoI2dyaWQpIi8+PC9zdmc+')] z-0"></div>
    </div>

    <header class="fixed top-0 inset-x-0 z-50 bg-white/80 backdrop-blur-xl border-b border-slate-200/50 transition-all duration-300 shadow-sm">
      <div class="max-w-6xl mx-auto px-6 py-4 flex justify-between items-center">
        <div class="flex items-center gap-3">
          <div class="w-8 h-8 rounded-xl bg-blue-600 flex items-center justify-center shadow-[0_4px_15px_rgba(37,99,235,0.3)]">
            <Compass class="w-5 h-5 text-white" />
          </div>
          <span class="font-black text-lg tracking-tight text-slate-900">GoalIn<span class="text-blue-600">.Elite</span></span>
        </div>
        <div class="text-xs font-bold text-blue-600 uppercase tracking-widest border border-blue-100 bg-blue-50 px-4 py-1.5 rounded-full">Career Coaching</div>
      </div>
    </header>

    <main class="relative z-10 pt-32 pb-32">
      <section class="max-w-4xl mx-auto px-6 min-h-[75vh] flex flex-col justify-center text-center">
        <div class="space-y-6">
          <div class="overflow-hidden"><h1 class="text-5xl md:text-7xl font-black tracking-tight text-slate-900 leading-[1.15] animate-slide-up-1">Rải hàng trăm CV.</h1></div>
          <div class="overflow-hidden"><h1 class="text-5xl md:text-7xl font-black tracking-tight text-slate-900 leading-[1.15] animate-slide-up-2">Nhảy việc liên tục.</h1></div>
          <div class="overflow-hidden">
            <h1 class="text-5xl md:text-7xl font-black tracking-tight text-transparent bg-clip-text bg-gradient-to-r from-blue-600 via-cyan-500 to-indigo-600 leading-[1.15] animate-slide-up-3 pb-2">
              Bạn đang lãng phí thanh xuân?
            </h1>
          </div>
          <div class="overflow-hidden pt-6">
            <p class="text-xl text-slate-500 max-w-2xl mx-auto font-medium leading-relaxed animate-slide-up-4">
              Không thiếu năng lực, bạn chỉ đang thiếu một định hướng chuẩn xác. Đừng tự thử và sai khi bạn có thể đi thẳng đến đích.
            </p>
          </div>
        </div>

        <div class="mt-20 w-full max-w-3xl mx-auto animate-fade-in-delayed">
          <h3 class="text-sm font-bold text-slate-400 uppercase tracking-widest mb-6">Đứng trước ngã rẽ, bạn chọn con đường nào?</h3>
          <div class="flex flex-col sm:flex-row gap-4">
            
            <button 
              @click="handleChoice('alone')"
              class="flex-1 p-6 rounded-3xl border-2 transition-all duration-500 text-left group relative overflow-hidden bg-white/60 backdrop-blur-sm shadow-sm"
              :class="userChoice === 'alone' ? 'border-slate-300 bg-slate-100 scale-[0.98] opacity-60' : 'border-white hover:border-slate-200 hover:bg-white hover:-translate-y-1 hover:shadow-md'"
            >
              <h4 class="text-lg font-bold text-slate-800 mb-2">Tự mình mò mẫm</h4>
              <p class="text-sm text-slate-500 font-medium">Chấp nhận sai lầm, tốn 2-3 năm đi đường vòng để đổi lấy bài học.</p>
              <div class="absolute top-6 right-6 transition-all duration-300" :class="userChoice === 'alone' ? 'opacity-100 scale-100' : 'opacity-0 scale-50'">
                <CheckCircle2 class="w-6 h-6 text-slate-400" />
              </div>
            </button>

            <button 
              @click="handleChoice('guide')"
              class="flex-1 p-6 rounded-3xl border-2 transition-all duration-500 text-left group relative overflow-hidden bg-white/60 backdrop-blur-sm shadow-sm"
              :class="userChoice === 'guide' ? 'border-blue-500 bg-blue-50 shadow-[0_10px_40px_rgba(59,130,246,0.15)] scale-[1.02]' : 'border-white hover:border-blue-200 hover:bg-blue-50/50 hover:-translate-y-1 hover:shadow-md'"
            >
              <h4 class="text-lg font-bold text-blue-700 mb-2">Gặp Chuyên gia ngành</h4>
              <p class="text-sm text-slate-600 font-medium">Lấy thẳng bản đồ từ những Giám đốc Nhân sự (HR) đã đi qua con đường đó.</p>
              <div class="absolute top-6 right-6 transition-all duration-300" :class="userChoice === 'guide' ? 'opacity-100 scale-100' : 'opacity-0 scale-50'">
                <CheckCircle2 class="w-6 h-6 text-blue-600" />
              </div>
            </button>
          </div>
        </div>
      </section>

      <section id="solution-section" class="py-24 transition-all duration-1000 overflow-hidden relative" :class="userChoice ? 'opacity-100 h-auto translate-y-0' : 'opacity-0 h-0 -translate-y-10 pointer-events-none'">
        <div class="absolute inset-0 bg-gradient-to-b from-blue-50 via-slate-50 to-slate-50 pointer-events-none border-y border-blue-100/50"></div>
        <div class="max-w-4xl mx-auto px-6 text-center relative z-10 scroll-reveal">
          
          <div class="mb-12">
            <h3 v-if="userChoice === 'alone'" class="text-2xl md:text-3xl font-bold text-slate-500 italic leading-relaxed">
              "Sự kiên trì là tốt, nhưng kiên trì đi sai đường thì là thảm họa.<br/> Hãy để các chuyên gia giúp bạn tiết kiệm 80% thời gian tuổi trẻ."
            </h3>
            <h3 v-else-if="userChoice === 'guide'" class="text-2xl md:text-3xl font-bold text-blue-600 italic leading-relaxed">
              "Đứng trên vai người khổng lồ chính là tư duy của những người dẫn đầu.<br/> Bạn đã sẵn sàng để lột xác chưa?"
            </h3>
          </div>

          <div class="bg-white backdrop-blur-md p-8 rounded-[2rem] shadow-2xl shadow-blue-900/5 border border-white max-w-2xl mx-auto mt-16">
            <h4 class="text-xs font-black text-slate-400 uppercase tracking-[0.2em] mb-8">Mô phỏng hành trình sự nghiệp</h4>
            
            <div class="space-y-8">
              <div>
                <div class="flex justify-between text-sm font-bold text-slate-600 mb-3">
                  <span>Tự bơi (Thử việc ➔ Chán ➔ Đổi ngành)</span>
                  <span>Mất 2-3 năm</span>
                </div>
                <div class="w-full bg-slate-100 rounded-full h-3 overflow-hidden flex">
                  <div class="bg-slate-300 w-[70%] h-full"></div>
                  <div class="bg-rose-400 w-[30%] h-full flex items-center justify-center text-[9px] text-white font-bold uppercase">Mông lung</div>
                </div>
              </div>

              <div>
                <div class="flex justify-between text-sm font-bold text-blue-600 mb-3">
                  <span>Có Mentor (Định vị ➔ Chuẩn bị CV ➔ Trúng tuyển)</span>
                  <span>Chỉ 1-3 tháng</span>
                </div>
                <div class="w-full bg-slate-100 rounded-full h-3 overflow-hidden flex">
                  <div class="bg-gradient-to-r from-blue-500 to-cyan-400 w-[35%] h-full relative overflow-hidden">
                    <div class="absolute inset-0 bg-white/40 w-full h-full transform -skew-x-12 animate-[shimmer_2s_infinite]"></div>
                  </div>
                </div>
              </div>
            </div>
          </div>

        </div>
      </section>

      <section class="max-w-6xl mx-auto px-6 py-32" v-show="userChoice">
        <div class="text-center mb-16 scroll-reveal">
          <h2 class="text-3xl md:text-5xl font-black text-slate-900 mb-4">Sự khác biệt của GoalIn Elite</h2>
          <p class="text-slate-500 font-medium text-lg">Chạm vào từng thẻ để khám phá quyền năng của Coaching 1:1.</p>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-6 auto-rows-[280px]">
          
          <div class="md:col-span-2 bg-white rounded-[2.5rem] p-8 relative overflow-hidden group cursor-pointer scroll-reveal shadow-xl shadow-slate-200/40 border border-slate-100">
            <div class="absolute inset-0 p-10 flex flex-col justify-center transition-transform duration-700 group-hover:-translate-y-full">
              <Users class="w-14 h-14 text-blue-600 mb-6" />
              <h3 class="text-3xl font-black text-slate-800 tracking-tight">Mentor là <br/>HR & Chuyên gia đầu ngành</h3>
            </div>
            <div class="absolute inset-0 p-10 bg-blue-600 flex flex-col justify-center translate-y-full transition-transform duration-700 group-hover:translate-y-0">
              <h3 class="text-2xl font-bold text-white mb-3">Không phải lý thuyết suông.</h3>
              <p class="text-blue-50 font-medium text-lg leading-relaxed">
                Người ngồi đối diện bạn là Giám đốc Nhân sự, Tech Lead, Marketing Manager từ các tập đoàn lớn. Họ biết chính xác doanh nghiệp đang tìm kiếm điều gì ở bạn.
              </p>
            </div>
          </div>

          <div class="bg-slate-50 rounded-[2.5rem] p-8 border border-slate-200 relative overflow-hidden group cursor-pointer scroll-reveal delay-100 shadow-sm">
            <div class="absolute inset-0 p-8 flex flex-col justify-center items-center text-center transition-transform duration-700 group-hover:-translate-y-full">
              <FileEdit class="w-12 h-12 text-slate-600 mb-6" />
              <h3 class="text-2xl font-bold text-slate-800">Review CV & <br/>Phỏng vấn giả lập</h3>
            </div>
            <div class="absolute inset-0 p-8 bg-blue-600 flex flex-col justify-center items-center text-center translate-y-full transition-transform duration-700 group-hover:translate-y-0">
              <p class="text-white font-medium">
                Mổ xẻ từng dòng CV, tối ưu Portfolio và tham gia các vòng Mock Interview (phỏng vấn thử) áp lực cao y như thật.
              </p>
            </div>
          </div>

          <div class="bg-blue-50 rounded-[2.5rem] p-8 border border-blue-100 relative overflow-hidden group cursor-pointer scroll-reveal delay-200 shadow-sm">
            <div class="absolute inset-0 p-8 flex flex-col justify-center items-center text-center transition-transform duration-700 group-hover:-translate-y-full">
              <Compass class="w-12 h-12 text-blue-600 mb-6" />
              <h3 class="text-2xl font-bold text-blue-900">Khám phá<br/>năng lực ẩn</h3>
            </div>
            <div class="absolute inset-0 p-8 bg-blue-600 flex flex-col justify-center items-center text-center translate-y-full transition-transform duration-700 group-hover:translate-y-0">
              <p class="text-blue-50 font-medium">
                Dựa trên bài test DISC/Holland và kinh nghiệm thực tế, Mentor sẽ chỉ ra điểm mạnh cốt lõi mà chính bạn cũng chưa nhận ra.
              </p>
            </div>
          </div>

          <div class="md:col-span-2 bg-white rounded-[2.5rem] p-8 border border-slate-100 shadow-xl shadow-slate-200/40 relative overflow-hidden group cursor-pointer scroll-reveal delay-300">
            <div class="absolute inset-0 p-10 flex flex-col justify-center transition-transform duration-700 group-hover:translate-y-full">
               <ShieldCheck class="w-12 h-12 text-emerald-500 mb-6" />
              <h3 class="text-3xl font-black text-slate-800">Minh bạch chất lượng</h3>
            </div>
            <div class="absolute inset-0 p-10 bg-blue-600 flex flex-col justify-center -translate-y-full transition-transform duration-700 group-hover:translate-y-0">
              <h3 class="text-2xl font-bold text-white mb-2">Quyền quyết định nằm ở bạn.</h3>
              <p class="text-blue-50 font-medium text-lg leading-relaxed">
                Mọi đánh giá (Rating) từ những ứng viên đã đậu phỏng vấn nhờ Mentor đều được công khai. Tiền của bạn, bạn có quyền khắt khe chọn người xứng đáng.
              </p>
            </div>
          </div>

        </div>
      </section>

      <section class="max-w-5xl mx-auto px-6 py-20" v-show="userChoice">
        <div class="text-center mb-32 scroll-reveal">
          <h2 class="text-4xl md:text-5xl font-black text-slate-900">Quy trình làm việc</h2>
          <p class="text-xl text-slate-500 mt-4 font-medium">4 bước chuẩn hóa để chạm tới công việc mơ ước.</p>
        </div>

        <div class="relative pb-20">
          <div class="absolute left-6 md:left-1/2 top-0 bottom-0 w-1 md:-ml-[2px] bg-slate-200 rounded-full overflow-hidden">
            <div id="timeline-progress" class="absolute top-0 left-0 w-full bg-gradient-to-b from-blue-400 to-blue-600 h-0 transition-all duration-300"></div>
          </div>
          
          <div class="space-y-24 md:space-y-32">
            <div v-for="(step, index) in steps" :key="index" 
                 class="timeline-item relative flex flex-col md:flex-row items-start md:items-center justify-between group"
                 :class="index % 2 === 0 ? 'md:flex-row' : 'md:flex-row-reverse'">
              
              <div class="absolute left-6 md:left-1/2 md:-translate-x-1/2 flex items-center justify-center w-14 h-14 rounded-full bg-white border-4 border-slate-200 text-slate-400 font-black shadow-sm z-10 transition-colors duration-500 node-indicator">
                {{ index + 1 }}
              </div>

              <div class="w-full md:w-[45%] pl-20 md:pl-0 content-card opacity-0 transition-all duration-700 ease-out"
                   :class="index % 2 === 0 ? 'translate-x-[-50px]' : 'translate-x-[50px]'">
                <div class="p-8 md:p-10 rounded-[2.5rem] bg-white border border-slate-100 shadow-xl shadow-slate-200/50 hover:shadow-2xl hover:shadow-blue-100 transition-all">
                  <div class="w-12 h-12 bg-blue-50 rounded-2xl flex items-center justify-center text-blue-600 mb-6 border border-blue-100">
                    <component :is="step.icon" class="w-6 h-6" />
                  </div>
                  <h4 class="text-2xl font-bold text-slate-900 mb-4">{{ step.title }}</h4>
                  <p class="text-slate-600 text-lg leading-relaxed font-medium">{{ step.desc }}</p>
                </div>
              </div>

            </div>
          </div>

        </div>
      </section>

      <section class="max-w-4xl mx-auto px-6 py-32" v-show="userChoice">
        <div class="relative rounded-[3rem] p-1 focus-ring-animation scroll-reveal shadow-2xl shadow-blue-900/10">
          <div class="absolute inset-0 rounded-[3rem] bg-[conic-gradient(from_0deg,transparent_0_340deg,rgba(37,99,235,0.4)_360deg)] animate-spin-slow"></div>
          
          <div class="bg-white rounded-[2.8rem] p-12 md:p-20 text-center relative z-10 overflow-hidden border border-white">
            <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[120%] h-[120%] bg-blue-50/50 rounded-full blur-[80px] pointer-events-none"></div>

            <div class="relative z-20">
              <h2 class="text-4xl md:text-6xl font-black mb-6 tracking-tight text-slate-900">Sẵn sàng vẽ lại <br/>bản đồ sự nghiệp?</h2>
              <p class="text-xl text-slate-500 mb-12 font-medium max-w-xl mx-auto">Đừng để sự nghiệp của bạn trôi dạt vô định. Hãy để chuyên gia chắp cánh cho bạn.</p>
              
              <button 
                @click="$router.push('/contact')" 
                class="group bg-blue-600 text-white font-extrabold text-lg py-5 px-12 rounded-full hover:bg-blue-700 hover:shadow-[0_10px_30px_rgba(37,99,235,0.3)] active:scale-95 transition-all duration-300 flex items-center justify-center gap-3 mx-auto uppercase tracking-wide"
              >
                Gặp gỡ Mentor của bạn
                <ArrowRight class="w-6 h-6 group-hover:translate-x-2 transition-transform" />
              </button>
            </div>
          </div>
        </div>
      </section>

    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { 
  Sparkles, Compass, CheckCircle2, Trophy, User, 
  Target, LineChart, Search, MessageCircle, 
  MonitorPlay, ShieldCheck, ArrowRight, FileEdit, Users
} from 'lucide-vue-next';

const router = useRouter();
const userChoice = ref<'alone' | 'guide' | null>(null);

const handleChoice = async (choice: 'alone' | 'guide') => {
  userChoice.value = choice;
  await nextTick();
  setTimeout(() => {
    document.getElementById('solution-section')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    initObservers();
  }, 100);
};

const steps = [
  { icon: Search, title: "Lọc Mentor theo Ngành", desc: "Marketing, IT, Tài chính hay HR? Dễ dàng xem hồ sơ, kinh nghiệm thực chiến và các công ty họ từng làm việc để chọn ra Mentor phù hợp nhất." },
  { icon: FileEdit, title: "Gửi CV & Kết nối", desc: "Nhắn tin trực tiếp và gửi trước CV/Portfolio của bạn. Chuyên gia sẽ xem qua và chốt xem họ có thể giúp bạn lột xác được không." },
  { icon: MonitorPlay, title: "Khởi tạo Không gian 1:1", desc: "Sau khi chốt mục tiêu, hệ thống sẽ mở một Workspace bảo mật riêng biệt. Đây là nơi bạn và Mentor sẽ trao đổi tài liệu và lên lịch họp." },
  { icon: ShieldCheck, title: "Bắt đầu Khai vấn", desc: "Thanh toán an toàn qua hệ thống. Bật Google Meet lên, đối mặt với chuyên gia và bắt đầu quá trình gỡ rối sự nghiệp của bạn!" }
];

let revealObserver: IntersectionObserver;

const initObservers = () => {
  if (revealObserver) revealObserver.disconnect();
  revealObserver = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('opacity-100', 'translate-y-0');
        entry.target.classList.remove('opacity-0', 'translate-y-10');
      }
    });
  }, { threshold: 0.15 });

  document.querySelectorAll('.scroll-reveal').forEach(el => {
    el.classList.add('transition-all', 'duration-1000', 'opacity-0', 'translate-y-10');
    revealObserver.observe(el);
  });

  const timelineObserver = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const card = entry.target.querySelector('.content-card');
        if (card) {
          card.classList.remove('opacity-0', 'translate-x-[-50px]', 'translate-x-[50px]');
          card.classList.add('opacity-100', 'translate-x-0');
        }
        
        const node = entry.target.querySelector('.node-indicator');
        if (node) {
          node.classList.remove('bg-white', 'border-slate-200', 'text-slate-400');
          node.classList.add('bg-blue-600', 'border-blue-200', 'text-white', 'shadow-[0_0_20px_rgba(59,130,246,0.4)]');
        }
      }
    });
  }, { rootMargin: "-20% 0px -20% 0px" });

  document.querySelectorAll('.timeline-item').forEach(el => timelineObserver.observe(el));

  window.addEventListener('scroll', () => {
    if (!userChoice.value) return;
    const windowHeight = window.innerHeight;
    const timelineProgress = document.getElementById('timeline-progress');
    
    if (timelineProgress) {
      const parentRect = timelineProgress.parentElement?.getBoundingClientRect();
      if (parentRect && parentRect.top < windowHeight / 2) {
        let heightPercentage = Math.abs(parentRect.top - windowHeight / 2) / parentRect.height * 100;
        heightPercentage = Math.min(Math.max(heightPercentage, 0), 100);
        timelineProgress.style.height = `${heightPercentage}%`;
      }
    }
  });
};

onMounted(() => {});
</script>

<style scoped>
@keyframes slideUpFade {
  0% { opacity: 0; transform: translateY(60px); filter: blur(8px); }
  100% { opacity: 1; transform: translateY(0); filter: blur(0px); }
}
.animate-slide-up-1 { animation: slideUpFade 1s cubic-bezier(0.16, 1, 0.3, 1) forwards 0.1s; opacity: 0; }
.animate-slide-up-2 { animation: slideUpFade 1s cubic-bezier(0.16, 1, 0.3, 1) forwards 0.3s; opacity: 0; }
.animate-slide-up-3 { animation: slideUpFade 1s cubic-bezier(0.16, 1, 0.3, 1) forwards 0.5s; opacity: 0; }
.animate-slide-up-4 { animation: slideUpFade 1s cubic-bezier(0.16, 1, 0.3, 1) forwards 0.8s; opacity: 0; }

@keyframes fadeInDelayed {
  0% { opacity: 0; }
  100% { opacity: 1; }
}
.animate-fade-in-delayed { animation: fadeInDelayed 1s ease forwards 1.2s; opacity: 0; }

.animate-pulse-slow { animation: pulse 6s cubic-bezier(0.4, 0, 0.6, 1) infinite; }
.animation-delay-2000 { animation-delay: 2s; }
.animate-spin-slow { animation: spin 4s linear infinite; }

@keyframes shimmer {
  0% { transform: translateX(-100%) skewX(-12deg); }
  100% { transform: translateX(400%) skewX(-12deg); }
}

.focus-ring-animation {
  position: relative;
}
.focus-ring-animation::before {
  content: '';
  position: absolute;
  inset: -2px;
  border-radius: 3.1rem;
  background: conic-gradient(from 0deg, transparent 0 340deg, rgba(37,99,235,0.3) 360deg);
  animation: spin 3s linear infinite;
  z-index: 0;
}
</style>