<script setup lang="ts">
import { Facebook, Linkedin, Youtube, Mail, MapPin, Phone, ArrowRight } from 'lucide-vue-next';

// MAPPING CHUẨN XÁC ROUTE NAME CỦA HỆ THỐNG
const studentLinks = [
  { label: 'Khám phá Lộ trình học', routeName: 'EnrollmentPackages' },
  { label: 'Giải mã bản thân (Phương pháp DISC)', routeName: 'public-disc-method' },
  { label: 'Hướng dẫn sử dụng nền tảng', routeName: 'public-user-guide' },
  { label: 'Câu hỏi thường gặp (FAQ)', routeName: 'public-faq' },
];

const aboutLinks = [
  { label: 'Về GoalIn Education', routeName: 'public-about-us' },
  { label: 'Tuyển dụng Giảng viên / Mentor', routeName: 'public-lecturer-hiring' },
  { label: 'Liên hệ với chúng tôi', routeName: 'public-contact' },
];
</script>

<template>
  <footer class="relative bg-gradient-to-b from-[#0F172A] to-[#0B1120] text-slate-300 font-sans border-t border-slate-800/50 overflow-hidden">
    
    <div class="absolute top-0 left-0 w-[500px] h-[500px] bg-blue-600/5 rounded-full blur-[100px] pointer-events-none"></div>
    <div class="absolute bottom-0 right-0 w-[400px] h-[400px] bg-indigo-500/5 rounded-full blur-[80px] pointer-events-none"></div>

    <div class="relative z-10 container mx-auto px-4 py-16 md:py-20">
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-12 lg:gap-8">
        
        <div class="space-y-8 pr-4">
          
          <router-link to="/" class="relative inline-block transition-transform duration-500 hover:scale-105 group">
            <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[150%] h-[150%] bg-white/70 blur-[35px] rounded-[100%] group-hover:bg-white/100 transition-all duration-500 pointer-events-none"></div>
            
            <img 
              src="@/assets/images/about/Logo.png" 
              alt="GoalIn Logo" 
              class="relative z-10 h-16 md:h-24 lg:h-28 w-auto object-contain transform origin-left drop-shadow-2xl" 
            />
          </router-link>

          <p class="text-sm leading-relaxed text-slate-400">
            Nền tảng định hướng nghề nghiệp thực chiến dành cho Gen Z. Kết nối trực tiếp với các HR Manager và Chuyên gia đầu ngành để vẽ đúng lộ trình tương lai của bạn.
          </p>
          
          <div class="flex gap-4">
            <a href="#" class="w-11 h-11 rounded-full bg-white/5 border border-white/10 flex items-center justify-center hover:bg-blue-600 hover:border-blue-500 hover:shadow-[0_0_15px_rgba(37,99,235,0.5)] hover:-translate-y-1 text-slate-300 hover:text-white transition-all duration-300">
              <Facebook class="w-5 h-5" />
            </a>
            <a href="#" class="w-11 h-11 rounded-full bg-white/5 border border-white/10 flex items-center justify-center hover:bg-blue-600 hover:border-blue-500 hover:shadow-[0_0_15px_rgba(37,99,235,0.5)] hover:-translate-y-1 text-slate-300 hover:text-white transition-all duration-300">
              <Linkedin class="w-5 h-5" />
            </a>
            <a href="#" class="w-11 h-11 rounded-full bg-white/5 border border-white/10 flex items-center justify-center hover:bg-red-600 hover:border-red-500 hover:shadow-[0_0_15px_rgba(220,38,38,0.5)] hover:-translate-y-1 text-slate-300 hover:text-white transition-all duration-300">
              <Youtube class="w-5 h-5" />
            </a>
          </div>
        </div>

        <div>
          <h3 class="text-white font-bold text-lg mb-6 flex items-center gap-3">
            <span class="w-1.5 h-6 bg-gradient-to-b from-amber-400 to-orange-500 rounded-full shadow-[0_0_10px_rgba(245,158,11,0.5)]"></span>
            Dành cho Học viên
          </h3>
          <ul class="space-y-4">
            <li v-for="(item, idx) in studentLinks" :key="idx">
              <router-link :to="{ name: item.routeName }" class="group flex items-center gap-3 text-sm text-slate-400 hover:text-white transition-colors">
                <ArrowRight class="w-4 h-4 text-slate-600 group-hover:text-blue-500 group-hover:translate-x-1 transition-all duration-300" />
                {{ item.label }}
              </router-link>
            </li>
          </ul>
        </div>

        <div>
          <h3 class="text-white font-bold text-lg mb-6 flex items-center gap-3">
            <span class="w-1.5 h-6 bg-gradient-to-b from-blue-400 to-indigo-600 rounded-full shadow-[0_0_10px_rgba(59,130,246,0.5)]"></span>
            Về GoalIn
          </h3>
          <ul class="space-y-4">
            <li v-for="(item, idx) in aboutLinks" :key="idx">
              <router-link :to="{ name: item.routeName }" class="text-sm text-slate-400 hover:text-white transition-colors inline-block hover:translate-x-1 duration-300">
                {{ item.label }}
              </router-link>
            </li>
          </ul>
        </div>

        <div>
          <h3 class="text-white font-bold text-lg mb-6">Liên hệ tư vấn</h3>
          <div class="space-y-5">
            <div class="flex items-start gap-3 group">
              <div class="p-2 rounded-lg bg-white/5 border border-white/10 group-hover:bg-blue-600/20 group-hover:border-blue-500/30 transition-colors">
                <MapPin class="w-4 h-4 text-blue-400" />
              </div>
              <span class="text-sm text-slate-400 leading-relaxed mt-1">Tầng 3, Tòa nhà TechHub,<br/>16A Lê Hồng Phong, TP.HCM</span>
            </div>
            
            <div class="flex items-center gap-3 group">
              <div class="p-2 rounded-lg bg-white/5 border border-white/10 group-hover:bg-blue-600/20 group-hover:border-blue-500/30 transition-colors">
                <Phone class="w-4 h-4 text-blue-400" />
              </div>
              <span class="text-sm font-bold text-white tracking-wide">1900 6868 <span class="text-slate-500 font-normal text-xs ml-1">(24/7)</span></span>
            </div>
            
            <div class="flex items-center gap-3 group">
              <div class="p-2 rounded-lg bg-white/5 border border-white/10 group-hover:bg-blue-600/20 group-hover:border-blue-500/30 transition-colors">
                <Mail class="w-4 h-4 text-blue-400" />
              </div>
              <a href="mailto:tuvan@goalin.edu.vn" class="text-sm text-slate-400 hover:text-white transition-colors">tuvan@goalin.edu.vn</a>
            </div>
            
            <div class="pt-6 mt-6 border-t border-slate-800/60">
              <p class="text-xs text-slate-500 mb-3 font-medium uppercase tracking-wider">Chứng nhận uy tín</p>
              <div class="flex gap-3 opacity-50 grayscale hover:grayscale-0 transition-all duration-500">
                <div class="h-9 w-14 bg-slate-800 rounded border border-slate-700"></div>
                <div class="h-9 w-14 bg-slate-800 rounded border border-slate-700"></div>
                <div class="h-9 w-14 bg-slate-800 rounded border border-slate-700"></div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </div>

    <div class="relative z-10 bg-[#070b14]/80 backdrop-blur-md py-6 border-t border-slate-800/60">
      <div class="container mx-auto px-4 flex flex-col md:flex-row justify-between items-center gap-4 text-xs font-medium text-slate-500">
        <p>&copy; 2026 GoalIn Education. All rights reserved.</p>
        <div class="flex flex-wrap justify-center gap-6">
          <router-link :to="{ name: 'public-terms' }" class="hover:text-blue-400 transition-colors">Điều khoản sử dụng</router-link>
          <router-link :to="{ name: 'public-privacy' }" class="hover:text-blue-400 transition-colors">Chính sách bảo mật</router-link>
          <router-link :to="{ name: 'public-payment-policy' }" class="hover:text-blue-400 transition-colors">Chính sách hoàn tiền</router-link>
        </div>
      </div>
    </div>
  </footer>
</template>