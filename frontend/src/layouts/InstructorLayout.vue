<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAppStore } from '@/stores/app.store';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import {
  Calendar, Notebook, ChatLineRound, HomeFilled,
  Expand, Fold, Moon, Sunny, Bell, SwitchButton, Clock
} from '@element-plus/icons-vue';
import UserDropdown from '@/shared/components/UserDropdown.vue';

// 🌟 IMPORT STORE VÀ COMPONENT THÔNG BÁO THẬT
import { useNotificationStore } from '@/modules/notification/stores/notification.store';
import NotificationPopup from '@/modules/notification/components/NotificationPopup.vue';
import { storeToRefs } from 'pinia';

const instructorId = computed(() => {
  return (authStore.user as any)?.instructorProfile?.id || authStore.user?.id || '';
});

const appStore = useAppStore();
const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();

// 🌟 KHỞI TẠO STORE THÔNG BÁO
const notificationStore = useNotificationStore();
const { unreadCount } = storeToRefs(notificationStore);

const feedbackRoute = computed(() => {
  return `/instructor/feedbacks/instructor/${instructorId.value}`;
});

const pageTitle = computed(() => route.meta.title || 'Instructor Hub');

const handleToggleTheme = () => {
  appStore.toggleTheme();
  if (appStore.isDark) {
    document.documentElement.classList.add('dark');
  } else {
    document.documentElement.classList.remove('dark');
  }
};
// tắt popup thông báo khi truy cập 1 trang khác
const isNotificationVisible = ref(false);

// 🌟 GỌI API FETCH THÔNG BÁO KHI LOAD TRANG
onMounted(() => {
  if (appStore.isDark) document.documentElement.classList.add('dark');
  notificationStore.fetchNotifications(true);
});
</script>

<template>
  <el-container class="is-layout">
    <el-aside :width="appStore.isCollapse ? '80px' : '280px'" class="is-sidebar">
      <div class="is-sidebar-content">
        <div class="brand-box">
          <div class="brand-icon">G</div>
          <div v-show="!appStore.isCollapse" class="brand-info">
            <span class="brand-name">GoalIn</span>
            <span class="brand-tag">Instructor</span>
          </div>
        </div>

        <el-menu :default-active="route.path" :collapse="appStore.isCollapse" router class="is-menu">
          <el-menu-item index="/instructor/dashboard">
            <el-icon>
              <HomeFilled />
            </el-icon>
            <template #title>Tổng quan</template>
          </el-menu-item>

          <div class="is-menu-group" v-show="!appStore.isCollapse">GIẢNG DẠY</div>

          <el-menu-item index="/instructor/schedule">
            <el-icon>
              <Calendar />
            </el-icon>
            <template #title>Lịch dạy hôm nay</template>
          </el-menu-item>

          <el-menu-item index="/instructor/coaching-group/availability">
            <el-icon>
              <Clock />
            </el-icon>
            <template #title>Khai báo Lịch rảnh</template>
          </el-menu-item>

          <el-menu-item index="/instructor/workshops/proposals">
            <el-icon>
              <Notebook />
            </el-icon>
            <template #title>Đề xuất workshop</template>
          </el-menu-item>

          <div class="is-menu-group" v-show="!appStore.isCollapse">HỌC VIÊN</div>

          <el-menu-item :index="feedbackRoute">
            <el-icon>
              <ChatLineRound />
            </el-icon>
            <template #title>Phản hồi & Đánh giá</template>
          </el-menu-item>
        </el-menu>

        <div class="is-sidebar-footer">
          <div class="switch-portal-btn" @click="router.push('/')">
            <el-icon>
              <SwitchButton />
            </el-icon>
            <span v-show="!appStore.isCollapse">Về trang chủ</span>
          </div>
        </div>
      </div>
    </el-aside>

    <el-container class="is-main-wrapper">
      <el-header class="is-header">
        <div class="header-left">
          <div class="toggle-icon" @click="appStore.toggleSidebar">
            <el-icon>
              <component :is="appStore.isCollapse ? Expand : Fold" />
            </el-icon>
          </div>
          <div class="page-meta">
            <h2 class="is-page-title">{{ pageTitle }}</h2>
          </div>
        </div>

        <div class="header-right">
          <div class="action-icons">

            <!-- <el-tooltip content="Giao diện tối/sáng" placement="bottom">
              <div class="icon-circle" @click="handleToggleTheme">
                <el-icon>
                  <component :is="appStore.isDark ? Moon : Sunny" />
                </el-icon>
              </div>
            </el-tooltip> -->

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

          </div>

          <el-divider direction="vertical" class="mx-4" />

          <UserDropdown />

        </div>
      </el-header>

      <el-main class="is-content">
        <div class="content-view">
          <router-view v-slot="{ Component }">
            <transition name="is-fade" mode="out-in">
              <component :is="Component" :key="$route.fullPath" />
            </transition>
          </router-view>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.is-layout {
  height: 100vh;
  background-color: #f8fafc;
  font-family: 'Inter', sans-serif;
}

.is-sidebar {
  background: #fff;
  border: none;
  padding: 20px 0;
}

.is-sidebar-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 0 15px;
}

.brand-box {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 15px 30px;
}

.brand-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #6366f1 0%, #4338ca 100%);
  border-radius: 12px;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 20px;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}

.brand-name {
  font-weight: 800;
  font-size: 20px;
  color: #1e293b;
  display: block;
  line-height: 1;
}

.brand-tag {
  font-size: 11px;
  color: #64748b;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.is-menu {
  border-right: none !important;
}

.is-menu-group {
  padding: 25px 20px 10px;
  font-size: 11px;
  font-weight: 700;
  color: #94a3b8;
  letter-spacing: 1.2px;
}

.is-menu :deep(.el-menu-item) {
  border-radius: 12px;
  margin-bottom: 5px;
  height: 50px;
  font-weight: 500;
  color: #64748b;
}

.is-menu :deep(.el-menu-item.is-active) {
  background: #f1f5f9 !important;
  color: #4f46e5 !important;
}

.is-menu :deep(.el-menu-item:hover) {
  background: #f8fafc;
  color: #4f46e5;
}

.is-sidebar-footer {
  margin-top: auto;
  padding: 20px 0;
}

.switch-portal-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  background: #f1f5f9;
  border-radius: 12px;
  cursor: pointer;
  color: #475569;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s;
}

.switch-portal-btn:hover {
  background: #e2e8f0;
  color: #1e293b;
}

.is-header {
  height: 80px !important;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  background: transparent;
}

.header-left {
  display: flex;
  align-items: center;
}

.toggle-icon {
  font-size: 24px;
  color: #64748b;
  cursor: pointer;
  margin-right: 20px;
  display: flex;
  align-items: center;
}

.is-page-title {
  font-size: 24px;
  font-weight: 800;
  color: #1e293b;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
}

.action-icons {
  display: flex;
  gap: 15px;
}

.icon-circle {
  width: 42px;
  height: 42px;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
}

.icon-circle:hover {
  background: #f1f5f9;
  color: #4f46e5;
  transform: translateY(-2px);
}

.is-content {
  padding: 0 40px 40px;
}

.content-view {
  background: #fff;
  border-radius: 24px;
  min-height: calc(100vh - 120px);
  padding: 30px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.02);
}

.is-fade-enter-active,
.is-fade-leave-active {
  transition: all 0.3s ease;
}

.is-fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.is-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>