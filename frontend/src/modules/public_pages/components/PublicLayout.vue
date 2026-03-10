<script setup lang="ts">
import { ref } from 'vue';
import { RouterView, RouterLink } from 'vue-router';
import { ElDrawer, ElIcon } from 'element-plus';
import { Menu, Close } from '@element-plus/icons-vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const isMobileMenuOpen = ref(false);

// Icon SVG cho Mạng xã hội (Đã cập nhật SVG Youtube/Instagram/Facebook chuẩn)
const socialIcons = [
  { 
    name: 'Facebook', 
    url: '#', 
    path: 'M18 2h-3a5 5 0 00-5 5v3H7v4h3v8h4v-8h3l1-4h-4V7a1 1 0 011-1h3z',
    color: 'hover:text-blue-600'
  },
  { 
    name: 'Instagram', 
    url: '#', 
    // SVG Instagram path
    customSvg: `<rect x="2" y="2" width="20" height="20" rx="5" ry="5"></rect><path d="M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z"></path><line x1="17.5" y1="6.5" x2="17.51" y2="6.5"></line>`,
    color: 'hover:text-pink-600'
  },
  { 
    name: 'Youtube', 
    url: '#', 
    // SVG Youtube path
    customSvg: `<path d="M22.54 6.42a2.78 2.78 0 0 0-1.94-2C18.88 4 12 4 12 4s-6.88 0-8.6.46a2.78 2.78 0 0 0-1.94 2A29 29 0 0 0 1 11.75a29 29 0 0 0 .46 5.33A2.78 2.78 0 0 0 3.4 19c1.72.46 8.6.46 8.6.46s6.88 0 8.6-.46a2.78 2.78 0 0 0 1.94-2 29 29 0 0 0 .46-5.25 29 29 0 0 0-.46-5.33z"></path><polygon points="9.75 15.02 15.5 11.75 9.75 8.48 9.75 15.02"></polygon>`,
    color: 'hover:text-red-600'
  }
];

const legalLinks = [
  { name: 'Cookie Settings', url: '#' },
  { name: 'Acceptable Use Policy', url: '#' },
  { name: 'Privacy Policy', url: '/privacy-policy' },
  { name: 'Terms of Service', url: '/terms-of-service' },
];
</script>

