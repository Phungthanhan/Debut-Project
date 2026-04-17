// src/layouts/MainLayout.vue
<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter, type RouteLocationMatched } from "vue-router";
import { useAppStore } from "@/stores/app.store";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { useNotificationStore } from "@/modules/notification/stores/notification.store";
import NotificationPopup from "@/modules/notification/components/NotificationPopup.vue";
import { storeToRefs } from "pinia";

// --- IMPORT ICONS TỪ ELEMENT PLUS ---
import {
  Expand,
  Fold,
  Moon,
  Sunny,
  Bell,
  UserFilled,
  Monitor,
  Setting,
  Document,
  Trophy,
  ChatLineRound,
  HomeFilled,
  User,
  Reading,
  DataAnalysis,
  Key,
  VideoPlay,
  Notebook,
  Money,
  Files,
  Calendar,
  Management,
  TrendCharts,
  Clock,
  CircleCheck,
  DataLine,
  Box,
  VideoCamera,
  Collection,
  Suitcase,
  Ticket,
  DataBoard,
  Service,
  Connection,
  Goods,
  Promotion,
  Grid,
} from "@element-plus/icons-vue";

// --- IMPORT ICONS TỪ LUCIDE ---
import {
  Gift,
  Briefcase,
  FileSignature,
  Target,
  Megaphone,
  Users,
  Award,
} from "lucide-vue-next";

// --- IMPORT COMPONENT ---
import UserDropdown from "@/shared/components/UserDropdown.vue";

const appStore = useAppStore();
const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const notificationStore = useNotificationStore();
const { unreadCount } = storeToRefs(notificationStore);

// --- KIỂM TRA QUYỀN (RBAC) ---
const hasPermission = (permissionCode: string) => {
  const roles = authStore.user?.roles || [];
  if (roles.includes("SUPER_ADMIN")) return true;
  const permissions = authStore.user?.permissions || [];
  return permissions.includes(permissionCode);
};

// --- LOGIC ACTIVE MENU CHO CÁC TRANG CON (THÊM, SỬA, CHI TIẾT) ---
// Nếu ở trang con, Sidebar sẽ tự động highlight menu cha dựa vào meta.activeMenu
const activeMenu = computed<string>(() => {
  const { meta, path } = route;
  if (meta.activeMenu) {
    return meta.activeMenu as string;
  }
  return path;
});

// tắt popup thông báo khi truy cập 1 trang khác
const isNotificationVisible = ref(false);

