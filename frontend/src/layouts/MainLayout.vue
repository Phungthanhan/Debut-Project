<script setup lang="ts">
import { computed, onMounted } from "vue";
import { useRoute, useRouter, type RouteLocationMatched } from "vue-router";
import { useAppStore } from "@/stores/app.store";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { useNotificationStore } from '@/modules/notification/stores/notification.store';
import NotificationPopup from '@/modules/notification/components/NotificationPopup.vue';
import { storeToRefs } from 'pinia';

import {
  Expand, Fold, Moon, Sunny, Bell, UserFilled, Monitor, Setting, Document, 
  Trophy, ChatLineRound, HomeFilled, User, Reading, DataAnalysis, Key, 
  VideoPlay, Notebook, Money, Files, Calendar, Management, TrendCharts,
  Clock, CircleCheck, DataLine, Box, VideoCamera, Collection
} from "@element-plus/icons-vue";
import { Gift } from "lucide-vue-next"; 
// --- Init ---
const appStore = useAppStore();
const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const notificationStore = useNotificationStore();
const { unreadCount } = storeToRefs(notificationStore);

// --- Computed & Logic ---
const breadcrumbs = computed(() => {
  return route.matched.filter(
    (item: RouteLocationMatched) => item.meta && item.meta.title,
  );
});

const hasPermission = (permissionCode: string) => {
  const roles = authStore.user?.roles || [];
  if (roles.includes("SUPER_ADMIN")) return true;
  const permissions = authStore.user?.permissions || [];
  return permissions.includes(permissionCode);
};

const activeMenu = computed<string>(() => {
  const { meta, path } = route;
  if (meta.activeMenu) {
    return meta.activeMenu as string;
  }
  return path;
});

const currentUser = computed(() => authStore.user);
const userRoles = computed(() => authStore.user?.roles || []);

const handleLogout = async () => {
  await authStore.logout();
  router.push("/auth/login");
};

onMounted(() => {
  notificationStore.fetchNotifications(true);
});
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="appStore.isCollapse ? '64px' : '240px'" class="aside-menu transition-width duration-300">
      <div class="logo-area">
        <div class="logo-icon">G</div>
        <span v-show="!appStore.isCollapse" class="logo-text">Goalin Admin</span>
      </div>

      <el-menu :default-active="activeMenu" class="el-menu-vertical border-r-0" :collapse="appStore.isCollapse"
        background-color="#001529" text-color="#bfcbd9" active-text-color="#409EFF" :collapse-transition="false" router
        unique-opened>
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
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
          <el-menu-item index="/admin/disc/results">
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
          <el-menu-item index="/admin/classes">
            <el-icon><Notebook /></el-icon>
            <span>Lớp public</span>
          </el-menu-item>
          <el-menu-item index="/admin/service-packages">
            <el-icon><Money /></el-icon>
            <span>Gói dịch vụ</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/admin/coaching-group">
          <template #title>
            <el-icon><Monitor /></el-icon>
            <span>Coaching Group</span>
          </template>

          <el-menu-item index="/admin/coaching-group/class-manager">
            <el-icon><VideoCamera /></el-icon>
            <span>Quản lý Lớp học</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/coaching-group/availability">
            <el-icon><Calendar /></el-icon>
            <span>Lịch rảnh Giảng viên</span>
          </el-menu-item>

          <el-menu-item index="/admin/coaching-group/pool-heatmap">
            <el-icon><DataLine /></el-icon>
            <span>Biểu đồ Bể chờ (Pool)</span>
          </el-menu-item>

          <el-menu-item index="/admin/coaching-group/pathways">
            <el-icon><Box /></el-icon>
            <span>Gói Lộ trình (Pathways)</span>
          </el-menu-item>

          <el-menu-item index="/admin/coaching-group/blueprints">
            <el-icon><Reading /></el-icon>
            <span>Giáo trình (Blueprints)</span>
          </el-menu-item>

          <el-menu-item index="/admin/coaching-group/surveys">
            <el-icon><Document /></el-icon>
            <span>Bài Khảo sát</span>
          </el-menu-item>

          <el-menu-item index="/admin/coaching-group/tags">
            <el-icon><Collection /></el-icon>
            <span>Quản lý Thẻ (Tags)</span>
          </el-menu-item>

          <el-menu-item index="/admin/coaching-group/withdrawals">
            <el-icon><Money /></el-icon>
            <span>Yêu cầu Rút tiền</span>
          </el-menu-item>

          <el-menu-item index="/admin/coaching-group/refund-rules">
            <el-icon><Setting /></el-icon>
            <span>Luật Hoàn tiền</span>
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
          <el-menu-item index="/admin/feedback-dashboard">
            <el-icon><DataLine /></el-icon>
            <span>Thống kê Feedback</span>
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
          <el-menu-item index="/finance/settlement">
            <el-icon><Money /></el-icon>
            <span>Đối soát Hoa hồng</span>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/system">
          <el-icon><Monitor /></el-icon>
          <template #title>Hệ thống</template>
        </el-menu-item>

        <el-sub-menu index="/referral">
          <template #title>
            <el-icon><Gift /></el-icon>
            <span>Chiến dịch Referral</span>
          </template>
          <el-menu-item index="/referral/campaigns">
            <el-icon><Setting /></el-icon>
            <span>Cấu hình chiến dịch</span>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <template #title>Cài đặt</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container direction="vertical">
      <el-header class="main-header">
        <div class="header-left">
          <el-icon class="toggle-btn" @click="appStore.toggleSidebar">
            <component :is="appStore.isCollapse ? Expand : Fold" />
          </el-icon>
          <el-breadcrumb separator="/" class="hidden-xs-only">
            <el-breadcrumb-item>Portal</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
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

          <el-popover placement="bottom-end" :width="350" trigger="click" popper-style="padding: 0;">
            <template #reference>
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="mt-1 cursor-pointer">
                <el-button circle text>
                  <el-icon :size="20"><Bell /></el-icon>
                </el-button>
              </el-badge>
            </template>
            <NotificationPopup />
          </el-popover>

          <el-dropdown trigger="click" class="cursor-pointer">
            <div class="flex items-center gap-2 outline-none">
              <el-avatar :size="32" :src="currentUser?.profile?.avatar" />
              <div class="flex flex-col text-right">
                <span class="text-sm font-medium">{{ currentUser?.fullName }}</span>
                <span class="text-[10px] text-gray-500">Quản trị viên</span>
              </div>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>Hồ sơ cá nhân</el-dropdown-item>
                <el-dropdown-item 
                  v-if="userRoles.includes('INSTRUCTOR') || userRoles.includes('SUPER_ADMIN')" 
                  @click="router.push('/instructor/dashboard')"
                >
                  <el-icon><Monitor /></el-icon> Chế độ Giảng viên
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">Đăng xuất</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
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