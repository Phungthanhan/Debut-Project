<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { ElRow, ElCol, ElIcon } from 'element-plus';
import { Location, Phone, Message, WarningFilled, UserFilled, Briefcase, OfficeBuilding, Timer } from '@element-plus/icons-vue';

// Import hình ảnh từ thư mục assets
import imgCuocHop from '@/assets/images/about/Cuochop.png';
import imgLogo from '@/assets/images/about/Logo.png'; 

// State quản lý hiệu ứng Intro
const introCompleted = ref(false); 
const showLogo = ref(true); 

// State theo dõi cuộn chuột
const scrollY = ref(0); 
const isScrolled = ref(false); 

const handleScroll = () => {
  window.requestAnimationFrame(() => {
    scrollY.value = window.scrollY;
    // Cập nhật trạng thái isScrolled (điểm ngắt 50px)
    isScrolled.value = window.scrollY > 50;
  });
};

onMounted(() => {
  // Ép trình duyệt cuộn lên điểm trên cùng ngay khi tải trang
  window.scrollTo({ top: 0, left: 0, behavior: 'instant' });
  
  // Khởi tạo giá trị scroll
  scrollY.value = window.scrollY;
  isScrolled.value = window.scrollY > 50;
  
  // Lắng nghe sự kiện cuộn
  window.addEventListener('scroll', handleScroll, { passive: true });

  // Animation siêu tốc
  // 1. Sau 0.6 giây, ẩn logo Goalin đi
  setTimeout(() => {
    showLogo.value = false;
  }, 600);

  // 2. Sau 1.2 giây, hoàn tất Intro và hiện nội dung chính
  setTimeout(() => {
    introCompleted.value = true;
  }, 1200);
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
});
</script>

