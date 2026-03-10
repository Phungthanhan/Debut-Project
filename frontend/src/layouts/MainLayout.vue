<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRoute, useRouter, type RouteLocationMatched } from 'vue-router';
import { useAppStore } from '@/stores/app.store';
import { useAuthStore } from '@/modules/auth/stores/auth.store'; // Auth Store
import { useNotificationStore } from '@/modules/notification/stores/notification.store'; // Noti Store
import NotificationPopup from '@/modules/notification/components/NotificationPopup.vue'; // Popup component

// Tổng hợp Import toàn bộ Icon từ cả File 1 và File 2
import {
  Expand, Fold, Moon, Sunny, Bell, UserFilled, Monitor, Setting, House,
  DataAnalysis, Document, Trophy, CircleCheck, Clock, ChatLineRound, HomeFilled,
  User, Reading, Key, VideoPlay, Notebook, Money, Files, Calendar, Management, TrendCharts
} from '@element-plus/icons-vue';

// --- Init Stores ---
const appStore = useAppStore();
const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const notiStore = useNotificationStore(); 

// --- Computed & Logic (Gộp từ cả 2 file) ---

// [FILE 1 & 2] Lấy breadcrumbs
const breadcrumbs = computed(() => {
  return route.matched.filter((item: RouteLocationMatched) =>
    item.meta && item.meta.title
  );
});

// [FILE 1 & 2] Active Menu
const activeMenu = computed<string>(() => {
  const { meta, path } = route;
  if (meta.activeMenu) {
    return meta.activeMenu as string;
  }
  return path;
});

// [FILE 1] Lấy thông tin user hiện tại
const currentUser = computed(() => authStore.user);

// [FILE 2] Lấy danh sách roles để check quyền hiển thị menu
const userRoles = computed(() => authStore.user?.roles || []);

// [FILE 2] Hàm check quyền động
const hasPermission = (permissionCode: string) => {
  const roles = authStore.user?.roles || [];
  if (roles.includes("SUPER_ADMIN")) return true; // Super Admin luôn full quyền
  const permissions = authStore.user?.permissions || [];
  return permissions.includes(permissionCode);
};

// [FILE 1] Xử lý đăng xuất
const handleLogout = async () => {
  await authStore.logout(); // Xóa token, role
  router.push('/auth/login'); // Đá về trang login
};

// [FILE 1] Gọi API lấy số lượng tin chưa đọc ngay khi load trang
onMounted(() => {
  notiStore.fetchNotifications(true);
});
</script>