onMounted(() => {
  notificationStore.fetchNotifications(true);
});
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="appStore.isCollapse ? '64px' : '260px'" class="aside-menu transition-width duration-300">
      <div class="logo-area">
        <div class="logo-icon">G</div>
        <span v-show="!appStore.isCollapse" class="logo-text">Goalin Admin</span>
      </div>

      <el-menu :default-active="activeMenu" class="el-menu-vertical border-r-0 pb-20" :collapse="appStore.isCollapse"
        background-color="#001529" text-color="#bfcbd9" active-text-color="#409EFF" :collapse-transition="false" router
        unique-opened>
        <el-menu-item index="/admin/dashboard">
          <el-icon>
            <HomeFilled />
          </el-icon>
          <template #title>Dashboard Tổng quan</template>
        </el-menu-item>

        <el-sub-menu index="lms-education">
          <template #title>
            <el-icon>
              <Reading />
            </el-icon>
            <span>Đào tạo</span>
          </template>
          <el-menu-item index="/admin/disc/templates">
            <el-icon>
              <Document />
            </el-icon>
            <span>Danh sách Đề thi</span>
          </el-menu-item>
          <el-menu-item index="/admin/disc/results">
            <el-icon>
              <Trophy />
            </el-icon>
            <span>Kết quả thi</span>
          </el-menu-item>
          <el-menu-item index="/admin/disc/queue">
            <el-icon>
              <CircleCheck />
            </el-icon>
            <span>Duyệt báo cáo AI</span>
          </el-menu-item>
          <el-menu-item index="/admin/disc/holland-matrix">
            <el-icon>
              <Grid />
            </el-icon>
            <span>Ma trận DISC x Holland</span>
          </el-menu-item>
          <el-menu-item index="/admin/disc/surveys">
            <el-icon>
              <Files />
            </el-icon>
            <span>Quản lý Form khảo sát</span>
          </el-menu-item>
          <el-menu-item index="/admin/disc/holland-questions">
            <el-icon>
              <Collection />
            </el-icon>
            <span>Kho câu hỏi Holland</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/users">
          <template #title>
            <el-icon>
              <UserFilled />
            </el-icon>
            <span>Quản lý người dùng</span>
          </template>
          <el-menu-item index="/admin/users">
            <el-icon>
              <User />
            </el-icon>
            <span>Danh sách người dùng</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/education">
          <template #title>
            <el-icon>
              <Management />
            </el-icon>
            <span>Quản lý lớp học</span>
          </template>
          <el-menu-item index="/admin/classes">
            <el-icon>
              <Notebook />
            </el-icon>Lớp học Public
          </el-menu-item>
          <el-menu-item index="/admin/coaching-sessions">
            <el-icon>
              <VideoPlay />
            </el-icon>Lớp Coaching 1:1
          </el-menu-item>
          <el-menu-item index="/admin/workshop-proposals">
            <el-icon>
              <Connection />
            </el-icon>Workshop & Sự kiện
          </el-menu-item>
          <el-menu-item index="/admin/service-packages">
            <el-icon>
              <DataAnalysis />
            </el-icon>Gói dịch vụ
          </el-menu-item>
          <el-menu-item index="/admin/analytics">
            <el-icon>
              <DataAnalysis />
            </el-icon>Báo cáo & Phân tích
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/admin/coaching-group">
          <template #title>
            <el-icon>
              <Monitor />
            </el-icon>
            <span>Coaching Group</span>
          </template>
          <el-menu-item index="/admin/coaching-group/class-manager">Quản lý Lớp học Coaching group</el-menu-item>
          <el-menu-item index="/admin/coaching-group/pool-heatmap">Biểu đồ Bể chờ (Pool)</el-menu-item>
          <el-menu-item index="/admin/coaching-group/pathways">Gói Lộ trình (Pathways)</el-menu-item>
          <el-menu-item index="/admin/coaching-group/blueprints">Giáo trình (Blueprints)</el-menu-item>
          <el-menu-item index="/admin/coaching-group/surveys">Bài Khảo sát Nhóm</el-menu-item>
          <el-menu-item index="/admin/coaching-group/tags">Quản lý Thẻ (Tags)</el-menu-item>
          <el-menu-item index="/admin/coaching-group/withdrawals">Duyệt Rút tiền</el-menu-item>
          <el-menu-item index="/admin/coaching-group/refund-rules">Luật Hoàn tiền</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/feedback">
          <template #title>
            <el-icon>
              <ChatLineRound />
            </el-icon>
            <span>Quản lý Feedback</span>
          </template>
          <el-menu-item index="/admin/feedback-forms">Danh sách Form</el-menu-item>
          <el-menu-item index="/admin/feedback-dashboard">Thống kê Feedback</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="/finance" v-if="hasPermission('FINANCE_VIEW')">
          <template #title>
            <el-icon>
              <TrendCharts />
            </el-icon>
            <span>Quản lý Tài chính</span>
          </template>
          <el-menu-item index="/admin/finance/dashboard">Dashboard Tài chính</el-menu-item>
          <el-menu-item index="/admin/finance/settlement">Đối soát Hoa hồng</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="/operator" v-if="hasPermission('OPERATING_ACTION_EXECUTE')">
          <template #title>
            <el-icon>
              <VideoCamera />
            </el-icon>
            <span>Vận hành Lớp học</span>
          </template>
          <el-menu-item index="/operator/dashboard">
            <el-icon>
              <VideoPlay />
            </el-icon>Lịch trực của tôi
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu>
          <template #title>
            <span>Quản lý ctv</span>
          </template>
          <el-menu-item index="/admin/gamification-badges">
            <el-icon>
              <Award />
            </el-icon>
            <span>Quản lý Huy hiệu</span>
          </el-menu-item>
          <el-menu-item index="/admin/lms-paths">
            <el-icon>
              <Award />
            </el-icon>
            <span>Quản lý LMS Paths</span>
          </el-menu-item>
          <el-menu-item index="/admin/lms-assignments">
            <el-icon>
              <Award />
            </el-icon>
            <span>Quản lý LMS Assignments</span>
          </el-menu-item>
          <el-menu-item index="/admin/lms-questions">
            <el-icon><Award /></el-icon>
            <span>Quản lý câu hỏi</span>
          </el-menu-item>
          <el-menu-item index="/admin/lms-manager">
            <el-icon><Award /></el-icon>
            <span>Quản lý khóa học</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/admin/email-templates">
          <el-icon>
            <Message />
          </el-icon>
          <span>Quản lý Template Email</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container direction="vertical">
      <el-header class="main-header">
        <div class="header-left">
          <el-icon class="toggle-btn" @click="appStore.toggleSidebar">
            <component :is="appStore.isCollapse ? Expand : Fold" />
          </el-icon>
        </div>

        <div class="flex items-center gap-5">
          <el-tooltip content="Giao diện tối/sáng" placement="bottom">
            <el-button circle text @click="appStore.toggleTheme">
              <el-icon :size="20">
                <component :is="appStore.isDark ? Moon : Sunny" />
              </el-icon>
            </el-button>
          </el-tooltip>

          <el-popover v-model:visible="isNotificationVisible" placement="bottom-end" :width="350" trigger="click"
            popper-style="padding: 0; border-radius: 16px; overflow: hidden; box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04); border: 1px solid #f1f5f9;">
            <template #reference>
              <button
                class="relative p-2.5 bg-gray-50 hover:bg-gray-100 rounded-full text-gray-600 transition-all duration-200 focus:outline-none cursor-pointer">
                <el-icon :size="22" class="flex items-center justify-center">
                  <Bell />
                </el-icon>
                <span v-if="unreadCount > 0"
                  class="absolute top-0 right-0 transform translate-x-1/4 -translate-y-1/4 w-5 h-5 bg-[#FF3B30] text-white text-[10px] font-black flex items-center justify-center rounded-full border-2 border-white shadow-sm">
                  {{ unreadCount > 99 ? '99+' : unreadCount }}
                </span>
              </button>
            </template>

            <NotificationPopup @close="isNotificationVisible = false" />
          </el-popover>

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
.layout-container {
  height: 100vh;
  background-color: var(--el-bg-color-page);
}

/* Đã chỉnh màu Aside tối hơn cho giống Ant Design / Pro Layout */
.aside-menu {
  background: #001529;
}

.aside-menu :deep(.el-menu) {
  border-right: none;
}

.aside-menu :deep(.el-sub-menu__title:hover),
.aside-menu :deep(.el-menu-item:hover) {
  background-color: #002140 !important;
}

.logo-area {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #002140;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.15);
  z-index: 10;
}

.logo-icon {
  width: 32px;
  height: 32px;
  background: #409eff;
  border-radius: 8px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 900;
  font-size: 18px;
}

.logo-text {
  color: #fff;
  margin-left: 12px;
  font-weight: 700;
  font-size: 16px;
  letter-spacing: 0.5px;
}

.main-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--el-bg-color);
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  z-index: 9;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.toggle-btn {
  cursor: pointer;
  font-size: 20px;
  color: var(--el-text-color-regular);
  transition: color 0.3s;
}

.toggle-btn:hover {
  color: #409eff;
}

.content-body {
  background: var(--el-bg-color-page);
  padding: 24px;
  overflow-y: auto;
}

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
