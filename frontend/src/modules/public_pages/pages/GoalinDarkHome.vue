<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { ElIcon } from 'element-plus';
import { 
  Promotion, Compass, DataLine, Lock, UserFilled, CirclePlus, Right
} from '@element-plus/icons-vue';

const router = useRouter();

// ==============================================================
// 0. LOGIC ĐIỀU KHIỂN INTRO THÔNG MINH (CHUẨN SPA)
// ==============================================================
const isFirstPageLoad = window.history.state?.back === null || window.history.state?.back === undefined;
const hasPlayedInSession = (window as any).__homeIntroPlayed === true;
const shouldPlayIntro = isFirstPageLoad && !hasPlayedInSession;

const showIntro = ref(shouldPlayIntro); 
const flyActive = ref(false);

// --- 1. Timer & Slideshow Logic (Section Lock-seat) ---
const timeRemaining = ref(50); // Bắt đầu ở 50 giây
const hasTimerExpiredOnce = ref(false); 
let timerInterval: ReturnType<typeof setInterval>;
let slideInterval: ReturnType<typeof setInterval>;

const currentSlide = ref(0);
const slideshowImages = [
  '/src/assets/images/about/hero-bg.png',
  '/src/assets/images/about/HopGoalin.png',
  '/src/assets/images/about/Cuochop.png'
];

const formattedTime = () => {
  const m = Math.floor(timeRemaining.value / 60).toString().padStart(2, '0');
  const s = (timeRemaining.value % 60).toString().padStart(2, '0');
  return `${m}:${s}`;
};

const startSlideshow = () => {
  slideInterval = setInterval(() => {
    currentSlide.value = (currentSlide.value + 1) % slideshowImages.length;
  }, 2000); 
};

// --- 2. Observer Logic cho Scroll Reveal & Custom Animations ---
const observer = ref<IntersectionObserver | null>(null);

const initObserver = () => {
  observer.value = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        // Áp dụng animation tùy chỉnh dựa trên class target
        if (entry.target.classList.contains('wipe-target')) {
          entry.target.classList.add('animate-wipe');
        } else if (entry.target.classList.contains('pop-target')) {
          entry.target.classList.add('animate-pop');
        } else {
          entry.target.classList.add('animate-reveal-in');
        }
        observer.value?.unobserve(entry.target);
      }
    });
  }, { threshold: 0.1, rootMargin: '0px 0px -50px 0px' });

  // Quan sát tất cả các target
  document.querySelectorAll('.scroll-hidden, .wipe-target, .pop-target').forEach((el) => {
    observer.value?.observe(el);
  });
};

onMounted(() => {
  // 🌟 FIX SCROLL JUMP BUG: Ngăn trình duyệt tự động khôi phục vị trí cuộn cũ
  if ('scrollRestoration' in history) {
    history.scrollRestoration = 'manual';
  }

  // --- KỊCH BẢN BỎ QUA INTRO (Từ trang khác tới hoặc Back lại) ---
  if (!shouldPlayIntro) {
    document.body.style.overflow = 'auto'; // Đảm bảo không bị khóa cuộn
    window.scrollTo({ top: 0, behavior: 'instant' });
    nextTick(() => {
      initObserver();
    });
  } 
  // --- KỊCH BẢN CHẠY INTRO (F5 hoặc load thẳng URL) ---
  else {
    (window as any).__homeIntroPlayed = true; // Lưu cờ vào RAM
    
    document.body.style.overflow = 'hidden'; // Khóa cuộn màn hình
    window.scrollTo({ top: 0, behavior: 'instant' });

    // Intro Sequence (1.2s total)
    setTimeout(() => {
      flyActive.value = true; // Chữ bắt đầu bay
    }, 400);

    setTimeout(() => {
      showIntro.value = false;
      document.body.style.overflow = 'auto'; // Mở khóa cuộn
      
      nextTick(() => {
        window.scrollTo({ top: 0, behavior: 'instant' }); 
        initObserver(); 
      });
    }, 1200); 
  }

  // --- 3. Timer Logic (Luôn chạy bất kể có intro hay không) ---
  timerInterval = setInterval(() => {
    if (timeRemaining.value > 0) {
      timeRemaining.value--;
    } else {
      if (!hasTimerExpiredOnce.value) {
        hasTimerExpiredOnce.value = true;
        startSlideshow(); 
      }
      timeRemaining.value = 50; 
    }
  }, 1000);
});

onUnmounted(() => {
  clearInterval(timerInterval);
  if (slideInterval) clearInterval(slideInterval);
  observer.value?.disconnect();
  document.body.style.overflow = 'auto'; 
});

// --- 4. Mock Data Instructors & Roadmap ---
// 1. IMPORT HÌNH ẢNH TRỰC TIẾP VÀO BIẾN
import imgLec1 from '@/assets/images/home/lecturer-1.png';
import imgLec2 from '@/assets/images/home/lecturer-2.png';
import imgLec3 from '@/assets/images/home/lecturer-3.png';
import imgLec4 from '@/assets/images/home/lecturer-4.png';
import imgLec5 from '@/assets/images/home/lecturer-5.png';
import imgLec6 from '@/assets/images/home/lecturer-6.png';
import imgLec7 from '@/assets/images/home/lecturer-7.png';
import imgLec8 from '@/assets/images/home/lecturer-8.png';
import imgRoad1 from '@/assets/images/roadmap-1.png';
import imgRoad2 from '@/assets/images/roadmap-2.png';
import imgRoad4 from '@/assets/images/roadmap-4.png';

interface Instructor {
  name: string;
  role: string;
  img: string;
  quote: string;
  description: string;
  rating: number;
}

