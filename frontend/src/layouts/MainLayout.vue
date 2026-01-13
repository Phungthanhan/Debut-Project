<script setup lang="ts">
import { computed } from 'vue';
import { useRoute, useRouter, type RouteLocationMatched } from 'vue-router';
import { useAppStore } from '@/stores/app';
import {
  Expand,
  Fold,
  Moon,
  Sunny,
  Bell,
  UserFilled,
  Monitor,
  Setting,
  House
} from '@element-plus/icons-vue';

// --- Init ---
const appStore = useAppStore();
const route = useRoute();
const router = useRouter();

// --- Types ---
// (Optional) Nếu dự án bạn chưa định nghĩa RouteMeta toàn cục, 
// TypeScript có thể cảnh báo `title` không tồn tại.
// Đoạn code dưới đây hoạt động tốt với setup mặc định của Vue Router.

// --- Computed & Logic ---
const breadcrumbs = computed(() => {
  // Lọc các route có meta.title để hiển thị
  return route.matched.filter((item: RouteLocationMatched) => 
    item.meta && item.meta.title
  );
});

const activeMenu = computed<string>(() => route.path);

// Xử lý đăng xuất
const handleLogout = () => {
  console.log('User logged out');
  router.push('/login');
};
</script>

<template>
  <el-container class="layout-container">
    
    <el-aside 
      :width="appStore.isCollapse ? '64px' : '240px'" 
      class="aside-menu transition-width duration-300"
    >
      <div class="logo-area">
        <img src="https://element-plus.org/images/element-plus-logo.svg" alt="Logo" class="w-8 h-8" />
        <span v-show="!appStore.isCollapse" class="logo-text ml-3 truncate">Goalin System</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical border-r-0"
        :collapse="appStore.isCollapse"
        background-color="#001529"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        :collapse-transition="false" 
        router
      >
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <template #title>Dashboard</template>
        </el-menu-item>

        <el-sub-menu index="/users">
          <template #title>
            <el-icon><UserFilled /></el-icon>
            <span>Quản lý người dùng</span>
          </template>
          <el-menu-item index="/users/list">Danh sách</el-menu-item>
          <el-menu-item index="/users/roles">Phân quyền</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/system">
          <el-icon><Monitor /></el-icon>
          <template #title>Hệ thống</template>
        </el-menu-item>

        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <template #title>Cài đặt</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      
      <el-header class="main-header flex items-center justify-between px-5 h-[60px] bg-white shadow-sm relative z-10">
        <div class="flex items-center gap-5">
          <el-icon 
            class="cursor-pointer text-xl hover:text-blue-500 transition-colors" 
            @click="appStore.toggleSidebar"
          >
            <component :is="appStore.isCollapse ? Expand : Fold" />
          </el-icon>

          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">Home</el-breadcrumb-item>
            <el-breadcrumb-item v-for="(item, index) in breadcrumbs" :key="index">
              {{ item.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="flex items-center gap-5">
          <el-tooltip content="Giao diện tối/sáng" placement="bottom">
            <el-button circle text @click="appStore.toggleTheme">
              <el-icon :size="20">
                <component :is="appStore.isDark ? Moon : Sunny" />
              </el-icon>
            </el-button>
          </el-tooltip>

          <el-badge :value="12" class="mt-1">
            <el-button circle text>
              <el-icon :size="20"><Bell /></el-icon>
            </el-button>
          </el-badge>

          <el-dropdown trigger="click" class="cursor-pointer">
            <div class="flex items-center gap-2 outline-none">
              <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
              <span class="text-sm font-medium text-gray-700 dark:text-gray-200">Admin User</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>Hồ sơ cá nhân</el-dropdown-item>
                <el-dropdown-item>Đổi mật khẩu</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">Đăng xuất</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="bg-[#f0f2f5] dark:bg-[#141414] p-5 overflow-x-hidden">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
/* --- Layout Global --- */
.layout-container {
  height: 100vh;
  width: 100%;
}

/* --- Sidebar Customization --- */
.aside-menu {
  background-color: #001529;
  color: #fff;
  overflow: hidden;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
  display: flex;
  flex-direction: column;
}

/* Fix border bên phải của menu Element Plus */
.el-menu-vertical:not(.el-menu--collapse) {
  width: 240px;
}
.el-menu-vertical {
  border-right: none;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #002140;
  overflow: hidden;
}

.logo-text {
  font-weight: 700;
  font-size: 18px;
  color: white;
}

/* --- Transition Effects --- */
/* Sidebar Width Transition */
.transition-width {
  transition: width 0.3s cubic-bezier(0.2, 0, 0, 1) 0s;
}

/* Router View Fade-Slide Effect */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

/* --- Dark Mode Overrides --- */
/* Nếu bạn dùng class .dark ở html tag */
:global(.dark) .main-header {
  background: #1d1e1f;
  color: #fff;
  border-bottom: 1px solid #333;
}
</style>