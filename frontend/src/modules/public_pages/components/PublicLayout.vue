// frontend/src/modules/public_pages/components/PublicLayout.vue
<script setup lang="ts">
import { ref } from 'vue';
import { RouterView, RouterLink, useRouter } from 'vue-router';
import { ElDrawer, ElIcon } from 'element-plus';
import { Menu, Close, Location, Timer, Message } from '@element-plus/icons-vue';

// 🔥 IMPORT AUTH STORE ĐỂ KIỂM TRA TRẠNG THÁI ĐĂNG NHẬP
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import imgLogo from '@/assets/images/about/Logo.png';

const isMobileMenuOpen = ref(false);
const authStore = useAuthStore();
const router = useRouter();

// Tự động điều hướng đến đúng Dashboard của từng Role
const goToDashboard = () => {
  const roles = authStore.user?.roles || [];
  if (roles.includes("SUPER_ADMIN")) router.push("/super-admin/dashboard");
  else if (roles.includes("INSTRUCTOR")) router.push("/instructor/dashboard");
  else if (roles.includes("STUDENT") && roles.length === 1) router.push("/enrollment/my-learning");
  else router.push("/portal/dashboard");
};

// Đăng xuất từ Mobile Menu
const handleLogout = async () => {
  isMobileMenuOpen.value = false;
  await authStore.logout();
  router.push('/auth/login');
};
</script>

<template>
  <div class="public-layout flex flex-col min-h-screen bg-white font-sans">
    <header class="fixed top-0 left-0 right-0 bg-white/90 backdrop-blur-md z-50 border-b border-[var(--border-color)] shadow-sm">
      <div class="container mx-auto px-4 h-20 flex items-center justify-between">
        <router-link to="/" class="flex items-center gap-2 z-50">
          <img :src="imgLogo" alt="GoalIn Logo" class="h-10 w-auto" />
          <span class="text-2xl font-black text-[var(--color-primary)] tracking-tight">GoalIn Edu</span>
        </router-link>

        <nav class="hidden lg:flex items-center gap-8">
          <router-link to="/" class="nav-link">Trang chủ</router-link>
          <router-link to="/about-us" class="nav-link">Về chúng tôi</router-link>
          <router-link to="/disc-method" class="nav-link">DISC Test</router-link>
          <router-link to="/enrollment/packages" class="nav-link">Khóa học</router-link>
          <router-link to="/contact" class="nav-link">Liên hệ</router-link>
        </nav>

        <div class="hidden lg:flex items-center gap-4">
          <template v-if="authStore.isAuthenticated">
            <div class="flex items-center gap-3">
              <span class="text-sm font-medium text-[var(--text-secondary)]">
                Xin chào, <strong class="text-[var(--color-primary)]">{{ authStore.user?.fullName || 'bạn' }}</strong>
              </span>
              <button @click="goToDashboard" class="bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)] text-white px-5 py-2.5 rounded-full font-bold transition-all shadow-md hover:shadow-lg hover:-translate-y-0.5">
                Vào Không gian làm việc
              </button>
            </div>
          </template>

          <template v-else>
            <router-link to="/auth/login" class="text-[var(--text-secondary)] hover:text-[var(--color-primary)] font-semibold transition-colors">
              Đăng nhập
            </router-link>
            <router-link to="/auth/register">
              <button class="bg-[var(--color-primary)] hover:bg-[var(--color-primary-dark)] text-white px-6 py-2.5 rounded-full font-bold transition-all shadow-md hover:shadow-lg hover:-translate-y-0.5">
                Đăng ký ngay
              </button>
            </router-link>
          </template>
        </div>

        <button class="lg:hidden p-2 text-[var(--text-primary)] hover:text-[var(--color-primary)] transition-colors z-50" @click="isMobileMenuOpen = !isMobileMenuOpen">
          <el-icon :size="28">
            <Menu v-if="!isMobileMenuOpen" />
            <Close v-else />
          </el-icon>
        </button>
      </div>
    </header>

    <div v-show="isMobileMenuOpen" class="fixed inset-0 bg-black/20 z-40 lg:hidden backdrop-blur-sm" @click="isMobileMenuOpen = false"></div>
    
    <div class="fixed top-0 right-0 bottom-0 w-[280px] bg-white z-40 lg:hidden transform transition-transform duration-300 ease-in-out shadow-2xl flex flex-col" :class="isMobileMenuOpen ? 'translate-x-0' : 'translate-x-full'">
      <div class="p-6 pt-24 flex-1 overflow-y-auto">
        <nav class="flex flex-col gap-6">
          <router-link to="/" class="mobile-nav-link" @click="isMobileMenuOpen = false">Trang chủ</router-link>
          <router-link to="/about-us" class="mobile-nav-link" @click="isMobileMenuOpen = false">Về chúng tôi</router-link>
          <router-link to="/disc-method" class="mobile-nav-link" @click="isMobileMenuOpen = false">DISC Test</router-link>
          <router-link to="/enrollment/packages" class="mobile-nav-link" @click="isMobileMenuOpen = false">Khóa học</router-link>
          <router-link to="/contact" class="mobile-nav-link" @click="isMobileMenuOpen = false">Liên hệ</router-link>
        </nav>

        <div class="flex flex-col gap-3 mt-8 pt-6 border-t border-[var(--border-color)]">
          <template v-if="authStore.isAuthenticated">
            <button @click="() => { isMobileMenuOpen = false; goToDashboard(); }" class="w-full text-center py-3 rounded-xl bg-[var(--color-primary)] text-white font-bold">
              Vào Không gian làm việc
            </button>
            <button @click="handleLogout" class="w-full text-center py-3 rounded-xl border-2 border-red-500 text-red-500 font-bold">
              Đăng xuất
            </button>
          </template>
          <template v-else>
            <router-link to="/auth/login" @click="isMobileMenuOpen = false" class="w-full text-center py-3 rounded-xl border-2 border-[var(--color-primary)] text-[var(--color-primary)] font-bold">
              Đăng nhập
            </router-link>
            <router-link to="/auth/register" @click="isMobileMenuOpen = false" class="w-full text-center py-3 rounded-xl bg-[var(--color-primary)] text-white font-bold">
              Đăng ký ngay
            </router-link>
          </template>
        </div>
      </div>
    </div>

    <main class="flex-1 pt-20">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

  </div>
</template>

<style scoped>
.nav-link {
  color: var(--text-secondary);
  font-weight: 600;
  font-size: 0.95rem;
  transition: all 0.2s ease;
  position: relative;
}
.nav-link:hover { color: var(--color-primary); }
.nav-link.router-link-active { color: var(--color-primary); }
.nav-link::after {
  content: ''; position: absolute; bottom: -4px; left: 0; width: 0; height: 2px;
  background-color: var(--color-primary); transition: width 0.3s ease; border-radius: 2px;
}
.nav-link.router-link-active::after { width: 100%; }

.mobile-nav-link {
  font-size: 1.1rem; font-weight: 700; color: var(--text-primary); transition: color 0.2s ease;
}
.mobile-nav-link:hover { color: var(--color-primary); }
.mobile-nav-link.router-link-active { color: var(--color-primary); }

.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>