// 2. SỬ DỤNG BIẾN ẢNH VỪA IMPORT VÀO MẢNG DỮ LIỆU
const baseInstructors : Instructor[] = [
  { 
    name: 'Tiến sĩ Alex Nova', 
    role: 'Chiến Lược Gia Sự Nghiệp', 
    img: imgLec1, 
    quote: '"Thành công không đến từ may mắn, nó đến từ việc bạn chuẩn bị sẵn sàng cho những cơ hội."',
    description: 'Tiến sĩ Alex Nova là chuyên gia hàng đầu trong lĩnh vực hoạch định và xây dựng chiến lược phát triển sự nghiệp cá nhân. Với hơn 15 năm kinh nghiệm, cô chuyên giúp các chuyên gia trẻ và quản lý cấp trung vượt qua giai đoạn chững lại trong công việc. Bằng cách phân tích chuyên sâu xu hướng thị trường, cô thiết kế các lộ trình thăng tiến mang tính cá nhân hóa cao. Sự hướng dẫn của cô chính là kim chỉ nam giúp học viên nắm bắt cơ hội và xây dựng thương hiệu cá nhân xuất sắc.',
    rating: 5.0
  },
  { 
    name: 'Sarah Jin', 
    role: 'Chuyên Gia Đào Tạo DISC', 
    img: imgLec2, 
    quote: '"Thấu hiểu bản thân là bước đầu tiên để làm chủ mọi kỹ năng giao tiếp và lãnh đạo đội nhóm."',
    description: 'Sarah Jin nổi tiếng với khả năng giải mã hành vi con người thông qua hệ thống đánh giá tính cách DISC chuyên sâu. Lĩnh vực chuyên môn của cô tập trung vào việc cải thiện kỹ năng giao tiếp, giải quyết xung đột và xây dựng đội ngũ hiệu suất cao. Cô giúp các nhà lãnh đạo nhận diện chính xác phong cách làm việc của từng cá nhân để áp dụng phương pháp quản lý thấu cảm. Thông qua các khóa huấn luyện thực chiến, học viên sẽ nhanh chóng làm chủ nghệ thuật giao tiếp và bứt phá năng lực lãnh đạo.',
    rating: 4.5
  },
  { 
    name: 'Marcus Cole', 
    role: 'Cố Vấn Cấp Cao', 
    img: imgLec3, 
    quote: '"Sự nghiệp của bạn là một cuộc chạy marathon. Hãy trang bị đúng hướng để không bị kiệt sức."',
    description: 'Marcus Cole mang đến bề dày kinh nghiệm trong việc định hướng tư duy chiến lược cho giới tinh hoa doanh nghiệp. Chuyên ngành của ông tập trung vào phát triển năng lực quản trị rủi ro và rèn luyện sự bền bỉ trong môi trường làm việc áp lực cao. Ông giúp các cá nhân nhận diện điểm mù trong tư duy, đồng thời cung cấp giải pháp duy trì sự cân bằng giữa công việc và cuộc sống. Phương pháp tiếp cận của Marcus giúp học viên giữ vững nhiệt huyết để chinh phục chặng đường dài hạn của sự nghiệp.',
    rating: 5.0
  },
  { 
    name: 'Emily Tran', 
    role: 'Chuyên Gia Phát Triển Năng Lực', 
    img: imgLec4, 
    quote: '"Năng lực không phải là thứ bạn có, mà là thứ bạn liên tục phát triển."',
    description: 'Emily Tran dành toàn tâm huyết để nghiên cứu và ứng dụng các phương pháp tối ưu hóa năng lực tiềm ẩn của con người. Chuyên môn của cô xoay quanh việc thiết kế các khung chương trình học tập liên tục và nâng cao kỹ năng (upskilling) trong thời đại số. Cô giúp học viên phá vỡ giới hạn bản thân thông qua các bài tập thực hành vượt ngưỡng an toàn và đánh giá năng lực định kỳ. Dưới sự dẫn dắt của cô, hàng ngàn người đã tìm thấy động lực để không ngừng nâng cấp bộ kỹ năng chuyên môn mỗi ngày.',
    rating: 4.5
  },
  { 
    name: 'David Lee', 
    role: 'Nhà Tâm Lý Học Công Nghiệp', 
    img: imgLec5, 
    quote: '"Môi trường làm việc phù hợp sẽ giúp bạn phát huy tối đa tiềm năng của mình."',
    description: 'David Lee chuyên nghiên cứu sự tương tác phức tạp giữa tâm lý con người và hệ sinh thái môi trường làm việc tại doanh nghiệp. Ông đi sâu vào phân tích mức độ phù hợp giữa tính cách cá nhân và văn hóa công ty, từ đó giảm thiểu tình trạng kiệt sức (burnout). David cung cấp những công cụ tâm lý học hữu ích để đối phó với áp lực, căng thẳng và sự cạnh tranh nơi công sở. Thông qua sự tư vấn của ông, học viên sẽ dễ dàng kiến tạo không gian làm việc lý tưởng để bung tỏa năng lượng tích cực.',
    rating: 4.5
  },
  { 
    name: 'Sophia Kim', 
    role: 'Chuyên Gia Định Hướng Nghề Nghiệp', 
    img: imgLec6, 
    quote: '"Định hướng đúng đắn sẽ giúp bạn không chỉ thành công mà còn hạnh phúc trong sự nghiệp."',
    description: 'Sophia Kim là người đồng hành đáng tin cậy cho những ai đang đứng trước ngã rẽ sự nghiệp hoặc cảm thấy mất phương hướng. Chuyên môn của cô tập trung vào việc khai vấn (coaching), giúp cá nhân khám phá lại đam mê cốt lõi và giá trị sống đích thực. Cô hỗ trợ thiết kế các bước chuyển đổi nghề nghiệp an toàn, từ đánh giá kỹ năng chuyển đổi đến chiến lược tái định vị bản thân. Sophia đặc biệt chú trọng đến chỉ số hạnh phúc, đảm bảo mỗi bước đi đều mang lại sự thỏa mãn và ý nghĩa trọn vẹn.',
    rating: 5.0
  },
  { 
    name: 'James Park', 
    role: 'Chuyên Gia Phân Tích Dữ Liệu', 
    img: imgLec7, 
    quote: '"Dữ liệu là ngôn ngữ của tương lai. Biết cách đọc nó sẽ giúp bạn dẫn đầu trong mọi lĩnh vực."',
    description: 'James Park mang đến lăng kính mới về cách dữ liệu định hình lại mọi khía cạnh của bức tranh nghề nghiệp hiện đại. Chuyên ngành của ông tập trung vào việc "bình dân hóa" dữ liệu, huấn luyện tư duy phân tích để bất kỳ ai cũng có thể đọc hiểu và ứng dụng. Ông giúp học viên đưa ra quyết định dựa trên số liệu thực tế (data-driven), thay vì cảm tính. Sự hướng dẫn của James là chìa khóa để người lao động biết cách thu thập, trực quan hóa insight và dẫn đầu trong kỷ nguyên chuyển đổi số.',
    rating: 4.5
  },
  { 
    name: 'Linda Chen', 
    role: 'Chuyên Gia Phát Triển Kỹ Năng Mềm', 
    img: imgLec8, 
    quote: '"Kỹ năng mềm là cầu nối giữa kiến thức và thành công thực sự trong sự nghiệp."',
    description: 'Linda Chen tập trung đào tạo mảnh ghép quan trọng nhưng thường bị bỏ quên: trí tuệ cảm xúc (EQ) và bộ kỹ năng mềm cốt lõi. Chuyên ngành của cô bao phủ từ kỹ năng thuyết trình truyền cảm hứng, đàm phán thuyết phục đến sự thích ứng linh hoạt trong công việc. Cô thiết kế các kịch bản mô phỏng thực tế tại công sở, giúp người học cọ xát và rèn luyện phản xạ xử lý tình huống khéo léo. Các khóa học của Linda luôn mang tính tương tác cao, đem lại sự chuyển biến rõ rệt về phong thái làm việc chuyên nghiệp.',
    rating: 5.0
  }
];