<template>
  <el-container class="layout-container">

    <el-aside :width="appStore.isCollapse ? '64px' : '240px'" class="aside-menu transition-width duration-300">
      <div class="logo-area">
        <img src="https://element-plus.org/images/element-plus-logo.svg" alt="Logo" class="w-8 h-8" />
        <span v-show="!appStore.isCollapse" class="logo-text ml-3 truncate">Goalin System</span>
      </div>

      <el-menu :default-active="activeMenu" class="el-menu-vertical border-r-0" :collapse="appStore.isCollapse"
        background-color="#001529" text-color="#bfcbd9" active-text-color="#409EFF" :collapse-transition="false" router
        unique-opened>
        
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <template #title>Dashboard</template>
        </el-menu-item>

        <el-sub-menu index="/admin/disc">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>Quản lý DISC</span>
          </template>
          <el-menu-item index="/admin/disc/templates">
            <el-icon><Document /></el-icon>
            <span>Danh sách Đề thi</span>
          </el-menu-item>
          <el-menu-item index="/admin/disc/attempts">
            <el-icon><Trophy /></el-icon>
            <span>Kết quả thi</span>
          </el-menu-item>
          <el-menu-item index="/admin/disc/queue">
            <el-icon><CircleCheck /></el-icon>
            <span>Kết quả chi tiết</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/class-preparation">
          <template #title>
            <el-icon><Calendar /></el-icon>
            <span>Quản lý lịch training</span>
          </template>
          <el-menu-item index="/class-preparation/schedule">
            <el-icon><Clock /></el-icon>
            <span>Lịch training của tôi</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/users">
          <template #title>
            <el-icon><UserFilled /></el-icon>
            <span>Quản lý người dùng</span>
          </template>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>Danh sách người dùng</span>
          </el-menu-item>
          <el-menu-item index="/admin/roles">
            <el-icon><Key /></el-icon>
            <span>Phân quyền</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/education">
          <template #title>
            <el-icon><Management /></el-icon>
            <span>Quản lý lớp học</span>
          </template>
          <el-menu-item index="/admin/coaching-sessions">
            <el-icon><VideoPlay /></el-icon>
            <span>Lớp coaching 1:1</span>
          </el-menu-item>
          <el-menu-item index="/admin/workshop-proposals">
            <el-icon><Reading /></el-icon>
            <span>Danh sách Workshop</span>
          </el-menu-item>
          <el-menu-item index="/classes">
            <el-icon><Notebook /></el-icon>
            <span>Danh sách lớp</span>
          </el-menu-item>
          <el-menu-item index="/admin/service-packages">
            <el-icon><Money /></el-icon>
            <span>Gói dịch vụ</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/feedback">
          <template #title>
            <el-icon><ChatLineRound /></el-icon>
            <span>Quản lý feedback</span>
          </template>
          <el-menu-item index="/admin/feedback-forms">
            <el-icon><Files /></el-icon>
            <span>Danh sách Form</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/finance" v-if="hasPermission('FINANCE_VIEW')">
          <template #title>
            <el-icon><TrendCharts /></el-icon>
            <span>Quản lý Tài chính</span>
          </template>
          <el-menu-item index="/finance/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>Báo cáo & Thống kê</span>
          </el-menu-item>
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
          <el-icon class="cursor-pointer text-xl hover:text-[var(--color-primary)] transition-colors"
            @click="appStore.toggleSidebar">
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

          <el-popover placement="bottom" :width="350" trigger="click" popper-class="!p-0">
            <template #reference>
              <div class="cursor-pointer relative mt-1 mx-2">
                <el-badge :value="notiStore.unreadCount" :max="99" :hidden="notiStore.unreadCount === 0">
                  <el-button circle text>
                    <el-icon :size="20"><Bell /></el-icon>
                  </el-button>
                </el-badge>
              </div>
            </template>
            <NotificationPopup />
          </el-popover>

          <el-dropdown trigger="click" class="cursor-pointer">
            <div class="flex items-center gap-2 outline-none">
              <el-avatar :size="32"
                :src="currentUser?.profile?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
              <div class="flex flex-col text-right">
                <span class="text-sm font-medium text-gray-700 dark:text-gray-200 leading-none">
                  {{ currentUser?.fullName || 'User' }}
                </span>
                <span class="text-[10px] text-gray-500 mt-1">
                  {{ authStore.isInstructor ? 'Giảng viên' : (authStore.isStudent ? 'Học viên' : 'Admin') }}
                </span>
              </div>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>Hồ sơ cá nhân</el-dropdown-item>
                <el-dropdown-item>Đổi mật khẩu</el-dropdown-item>
                
                <el-dropdown-item 
                  v-if="userRoles.includes('INSTRUCTOR') || userRoles.includes('SUPER_ADMIN')" 
                  @click="router.push('/instructor/dashboard')"
                >
                  <el-icon><Monitor /></el-icon> Chế độ Giảng viên
                </el-dropdown-item>

                <el-dropdown-item divided @click="handleLogout">
                  <span class="text-red-500">Đăng xuất</span>
                </el-dropdown-item>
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
.transition-width {
  transition: width 0.3s cubic-bezier(0.2, 0, 0, 1) 0s;
}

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
:global(.dark) .main-header {
  background: #1d1e1f;
  color: #fff;
  border-bottom: 1px solid #333;
}
</style>