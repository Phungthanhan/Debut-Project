<!-- frontend/src/layouts/AdminLayout.vue -->
<template>
  <el-container class="admin-layout" :class="{ 'dark-mode': isDark }">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="aside-container">
      <div class="logo-area" :class="{ collapsed: isCollapse }">
        <div class="logo-icon">G</div>
        <span class="logo-text" v-show="!isCollapse">Goalin System</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        background-color="#001529"
        text-color="rgba(255, 255, 255, 0.65)"
        active-text-color="#fff"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
      >
        <el-menu-item index="/super-admin/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>Dashboard</template>
        </el-menu-item>

        <el-sub-menu index="user-mgmt">
          <template #title>
            <el-icon><User /></el-icon>
            <span>Quản lý người dùng</span>
          </template>
          <el-menu-item index="/super-admin/admins"
            >Danh sách Admin</el-menu-item
          >
          <el-menu-item index="/super-admin/roles">Phân quyền</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="system">
          <template #title>
            <el-icon><Monitor /></el-icon>
            <span>Hệ thống</span>
          </template>
          <el-menu-item index="/super-admin/system-config"
            >Cấu hình</el-menu-item
          >
          <el-menu-item index="/super-admin/audit-logs"
            >Nhật ký (Logs)</el-menu-item
          >
        </el-sub-menu>

        <el-menu-item index="/super-admin/referrals">
          <el-icon><Money /></el-icon>
          <template #title>Referral</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header-container">
        <div class="header-left">
          <el-icon class="toggle-icon" :size="24" @click="toggleSidebar">
            <component :is="isCollapse ? Expand : Fold" />
          </el-icon>

          <el-breadcrumb separator="/" class="ml-4">
            <el-breadcrumb-item :to="{ path: '/super-admin/dashboard' }"
              >Home</el-breadcrumb-item
            >
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <div class="icon-btn" @click="toggleTheme" title="Chế độ Sáng/Tối">
            <el-icon :size="20">
              <component :is="isDark ? Sunny : Moon" />
            </el-icon>
          </div>

          <div class="icon-btn">
            <el-badge :value="12" class="item" type="danger">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
          </div>

          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-profile">
              <el-avatar
                :size="32"
                src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png"
              />
              <span class="username">Super Admin</span>
              <el-icon class="el-icon--right"><CaretBottom /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">Hồ sơ</el-dropdown-item>
                <el-dropdown-item
                  divided
                  command="logout"
                  style="color: #f56c6c"
                  >Đăng xuất</el-dropdown-item
                >
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-body">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAuthStore } from "@/modules/system_governance/stores/auth";
import {
  Odometer,
  User,
  Monitor,
  Expand,
  Fold,
  Bell,
  CaretBottom,
  Money,
  Moon,
  Sunny,
} from "@element-plus/icons-vue";

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();

// --- STATE ---
const isCollapse = ref(false); // Trạng thái đóng/mở Sidebar
const isDark = ref(false); // Trạng thái Dark Mode

// Highlight menu
const activeMenu = computed(() => route.path);

// --- ACTIONS ---
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value;
};

const toggleTheme = () => {
  isDark.value = !isDark.value;
  // Thêm class 'dark' vào thẻ HTML để các thư viện (Tailwind/Element) nhận biết
  const htmlEl = document.documentElement;
  if (isDark.value) {
    htmlEl.classList.add("dark");
  } else {
    htmlEl.classList.remove("dark");
  }
};

const handleCommand = async (command: string) => {
  if (command === "logout") {
    await authStore.logout();
    router.push("/auth/login");
  }
};
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  width: 100vw;
  background-color: #f0f2f5;
}

/* --- SIDEBAR --- */
.aside-container {
  background-color: #001529;
  color: white;
  transition: width 0.3s cubic-bezier(0.2, 0, 0, 1); /* Hiệu ứng mượt */
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
  z-index: 10;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  padding-left: 20px;
  background-color: #002140;
  overflow: hidden;
  white-space: nowrap;
}
.logo-area.collapsed {
  padding-left: 14px;
} /* Căn chỉnh khi đóng */
.logo-icon {
  width: 32px;
  height: 32px;
  background: #1890ff;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 20px;
  color: #fff;
  flex-shrink: 0;
}
.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  margin-left: 12px;
  transition: opacity 0.3s;
}

.el-menu-vertical {
  border-right: none;
}
:deep(.el-menu-item.is-active) {
  background-color: #1890ff !important;
  color: #fff !important;
}

/* --- HEADER --- */
.header-container {
  background-color: #fff;
  height: 60px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  z-index: 9;
}
.header-left,
.header-right {
  display: flex;
  align-items: center;
}
.toggle-icon {
  cursor: pointer;
  color: #555;
  transition: 0.2s;
}
.toggle-icon:hover {
  color: #1890ff;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}
.ml-4 {
  margin-left: 16px;
}

.icon-btn {
  padding: 8px;
  cursor: pointer;
  color: #555;
  border-radius: 50%;
  display: flex;
  align-items: center;
  margin-right: 12px;
}
.icon-btn:hover {
  background-color: #f5f5f5;
}

.user-profile {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
}
.username {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

/* --- MAIN BODY --- */
.main-body {
  padding: 20px;
  background-color: #f0f2f5;
  overflow-y: auto;
}

/* --- DARK MODE STYLES (Cơ bản) --- */
/* Khi bật dark mode, class .dark-mode sẽ được thêm vào container cha */
.admin-layout.dark-mode {
  background-color: #121212;
}
.admin-layout.dark-mode .header-container {
  background-color: #1e1e1e;
  box-shadow: 0 1px 4px rgba(255, 255, 255, 0.05);
}
.admin-layout.dark-mode .toggle-icon,
.admin-layout.dark-mode .icon-btn,
.admin-layout.dark-mode .username {
  color: #e0e0e0;
}
.admin-layout.dark-mode .icon-btn:hover {
  background-color: #333;
}
.admin-layout.dark-mode .main-body {
  background-color: #121212;
}

/* Transition */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
