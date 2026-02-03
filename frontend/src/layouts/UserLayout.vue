<script setup lang="ts">
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { useRouter } from 'vue-router';
import { LogOut, User as UserIcon, BookOpen, Heart, Menu } from 'lucide-vue-next';
import AppFooter from '@/layouts/AppFooter.vue'; // 🔥 Import Footer mới

const authStore = useAuthStore();
const router = useRouter();

const handleLogout = async () => {
  await authStore.logout();
  router.push('/auth/login');
};
</script>

<template>
  <div class="min-h-screen bg-background flex flex-col font-sans text-foreground">
    
    <header class="bg-white/80 backdrop-blur-md border-b border-border sticky top-0 z-50 transition-all duration-300">
      <div class="container mx-auto px-4 h-20 flex items-center justify-between">
        
        <router-link to="/" class="flex items-center gap-3 group">
          <div class="w-10 h-10 rounded-xl bg-primary text-primary-foreground flex items-center justify-center font-bold text-xl shadow-lg shadow-primary/20 group-hover:scale-105 transition-transform">
            G
          </div>
          <div class="flex flex-col">
            <span class="font-bold text-lg leading-none tracking-tight text-slate-800">GoalIn</span>
            <span class="text-[10px] uppercase font-bold text-primary tracking-widest">Career Path</span>
          </div>
        </router-link>

        <nav class="hidden md:flex items-center gap-8 text-sm font-medium">
          <router-link to="/" class="text-slate-600 hover:text-primary transition">Trang chủ</router-link>
          
          <router-link to="/enrollment/packages" active-class="text-primary font-bold" class="text-slate-600 hover:text-primary transition flex items-center gap-1.5">
            <BookOpen class="w-4 h-4" /> Gói định hướng
          </router-link>
          
          <a href="#" class="text-slate-600 hover:text-primary transition">Đội ngũ Mentor</a>
          <a href="#" class="text-slate-600 hover:text-primary transition">Blog</a>
        </nav>

        <div class="flex items-center gap-4">
          <div v-if="authStore.user" class="flex items-center gap-3 group relative cursor-pointer">
            <div class="text-right hidden sm:block">
              <p class="text-sm font-bold text-slate-700 leading-tight">{{ authStore.user.fullName }}</p>
              <p class="text-[10px] text-muted-foreground uppercase">Học viên</p>
            </div>
            
            <div class="w-10 h-10 rounded-full bg-slate-100 border border-slate-200 flex items-center justify-center overflow-hidden transition ring-2 ring-transparent group-hover:ring-primary/20">
              <img v-if="authStore.user.avatar" :src="authStore.user.avatar" class="w-full h-full object-cover" />
              <UserIcon v-else class="w-5 h-5 text-slate-400" />
            </div>
            
            <div class="absolute right-0 top-full mt-3 w-56 bg-white border border-slate-100 rounded-xl shadow-xl opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-200 py-2 transform origin-top-right">
              <router-link to="/enrollment/my-learning" class="flex items-center gap-2 px-4 py-2.5 text-sm text-slate-600 hover:bg-slate-50 hover:text-primary transition">
                <Heart class="w-4 h-4" /> Lớp của tôi
              </router-link>
              <router-link to="/profile" class="flex items-center gap-2 px-4 py-2.5 text-sm text-slate-600 hover:bg-slate-50 hover:text-primary transition">
                <UserIcon class="w-4 h-4" /> Hồ sơ cá nhân
              </router-link>
              <div class="h-px bg-slate-100 my-1 mx-4"></div>
              <button @click="handleLogout" class="w-full text-left px-4 py-2.5 text-sm text-red-500 hover:bg-red-50 transition flex items-center gap-2">
                <LogOut class="w-4 h-4" /> Đăng xuất
              </button>
            </div>
          </div>

          <div v-else class="flex items-center gap-3">
            <router-link to="/auth/login" class="text-sm font-semibold text-slate-600 hover:text-primary px-3 py-2">
              Đăng nhập
            </router-link>
            <router-link to="/auth/register" class="text-sm font-bold bg-primary text-white px-5 py-2.5 rounded-full hover:bg-primary-hover shadow-lg shadow-primary/30 transition transform hover:-translate-y-0.5">
              Đăng ký
            </router-link>
          </div>
        </div>
      </div>
    </header>

    <main class="flex-1">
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
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>