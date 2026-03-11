<script setup lang="ts">
import { computed } from "vue";
import { useRoute } from "vue-router";
import { useAppStore } from "@/stores/app.store";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { 
  HomeFilled, DataAnalysis, Management, TrendCharts, Share, Monitor, Bell, Expand, Fold 
} from "@element-plus/icons-vue";
import ThemePicker from "@/shared/components/ThemePicker.vue";
import UserDropdown from "@/shared/components/UserDropdown.vue";

const appStore = useAppStore();
const authStore = useAuthStore();
const route = useRoute();

const hasPermission = (code: string) => {
  if (authStore.user?.roles?.includes("SUPER_ADMIN")) return true;
  return authStore.permissions?.includes(code);
};
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="appStore.isCollapse ? '64px' : '240px'" class="aside-menu transition-all duration-300">
      <div class="logo-area">
        <div class="logo-icon">G</div>
        <span v-show="!appStore.isCollapse" class="logo-text">Goalin Admin</span>
      </div>

      <el-menu :default-active="route.path" :collapse="appStore.isCollapse" background-color="#001529" 
        text-color="#bfcbd9" active-text-color="#409EFF" router class="border-r-0">
        <el-menu-item index="/"><el-icon><HomeFilled /></el-icon><template #title>Dashboard</template></el-menu-item>
        
        <el-sub-menu index="/admin/disc">
          <template #title><el-icon><DataAnalysis /></el-icon><span>Quản lý DISC</span></template>
          <el-menu-item index="/admin/disc/templates">Đề thi</el-menu-item>
          <el-menu-item index="/admin/disc/results">Kết quả</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/education">
          <template #title><el-icon><Management /></el-icon><span>Đào tạo</span></template>
          <el-menu-item index="/classes">Danh sách lớp</el-menu-item>
          <el-menu-item index="/admin/workshop-proposals">Workshop</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/admin/referrals"><el-icon><Share /></el-icon><template #title>Referral</template></el-menu-item>
        <el-menu-item index="/system"><el-icon><Monitor /></el-icon><template #title>Hệ thống</template></el-menu-item>
      </el-menu>
    </el-aside>

    <el-container direction="vertical">
      <el-header class="main-header">
        <div class="header-left">
          <el-icon class="toggle-btn" @click="appStore.toggleSidebar"><component :is="appStore.isCollapse ? Expand : Fold" /></el-icon>
          <el-breadcrumb separator="/" class="hidden-xs-only">
            <el-breadcrumb-item>Portal</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <ThemePicker />
          <el-badge :value="12" class="noti-badge"><el-icon :size="20"><Bell /></el-icon></el-badge>
          <el-divider direction="vertical" />
          <UserDropdown />
        </div>
      </el-header>

      <el-main class="content-body">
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
.layout-container { height: 100vh; background-color: var(--el-bg-color-page); }
.aside-menu { background: #001529; }
.logo-area { height: 60px; display: flex; align-items: center; justify-content: center; background: #002140; }
.logo-icon { width: 30px; height: 30px; background: #409EFF; border-radius: 4px; color: #fff; display: flex; align-items: center; justify-content: center; font-weight: bold; }
.logo-text { color: #fff; margin-left: 10px; font-weight: 700; }

.main-header { height: 64px; display: flex; align-items: center; justify-content: space-between; background: var(--el-bg-color); padding: 0 24px; box-shadow: 0 1px 4px rgba(0,0,0,0.08); }
.header-left, .header-right { display: flex; align-items: center; gap: 20px; }
.toggle-btn { cursor: pointer; font-size: 20px; color: var(--el-text-color-regular); }
.content-body { background: var(--el-bg-color-page); padding: 24px; overflow-y: auto; }
</style>