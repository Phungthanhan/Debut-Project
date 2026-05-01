<script setup lang="ts">
import { computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { UserFilled, ArrowDown, Document, Trophy, House } from '@element-plus/icons-vue';

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();

// Kiểm tra xem user đã login chưa
const isLoggedIn = computed(() => !!authStore.accessToken);
const currentUser = computed(() => authStore.user);

const handleLogout = async () => {
  await authStore.logout();
  router.push('/auth/login');
};

const handleLogin = () => {
  router.push('/auth/login');
};

// Active menu dựa trên route hiện tại
const activeMenu = computed(() => route.path);
</script>

<template>
  <el-container class="client-layout min-h-screen flex flex-col">
    <el-header class="client-header sticky top-0 z-50 bg-white shadow-sm px-0">
      <div class="container mx-auto h-full flex items-center justify-between px-4">
        
        <div class="flex items-center gap-2 cursor-pointer" @click="router.push('/')">
          <img src="https://element-plus.org/images/element-plus-logo.svg" alt="Logo" class="w-8 h-8" />
          <span class="text-xl font-bold text-[#002140] hidden sm:block">Goalin DISC</span>
        </div>

        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          class="header-menu border-none bg-transparent flex-1 justify-center min-w-0"
          :ellipsis="false"
          router
        >
          <el-menu-item index="/">
            <el-icon><House /></el-icon> Trang chủ
          </el-menu-item>
          <el-menu-item index="/disc/library">
            <el-icon><Document /></el-icon> Thư viện Test
          </el-menu-item>
          <el-menu-item index="/disc/my-results" v-if="isLoggedIn">
            <el-icon><Trophy /></el-icon> Kết quả của tôi
          </el-menu-item>
        </el-menu>

        <div class="flex items-center gap-4">
          <template v-if="isLoggedIn">
            <el-dropdown trigger="click">
              <div class="flex items-center gap-2 cursor-pointer hover:bg-gray-100 p-1 rounded transition">
                <el-avatar :size="32" :src="currentUser?.profile?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                <span class="text-sm font-medium text-gray-700 hidden sm:block">
                  {{ currentUser?.fullName || 'Học viên' }}
                </span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/profile')">Hồ sơ cá nhân</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout" class="text-red-500">Đăng xuất</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>

          <template v-else>
            <el-button text @click="router.push('/auth/register')">Đăng ký</el-button>
            <el-button type="primary" round @click="handleLogin">Đăng nhập</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <el-main class="bg-gray-50 p-0 flex-grow">
      <div class="w-full min-h-[calc(100vh-60px-200px)]"> 
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" :key="$route.fullPath"/>
          </transition>
        </router-view>
      </div>
    </el-main>

    <el-footer class="bg-[#001529] text-gray-400 py-8 h-auto">
      <div class="container mx-auto px-4 grid grid-cols-1 md:grid-cols-3 gap-8 text-sm">
        <div>
          <h4 class="text-white font-bold text-lg mb-4">Goalin System</h4>
          <p>Hệ thống đánh giá năng lực và tính cách hàng đầu.</p>
        </div>
        <div>
          <h4 class="text-white font-bold mb-4">Liên kết</h4>
          <ul class="space-y-2">
            <li><a href="#" class="hover:text-white">Về chúng tôi</a></li>
            <li><a href="#" class="hover:text-white">Điều khoản sử dụng</a></li>
          </ul>
        </div>
        <div>
          <h4 class="text-white font-bold mb-4">Liên hệ</h4>
          <p>Email: support@goalin.com</p>
        </div>
      </div>
      <div class="text-center mt-8 pt-4 border-t border-gray-700">
        © 2026 Goalin System. All rights reserved.
      </div>
    </el-footer>
  </el-container>
</template>

<style scoped>
.header-menu :deep(.el-menu-item) {
  font-weight: 500;
  font-size: 15px;
}
.header-menu :deep(.el-menu-item:hover) {
  background-color: transparent !important;
  color: var(--el-color-primary) !important;
}
.header-menu :deep(.el-menu-item.is-active) {
  border-bottom: 2px solid var(--el-color-primary);
  color: var(--el-color-primary) !important;
}
/* Animation chuyển trang */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>