<template>
  <div class="min-h-screen bg-[#F8FAFC] flex font-sans text-gray-800">

    <aside class="bg-white transition-all duration-300 flex flex-col fixed h-full z-20 border-r border-gray-100"
      :class="isSidebarOpen ? 'w-64' : 'w-20'">
      <div class="h-20 flex items-center px-6 border-b border-gray-50">
        <div v-if="isSidebarOpen" class="flex items-center gap-3">
          <div
            class="w-8 h-8 rounded-xl bg-blue-600 flex items-center justify-center text-white font-black text-lg shadow-md shadow-blue-500/20">
            G</div>
          <div class="flex flex-col">
            <span class="font-extrabold text-xl tracking-tight text-gray-900 leading-none">GoalIn</span>
            <span class="text-[10px] font-bold text-blue-600 tracking-widest uppercase">Portal</span>
          </div>
        </div>
        <div v-else
          class="w-8 h-8 rounded-xl bg-blue-600 flex items-center justify-center text-white font-black text-lg mx-auto shadow-md shadow-blue-500/20">
          G</div>
      </div>

      <nav class="flex-1 py-6 px-4 space-y-2 overflow-y-auto custom-scrollbar">
        <router-link v-for="item in filteredMenu" :key="item.path" :to="item.path"
          class="flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-200 group relative font-semibold text-[14px]"
          :class="route.path.startsWith(item.path) ? 'bg-blue-600 text-white shadow-lg shadow-blue-500/30' : 'text-gray-500 hover:bg-gray-50 hover:text-gray-900'">
          <component :is="item.icon" class="w-5 h-5 shrink-0 transition-colors"
            :class="route.path.startsWith(item.path) ? 'text-white' : 'text-gray-400 group-hover:text-blue-500'" />
          <span v-if="isSidebarOpen" class="tracking-wide">{{ item.title }}</span>
        </router-link>
      </nav>
    </aside>

    <div class="flex-1 flex flex-col transition-all duration-300 min-h-screen"
      :class="isSidebarOpen ? 'ml-64' : 'ml-20'">

      <header
        class="h-20 bg-white/80 backdrop-blur-md border-b border-gray-100 flex items-center justify-between px-8 sticky top-0 z-10">
        <div class="flex items-center gap-6 w-1/2">
          <button @click="isSidebarOpen = !isSidebarOpen"
            class="p-2 hover:bg-gray-100 rounded-xl text-gray-500 transition-colors">
            <Menu class="w-5 h-5" />
          </button>

          <div class="relative w-full max-w-md hidden md:block">
            <Search class="w-4 h-4 absolute left-4 top-1/2 -translate-y-1/2 text-gray-400" />
            <input type="text" placeholder="Tìm kiếm khách hàng, tài liệu MKT..."
              class="w-full bg-gray-50/50 border border-gray-200 rounded-xl pl-11 pr-4 py-2.5 text-sm font-medium text-gray-700 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 focus:bg-white transition-all">
          </div>
        </div>

        <div class="flex items-center gap-5">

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
      </header>

      <main class="flex-1 overflow-hidden p-6">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" :key="$route.fullPath"/>
          </transition>
        </router-view>
      </main>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import UserDropdown from '@/shared/components/UserDropdown.vue';

// 🔥 IMPORT POPUP & STORE THÔNG BÁO
import NotificationPopup from '@/modules/notification/components/NotificationPopup.vue'; // Lưu ý check lại đường dẫn này nếu bạn để file chỗ khác
import { useNotificationStore } from '@/modules/notification/stores/notification.store';
import { storeToRefs } from 'pinia';

import {
  LayoutDashboard,
  Map,
  BookOpenCheck,
  Trophy,
  Megaphone,
  Users,
  Wallet,
  User,
  Gift,
  BarChart3,
  KanbanSquare,
  FolderOpen,
  ListTodo,
  Menu,
  Search,
  Bell // 🔥 THÊM ICON CHUÔNG
} from 'lucide-vue-next';

const authStore = useAuthStore();
const route = useRoute();
const isSidebarOpen = ref(true);

// --- SETUP THÔNG BÁO ---
const notificationStore = useNotificationStore();
const { unreadCount } = storeToRefs(notificationStore);

onMounted(() => {
  // Load số lượng thông báo ngay khi giao diện bật lên
  if (authStore.user) {
    notificationStore.fetchNotifications(true);
  }
});

// --- CẤU HÌNH MENU ---
const menuItems = [
  { title: 'Bảng điều khiển', path: '/portal/affiliate/affiliatedashboard', icon: LayoutDashboard, roles: ['ALL'] },
  { title: 'Lộ trình của tôi', path: '/portal/affiliate/my-path', icon: Map, roles: ['ALL'] },
  { title: 'Thư viện Đào tạo', path: '/portal/affiliate/courses', icon: BookOpenCheck, roles: ['ALL'] },
  { title: 'Bảng Vàng Vinh Danh', path: '/portal/affiliate/leaderboard', icon: Trophy, roles: ['ALL'] },
  { title: 'Kho Vũ Khí MKT', path: '/portal/mkt-materials', icon: Megaphone, roles: ['ALL'], permission: 'MKT_MATERIAL_VIEW' },
  { title: 'Quản lý Khách Hàng', path: '/portal/affiliate/my-leads', icon: Users, roles: ['ALL'] },
  { title: 'Ví & Thu Nhập', path: '/portal/affiliate/commissions', icon: Wallet, roles: ['ALL'] },
  { title: 'KPI & Hoa hồng', path: '/portal/my-referral', icon: Gift, roles: ['ALL'] },
  { title: 'Hồ sơ & Thanh toán', path: '/portal/affiliate/profile', icon: User, roles: ['ALL'] },

  // NHÓM CRM
  { title: 'Sales Dashboard', path: '/portal/crm/dashboard', icon: BarChart3, roles: ['ADMIN', 'SUPER_ADMIN', 'OFFICE_STAFF', 'SALE'] },
  { title: 'Smart Kanban', path: '/portal/crm/kanban', icon: KanbanSquare, roles: ['ADMIN', 'SUPER_ADMIN', 'OFFICE_STAFF', 'SALE'] },
  { title: 'Ao Khách hàng', path: '/portal/crm/pool', icon: FolderOpen, roles: ['ADMIN', 'SUPER_ADMIN', 'OFFICE_STAFF', 'SALE'] },
  { title: 'Nhiệm vụ & Nhắc hẹn', path: '/portal/crm/tasks', icon: ListTodo, roles: ['ADMIN', 'SUPER_ADMIN', 'OFFICE_STAFF', 'SALE'] }
];

const filteredMenu = computed(() => {
  const userRoles = authStore.user?.roles || [];
  const userPermissions = authStore.user?.permissions || [];

  return menuItems.filter(item => {
    const matchRole = item.roles.includes('ALL') || item.roles.some(r => userRoles.includes(r));
    const matchPermission = !item.permission || userPermissions.includes(item.permission);
    return matchRole && matchPermission;
  });
});

// tắt popup thông báo khi truy cập 1 trang khác
const isNotificationVisible = ref(false);
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease-in-out, transform 0.2s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(5px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-5px);
}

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
</style>