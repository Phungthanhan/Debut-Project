// frontend/src/layouts/MainLayout.vue
<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAppStore } from "@/stores/app.store";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { useNotificationStore } from "@/modules/notification/stores/notification.store";
import NotificationPopup from "@/modules/notification/components/NotificationPopup.vue";
import { storeToRefs } from "pinia";

import {
  Expand,
  Fold,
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
  Files,
  Management,
  TrendCharts,
  CircleCheck,
  Box,
  VideoCamera,
  Collection,
  Suitcase,
  DataBoard,
  Connection,
  Promotion,
  Grid,
} from "@element-plus/icons-vue";

import { Target, Megaphone, Award,} from "lucide-vue-next";
import UserDropdown from "@/shared/components/UserDropdown.vue";

const appStore = useAppStore();
const authStore = useAuthStore();
const route = useRoute();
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
});
</script>

<template>
  <div class="min-h-screen bg-[#F8FAFC] font-sans text-gray-800">
    <aside
      class="bg-white transition-all duration-300 flex flex-col fixed h-full z-20 border-r border-gray-100"
      :class="appStore.isCollapse ? 'w-20' : 'w-64'"
    >
      <div class="h-20 flex items-center px-6 border-b border-gray-50 shrink-0">
        <div v-if="!appStore.isCollapse" class="flex items-center gap-3">
          <div
            class="w-8 h-8 rounded-xl bg-blue-600 flex items-center justify-center text-white font-black text-lg shadow-md shadow-blue-500/20"
          >
            G
          </div>
          <div class="flex flex-col">
            <span
              class="font-extrabold text-xl tracking-tight text-gray-900 leading-none"
              >GoalIn</span
            >
            <span
              class="text-[10px] font-bold text-blue-600 tracking-widest uppercase"
              >Admin</span
            >
          </div>
        </div>
        <div
          v-else
          class="w-8 h-8 rounded-xl bg-blue-600 flex items-center justify-center text-white font-black text-lg mx-auto shadow-md shadow-blue-500/20"
        >
          G
        </div>
      </div>

      <div class="overflow-y-auto custom-scrollbar py-4">
        <el-menu
          :default-active="activeMenu"
          class="custom-el-menu pb-20"
          :collapse="appStore.isCollapse"
          :collapse-transition="false"
          router
          unique-opened
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title>Dashboard Tổng quan</template>
          </el-menu-item>

          <el-sub-menu index="lms-education">
            <template #title>
              <el-icon><Reading /></el-icon>
              <span>Đào tạo</span>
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
              <span>Duyệt báo cáo AI</span>
            </el-menu-item>
            <el-menu-item index="/admin/disc/holland-matrix">
              <el-icon><Grid /></el-icon>
              <span>Ma trận DISC x Holland</span>
            </el-menu-item>
            <el-menu-item index="/admin/disc/surveys">
              <el-icon><Files /></el-icon>
              <span>Quản lý Form khảo sát</span>
            </el-menu-item>
            <el-menu-item index="/admin/disc/holland-questions">
              <el-icon><Collection /></el-icon>
              <span>Kho câu hỏi Holland</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="/users">
            <template #title>
              <el-icon><UserFilled /></el-icon>
              <span>Quản lý người dùng</span>
            </template>
            
            <el-menu-item index="/admin/users" v-if="hasPermission('USER_VIEW')">
              <el-icon><User /></el-icon>
              <span>Danh sách người dùng</span>
            </el-menu-item>

            <el-menu-item index="/admin/invitations" v-if="hasPermission('USER_VIEW')">
              <el-icon><Promotion /></el-icon>
              <span>Mời giảng viên</span>
            </el-menu-item>

            <el-menu-item index="/admin/manage-admins" v-if="hasPermission('ADMIN_MANAGE')">
              <el-icon><Key /></el-icon>
              <span>Mời Office Admin</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="/education">
            <template #title>
              <el-icon><Management /></el-icon>
              <span>Quản lý lớp học</span>
            </template>
            <el-menu-item index="/admin/classes">
              <el-icon><Notebook /></el-icon>Lớp học Public
            </el-menu-item>
            <el-menu-item index="/admin/coaching-sessions">
              <el-icon><VideoPlay /></el-icon>Lớp Coaching 1:1
            </el-menu-item>
            <el-menu-item index="/admin/workshop-proposals">
              <el-icon><Connection /></el-icon>Workshop & Sự kiện
            </el-menu-item>
            <el-menu-item index="/admin/service-packages">
              <el-icon><DataAnalysis /></el-icon>Gói dịch vụ
            </el-menu-item>
            <el-menu-item index="/admin/analytics">
              <el-icon><DataAnalysis /></el-icon>Báo cáo & Phân tích
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="/admin/coaching-group">
            <template #title>
              <el-icon><Monitor /></el-icon>
              <span>Coaching Group</span>
            </template>
            <el-menu-item index="/admin/coaching-group/class-manager"
              >Quản lý Lớp học Coaching group</el-menu-item
            >
            <el-menu-item index="/admin/coaching-group/pool-heatmap"
              >Biểu đồ Bể chờ (Pool)</el-menu-item
            >
            <el-menu-item index="/admin/coaching-group/pathways"
              >Gói Lộ trình (Pathways)</el-menu-item
            >
            <el-menu-item index="/admin/coaching-group/blueprints"
              >Giáo trình (Blueprints)</el-menu-item
            >
            <el-menu-item index="/admin/coaching-group/surveys"
              >Bài Khảo sát Nhóm</el-menu-item
            >
            <el-menu-item index="/admin/coaching-group/tags"
              >Quản lý Thẻ (Tags)</el-menu-item
            >
            <el-menu-item index="/admin/coaching-group/withdrawals"
              >Duyệt Rút tiền</el-menu-item
            >
            <el-menu-item index="/admin/coaching-group/refund-rules"
              >Luật Hoàn tiền</el-menu-item
            >
          </el-sub-menu>

          <el-sub-menu index="/feedback">
            <template #title>
              <el-icon><ChatLineRound /></el-icon>
              <span>Quản lý Feedback</span>
            </template>
            <el-menu-item index="/admin/feedback-forms"
              >Danh sách Form</el-menu-item
            >
            <el-menu-item index="/admin/feedback-dashboard"
              >Thống kê Feedback</el-menu-item
            >
          </el-sub-menu>

          <!-- <el-sub-menu index="/finance" v-if="hasPermission('FINANCE_VIEW')">
            <template #title>
              <el-icon><TrendCharts /></el-icon>
              <span>Quản lý Tài chính</span>
            </template>
            <el-menu-item index="/admin/finance/dashboard">Dashboard Tài chính</el-menu-item>
            <el-menu-item index="/admin/finance/settlement">Đối soát Hoa hồng</el-menu-item>
          </el-sub-menu> -->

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

          <el-sub-menu>
            <template #title>
              <el-icon><Award /></el-icon>
              <span>Quản lý Affiliate</span>
            </template>
            <el-menu-item index="/admin/gamification-badges">
              <el-icon><Award /></el-icon>
              <span>Quản lý Huy hiệu</span>
            </el-menu-item>
            <el-menu-item index="/admin/lms-paths">
              <el-icon><Award /></el-icon>
              <span>Quản lý LMS Paths</span>
            </el-menu-item>
            <el-menu-item index="/admin/lms-assignments">
              <el-icon><Award /></el-icon>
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

        
          <el-sub-menu
            index="/admin/crm"
            v-if="
              hasPermission('CRM_REPORT_VIEW') ||
              hasPermission('CRM_MANAGER_STAFF') ||
              hasPermission('CRM_AUTOMATION_VIEW') ||
              hasPermission('CRM_LEAD_VIEW') ||
              hasPermission('CRM_SETTING_VIEW')
            "
          >
            <template #title>
              <el-icon><DataBoard /></el-icon>
              <span
                >Quản trị CRM</span
              >
            </template>

            <el-menu-item
              index="/admin/crm/dashboard"
              v-if="hasPermission('CRM_REPORT_VIEW')"
            >
              <el-icon><TrendCharts /></el-icon>
              <span>Báo cáo Kinh doanh</span>
            </el-menu-item>

            <el-menu-item
              index="/admin/crm/leads"
              v-if="hasPermission('CRM_LEAD_VIEW')"
            >
              <el-icon><UserFilled /></el-icon>
              <span>Kho Khách hàng</span>
            </el-menu-item>

            <el-menu-item
              index="/admin/crm/staff-management"
              v-if="hasPermission('CRM_MANAGER_STAFF')"
            >
              <el-icon><Suitcase /></el-icon>
              <span>Quản lý Đội Sale & KPI</span>
            </el-menu-item>

            <el-menu-item
              index="/admin/crm/automation/dashboard"
              v-if="hasPermission('CRM_AUTOMATION_VIEW')"
            >
              <el-icon><Promotion /></el-icon>
              <span>Tổng đài Automation</span>
            </el-menu-item>

            <el-menu-item
              index="/admin/crm/automation/templates"
              v-if="hasPermission('CRM_AUTOMATION_VIEW')"
            >
              <el-icon><Document /></el-icon>
              <span>Quản lý Mẫu Giao Tiếp</span>
            </el-menu-item>

            <el-menu-item
              index="/admin/crm/automation/segments"
              v-if="hasPermission('CRM_AUTOMATION_VIEW')"
            >
              <el-icon><Target /></el-icon>
              <span>Phân Khúc Khách Hàng</span>
            </el-menu-item>

            <el-menu-item
              index="/admin/crm/automation/campaigns"
              v-if="hasPermission('CRM_AUTOMATION_VIEW')"
            >
              <el-icon><Megaphone /></el-icon>
              <span>Quản lý Kịch Bản</span>
            </el-menu-item>

            <el-menu-item
              index="/admin/crm/automation/blacklist"
              v-if="hasPermission('CRM_AUTOMATION_VIEW')"
            >
              <el-icon><Box /></el-icon>
              <span>Danh sách đen (Blacklist)</span>
            </el-menu-item>

            <el-menu-item
              index="/admin/crm/automation/settings"
              v-if="hasPermission('CRM_AUTOMATION_MANAGE')"
            >
              <el-icon><Connection /></el-icon>
              <span>Cấu hình Tích hợp</span>
            </el-menu-item>

            <el-menu-item
              index="/admin/crm/settings"
              v-if="hasPermission('CRM_SETTING_VIEW')"
            >
              <el-icon><Setting /></el-icon>
              <span>Cấu hình CRM</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item index="/admin/email-templates">
            <el-icon><Message /></el-icon>
            <template #title>Quản lý Template Email</template>
          </el-menu-item>
        </el-menu>
      </div>
    </aside>

    <div
      class="flex-1 flex flex-col transition-all duration-300 min-h-screen"
      :class="appStore.isCollapse ? 'ml-20' : 'ml-64'"
    >
      <header
        class="h-20 bg-white/80 backdrop-blur-md border-b border-gray-100 flex items-center justify-between px-8 sticky top-0 z-10"
      >
        <div class="flex items-center gap-6">
          <button
            @click="appStore.toggleSidebar"
            class="p-2 hover:bg-gray-100 rounded-xl text-gray-500 transition-colors"
          >
            <el-icon class="w-5 h-5 flex items-center justify-center">
              <component :is="appStore.isCollapse ? Expand : Fold" />
            </el-icon>
          </button>
        </div>

        <div class="flex items-center gap-5">
          <el-popover
            v-model:visible="isNotificationVisible"
            placement="bottom-end"
            :width="350"
            trigger="click"
            popper-style="padding: 0; border-radius: 16px; overflow: hidden; box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04); border: 1px solid #f1f5f9;"
          >
            <template #reference>
              <button
                class="relative p-2.5 bg-gray-50 hover:bg-gray-100 rounded-full text-gray-600 transition-all duration-200 focus:outline-none cursor-pointer"
              >
                <el-icon :size="22" class="flex items-center justify-center">
                  <Bell />
                </el-icon>
                <span
                  v-if="unreadCount > 0"
                  class="absolute top-0 right-0 transform translate-x-1/4 -translate-y-1/4 w-5 h-5 bg-[#FF3B30] text-white text-[10px] font-black flex items-center justify-center rounded-full border-2 border-white shadow-sm"
                >
                  {{ unreadCount > 99 ? "99+" : unreadCount }}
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
  box-shadow:
    0 10px 15px -3px rgba(37, 99, 235, 0.3),
    0 4px 6px -4px rgba(37, 99, 235, 0.3);
}

:deep(.el-menu-item.is-active .el-icon) {
  color: white !important;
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
