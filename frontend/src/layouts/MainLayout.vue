// frontend/src/layouts/MainLayout.vue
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
  Message // Thêm Message icon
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
  
  // 🔥 CHỈ CẦN SỬA DÒNG NÀY: Trỏ vào state gốc của authStore
  const permissions = authStore.permissions || [];
  return permissions.includes(permissionCode);
};

// --- LOGIC ACTIVE MENU CHO CÁC TRANG CON (THÊM, SỬA, CHI TIẾT) ---
const activeMenu = computed<string>(() => {
  const { meta, path } = route;
  if (meta.activeMenu) {
    return meta.activeMenu as string;
  }
  return path;
});

const isNotificationVisible = ref(false);

onMounted(() => {
  notificationStore.fetchNotifications(true);

  // Thêm 2 dòng này để test:
  console.log("Quyền ở Root State:", authStore.permissions);
  console.log("Quyền ở User State:", authStore.user?.permissions);
});
</script>

<template>
  <div class="min-h-screen bg-[#F8FAFC] font-sans text-gray-800">
    
    <aside class="bg-white transition-all duration-300 flex flex-col fixed h-full z-20 border-r border-gray-100"
      :class="appStore.isCollapse ? 'w-20' : 'w-64'">
      
      <div class="h-20 flex items-center px-6 border-b border-gray-50 shrink-0">
        <div v-if="!appStore.isCollapse" class="flex items-center gap-3">
          <div class="w-8 h-8 rounded-xl bg-blue-600 flex items-center justify-center text-white font-black text-lg shadow-md shadow-blue-500/20">
            G
          </div>
          <div class="flex flex-col">
            <span class="font-extrabold text-xl tracking-tight text-gray-900 leading-none">GoalIn</span>
            <span class="text-[10px] font-bold text-blue-600 tracking-widest uppercase">Admin</span>
          </div>
        </div>
        <div v-else class="w-8 h-8 rounded-xl bg-blue-600 flex items-center justify-center text-white font-black text-lg mx-auto shadow-md shadow-blue-500/20">
          G
        </div>
      </div>

      <div class="overflow-y-auto custom-scrollbar py-4">
        <el-menu :default-active="activeMenu" class="custom-el-menu pb-20" :collapse="appStore.isCollapse"
          :collapse-transition="false" router unique-opened>
          
          <el-menu-item index="/admin/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title><span class="menu-text">Dashboard Tổng quan</span></template>
          </el-menu-item>

          <el-sub-menu index="lms-education">
            <template #title>
              <el-icon><Reading /></el-icon>
              <span class="menu-text">Đào tạo</span>
            </template>
            <el-menu-item index="/admin/disc/templates">
              <el-icon><Document /></el-icon>
              <span class="menu-text">Danh sách Đề thi</span>
            </el-menu-item>
            <el-menu-item index="/admin/disc/results">
              <el-icon><Trophy /></el-icon>
              <span class="menu-text">Kết quả thi</span>
            </el-menu-item>
            <el-menu-item index="/admin/disc/queue">
              <el-icon><CircleCheck /></el-icon>
              <span class="menu-text">Duyệt báo cáo AI</span>
            </el-menu-item>
            <el-menu-item index="/admin/disc/holland-matrix">
              <el-icon><Grid /></el-icon>
              <span class="menu-text">Ma trận DISC x Holland</span>
            </el-menu-item>
            <el-menu-item index="/admin/disc/surveys">
              <el-icon><Files /></el-icon>
              <span class="menu-text">Quản lý Form khảo sát</span>
            </el-menu-item>
            <el-menu-item index="/admin/disc/holland-questions">
              <el-icon><Collection /></el-icon>
              <span class="menu-text">Kho câu hỏi Holland</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="/users">
            <template #title>
              <el-icon><UserFilled /></el-icon>
              <span class="menu-text">Quản lý người dùng</span>
            </template>
            <el-menu-item index="/admin/users">
              <el-icon><UserFilled /></el-icon>
              <span class="menu-text">Danh sách người dùng</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="/education">
            <template #title>
              <el-icon><Management /></el-icon>
              <span class="menu-text">Quản lý lớp học</span>
            </template>
            <el-menu-item index="/admin/classes">
              <el-icon><Notebook /></el-icon><span class="menu-text">Lớp học Public</span>
            </el-menu-item>
            <el-menu-item index="/admin/coaching-sessions">
              <el-icon><VideoPlay /></el-icon><span class="menu-text">Lớp Coaching 1:1</span>
            </el-menu-item>
            <el-menu-item index="/admin/workshop-proposals">
              <el-icon><Connection /></el-icon><span class="menu-text">Workshop & Sự kiện</span>
            </el-menu-item>
            <el-menu-item index="/admin/service-packages">
              <el-icon><Box /></el-icon><span class="menu-text">Gói dịch vụ</span>
            </el-menu-item>
            <el-menu-item index="/admin/analytics">
              <el-icon><DataAnalysis /></el-icon><span class="menu-text">Báo cáo & Phân tích</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="/admin/coaching-group">
            <template #title>
              <el-icon><Monitor /></el-icon>
              <span class="menu-text">Coaching Group</span>
            </template>
            <el-menu-item index="/admin/coaching-group/class-manager">
              <span class="menu-text">Quản lý Lớp học Coaching group</span>
            </el-menu-item>
            <el-menu-item index="/admin/coaching-group/pool-heatmap">
              <span class="menu-text">Biểu đồ Bể chờ (Pool)</span>
            </el-menu-item>
            <el-menu-item index="/admin/coaching-group/pathways">
              <span class="menu-text">Gói Lộ trình (Pathways)</span>
            </el-menu-item>
            <el-menu-item index="/admin/coaching-group/blueprints">
              <span class="menu-text">Giáo trình (Blueprints)</span>
            </el-menu-item>
            <el-menu-item index="/admin/coaching-group/surveys">
              <span class="menu-text">Bài Khảo sát Nhóm</span>
            </el-menu-item>
            <el-menu-item index="/admin/coaching-group/tags">
              <span class="menu-text">Quản lý Thẻ (Tags)</span>
            </el-menu-item>
            <el-menu-item index="/admin/coaching-group/withdrawals">
              <span class="menu-text">Duyệt Rút tiền</span>
            </el-menu-item>
            <el-menu-item index="/admin/coaching-group/refund-rules">
              <span class="menu-text">Luật Hoàn tiền</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="/feedback">
            <template #title>
              <el-icon><ChatLineRound /></el-icon>
              <span class="menu-text">Quản lý Feedback</span>
            </template>
            <el-menu-item index="/admin/feedback-forms">
              <span class="menu-text">Danh sách Form</span>
            </el-menu-item>
            <el-menu-item index="/admin/feedback-dashboard">
              <span class="menu-text">Thống kê Feedback</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="/operator" v-if="hasPermission('OPERATING_ACTION_EXECUTE')">
            <template #title>
              <el-icon><VideoCamera /></el-icon>
              <span class="menu-text">Vận hành Lớp học</span>
            </template>
            <el-menu-item index="/operator/dashboard">
              <el-icon><VideoPlay /></el-icon><span class="menu-text">Lịch trực của tôi</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="affiliate-management">
            <template #title>
              <el-icon><Award /></el-icon>
              <span class="menu-text">Quản lý Affiliate</span>
            </template>
            <el-menu-item index="/admin/gamification-badges">
              <el-icon><Award /></el-icon>
              <span class="menu-text">Quản lý Huy hiệu</span>
            </el-menu-item>
            <el-menu-item index="/admin/lms-paths">
              <el-icon><Award /></el-icon>
              <span class="menu-text">Quản lý LMS Paths</span>
            </el-menu-item>
            <el-menu-item index="/admin/lms-assignments">
              <el-icon><Award /></el-icon>
              <span class="menu-text">Quản lý LMS Assignments</span>
            </el-menu-item>
            <el-menu-item index="/admin/lms-questions">
              <el-icon><Award /></el-icon>
              <span class="menu-text">Quản lý câu hỏi</span>
            </el-menu-item>
            <el-menu-item index="/admin/lms-manager">
              <el-icon><Award /></el-icon>
              <span class="menu-text">Quản lý khóa học</span>
            </el-menu-item>
            <el-menu-item index="/admin/lms-grading">
              <el-icon><Award /></el-icon>
              <span class="menu-text">Quản lý Chấm thi</span>
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/admin/email-templates">
            <el-icon><Message /></el-icon>
            <template #title><span class="menu-text">Quản lý Template Email</span></template>
          </el-menu-item>
