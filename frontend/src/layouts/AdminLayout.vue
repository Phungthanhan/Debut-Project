<script setup lang="ts">
import { useRoute } from "vue-router";
import { useAppStore } from "@/stores/app.store";
import { 
  Odometer, User, Monitor, Expand, Fold, Bell, Share
} from "@element-plus/icons-vue";
import ThemePicker from "@/shared/components/ThemePicker.vue";
import UserDropdown from "@/shared/components/UserDropdown.vue";

const route = useRoute();
const appStore = useAppStore();
</script>

<template>
  <el-container class="h-screen bg-[var(--el-bg-color-page)] overflow-hidden">
    
    <el-aside :width="appStore.isCollapse ? '64px' : '260px'" class="bg-[#001529] z-50 transition-all duration-300 flex flex-col shadow-lg">
      
      <div class="h-16 flex items-center px-5 bg-[#002140] gap-3 border-b border-[#001529] overflow-hidden">
        <div class="min-w-[32px] h-8 bg-red-400 rounded-lg text-white flex items-center justify-center font-bold text-base">
          S
        </div>
        <span class="text-white font-bold text-base whitespace-nowrap transition-opacity duration-200" v-show="!appStore.isCollapse">
          Super Admin
        </span>
      </div>

      <el-menu :default-active="route.path" :collapse="appStore.isCollapse" background-color="#001529" 
        text-color="#bfcbd9" active-text-color="#fff" router class="border-r-0 flex-1 overflow-x-hidden">
        
        <el-menu-item index="/super-admin/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>Dashboard</template>
        </el-menu-item>
        
        <el-sub-menu index="/super-admin/admins">
          <template #title><el-icon><User /></el-icon><span>Danh sách Admin</span></template>
          <el-menu-item index="/super-admin/roles">Phân quyền</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/super-admin/referral-campaigns">
          <el-icon><Share /></el-icon>
          <template #title>Cấu hình Referral</template>
        </el-menu-item>

        <el-sub-menu index="/super-admin/system-config">
          <template #title><el-icon><Monitor /></el-icon><span>Cấu hình Hệ thống</span></template>
          <el-menu-item index="/super-admin/audit-logs">Nhật ký Logs</el-menu-item>
        </el-sub-menu>

      </el-menu>
    </el-aside>

    <el-container direction="vertical" class="flex-1">
      
      <el-header class="bg-[var(--el-bg-color)] h-16 flex items-center justify-between px-6 border-b border-[var(--el-border-color-light)] shadow-sm z-10">
        <div class="flex items-center gap-5">
          <el-icon class="cursor-pointer text-[22px] text-[var(--el-text-color-regular)] hover:text-blue-500 transition-colors" @click="appStore.toggleSidebar">
            <component :is="appStore.isCollapse ? Expand : Fold" />
          </el-icon>
          <el-breadcrumb separator="/" class="hidden sm:block">
            <el-breadcrumb-item>Super Admin</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="flex items-center gap-5">
          <ThemePicker />
          <el-badge :value="5" is-dot>
            <el-icon :size="20" class="cursor-pointer text-gray-500 hover:text-gray-900 transition-colors"><Bell /></el-icon>
          </el-badge>
          <el-divider direction="vertical" />
          <UserDropdown />
        </div>
      </el-header>

      <el-main class="p-6 bg-[var(--el-bg-color-page)] overflow-y-auto w-full h-full relative"> 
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
/* CHỈ GIỮ LẠI STYLE CHO TRANSITION ANIMATION ĐỂ MƯỢT MÀ */
.fade-transform-enter-active, .fade-transform-leave-active { transition: all 0.3s; }
.fade-transform-enter-from { opacity: 0; transform: translateX(-20px); }
.fade-transform-leave-to { opacity: 0; transform: translateX(20px); }
</style>