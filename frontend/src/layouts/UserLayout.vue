<script setup lang="ts">
import { useAuthStore } from "@/modules/auth/stores/auth.store";
// Thêm icon History và GraduationCap từ Lucide cho menu học viên
import { BookOpen, Gift, History, GraduationCap } from "lucide-vue-next"; 
import AppFooter from "@/layouts/AppFooter.vue";
import UserDropdown from "@/shared/components/UserDropdown.vue";

const authStore = useAuthStore();
</script>

<template>
  <div class="min-h-screen bg-background flex flex-col font-sans text-foreground">
    <header class="bg-white/90 backdrop-blur-md border-b border-gray-100 sticky top-0 z-40 transition-all duration-300 shadow-sm">
      <div class="container mx-auto px-4 h-20 flex items-center justify-between">
        
        <router-link to="/" class="flex items-center gap-3 group">
          <div class="w-10 h-10 rounded-xl bg-primary text-white flex items-center justify-center font-bold text-xl shadow-lg shadow-primary/20 group-hover:scale-105 transition-transform">G</div>
          <div class="flex flex-col">
            <span class="font-bold text-lg leading-none tracking-tight text-slate-800">GoalIn</span>
            <span class="text-[10px] uppercase font-bold text-primary tracking-widest">Career Path</span>
          </div>
        </router-link>

        <nav class="hidden md:flex items-center gap-8 text-sm font-medium">
          <router-link to="/" exact-active-class="text-primary font-bold" class="text-slate-600 hover:text-primary transition">
            Trang chủ
          </router-link>
          
          <router-link to="/enrollment/packages" active-class="text-primary font-bold" class="text-slate-600 hover:text-primary transition flex items-center gap-1.5">
            <BookOpen class="w-4 h-4" /> Gói định hướng
          </router-link>

          <template v-if="authStore.user">
            <router-link to="/enrollment/my-learning" active-class="text-primary font-bold" class="text-slate-600 hover:text-primary transition flex items-center gap-1.5">
              <GraduationCap class="w-4 h-4" /> Lớp học của tôi
            </router-link>

            <router-link to="/enrollment/payment-history" active-class="text-primary font-bold" class="text-slate-600 hover:text-primary transition flex items-center gap-1.5">
              <History class="w-4 h-4" /> Lịch sử thanh toán
            </router-link>
          </template>
        </nav>

        <div class="flex items-center gap-4">
          <UserDropdown v-if="authStore.user" />
          
          <div v-else class="flex items-center gap-3">
            <router-link to="/auth/login" class="text-sm font-semibold text-slate-600 hover:text-primary px-3 py-2 transition">
              Đăng nhập
            </router-link>
            <router-link to="/auth/register" class="text-sm font-bold bg-primary text-white px-5 py-2.5 rounded-full hover:bg-primary-600 shadow-lg shadow-primary/30 transition transform hover:-translate-y-0.5">
              Đăng ký
            </router-link>
          </div>
        </div>
      </div>
    </header>

    <main class="flex-1 bg-gray-50/50">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <AppFooter />
  </div>
</template>

<style scoped>
/* Hiệu ứng chuyển trang mượt mà */
.fade-enter-active, .fade-leave-active { transition: opacity 0.25s ease-in-out; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>