<el-sub-menu index="/admin/crm" v-if="hasPermission('CRM_REPORT_VIEW') || hasPermission('CRM_MANAGER_STAFF')">
            <template #title>
              <el-icon><DataBoard /></el-icon>
              <span class="font-bold text-indigo-600">Quản trị CRM (Sales)</span>
            </template>
            
            <el-menu-item index="/admin/crm/dashboard" v-if="hasPermission('CRM_REPORT_VIEW')">
              <el-icon><TrendCharts /></el-icon>
              <span>Báo cáo Kinh doanh</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/crm/leads" v-if="hasPermission('CRM_LEAD_VIEW')">
              <el-icon><UserFilled /></el-icon>
              <span>Kho Khách hàng</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/crm/staff-management" v-if="hasPermission('CRM_MANAGER_STAFF')">
              <el-icon><Suitcase /></el-icon>
              <span>Quản lý Đội Sale & KPI</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/crm/automation/dashboard" v-if="hasPermission('CRM_AUTOMATION_VIEW')">
              <el-icon><Promotion /></el-icon>
              <span>Tổng đài Automation</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/crm/settings" v-if="hasPermission('CRM_SETTING_VIEW')">
              <el-icon><Setting /></el-icon>
              <span>Cấu hình CRM</span>
            </el-menu-item>
          </el-sub-menu>
        </el-menu>
      </div>
    </aside>

    <div class="flex-1 flex flex-col transition-all duration-300 min-h-screen"
      :class="appStore.isCollapse ? 'ml-20' : 'ml-64'">
      
      <header class="h-20 bg-white/80 backdrop-blur-md border-b border-gray-100 flex items-center justify-between px-8 sticky top-0 z-10">
        <div class="flex items-center gap-6">
          <button @click="appStore.toggleSidebar" class="p-2 hover:bg-gray-100 rounded-xl text-gray-500 transition-colors">
            <el-icon class="w-5 h-5 flex items-center justify-center">
              <component :is="appStore.isCollapse ? Expand : Fold" />
            </el-icon>
          </button>
        </div>

        <div class="flex items-center gap-5">
          <el-popover v-model:visible="isNotificationVisible" placement="bottom-end" :width="350" trigger="click"
            popper-style="padding: 0; border-radius: 16px; overflow: hidden; box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04); border: 1px solid #f1f5f9;">
            <template #reference>
              <button class="relative p-2.5 bg-gray-50 hover:bg-gray-100 rounded-full text-gray-600 transition-all duration-200 focus:outline-none cursor-pointer">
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
      </header>

      <main class="flex-1 overflow-x-hidden p-6 relative">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>

    </div>
  </div>