const marqueeInstructors = [...baseInstructors, ...baseInstructors, ...baseInstructors];
// 4. Logic quản lý Popup (Modal)
const selectedInstructor = ref<Instructor | null>(null);

const openModal = (instructor: Instructor) => {
  selectedInstructor.value = instructor;
  document.body.style.overflow = 'hidden'; // Khóa cuộn trang khi mở popup
};

const closeModal = () => {
  selectedInstructor.value = null;
  document.body.style.overflow = 'auto'; // Mở lại cuộn trang
};

const roadmapSteps = [
  { title: 'Khám Phá Tính Cách Cốt Lõi', img: imgRoad1 },
  { title: 'Định Vị Ngành Nghề Phù Hợp', img: imgRoad2 },
  { title: 'Tăng Tốc Phát Triển Năng Lực', img: imgRoad4 }
];
</script>

<template>
  <div class="page-wrapper">

  <transition name="fade">
    <div v-if="showIntro" class="fixed inset-0 z-[9999] bg-slate-50 flex flex-col items-center justify-center overflow-hidden">
      <div class="flex flex-col items-center justify-center" :class="{ 'fly-active': flyActive }">
        <img src="@/assets/images/about/Logo.png" alt="Goalin Logo" class="w-56 md:w-80 h-auto mb-12 intro-logo drop-shadow-[0_10px_30px_rgba(0,0,0,0.15)]" />
        
        <div class="flex gap-3 md:gap-4 text-7xl md:text-9xl font-black tracking-widest uppercase">
          <span class="fly-letter l-g text-3d-cyan">G</span>
          <span class="fly-letter l-o text-3d-orange">O</span>
          <span class="fly-letter l-a text-3d-blue">A</span>
          <span class="fly-letter l-l text-3d-purple">L</span>
          <span class="fly-letter l-i text-3d-green">I</span>
          <span class="fly-letter l-n text-3d-red">N</span>
        </div>
      </div>
    </div>
  </transition>

  <div 
    class="bg-slate-50 min-h-screen text-slate-700 font-sans overflow-x-hidden selection:bg-cyan-500 selection:text-white transition-opacity duration-800"
    :class="{ 'opacity-0 h-screen overflow-hidden': showIntro, 'opacity-100': !showIntro }"
  >
    <div class="fixed top-0 left-[-10%] w-[50vw] h-[50vw] bg-cyan-400/20 rounded-full blur-[150px] pointer-events-none z-0 transform-gpu"></div>
    <div class="fixed bottom-1/2 right-[-10%] w-[40vw] h-[40vw] bg-orange-400/20 rounded-full blur-[150px] pointer-events-none z-0 transform-gpu"></div>
    <div class="fixed bottom-0 left-1/4 w-[60vw] h-[40vw] bg-blue-400/15 rounded-full blur-[150px] pointer-events-none z-0 transform-gpu"></div>

    <section class="relative min-h-[100vh] flex items-center justify-center pt-20 z-10 overflow-hidden bg-gradient-to-b from-transparent to-cyan-100">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[2%] z-0" style="--fill-color: rgba(6, 182, 212, 0.08); --stroke-color: rgba(6, 182, 212, 0.25);">G</div>
      
      <div class="container mx-auto px-6 relative z-10">
        <div class="absolute top-10 left-10 md:left-20 w-56 p-4 rounded-2xl bg-white/80 backdrop-blur-xl shadow-[0_15px_40px_rgba(6,182,212,0.15)] wipe-target hidden md:block">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-cyan-100 flex items-center justify-center text-cyan-600"><el-icon><CirclePlus/></el-icon></div>
            <div>
              <p class="text-xs text-slate-500 font-bold uppercase tracking-wider">Tăng Trưởng</p>
              <p class="text-lg font-black text-slate-800">98% Thành Công</p>
            </div>
          </div>
        </div>

        <div class="absolute bottom-10 right-10 md:right-20 w-56 p-4 rounded-2xl bg-white/80 backdrop-blur-xl shadow-[0_15px_40px_rgba(249,115,22,0.15)] wipe-target hidden md:block" style="animation-delay: 0.3s;">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-orange-100 flex items-center justify-center text-orange-600"><el-icon><Promotion/></el-icon></div>
            <div>
              <p class="text-xs text-slate-500 font-bold uppercase tracking-wider">Cộng Đồng</p>
              <p class="text-lg font-black text-slate-800">5,000+ Học Viên</p>
            </div>
          </div>
        </div>

        <div class="text-center max-w-5xl mx-auto scroll-hidden">
          <h2 class="text-cyan-600 font-black tracking-[0.3em] uppercase text-sm md:text-base mb-6 drop-shadow-[0_0_10px_rgba(6,182,212,0.3)]">
            [GROWTH] Khởi Nguồn Phát Triển
          </h2>
          <h1 class="text-5xl md:text-7xl lg:text-[6.5rem] font-black text-slate-800 leading-tight tracking-tighter mb-8">
            Khai Phá <br/>
            <span class="text-transparent bg-clip-text bg-gradient-to-r from-cyan-500 via-blue-600 to-orange-500 animate-gradient-x drop-shadow-sm">
              Đỉnh Cao Sự Nghiệp
            </span>
          </h1>
          <p class="text-lg md:text-2xl text-slate-600 font-medium max-w-3xl mx-auto mb-12">
            Bước vào kỷ nguyên thấu hiểu bản thân. Hệ thống dữ liệu phân tích chuyên sâu, được thiết kế riêng cho những nhà kiến tạo tương lai.
          </p>
          <button @click="router.push('/goalin-journey')" class="group relative inline-flex items-center justify-center px-8 py-4 font-black text-white transition-all duration-300 bg-cyan-500 shadow-[0_10px_30px_rgba(6,182,212,0.4)] rounded-full hover:scale-105 hover:bg-cyan-400">
            <span class="relative flex items-center gap-2 text-lg">Bắt Đầu Hành Trình <el-icon class="group-hover:translate-x-1 transition-transform"><Right/></el-icon></span>
          </button>
        </div>
      </div>
    </section>

    <section class="py-20 relative z-10 overflow-hidden bg-gradient-to-b from-cyan-100 via-white to-orange-100">
      <div class="giant-letter absolute top-1/2 right-[-10%] md:right-[5%] z-0" style="--fill-color: rgba(249, 115, 22, 0.08); --stroke-color: rgba(249, 115, 22, 0.25);">O</div>

      <div class="container mx-auto px-6 relative z-10">
        <div class="text-center mb-20 scroll-hidden">
          <h2 class="text-orange-600 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(249,115,22,0.3)]">[ORIENTATION] Định Hướng</h2>
          <h3 class="text-4xl md:text-5xl font-black text-slate-800">Lộ Trình Cá Nhân Hóa</h3>
        </div>

        <div class="max-w-4xl mx-auto relative">
          <div class="absolute left-[27px] md:left-1/2 top-0 bottom-0 w-1 bg-gradient-to-b from-cyan-400 via-orange-400 to-purple-400 md:-translate-x-1/2 rounded-full shadow-[0_0_20px_rgba(249,115,22,0.4)]"></div>

          <div class="relative flex flex-col gap-16 md:gap-24">
            <div 
              v-for="(step, index) in roadmapSteps" 
              :key="index" 
              class="flex flex-col items-center gap-8 md:gap-16 pop-target group"
              :class="index % 2 === 0 ? 'md:flex-row' : 'md:flex-row-reverse'"
            >
              <div class="md:w-1/2 flex w-full pl-20 md:pl-0" :class="index % 2 === 0 ? 'justify-end' : 'justify-start'">
                <div class="bg-white p-6 md:p-8 rounded-2xl shadow-[0_15px_40px_rgba(0,0,0,0.06)] w-full transition-all duration-500 hover:-translate-y-2 hover:shadow-[0_20px_50px_rgba(249,115,22,0.15)] text-left" :class="index % 2 === 0 ? 'md:text-right' : 'md:text-left'">
                  <h4 class="text-xl font-black text-slate-800 mb-2">Giai đoạn 0{{ index + 1 }}</h4>
                  <p class="text-slate-600 font-medium">{{ step.title }}</p>
                </div>
              </div>
              
              <div class="absolute left-0 md:left-1/2 w-14 h-14 bg-white rounded-full border-[5px] border-orange-400 md:-translate-x-1/2 flex items-center justify-center shadow-[0_0_25px_rgba(249,115,22,0.4)] z-10 group-hover:scale-125 transition-transform duration-300">
                <div class="w-4 h-4 bg-orange-600 rounded-full animate-ping"></div>
              </div>

              <div class="md:w-1/2 w-full flex pl-20 md:pl-0" :class="index % 2 === 0 ? 'justify-start' : 'justify-end'">
                <img :src="step.img" alt="Roadmap placeholder" class="w-full max-w-[280px] h-auto object-cover rounded-2xl shadow-lg border border-slate-100 hidden md:block bg-slate-100" />
              </div> 
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="py-20 relative z-10 overflow-hidden bg-gradient-to-b from-orange-100 via-blue-100/60 to-blue-100">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[2%] z-0" style="--fill-color: rgba(59, 130, 246, 0.08); --stroke-color: rgba(59, 130, 246, 0.25);">A</div>

      <div class="container mx-auto px-6 relative z-10">
        <div class="flex flex-col lg:flex-row items-center gap-16">
          <div class="lg:w-1/2 scroll-hidden">
            <h2 class="text-blue-600 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(59,130,246,0.3)]">[ASSESSMENT] Đánh Giá</h2>
            <h3 class="text-4xl md:text-5xl font-black text-slate-800 mb-6">BÀI TEST TÍNH CÁCH</h3>
            <p class="text-lg text-slate-700 leading-relaxed mb-8">
              Trải nghiệm mô hình DISC ở một tầm cao mới. Thuật toán độc quyền của chúng tôi phân tích câu trả lời của bạn thành một ma trận tâm lý đa chiều, trực quan và chính xác.
            </p>
            <ul class="space-y-4">
              <li class="flex items-center gap-4 text-slate-800 font-bold"><div class="w-3 h-3 rounded-full bg-blue-500 shadow-[0_0_15px_rgba(59,130,246,0.8)]"></div> Phân tích dữ liệu Thời gian thực</li>
              <li class="flex items-center gap-4 text-slate-800 font-bold"><div class="w-3 h-3 rounded-full bg-red-500 shadow-[0_0_15px_rgba(239,68,68,0.8)]"></div> Mô phỏng Môi trường Dự đoán</li>
            </ul>
          </div>
          
          <div class="lg:w-1/2 w-full scroll-hidden">
            <div class="relative w-full aspect-square max-w-lg mx-auto rounded-full bg-white/40 backdrop-blur-3xl border border-white/60 p-6 shadow-[0_0_60px_rgba(59,130,246,0.2)] flex items-center justify-center overflow-hidden transform-gpu">
              <div class="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')] opacity-[0.05]"></div>
              
              <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 z-30 flex items-center justify-center w-28 h-28 rounded-full bg-white shadow-2xl">
                 <img src="@/assets/images/about/Logo.png" alt="Goalin Center Logo" class="w-20 h-auto" />
              </div>

              <div class="wheel-spin relative w-72 h-72 md:w-96 md:h-96 border-2 border-blue-200/50 rounded-full flex items-center justify-center shadow-inner z-20">
                
                <div class="absolute top-0 left-1/2 -translate-x-1/2 -translate-y-1/2 flex items-center justify-center">
                    <div class="letter-counter-spin w-16 h-16 bg-red-500 rounded-full flex items-center justify-center shadow-[0_15px_30px_rgba(239,68,68,0.7)] text-white font-black text-2xl" title="Thống trị">D</div>
                </div>

                <div class="absolute top-1/2 right-0 translate-x-1/2 -translate-y-1/2 flex items-center justify-center">
                    <div class="letter-counter-spin w-16 h-16 bg-yellow-500 rounded-full flex items-center justify-center shadow-[0_15px_30px_rgba(234,179,8,0.7)] text-white font-black text-2xl" title="Ảnh hưởng">I</div>
                </div>

                <div class="absolute bottom-0 left-1/2 -translate-x-1/2 translate-y-1/2 flex items-center justify-center">
                    <div class="letter-counter-spin w-16 h-16 bg-green-500 rounded-full flex items-center justify-center shadow-[0_15px_30px_rgba(34,197,94,0.7)] text-white font-black text-2xl" title="Kiên định">S</div>
                </div>

                <div class="absolute top-1/2 left-0 -translate-x-1/2 -translate-y-1/2 flex items-center justify-center">
                    <div class="letter-counter-spin w-16 h-16 bg-blue-500 rounded-full flex items-center justify-center shadow-[0_15px_30px_rgba(59,130,246,0.7)] text-white font-black text-2xl" title="Tuân thủ">C</div>
                </div>
                
                <div class="w-full h-full absolute inset-0 border-4 border-blue-400/40 rounded-full scale-50 shadow-[0_0_40px_rgba(59,130,246,0.3)]"></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="py-20 relative z-10 overflow-hidden bg-gradient-to-b from-blue-100 via-purple-100/60 to-purple-100">
      <div class="giant-letter absolute top-1/2 right-[-10%] md:right-[5%] z-0" style="--fill-color: rgba(168, 85, 247, 0.08); --stroke-color: rgba(168, 85, 247, 0.25);">L</div>

      <div class="container mx-auto px-6 scroll-hidden relative z-10">
        <div class="text-center mb-16">
          <h2 class="text-purple-600 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(168,85,247,0.3)]">[LOCK-SEAT] Cơ Hội Duy Nhất</h2>
          <h3 class="text-4xl md:text-5xl font-black text-slate-800">Bảo Đảm Quyền Lợi Của Bạn</h3>
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 gap-12 items-stretch w-full max-w-6xl mx-auto">
          
          <div class="flex flex-col justify-center space-y-10">
            <div class="space-y-6">
              
              <div class="flex gap-5 items-start">
                <div class="flex-shrink-0 flex items-center justify-center w-11 h-11 rounded-xl bg-gradient-to-br from-blue-50 to-blue-100/50 border border-blue-200/50 text-blue-600 shadow-[0_2px_10px_rgba(59,130,246,0.1)]">
                  <svg xmlns="http://www.w3.org/2000/svg" class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                    <polyline points="22 4 12 14.01 9 11.01"></polyline>
                  </svg>
                </div>
                <div>
                  <h5 class="font-bold text-slate-800 text-lg mb-1">Giữ Nguyên Mức Giá Ưu Đãi</h5>
                  <p class="text-slate-600 text-sm leading-relaxed">Khóa học phí hiện tại, miễn nhiễm với mọi đợt tăng giá trong tương lai khi hệ thống cập nhật.</p>
                </div>
              </div>

              <div class="flex gap-5 items-start">
                <div class="flex-shrink-0 flex items-center justify-center w-11 h-11 rounded-xl bg-gradient-to-br from-purple-50 to-purple-100/50 border border-purple-200/50 text-purple-600 shadow-[0_2px_10px_rgba(168,85,247,0.1)]">
                  <svg xmlns="http://www.w3.org/2000/svg" class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
                    <path d="m9 12 2 2 4-4"></path>
                  </svg>
                </div>
                <div>
                  <h5 class="font-bold text-slate-800 text-lg mb-1">Đảm Bảo 100% Suất Tham Gia</h5>
                  <p class="text-slate-600 text-sm leading-relaxed">Lớp học giới hạn số lượng. Giữ chỗ ngay để không bỏ lỡ cơ hội khi danh sách đăng ký đầy.</p>
                </div>
              </div>

              <div class="flex gap-5 items-start">
                <div class="flex-shrink-0 flex items-center justify-center w-11 h-11 rounded-xl bg-gradient-to-br from-pink-50 to-pink-100/50 border border-pink-200/50 text-pink-500 shadow-[0_2px_10px_rgba(236,72,153,0.1)]">
                  <svg xmlns="http://www.w3.org/2000/svg" class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                    <path d="m12 3-1.912 5.813a2 2 0 0 1-1.275 1.275L3 12l5.813 1.912a2 2 0 0 1 1.275 1.275L12 21l1.912-5.813a2 2 0 0 1 1.275-1.275L21 12l-5.813-1.912a2 2 0 0 1-1.275-1.275L12 3Z"></path>
                    <path d="M5 3v4"></path>
                    <path d="M7 5H3"></path>
                  </svg>
                </div>
                <div>
                  <h5 class="font-bold text-slate-800 text-lg mb-1">Mở Khóa Đặc Quyền Sớm</h5>
                  <p class="text-slate-600 text-sm leading-relaxed">Nhận ngay quyền truy cập vào các tài liệu nội bộ và lộ trình chuẩn bị trước khi chính thức bắt đầu.</p>
                </div>
              </div>

            </div>

            <div class="flex flex-col items-center justify-center p-8 md:p-10 rounded-[2.5rem] bg-white shadow-[0_20px_60px_rgba(168,85,247,0.15)] border border-purple-200 transition-all w-full relative overflow-hidden">
              <div class="absolute top-0 inset-x-0 h-1 bg-gradient-to-r from-purple-400 to-pink-500"></div>
              <p class="text-slate-500 font-bold mb-4 uppercase tracking-widest text-sm text-center">Suất Đăng Ký Cập Nhật Mới Sau</p>
              <div class="font-black text-transparent bg-clip-text bg-gradient-to-b from-purple-500 to-pink-500 tabular-nums drop-shadow-[0_5px_15px_rgba(168,85,247,0.3)] mb-8 text-6xl md:text-7xl transition-all">
                {{ formattedTime() }}
              </div>
              <div class="flex items-center justify-center w-full gap-3 text-slate-700 font-bold bg-slate-50 py-3 px-6 rounded-full border border-slate-200 text-sm md:text-base whitespace-nowrap hover:bg-slate-100 cursor-pointer transition-colors">
                <el-icon class="text-purple-500 text-xl"><Lock/></el-icon>
                Cổng Đăng Ký Bảo Mật
              </div>
            </div>
          </div>

          <div class="flex flex-col justify-center h-full min-h-[400px]">
            <div class="relative w-full aspect-[4/3] lg:aspect-square xl:aspect-video rounded-3xl overflow-hidden shadow-2xl border-8 border-white bg-slate-100 transform-gpu">
              <transition-group name="slide-fade">
                <img 
                  v-for="(img, idx) in slideshowImages" 
                  :key="img"
                  v-show="currentSlide === idx || (!hasTimerExpiredOnce && idx === 0)"
                  :src="img" 
                  class="absolute inset-0 w-full h-full object-cover"
                />
              </transition-group>
            </div>
          </div>

        </div>
      </div>
    </section>

    <transition name="modal-fade">
    <div 
      v-if="selectedInstructor" 
      class="fixed inset-0 z-[10000] flex items-center justify-center bg-slate-900/70 backdrop-blur-md p-4 md:p-10"
      @click.self="closeModal"
    >
      <div class="bg-white rounded-[2rem] shadow-2xl w-full max-w-4xl max-h-[90vh] overflow-y-auto flex flex-col md:flex-row relative">
        <button @click="closeModal" class="absolute top-4 right-4 w-10 h-10 bg-slate-100 hover:bg-red-100 hover:text-red-500 rounded-full flex items-center justify-center transition-colors z-20">
          <el-icon :size="20"><Close /></el-icon>
        </button>

        <div class="w-full md:w-2/5 shrink-0 bg-green-50 relative overflow-hidden aspect-square md:aspect-auto">
          <div class="absolute inset-0 bg-gradient-to-t from-green-900/60 to-transparent z-10 hidden md:block"></div>
          <img :src="selectedInstructor.img" alt="Instructor" class="w-full h-full object-cover relative z-0" />
        </div>

        <div class="w-full md:w-3/5 p-8 md:p-12 flex flex-col justify-center">
          <h3 class="text-3xl md:text-4xl font-black text-slate-800 mb-2">
            {{ selectedInstructor.name }}
          </h3>
          
          <div class="wave-element delay-1 text-green-600 font-bold uppercase tracking-widest text-sm mb-6 flex items-center gap-2">
            <div class="w-2 h-2 bg-green-500 rounded-full"></div> {{ selectedInstructor.role }}
          </div>

          <div class="wave-element delay-2 text-xl font-medium text-slate-700 italic border-l-4 border-green-400 pl-6 mb-8 leading-relaxed">
            {{ selectedInstructor.quote }}
          </div>

          <div class="wave-element delay-3">
            <h4 class="text-sm font-bold text-slate-400 uppercase tracking-wider mb-3">Về Chuyên Gia</h4>
            <p class="text-slate-600 leading-relaxed text-justify">
              {{ selectedInstructor.description }}
            </p>
          </div>

          <div class="wave-element delay-4 mt-8 flex items-center gap-2 bg-slate-50 w-fit px-4 py-2 rounded-full border border-slate-100">
            <el-icon class="text-yellow-400 text-lg"><StarFilled /></el-icon>
            <span class="font-black text-slate-800">{{ selectedInstructor.rating }} <span class="font-medium text-slate-500 text-sm">/ 5.0</span></span>
          </div>
        </div>
      </div>
    </div>
  </transition>

    <section class="py-20 relative z-10 overflow-hidden bg-gradient-to-b from-purple-100 via-white to-green-100">
      <div class="giant-letter absolute top-1/2 left-[-10%] md:left-[2%] z-0" style="--fill-color: rgba(16, 185, 129, 0.08); --stroke-color: rgba(16, 185, 129, 0.25);">I</div>

      <div class="container mx-auto px-6 relative z-10">
        <div class="text-center mb-16 scroll-hidden">
          <h2 class="text-green-600 font-black tracking-[0.3em] uppercase text-sm mb-4 drop-shadow-[0_0_10px_rgba(16,185,129,0.3)]">[INSTRUCTORS] Chuyên Gia</h2>
          <h3 class="text-4xl md:text-5xl font-black text-slate-800">Đội Ngũ Dẫn Đường Tinh Hoa</h3>
        </div>

        <div class="marquee-container w-full overflow-hidden relative pb-10">
          <div class="absolute inset-y-0 left-0 w-32 bg-gradient-to-r from-slate-50 to-transparent z-10 pointer-events-none"></div>
          <div class="absolute inset-y-0 right-0 w-32 bg-gradient-to-l from-slate-50 to-transparent z-10 pointer-events-none"></div>

          <div class="marquee-content flex gap-8">
            <div 
              v-for="(ins, idx) in marqueeInstructors" 
              :key="idx" 
              class="flex-shrink-0 w-80 md:w-96"
              @click="openModal(ins)"
            >
              <div class="group h-full rounded-3xl bg-white border border-slate-200 overflow-hidden cursor-pointer transition-all duration-500 hover:-translate-y-4 hover:border-green-400 hover:shadow-[0_20px_50px_rgba(16,185,129,0.2)] flex flex-col">
                <div class="relative w-full aspect-[4/3] overflow-hidden">
                  <div class="absolute inset-0 bg-gradient-to-t from-slate-900/80 via-slate-900/20 to-transparent z-10"></div>
                  <img :src="ins.img" alt="Instructor" class="w-full h-full object-cover transition-transform duration-700 transform group-hover:scale-110" />
                  
                  <div class="absolute bottom-4 left-6 z-20">
                    <h4 class="text-2xl font-black text-white mb-1 drop-shadow-md">{{ ins.name }}</h4>
                    <p class="text-green-400 font-bold uppercase tracking-wider text-xs drop-shadow-md">{{ ins.role }}</p>
                  </div>
                </div>
                
                <div class="p-6 flex-grow flex flex-col bg-white relative overflow-hidden">
                  <div class="absolute top-0 right-0 w-16 h-16 bg-green-100 rounded-bl-full opacity-50"></div>
                  
                  <div class="flex items-center mb-4 relative z-10">
                    <div class="w-1 h-12 bg-green-500 rounded-full mr-4 opacity-50 group-hover:opacity-100 transition-opacity shrink-0"></div>
                    <p class="text-slate-700 font-medium italic text-sm leading-relaxed line-clamp-3">
                      {{ ins.quote }}
                    </p>
                  </div>

                  <div class="mt-auto flex items-center gap-1.5 text-sm font-bold text-slate-500 z-10">
                    <el-icon class="text-yellow-400 text-base"><StarFilled /></el-icon> {{ ins.rating }} Đánh giá
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="py-20 relative z-10 bg-gradient-to-b from-green-100 to-pink-100 overflow-hidden">
      <div class="giant-letter absolute top-1/2 right-[-10%] md:right-[5%] z-0" style="--fill-color: rgba(239, 68, 68, 0.08); --stroke-color: rgba(239, 68, 68, 0.25);">N</div>

      <div class="container mx-auto px-6 text-center scroll-hidden relative z-10">
        <h2 class="text-red-500 font-black tracking-[0.3em] uppercase text-sm mb-6 drop-shadow-[0_0_10px_rgba(239,68,68,0.3)]">[NOW] Bước Tiếp Theo</h2>
        <h3 class="text-5xl md:text-7xl font-black text-slate-800 mb-12">
          Sẵn Sàng <span class="text-transparent bg-clip-text bg-gradient-to-r from-red-500 to-orange-500 drop-shadow-[0_5px_15px_rgba(239,68,68,0.3)]">Bứt Phá?</span>
        </h3>
        
        <button @click="router.push('/auth/login')" class="relative inline-flex group">
          <div class="absolute transition-all duration-1000 opacity-60 -inset-px bg-gradient-to-r from-red-500 via-purple-500 to-orange-500 rounded-full blur-xl group-hover:opacity-100 group-hover:-inset-2 group-hover:duration-200 animate-tilt"></div>
          <div class="relative inline-flex items-center justify-center px-12 py-6 text-xl font-black text-white transition-all duration-200 bg-slate-900 border border-slate-800 rounded-full shadow-2xl hover:bg-slate-800 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 uppercase tracking-wide">
            Đăng Nhập Ngay
          </div>
        </button>
      </div>
    </section>

  </div>
  </div>
