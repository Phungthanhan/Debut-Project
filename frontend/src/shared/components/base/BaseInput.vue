// frontend/src/layouts/AppFooter.vue
<script setup lang="ts">
import { Facebook, Linkedin, Youtube, Mail, MapPin, Phone, ArrowRight } from 'lucide-vue-next';

// Dữ liệu Links (Mapping chuẩn theo router public và enrollment)
const studentLinks = [
  { label: 'Khám phá Lộ trình học', routeName: 'EnrollmentPackages' }, // Link về trang đăng ký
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
  <footer class="bg-slate-900 text-slate-300 font-sans border-t border-slate-800">
    
    <div class="container mx-auto px-4 py-16">
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-12">
        
        <div class="space-y-6">
          <div class="flex items-center gap-2">
            <div class="w-10 h-10 rounded-lg bg-primary flex items-center justify-center text-white font-bold text-2xl">G</div>
            <span class="text-2xl font-bold text-white tracking-tight">GoalIn Edu</span>
          </div>
          <p class="text-sm leading-relaxed text-slate-400">
            Nền tảng định hướng nghề nghiệp thực chiến dành cho Gen Z. Kết nối trực tiếp với các HR Manager và Chuyên gia đầu ngành để vẽ đúng lộ trình tương lai của bạn.
          </p>
          <div class="flex gap-4">
            <a href="#" class="w-10 h-10 rounded-full bg-slate-800 flex items-center justify-center hover:bg-primary hover:text-white transition-all duration-300">
              <Facebook class="w-5 h-5" />
            </a>
            <a href="#" class="w-10 h-10 rounded-full bg-slate-800 flex items-center justify-center hover:bg-primary hover:text-white transition-all duration-300">
              <Linkedin class="w-5 h-5" />
            </a>
            <a href="#" class="w-10 h-10 rounded-full bg-slate-800 flex items-center justify-center hover:bg-primary hover:text-white transition-all duration-300">
              <Youtube class="w-5 h-5" />
            </a>
          </div>
        </div>

        <div>
          <h3 class="text-white font-bold text-lg mb-6 flex items-center gap-2">
            <span class="w-1 h-6 bg-secondary rounded-full"></span>
            Dành cho Học viên
          </h3>
          <ul class="space-y-4">
            <li v-for="(item, idx) in studentLinks" :key="idx">
              <router-link :to="{ name: item.routeName }" class="group flex items-center gap-2 text-sm hover:text-white transition-colors">
                <ArrowRight class="w-3 h-3 text-slate-500 group-hover:text-secondary transition-all" />
                {{ item.label }}
              </router-link>
            </li>
          </ul>
        </div>

        <div>
          <h3 class="text-white font-bold text-lg mb-6 flex items-center gap-2">
            <span class="w-1 h-6 bg-primary rounded-full"></span>
            Về GoalIn
          </h3>
          <ul class="space-y-4">
            <li v-for="(item, idx) in aboutLinks" :key="idx">
              <router-link :to="{ name: item.routeName }" class="text-sm hover:text-white transition-colors hover:underline decoration-slate-600 underline-offset-4">
                {{ item.label }}
              </router-link>
            </li>
          </ul>
        </div>

        <div>
          <h3 class="text-white font-bold text-lg mb-6">Liên hệ tư vấn</h3>
          <div class="space-y-4">
            <div class="flex items-start gap-3">
              <MapPin class="w-5 h-5 text-primary mt-1 shrink-0" />
              <span class="text-sm">Tầng 3, Tòa nhà TechHub, 16A Lê Hồng Phong, TP.HCM</span>
            </div>
            <div class="flex items-center gap-3">
              <Phone class="w-5 h-5 text-primary shrink-0" />
              <span class="text-sm font-bold text-white">1900 6868 (Hotline 24/7)</span>
            </div>
            <div class="flex items-center gap-3">
              <Mail class="w-5 h-5 text-primary shrink-0" />
              <a href="mailto:tuvan@goalin.edu.vn" class="text-sm hover:text-white">tuvan@goalin.edu.vn</a>
            </div>
            
            <div class="pt-6 mt-6 border-t border-slate-800">
              <p class="text-xs text-slate-500 mb-2">Chứng nhận uy tín:</p>
              <div class="flex gap-3 opacity-70 grayscale hover:grayscale-0 transition-all duration-500">
                <div class="h-8 w-12 bg-white/10 rounded"></div>
                <div class="h-8 w-12 bg-white/10 rounded"></div>
                <div class="h-8 w-12 bg-white/10 rounded"></div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </div>

    <div class="bg-black/20 py-6 border-t border-slate-800">
      <div class="container mx-auto px-4 flex flex-col md:flex-row justify-between items-center gap-4 text-xs text-slate-500">
        <p>&copy; 2026 GoalIn Education. All rights reserved.</p>
        <div class="flex gap-6">
          <router-link :to="{ name: 'public-terms' }" class="hover:text-slate-300">Điều khoản sử dụng</router-link>
          <router-link :to="{ name: 'public-privacy' }" class="hover:text-slate-300">Chính sách bảo mật</router-link>
          <router-link :to="{ name: 'public-payment-policy' }" class="hover:text-slate-300">Chính sách thanh toán</router-link>
        </div>
      </div>
    </div>
  </footer>
</template>