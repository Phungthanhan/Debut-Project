<script setup lang="ts">
import { useRoute } from "vue-router";
import { useAppStore } from "@/stores/app.store";
import { 
  Odometer, User, Monitor, Expand, Fold, Bell, Money, Share 
} from "@element-plus/icons-vue";
import ThemePicker from "@/shared/components/ThemePicker.vue";
import UserDropdown from "@/shared/components/UserDropdown.vue";

const route = useRoute();
const appStore = useAppStore();
</script>

<template>
  <el-container class="admin-layout">
    <el-aside :width="appStore.isCollapse ? '64px' : '260px'" class="aside-container transition-all duration-300">
      <div class="logo-area">
        <div class="logo-icon">S</div>
        <span class="logo-text" v-show="!appStore.isCollapse">Super Admin</span>
      </div>

      <el-menu :default-active="route.path" :collapse="appStore.isCollapse" background-color="#001529" 
        text-color="#bfcbd9" active-text-color="#fff" router class="border-r-0">
        <el-menu-item index="/super-admin/dashboard"><el-icon><Odometer /></el-icon><template #title>Dashboard</template></el-menu-item>
        
        <el-sub-menu index="user-mgmt">
          <template #title><el-icon><User /></el-icon><span>Người dùng</span></template>
          <el-menu-item index="/super-admin/admins">Danh sách Admin</el-menu-item>
          <el-menu-item index="/super-admin/roles">Phân quyền</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="system">
          <template #title><el-icon><Monitor /></el-icon><span>Hệ thống</span></template>
          <el-menu-item index="/super-admin/system-config">Cấu hình</el-menu-item>
          <el-menu-item index="/super-admin/audit-logs">Nhật ký Logs</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/super-admin/referrals"><el-icon><Share /></el-icon><template #title>Referral</template></el-menu-item>
      </el-menu>
    </el-aside>

    <el-container direction="vertical">
      <el-header class="header-container">
        <div class="header-left">
          <el-icon class="toggle-icon" @click="appStore.toggleSidebar">
            <component :is="appStore.isCollapse ? Expand : Fold" />
          </el-icon>
          <el-breadcrumb separator="/" class="hidden-xs-only">
            <el-breadcrumb-item>Admin</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <ThemePicker />
          <el-badge :value="5" is-dot><el-icon :size="20" class="cursor-pointer"><Bell /></el-icon></el-badge>
          <el-divider direction="vertical" />
          <UserDropdown />
        </div>
      </el-header>

      <el-main class="main-body"> 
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
.admin-layout { height: 100vh; background-color: var(--el-bg-color-page); }
.aside-container { background: #001529; z-index: 100; }
.logo-area { height: 64px; display: flex; align-items: center; padding: 0 20px; background: #002140; gap: 12px; }
.logo-icon { width: 32px; height: 32px; background: #f56c6c; border-radius: 8px; color: #fff; display: flex; align-items: center; justify-content: center; font-weight: bold; }
.logo-text { color: #fff; font-weight: 700; font-size: 16px; }

.header-container { background: var(--el-bg-color); height: 64px !important; display: flex; align-items: center; justify-content: space-between; padding: 0 24px; border-bottom: 1px solid var(--el-border-color-light); box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.header-left, .header-right { display: flex; align-items: center; gap: 20px; }
.toggle-icon { cursor: pointer; font-size: 22px; color: var(--el-text-color-regular); }
.main-body { padding: 24px; background-color: var(--el-bg-color-page); overflow-y: auto; }

.fade-transform-enter-active, .fade-transform-leave-active { transition: all 0.3s; }
.fade-transform-enter-from { opacity: 0; transform: translateX(-20px); }
.fade-transform-leave-to { opacity: 0; transform: translateX(20px); }
</style>