<script setup lang="ts">
import { ref } from 'vue';
import { RouterView, RouterLink } from 'vue-router';
import { ElDrawer, ElIcon } from 'element-plus';
import { Menu, Close, Location, Timer, Message } from '@element-plus/icons-vue';

// Import Logo thật của dự án
import imgLogo from '@/assets/images/about/Logo.png';

const isMobileMenuOpen = ref(false);

</script>

<template>
  <div class="public-layout flex flex-col min-h-screen relative font-sans">
    
    <header class="h-[70px] md:h-[80px] bg-white border-b border-slate-200 sticky top-0 z-50 px-4 md:px-8 shadow-[0_2px_10px_rgba(0,0,0,0.02)] backdrop-blur-md bg-white/95 flex items-center">
      <div class="container mx-auto flex justify-between items-center h-full max-w-[1400px] gap-8">
        
        <router-link to="/" class="flex items-center cursor-pointer shrink-0">
          <img :src="imgLogo" alt="Goalin Logo" class="h-10 md:h-14 w-auto">
        </router-link>

        <nav class="hidden md:flex flex-1 justify-center items-center gap-10 font-bold text-slate-700 text-base">
          <router-link to="/about-us" class="nav-link hover:text-[#0047AB] transition-colors">Về chúng tôi</router-link>
          <router-link to="/disc-method" class="nav-link hover:text-[#0047AB] transition-colors">Phương pháp DISC</router-link>
          <router-link to="/lecturer-hiring" class="nav-link hover:text-[#0047AB] transition-colors">Tuyển dụng</router-link>
          <router-link to="/contact" class="nav-link text-[#0047AB]">Liên hệ</router-link>
        </nav>

        <div class="hidden md:flex items-center gap-3 shrink-0">
          <router-link 
            to="/auth/login" 
            class="px-5 py-2.5 text-sm md:text-base font-bold text-slate-600 bg-transparent hover:text-[#0047AB] hover:bg-blue-50 rounded-full transition-colors duration-300"
          >
            Đăng nhập
          </router-link>
          
          <router-link 
            to="/auth/login" 
            class="px-6 py-2.5 text-sm md:text-base font-bold text-white bg-[#0047AB] hover:bg-[#003380] rounded-full shadow-[0_4px_14px_rgba(0,71,171,0.25)] hover:shadow-[0_6px_20px_rgba(0,71,171,0.4)] hover:-translate-y-0.5 transition-all duration-300"
          >
            Đăng ký ngay
          </router-link>
        </div>

        <button class="md:hidden p-2 text-slate-700 shrink-0" @click="isMobileMenuOpen = true">
          <el-icon :size="28"><Menu /></el-icon>
        </button>
      </div>
    </header>

    <main class="flex-grow bg-[#F8FAFC]">
      <router-view />
    </main>

    <footer class="bg-white pt-16 pb-8 border-t border-slate-200 z-30 relative">
      <div class="container mx-auto px-4 md:px-6 max-w-[1400px]">
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-12 lg:gap-8 mb-12 text-center sm:text-left">
          
          <div class="flex flex-col items-center sm:items-start lg:col-span-2 lg:pr-12">
            <img :src="imgLogo" alt="Goalin Logo" class="h-24 md:h-32 w-auto mb-6">
            
            <p class="text-slate-600 font-medium leading-relaxed mb-6 text-sm lg:text-base">
              Nền tảng đánh giá năng lực và kết nối định hướng nghề nghiệp hàng đầu dành cho học sinh Việt Nam.
            </p>
            <div class="space-y-3 text-slate-700 text-sm font-bold">
              <p class="flex items-start gap-3 justify-center sm:justify-start">
                <el-icon class="mt-0.5 text-[#0047AB] text-lg"><Location/></el-icon> Tầng 5, Tòa nhà Innovation, HN
              </p>
              <p class="flex items-center gap-3 justify-center sm:justify-start">
                <el-icon class="text-[#0047AB] text-lg"><Timer/></el-icon> Hotline: 1900 9999
              </p>
              <p class="flex items-center gap-3 justify-center sm:justify-start hover:text-[#0047AB] transition-colors">
                <el-icon class="text-[#0047AB] text-lg"><Message/></el-icon> <a href="mailto:support@goalin.vn">support@goalin.vn</a>
              </p>
            </div>
          </div>

          <div>
            <h4 class="font-black text-slate-900 text-lg mb-6">Về chúng tôi</h4>
            <ul class="space-y-4 font-bold text-slate-500 text-base">
              <li><router-link to="/about-us" class="hover:text-[#0047AB] transition-colors">Câu chuyện Goalin</router-link></li>
              <li><router-link to="/disc-method" class="hover:text-[#0047AB] transition-colors">Phương pháp DISC</router-link></li>
              <li><router-link to="/lecturer-hiring" class="hover:text-[#0047AB] transition-colors">Tuyển dụng Giảng viên</router-link></li>
              <li><router-link to="/contact" class="hover:text-[#0047AB] transition-colors">Liên hệ</router-link></li>
            </ul>
          </div>

          <div>
            <h4 class="font-black text-slate-900 text-lg mb-6">Hỗ trợ khách hàng</h4>
            <ul class="space-y-4 font-bold text-slate-500 text-base">
              <li><router-link to="/faq" class="hover:text-[#0047AB] transition-colors">Câu hỏi thường gặp</router-link></li>
              <li><router-link to="/terms-of-service" class="hover:text-[#0047AB] transition-colors">Điều khoản sử dụng</router-link></li>
              <li><router-link to="/privacy-policy" class="hover:text-[#0047AB] transition-colors">Chính sách bảo mật</router-link></li>
              <li><router-link to="/payment-policy" class="hover:text-[#0047AB] transition-colors">Chính sách thanh toán</router-link></li>
            </ul>
          </div>

          <div class="flex flex-col items-center sm:items-start">
             <h4 class="font-black text-slate-900 text-lg mb-6">Kết nối với chúng tôi</h4>
             <div class="flex gap-4 justify-center sm:justify-start">
                <a href="#" class="w-12 h-12 rounded-full bg-slate-50 text-[#0047AB] flex items-center justify-center hover:bg-[#0047AB] hover:text-white transition-all duration-300">
                  <span class="font-black text-sm">FB</span>
                </a>
                <a href="#" class="w-12 h-12 rounded-full bg-slate-50 text-[#0047AB] flex items-center justify-center hover:bg-[#0047AB] hover:text-white transition-all duration-300">
                  <span class="font-black text-sm">IN</span>
                </a>
                <a href="#" class="w-12 h-12 rounded-full bg-slate-50 text-[#0047AB] flex items-center justify-center hover:bg-[#0047AB] hover:text-white transition-all duration-300">
                  <span class="font-black text-sm">ZL</span>
                </a>
             </div>
          </div>

        </div>
        <div class="pt-8 border-t border-slate-200 text-center text-sm md:text-base text-slate-400 font-bold">
          © 2026 Goalin Education. All rights reserved.
        </div>
      </div>
    </footer>

    <el-drawer v-model="isMobileMenuOpen" direction="rtl" size="80%" :with-header="false">
      <div class="flex flex-col h-full p-4">
        <div class="flex justify-between items-center mb-8">
           <img :src="imgLogo" alt="Goalin Logo" class="h-10 w-auto">
           <el-icon :size="28" @click="isMobileMenuOpen = false" class="text-slate-500"><Close /></el-icon>
        </div>
        <nav class="flex flex-col gap-6 text-xl font-bold text-slate-700">
           <router-link to="/about-us" @click="isMobileMenuOpen = false">Về chúng tôi</router-link>
           <router-link to="/disc-method" @click="isMobileMenuOpen = false">Phương pháp DISC</router-link>
           <router-link to="/lecturer-hiring" @click="isMobileMenuOpen = false">Tuyển dụng</router-link>
           <router-link to="/contact" @click="isMobileMenuOpen = false" class="text-[#0047AB]">Liên hệ</router-link>
        </nav>
        
        <div class="mt-auto flex flex-col gap-4 border-t border-slate-200 pt-6">
           <router-link to="/auth/login" @click="isMobileMenuOpen = false">
             <button class="w-full py-3.5 text-center text-base font-bold text-[#0047AB] bg-blue-50 hover:bg-blue-100 rounded-full transition-colors duration-300">Đăng nhập</button>
           </router-link>
           <router-link to="/auth/login" @click="isMobileMenuOpen = false">
             <button class="w-full py-3.5 text-center text-base font-bold text-white bg-[#0047AB] hover:bg-[#003380] rounded-full shadow-md transition-colors duration-300">Đăng ký ngay</button>
           </router-link>
        </div>
      </div>
    </el-drawer>

  </div>
</template>

<style scoped>
/* Hiệu ứng gạch dưới cho Menu Link */
.nav-link {
  position: relative;
  padding-bottom: 0.25rem;
}
.nav-link::after {
  content: '';
  position: absolute;
  width: 0;
  height: 2.5px;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  background-color: #0047AB;
  transition: width 0.3s ease-in-out;
  border-radius: 2px;
}
/* Hiển thị gạch dưới khi Hover hoặc đang ở trang đó (Active) */
.nav-link:hover::after, 
.nav-link.router-link-active::after {
  width: 100%;
}
</style>