<template>
  <div class="contact-page relative min-h-screen bg-slate-50 font-sans selection:bg-[#0047AB] selection:text-white">
    
    <div 
      v-if="!introCompleted"
      class="fixed inset-0 z-[100] bg-white flex items-center justify-center overflow-hidden transition-opacity duration-500 ease-out"
      :class="{'opacity-0 pointer-events-none': introCompleted}"
    >
      <div 
        class="relative w-56 h-56 sm:w-64 sm:h-64 md:w-80 md:h-80 rounded-full bg-white border border-slate-100 flex items-center justify-center shadow-[0_20px_50px_rgba(0,71,171,0.1)] transition-all duration-300"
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
          <span 
            v-if="!showLogo" 
            class="absolute text-transparent bg-clip-text bg-gradient-to-r from-[#0211d4] to-[#3b82f6] text-3xl sm:text-4xl md:text-5xl font-black tracking-tight drop-shadow-md"
          >
            Contact
          </span>
        </transition>
      </div>
    </div>

    <div class="absolute inset-0 z-0 overflow-hidden pointer-events-none transition-opacity duration-700" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      <div class="sticky top-0 w-full h-screen">
        
        <div 
          class="absolute inset-0 bg-cover bg-center origin-center transition-all duration-1000 ease-in-out"
          :class="isScrolled ? 'scale-105 blur-md' : 'scale-100 blur-0'"
          :style="{ backgroundImage: `url(${imgCuocHop})` }"
        ></div>

        <div 
          class="absolute inset-0 transition-colors duration-1000 ease-in-out"
          :class="isScrolled ? 'bg-slate-900/70' : 'bg-black/20'"
        ></div>
      </div>
    </div>

    <div class="absolute bottom-0 left-0 w-full h-[15vh] md:h-[30vh] bg-gradient-to-t from-slate-50 via-slate-50/90 to-transparent z-10 pointer-events-none"></div>

    <div class="relative z-20 flex flex-col transition-opacity duration-700" :class="introCompleted ? 'opacity-100' : 'opacity-0'">
      
      <div class="flex flex-col items-center justify-center min-h-[50vh] md:min-h-[65vh] px-4 pt-16 md:pt-0 text-center cursor-default">
        <h1 
          class="inline-block text-5xl sm:text-6xl md:text-7xl lg:text-8xl font-black mb-4 md:mb-6 tracking-tight transition-all duration-500 ease-out hover:scale-105 three-d-text"
          :class="isScrolled ? 'opacity-20' : 'opacity-100'"
        >
          Liên hệ với Goalin
        </h1>
        
        <p 
          class="text-xl sm:text-2xl md:text-3xl lg:text-4xl font-black leading-snug md:leading-relaxed mt-2 max-w-4xl mx-auto transition-all duration-500 ease-out hover:scale-105 px-2"
          :class="isScrolled ? 'opacity-20' : 'opacity-100 delay-100'"
        >
          <span 
            class="inline-block text-transparent bg-clip-text bg-gradient-to-r from-[#3928ff] via-white via-30% to-white"
            style="filter: drop-shadow(0 2px 4px rgba(0,0,0,0.8));"
          >
            Chúng tôi luôn ở đây để đồng hành và giải quyết mọi vấn đề của bạn.
          </span>
        </p>
      </div>

      <div class="container mx-auto px-4 sm:px-6 max-w-[1400px] pb-24 md:pb-32 relative z-30">
        
        <el-row :gutter="40" class="mb-8 md:mb-12">
          
          <el-col :xs="24" :lg="10" class="mb-8 lg:mb-0 flex flex-col gap-6">
            
            <div class="bg-white/95 backdrop-blur-md border-l-8 border-red-500 p-6 md:p-8 rounded-2xl md:rounded-3xl shadow-[0_15px_40px_rgba(0,0,0,0.15)] hover:-translate-y-1 transition-all duration-300 border border-white">
              <div class="flex items-center gap-2 md:gap-3 mb-2 md:mb-3 text-red-600">
                <el-icon :size="24" class="animate-bounce md:text-[28px]"><WarningFilled /></el-icon>
                <h3 class="font-black text-xl md:text-2xl">Hỗ trợ Khẩn cấp 24/7</h3>
              </div>
              <p class="text-sm md:text-base text-red-800 font-bold mb-4 leading-relaxed">
                Sự cố giao dịch VnPAY (bị trừ tiền nhưng rớt chỗ), lỗi phòng học trực tuyến.
              </p>
              <a href="tel:19009999" class="inline-flex items-center gap-2 px-5 py-2 md:px-6 md:py-3 bg-red-100 text-red-600 rounded-full font-black text-lg md:text-2xl hover:bg-red-600 hover:text-white transition-colors duration-300 shadow-sm w-fit">
                📞 1900 9999
              </a>
            </div>

            <div class="bg-white/95 backdrop-blur-md p-6 md:p-8 rounded-2xl md:rounded-3xl shadow-[0_15px_40px_rgba(0,0,0,0.15)] flex-grow hover:-translate-y-1 transition-all duration-300 border border-white">
              <h3 class="text-2xl md:text-3xl font-black mb-6 md:mb-8 text-slate-900">Trụ sở chính</h3>
              
              <div class="space-y-5 md:space-y-6 text-slate-700">
                <div class="flex items-start gap-4 md:gap-5">
                  <div class="w-10 h-10 md:w-12 md:h-12 rounded-xl md:rounded-2xl bg-blue-50 flex items-center justify-center shrink-0 shadow-inner border border-blue-100">
                    <el-icon :size="20" class="md:text-[24px] text-[#0047AB]"><Location /></el-icon>
                  </div>
                  <div>
                    <div class="font-black text-slate-900 text-base md:text-lg mb-1">Địa chỉ văn phòng</div>
                    <span class="text-sm md:text-base font-medium leading-relaxed block">
                      Tầng 5, Tòa nhà Innovation<br>
                      Số 1 Đại Cồ Việt, Hai Bà Trưng, Hà Nội<br>
                      <span class="text-slate-400">(Mã bưu chính: 100000)</span>
                    </span>
                  </div>
                </div>

                <div class="flex items-start gap-4 md:gap-5">
                  <div class="w-10 h-10 md:w-12 md:h-12 rounded-xl md:rounded-2xl bg-blue-50 flex items-center justify-center shrink-0 shadow-inner border border-blue-100">
                    <el-icon :size="20" class="md:text-[24px] text-[#0047AB]"><Timer /></el-icon>
                  </div>
                  <div>
                    <div class="font-black text-slate-900 text-base md:text-lg mb-1">Giờ làm việc</div>
                    <span class="text-sm md:text-base font-medium">Thứ Hai - Thứ Bảy: 08:30 - 18:00</span>
                  </div>
                </div>
              </div>
            </div>
          </el-col>

          <el-col :xs="24" :lg="14">
             <div class="w-full h-full min-h-[300px] sm:min-h-[400px] lg:min-h-full bg-white/90 backdrop-blur-md rounded-2xl md:rounded-3xl overflow-hidden shadow-[0_15px_40px_rgba(0,0,0,0.15)] border-4 border-white relative hover:-translate-y-1 transition-transform duration-300">
               <iframe 
                 src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d3724.640944302621!2d105.84094731533198!3d21.00702528601004!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x3135ac76ccab6dd7%3A0x55e92a5b07a97d03!2zRGFpIGhvYyBCYWNoIEtob2EgSGFub2k!5e0!3m2!1sen!2s!4v1628000000000!5m2!1sen!2s" 
                 width="100%" height="100%" style="border:0; position: absolute; top:0; left:0;" allowfullscreen loading="lazy" referrerpolicy="no-referrer-when-downgrade">
               </iframe>
             </div>
          </el-col>
        </el-row>

        <div class="bg-white/95 backdrop-blur-md p-6 sm:p-8 md:p-12 rounded-3xl md:rounded-[2rem] shadow-[0_15px_40px_rgba(0,0,0,0.15)] mt-8 md:mt-10 border border-white relative overflow-hidden">
          
          <h3 class="text-2xl md:text-3xl font-black mb-6 md:mb-10 text-slate-900 text-center tracking-tight relative z-10">Kênh hỗ trợ chuyên trách</h3>
          
          <el-row :gutter="24" class="relative z-10">
            <el-col :xs="24" :md="8" class="mb-6 md:mb-0">
              <div class="p-6 md:p-8 rounded-2xl md:rounded-3xl bg-blue-50/70 border-2 border-white hover:border-blue-300 hover:bg-blue-50 transition-all duration-300 h-full flex flex-col shadow-sm hover:shadow-md">
                <div class="flex items-center gap-2 md:gap-3 mb-3 md:mb-4 font-black text-xl md:text-2xl text-[#0047AB]">
                  <el-icon :size="24" class="md:text-[28px]"><UserFilled /></el-icon> Học viên
                </div>
                <div class="text-sm md:text-base font-bold text-slate-600 mb-4 md:mb-6 flex-grow">Tài khoản, bài test DISC, xếp lớp.</div>
                <div class="flex flex-col gap-2 md:gap-3 text-sm md:text-base font-black">
                  <a href="mailto:support@goalin.vn" class="flex items-center gap-2 hover:text-[#0047AB] transition-colors"><el-icon :size="16" class="md:text-[18px]"><Message /></el-icon> support@goalin.vn</a>
                  <a href="#" class="flex items-center gap-2 hover:text-[#0047AB] transition-colors"><el-icon :size="16" class="md:text-[18px]"><Phone /></el-icon> Zalo OA: Goalin Support</a>
                </div>
              </div>
            </el-col>

            <el-col :xs="24" :md="8" class="mb-6 md:mb-0">
              <div class="p-6 md:p-8 rounded-2xl md:rounded-3xl bg-orange-50/70 border-2 border-white hover:border-orange-300 hover:bg-orange-50 transition-all duration-300 h-full flex flex-col shadow-sm hover:shadow-md">
                <div class="flex items-center gap-2 md:gap-3 mb-3 md:mb-4 font-black text-xl md:text-2xl text-orange-600">
                  <el-icon :size="24" class="md:text-[28px]"><Briefcase /></el-icon> Giảng viên
                </div>
                <div class="text-sm md:text-base font-bold text-slate-600 mb-4 md:mb-6 flex-grow">Tuyển dụng, duyệt CV, lịch training.</div>
                <div class="flex flex-col gap-2 md:gap-3 text-sm md:text-base font-black">
                  <a href="mailto:tuyendung@goalin.vn" class="flex items-center gap-2 hover:text-orange-600 transition-colors"><el-icon :size="16" class="md:text-[18px]"><Message /></el-icon> tuyendung@goalin.vn</a>
                  <span class="flex items-center gap-2 text-slate-800"><el-icon :size="16" class="md:text-[18px]"><Phone /></el-icon> Hotline NS: 0988 123 456</span>
                </div>
              </div>
            </el-col>

            <el-col :xs="24" :md="8">
              <div class="p-6 md:p-8 rounded-2xl md:rounded-3xl bg-green-50/70 border-2 border-white hover:border-green-300 hover:bg-green-50 transition-all duration-300 h-full flex flex-col shadow-sm hover:shadow-md">
                <div class="flex items-center gap-2 md:gap-3 mb-3 md:mb-4 font-black text-xl md:text-2xl text-green-600">
                  <el-icon :size="24" class="md:text-[28px]"><OfficeBuilding /></el-icon> Đối tác B2B
                </div>
                <div class="text-sm md:text-base font-bold text-slate-600 mb-4 md:mb-6 flex-grow">Hợp tác doanh nghiệp, báo giá dịch vụ.</div>
                <div class="flex flex-col gap-2 md:gap-3 text-sm md:text-base font-black">
                  <a href="mailto:contact@goalin.vn" class="flex items-center gap-2 hover:text-green-600 transition-colors"><el-icon :size="16" class="md:text-[18px]"><Message /></el-icon> contact@goalin.vn</a>
                  <a href="tel:0988899789" class="flex items-center gap-2 hover:text-green-600 transition-colors mt-1"><el-icon :size="16" class="md:text-[18px]"><Phone /></el-icon> 098 8899 789</a>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
/* Hiệu ứng phông chữ 3D nổi bật */
.three-d-text {
  color: white; 
  text-shadow:
    1px 1px 0 #0211d4,
    2px 2px 0 #0211d4,
    3px 3px 0 #010c73,
    4px 4px 0 #010842,
    5px 5px 15px rgba(0,0,0,0.8),
    20px 20px 50px rgba(0,0,0,0.6);
}

/* CSS Transition siêu tốc (Fast Fade) */
.fade-fast-enter-active,
.fade-fast-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.fade-fast-enter-from,
.fade-fast-leave-to {
  opacity: 0;
  transform: scale(0.95);
}
</style>