<template>
  <div class="public-layout flex flex-col min-h-screen relative font-sans">
    
    <header class="h-[60px] md:h-[70px] bg-white border-b border-gray-100 sticky top-0 z-50 px-4 md:px-6 shadow-sm backdrop-blur-md bg-white/90">
      <div class="container mx-auto flex justify-between items-center h-full">
        <router-link to="/" class="text-xl md:text-2xl font-bold text-[var(--color-primary)] flex items-center gap-2">
          <img src="https://element-plus.org/images/element-plus-logo.svg" alt="Logo" class="w-8 h-8" />
          <span class="text-slate-800">Goal<span class="text-blue-600">In</span></span>
        </router-link>

        <nav class="hidden md:flex items-center gap-8 text-sm font-medium text-slate-600">
          <router-link to="/about-us" class="nav-link">Về chúng tôi</router-link>
          <router-link to="/disc-method" class="nav-link">Phương pháp DISC</router-link>
          <router-link to="/lecturer-hiring" class="nav-link">Tuyển dụng</router-link>
          <router-link to="/contact" class="nav-link">Liên hệ</router-link>
        </nav>

        <div class="hidden md:flex items-center gap-3">
          <router-link to="/auth/login">
            <BaseButton variant="ghost" class="text-slate-600 hover:text-blue-600 hover:bg-blue-50">Đăng nhập</BaseButton>
          </router-link>
          <router-link to="/auth/register">
            <BaseButton class="bg-blue-600 hover:bg-blue-700 text-white shadow-md shadow-blue-200">Đăng ký ngay</BaseButton>
          </router-link>
        </div>

        <button class="md:hidden p-2 text-slate-700" @click="isMobileMenuOpen = true">
          <el-icon :size="24"><Menu /></el-icon>
        </button>
      </div>
    </header>

    <main class="flex-grow bg-[#F8FAFC]">
      <router-view />
    </main>

    <footer class="bg-white border-t border-gray-200 pt-12 pb-8 px-4">
      <div class="container mx-auto">
        
        <div class="flex flex-col md:flex-row justify-between items-center mb-12 gap-8">
          
          <div class="flex items-center">
             <div class="group relative flex items-center justify-center p-4 rounded-2xl transition-all duration-500 hover:shadow-lg hover:shadow-blue-100 border border-transparent hover:border-blue-50">
                <div class="absolute inset-0 bg-blue-500 rounded-2xl blur-xl opacity-20 group-hover:opacity-30 transition-opacity duration-500"></div>
                
                <router-link to="/" class="relative z-10 flex items-center gap-3">
                   <img src="https://element-plus.org/images/element-plus-logo.svg" alt="Goalin Logo" class="w-10 h-10" />
                   <div class="flex flex-col">
                      <span class="text-2xl font-black text-slate-800 tracking-tight leading-none">Goal<span class="text-blue-600">In</span></span>
                      <span class="text-[10px] font-bold text-slate-400 tracking-[0.2em] uppercase">Education System</span>
                   </div>
                </router-link>
             </div>
          </div>

          <div class="flex gap-6">
            <a 
              v-for="social in socialIcons" 
              :key="social.name" 
              :href="social.url" 
              class="w-10 h-10 flex items-center justify-center rounded-full bg-slate-50 text-slate-400 transition-all duration-300 hover:bg-white hover:shadow-md hover:scale-110 border border-slate-100"
              :class="social.color"
            >
              <svg 
                v-if="social.customSvg" 
                v-html="social.customSvg"
                xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
              ></svg>
              <svg 
                v-else
                xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="currentColor"
              >
                <path :d="social.path"/>
              </svg>
            </a>
          </div>
        </div>

        <div class="border-t border-gray-100 pt-8 flex flex-col md:flex-row justify-between items-center gap-4 text-sm text-slate-500">
          
          <p class="order-2 md:order-1">© 2026 GoalIn Education System. All rights reserved.</p>

          <ul class="flex flex-wrap justify-center gap-6 order-1 md:order-2">
            <li v-for="link in legalLinks" :key="link.name">
              <router-link 
                :to="link.url" 
                class="hover:text-blue-600 transition-colors duration-200 relative group"
              >
                {{ link.name }}
                <span class="absolute -bottom-1 left-0 w-0 h-0.5 bg-blue-600 transition-all duration-300 group-hover:w-full"></span>
              </router-link>
            </li>
          </ul>

        </div>
      </div>
    </footer>

    <el-drawer v-model="isMobileMenuOpen" direction="rtl" size="80%" :with-header="false">
      <div class="flex flex-col h-full p-4">
        <div class="flex justify-between items-center mb-8">
           <span class="text-xl font-bold text-blue-600">Menu</span>
           <el-icon :size="24" @click="isMobileMenuOpen = false"><Close /></el-icon>
        </div>
        <nav class="flex flex-col gap-6 text-lg font-medium text-slate-700">
           <router-link to="/about-us" @click="isMobileMenuOpen = false">Về chúng tôi</router-link>
           <router-link to="/disc-method" @click="isMobileMenuOpen = false">Phương pháp DISC</router-link>
           <router-link to="/lecturer-hiring" @click="isMobileMenuOpen = false">Tuyển dụng</router-link>
           <router-link to="/contact" @click="isMobileMenuOpen = false">Liên hệ</router-link>
        </nav>
        <div class="mt-auto flex flex-col gap-4 border-t pt-6">
           <router-link to="/auth/login" @click="isMobileMenuOpen = false">
             <BaseButton variant="outline" class="w-full justify-center">Đăng nhập</BaseButton>
           </router-link>
           <router-link to="/auth/register" @click="isMobileMenuOpen = false">
             <BaseButton class="w-full justify-center bg-blue-600 text-white">Đăng ký ngay</BaseButton>
           </router-link>
        </div>
      </div>
    </el-drawer>

  </div>
</template>

<style scoped>
.nav-link {
  position: relative;
  transition: color 0.3s;
}
.nav-link::after {
  content: '';
  position: absolute;
  width: 0;
  height: 2px;
  bottom: -4px;
  left: 0;
  background-color: var(--color-primary);
  transition: width 0.3s ease-in-out;
}
.nav-link:hover::after, .nav-link.router-link-active::after {
  width: 100%;
}
.nav-link:hover, .nav-link.router-link-active {
  color: var(--color-primary);
}
</style>