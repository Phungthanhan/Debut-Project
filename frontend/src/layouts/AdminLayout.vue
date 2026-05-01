<script setup lang="ts">
import { computed } from "vue";
import { useRoute } from "vue-router";
import { useAppStore } from "@/stores/app.store";

// --- IMPORT ICONS TỪ ELEMENT PLUS ---
import {
  Odometer,
  UserFilled,
  Monitor,
  Expand,
  Fold,
  Bell,
  Share,
} from "@element-plus/icons-vue";

// --- IMPORT COMPONENT ---
import ThemePicker from "@/shared/components/ThemePicker.vue";
import UserDropdown from "@/shared/components/UserDropdown.vue";
import { useAuthStore } from "@/modules/auth/stores/auth.store"; 

const authStore = useAuthStore();
const route = useRoute();
const appStore = useAppStore();

// --- LOGIC ACTIVE MENU CHO CÁC TRANG CON ---
const activeMenu = computed<string>(() => {
  const { meta, path } = route;
  if (meta.activeMenu) {
    return meta.activeMenu as string;
  }
  return path;
});

const hasPermission = (permissionCode: string) => {
  const roles = authStore.user?.roles || [];
  if (roles.includes("SUPER_ADMIN")) return true;
  const permissions = authStore.user?.permissions || [];
  return permissions.includes(permissionCode);
};
</script>

<template>
  <el-container class="h-screen bg-[var(--el-bg-color-page)] overflow-hidden">
    <el-aside
      :width="appStore.isCollapse ? '64px' : '260px'"
      class="bg-[#001529] z-50 transition-all duration-300 flex flex-col shadow-lg"
    >
      <div
        class="h-16 flex items-center px-5 bg-[#002140] gap-3 border-b border-[#001529] overflow-hidden"
      >
        <div
          class="min-w-[32px] h-8 bg-red-500 rounded-lg text-white flex items-center justify-center font-black text-base shadow-sm"
        >
          SA
        </div>
        <span
          class="text-white font-bold text-base whitespace-nowrap transition-opacity duration-200 tracking-wide"
          v-show="!appStore.isCollapse"
        >
          Super Admin
        </span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="appStore.isCollapse"
        background-color="#001529"
        text-color="#bfcbd9"
        active-text-color="#fff"
        router
        unique-opened
        class="border-r-0 flex-1 overflow-x-hidden custom-menu"
      >
        <el-menu-item index="/super-admin/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>Dashboard Tổng quan</template>
        </el-menu-item>

        <el-sub-menu index="system-management">
          <template #title>
            <el-icon><Monitor /></el-icon>
            <span>Cấu hình Hệ thống</span>
          </template>
          <el-menu-item index="/super-admin/system-config"
            >Cấu hình tham số</el-menu-item
          >
          <el-menu-item index="/super-admin/audit-logs"
            >Nhật ký Hoạt động (Logs)</el-menu-item
          >
        </el-sub-menu>

        <el-sub-menu index="user-management">
          <template #title>
            <el-icon><UserFilled /></el-icon>
            <span>Quản trị Người dùng</span>
          </template>
          <el-menu-item index="/super-admin/admins"
            >Danh sách Quản trị viên</el-menu-item
          >
          <el-menu-item index="/super-admin/roles"
            >Phân quyền cho vai trò (Roles)</el-menu-item
          >
        </el-sub-menu>

        <el-sub-menu index="referral-management">
          <template #title>
            <el-icon><Share /></el-icon>
            <span>Chiến dịch Referral</span>
          </template>
          <el-menu-item index="/super-admin/referral-campaigns"
            >Cấu hình Chiến dịch</el-menu-item
          >
          <el-menu-item index="/super-admin/referral-default-config"
            >Cấu hình Mặc định</el-menu-item
          >

        </el-sub-menu>

        <el-sub-menu
          index="/operator"
          v-if="hasPermission('OPERATING_ACTION_EXECUTE')"
        >
          <template #title>
            <el-icon><VideoCamera /></el-icon>
            <span>Vận hành Lớp học</span>
          </template>
          <el-menu-item index="/operator/dashboard">
            <el-icon><VideoPlay /></el-icon>Lịch trực của tôi
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container direction="vertical" class="flex-1">
      <el-header
        class="bg-[var(--el-bg-color)] h-16 flex items-center justify-between px-6 border-b border-[var(--el-border-color-light)] shadow-sm z-10"
      >
        <div class="flex items-center gap-5">
          <el-icon
            class="cursor-pointer text-[22px] text-[var(--el-text-color-regular)] hover:text-blue-500 transition-colors"
            @click="appStore.toggleSidebar"
          >
            <component :is="appStore.isCollapse ? Expand : Fold" />
          </el-icon>
          <el-breadcrumb separator="/" class="hidden sm:block">
            <el-breadcrumb-item>Super Admin</el-breadcrumb-item>
            <el-breadcrumb-item class="font-bold">{{
              route.meta.title
            }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="flex items-center gap-5">
          <ThemePicker />
          <el-badge :value="0" :hidden="true" is-dot>
            <el-icon
              :size="20"
              class="cursor-pointer text-gray-500 hover:text-gray-900 transition-colors"
              ><Bell
            /></el-icon>
          </el-badge>
          <el-divider direction="vertical" />
          <UserDropdown />
        </div>
      </el-header>

      <el-main
        class="p-6 bg-[var(--el-bg-color-page)] overflow-y-auto w-full h-full relative"
      >
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" :key="$route.fullPath"/>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
/* Custom CSS cho Menu Super Admin (Màu đỏ làm điểm nhấn thay vì xanh blue) */
.custom-menu :deep(.el-menu-item.is-active) {
  background-color: #002140 !important;
  color: #f87171 !important; /* Màu đỏ nhạt đặc trưng của Super Admin */
  border-right: 3px solid #f87171;
}
.custom-menu :deep(.el-sub-menu__title:hover),
.custom-menu :deep(.el-menu-item:hover) {
  background-color: #002140 !important;
}

/* ANIMATION CHUYỂN TRANG MƯỢT MÀ */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
</style>