</template>

<style scoped>
/* 🌟 THE FLYING INTRO ANIMATIONS & 3D TEXT 🌟 */
.fade-leave-active { transition: opacity 0.4s ease; }
.fade-leave-to { opacity: 0; }

.intro-logo { transition: all 0.4s cubic-bezier(0.25, 1, 0.5, 1); }
.fly-active .intro-logo { transform: scale(0) rotate(-45deg); opacity: 0; }

.text-3d-cyan { color: #06b6d4; text-shadow: 1px 1px 0 #0891b2, 2px 2px 0 #0891b2, 3px 3px 0 #164e63, 4px 4px 15px rgba(6,182,212,0.6); }
.text-3d-orange { color: #f97316; text-shadow: 1px 1px 0 #ea580c, 2px 2px 0 #ea580c, 3px 3px 0 #9a3412, 4px 4px 15px rgba(249,115,22,0.6); }
.text-3d-blue { color: #3b82f6; text-shadow: 1px 1px 0 #2563eb, 2px 2px 0 #2563eb, 3px 3px 0 #1e3a8a, 4px 4px 15px rgba(59,130,246,0.6); }
.text-3d-purple { color: #a855f7; text-shadow: 1px 1px 0 #9333ea, 2px 2px 0 #9333ea, 3px 3px 0 #581c87, 4px 4px 15px rgba(168,85,247,0.6); }
.text-3d-green { color: #10b981; text-shadow: 1px 1px 0 #059669, 2px 2px 0 #059669, 3px 3px 0 #064e3b, 4px 4px 15px rgba(16,185,129,0.6); }
/* 🌟 Màu N đã được đổi sang RED RỰC RỠ 🌟 */
.text-3d-red { color: #ff2a2a; text-shadow: 1px 1px 0 #cc0000, 2px 2px 0 #cc0000, 3px 3px 0 #990000, 4px 4px 15px rgba(255,42,42,0.8); }

.fly-letter {
  display: inline-block;
  transition: all 0.8s cubic-bezier(0.7, 0, 0.1, 1);
}

.fly-active .l-g { transform: translate(-30vw, -30vh) scale(15) rotate(-10deg); opacity: 0; }
.fly-active .l-o { transform: translate(30vw, -10vh) scale(15) rotate(10deg); opacity: 0; }
.fly-active .l-a { transform: translate(-35vw, 15vh) scale(15) rotate(-15deg); opacity: 0; }
.fly-active .l-l { transform: translate(35vw, 40vh) scale(15) rotate(15deg); opacity: 0; }
.fly-active .l-i { transform: translate(-30vw, 60vh) scale(15) rotate(-10deg); opacity: 0; }
.fly-active .l-n { transform: translate(30vw, 80vh) scale(15) rotate(20deg); opacity: 0; }

/* 🌟 WATERMARK GIANT LETTERS 🌟 */
.giant-letter {
  font-size: 18rem;
  line-height: 1;
  font-weight: 900;
  color: var(--fill-color);
  -webkit-text-stroke: 4px var(--stroke-color);
  pointer-events: none;
  user-select: none;
  animation: float-parallax 12s ease-in-out infinite;
  transform: translateY(-50%);
  will-change: transform;
  transform: translateZ(0) translateY(-50%);
}
@media (min-width: 768px) { .giant-letter { font-size: 35rem; } }
@media (min-width: 1024px) { .giant-letter { font-size: 45rem; } }

@keyframes float-parallax {
  0%, 100% { transform: translateY(-50%) translateX(0); }
  50% { transform: translateY(-53%) translateX(2%); }
}

/* 🌟 SLIDESHOW ANIMATIONS 🌟 */
.slide-fade-enter-active, .slide-fade-leave-active {
  transition: all 0.8s ease;
}
.slide-fade-enter-from { opacity: 0; transform: scale(1.05); }
.slide-fade-leave-to { opacity: 0; transform: scale(0.95); }

/* 🌟 MARQUEE CAROUSEL 🌟 */
.marquee-content {
  display: flex;
  width: max-content;
  animation: scroll-marquee 60s linear infinite;
  will-change: transform;
  transform: translateZ(0);
}
.marquee-container:hover .marquee-content {
  animation-play-state: paused;
}
@keyframes scroll-marquee {
  0% { transform: translateX(0); }
  100% { transform: translateX(calc(-50% - 1rem)); } 
}

/* Các Animations Khác */
/* =======================================
   TỐI ƯU VÒNG QUAY DISC (GPU ACCELERATED) 
   ======================================= */

/* 1. Vòng tròn lớn: Quay tới (Cùng chiều kim đồng hồ) */
.wheel-spin {
  animation: spin-forward 20s linear infinite;
  will-change: transform;
}
@keyframes spin-forward {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 2. Chữ D-I-S-C: Quay lùi (Ngược chiều kim đồng hồ) để luôn đứng thẳng */
.letter-counter-spin {
  animation: spin-backward 20s linear infinite;
  will-change: transform;
}
@keyframes spin-backward {
  from { transform: rotate(360deg); }
  to { transform: rotate(0deg); }
}

/* ======================================= */


@keyframes gradient-x {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}
.animate-gradient-x {
  background-size: 200% 200%;
  animation: gradient-x 5s ease infinite;
  will-change: background-position;
}

@keyframes tilt {
  0%, 50%, 100% { transform: rotate(0deg); }
  25% { transform: rotate(1deg); }
  75% { transform: rotate(-1deg); }
}
.animate-tilt {
  animation: tilt 10s infinite linear;
  will-change: transform;
  transform: translateZ(0);
}

/* 🌟 NEW CUSTOM ANIMATIONS (Wipe & Pop) 🌟 */
.wipe-target { opacity: 0; }
@keyframes wipeRight {
  from { 
    opacity: 1;
    clip-path: polygon(0 0, 0 0, 0 100%, 0% 100%); 
  }
  to { 
    opacity: 1;
    clip-path: polygon(0 0, 100% 0, 100% 100%, 0% 100%); 
  }
}
.animate-wipe {
  animation: wipeRight 0.7s ease-in-out forwards;
}

.pop-target { opacity: 0; transform: scale(0.5); }
@keyframes popIn {
  0% { opacity: 0; transform: scale(0.5); }
  70% { opacity: 1; transform: scale(1.05); }
  100% { opacity: 1; transform: scale(1); }
}
.animate-pop { 
  animation: popIn 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards; 
}


/* Transitions */
.animate-fade-in-right {
  animation: fadeInRight 1s ease-out forwards;
}
@keyframes fadeInRight {
  from { opacity: 0; transform: translateX(30px); }
  to { opacity: 1; transform: translateX(0); }
}

.scroll-hidden {
  opacity: 0;
  transform: translateY(40px);
  transition: opacity 0.8s cubic-bezier(0.25, 1, 0.5, 1), transform 0.8s cubic-bezier(0.25, 1, 0.5, 1);
}
.animate-reveal-in {
  opacity: 1;
  transform: translateY(0);
}

/* ==============================================================
   🌟 CSS MODAL & WAVE ANIMATIONS (HIỆU ỨNG LƯỚT SÓNG)
   ============================================================== */
.modal-fade-enter-active, .modal-fade-leave-active {
  transition: opacity 0.3s ease;
}
.modal-fade-enter-from, .modal-fade-leave-to {
  opacity: 0;
}
.modal-fade-enter-active .bg-white {
  animation: modal-pop 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
}
.modal-fade-leave-active .bg-white {
  transform: scale(0.9);
  transition: transform 0.3s ease;
}

@keyframes modal-pop {
  0% { opacity: 0; transform: scale(0.8) translateY(30px); }
  100% { opacity: 1; transform: scale(1) translateY(0); }
}

/* Lớp chung cho các dòng lướt sóng */
.wave-element {
  opacity: 0;
  transform: translateY(20px);
  animation: waveUp 0.6s ease-out forwards;
}

/* Độ trễ xếp lớp (Staggered delays) */
.delay-1 { animation-delay: 0.1s; }
.delay-2 { animation-delay: 0.2s; }
.delay-3 { animation-delay: 0.3s; }
.delay-4 { animation-delay: 0.4s; }

@keyframes waveUp {
  0% { opacity: 0; transform: translateY(20px); }
  100% { opacity: 1; transform: translateY(0); }
}

</style>