</template>

<style scoped>
/* TRANG TRÍ RIÊNG CHO EL-MENU ĐỂ GIỐNG INTERNAL LAYOUT */
.custom-el-menu {
  --el-menu-bg-color: transparent;
  --el-menu-hover-bg-color: #f8fafc;
  --el-menu-text-color: #64748b;
  --el-menu-active-color: #ffffff;
  border-right: none;
}

/* Nút bấm bo góc */
:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  margin: 4px 16px;
  border-radius: 12px;
  height: 48px;
  line-height: 48px;
  font-weight: 600;
  font-size: 14px;
  width: auto;
  transition: all 0.2s ease;
  overflow: hidden;
}

/* 1. HIỆU ỨNG NỀN XÁM NHẠT KHI MỞ MỤC TO */
:deep(.el-sub-menu.is-active > .el-sub-menu__title),
:deep(.el-sub-menu.is-opened > .el-sub-menu__title) {
  background-color: #e2e8f0 !important; 
  color: #0f172a !important;
}

/* Fix hover text */
:deep(.el-menu-item:not(.is-active):hover),
:deep(.el-sub-menu__title:hover) {
  color: #0f172a;
}

/* Fix Active State giống Tailwind */
:deep(.el-menu-item.is-active) {
  background-color: #2563eb !important;
  color: white !important;
  box-shadow: 0 10px 15px -3px rgba(37, 99, 235, 0.3), 0 4px 6px -4px rgba(37, 99, 235, 0.3);
  
  /* Hỗ trợ mở rộng chiều cao khi chữ rớt dòng */
  height: auto !important;
  min-height: 48px;
  padding-top: 8px;
  padding-bottom: 8px;
  display: flex;
  align-items: center;
}

:deep(.el-menu-item.is-active .el-icon) {
  color: white !important;
}

/* 2. XỬ LÝ TRÀN CHỮ VÀ DẤU ... */
:deep(.menu-text) {
  display: inline-block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: middle;
  width: 100%;
  transition: all 0.3s ease;
}

/* Khi Active -> Hiển thị đầy đủ chữ */
:deep(.el-menu-item.is-active .menu-text) {
  white-space: normal;
  line-height: 1.3;
  overflow: visible;
}

/* 3. HIỆU ỨNG 3D FLIP CHO ICON KHI ĐƯỢC CHỌN */
@keyframes icon-pop-flip {
  0% { transform: perspective(400px) rotateY(0deg) scale(1); }
  50% { transform: perspective(400px) rotateY(180deg) scale(1.2); }
  100% { transform: perspective(400px) rotateY(360deg) scale(1); }
}

:deep(.el-menu-item.is-active .el-icon) {
  animation: icon-pop-flip 0.6s cubic-bezier(0.34, 1.56, 0.64, 1) forwards;
}

/* Làm trong suốt background của sub-menu mở ra */
:deep(.el-menu .el-menu) {
  background-color: transparent;
}

/* Tùy chỉnh thanh cuộn siêu mượt */
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #e2e8f0;
  border-radius: 10px;
}
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background: #cbd5e1;
}

/* Transition Page */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateY(10px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>