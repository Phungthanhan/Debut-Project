<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRoute } from 'vue-router';
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import UserDropdown from "./UserDropdown.vue"; // Tái sử dụng cái cũ
import { 
  LayoutDashboard, Users, Ticket, Gift, 
  Settings, Menu, X, ShieldAlert 
} from 'lucide-vue-next';

const authStore = useAuthStore();
const route = useRoute();
const isSidebarOpen = ref(true);

// Check quyền Office Admin (để hiện menu quản lý)
const isOfficeAdmin = computed(() => {
  return authStore.user?.roles.includes('ADMIN') || authStore.user?.roles.includes('OFFICE_STAFF');
});

const menuItems = [
  { 
    title: 'Tổng quan', 
    path: '/portal/dashboard', 
    icon: LayoutDashboard,
    roles: ['ALL'] 
  },
  { 
    title: 'Mã giới thiệu của tôi', 
    path: '/portal/my-referral', 
    icon: Gift,
    roles: ['ALL'] 
  },
  // 🔥 MENU DÀNH RIÊNG CHO ADMIN ĐỂ QUẢN LÝ CODE
  { 
    title: 'Quản lý Mã Giới Thiệu', 
    path: '/portal/manage-referrals', 
    icon: Ticket, 
    roles: ['ADMIN', 'OFFICE_STAFF'] 
  },
  { 
    title: 'Hồ sơ nhân sự', 
    path: '/portal/staff-profile', 
    icon: Users,
    roles: ['ALL'] 
  }
];

// Filter menu theo role
const filteredMenu = computed(() => {
  return menuItems.filter(item => 
    item.roles.includes('ALL') || 
    item.roles.some(r => authStore.user?.roles.includes(r))
  );
});
</script>

<template>
  <div class="min-h-screen bg-gray-100 flex font-sans text-gray-800">
    
    <aside 
      class="bg-slate-900 text-white transition-all duration-300 flex flex-col fixed h-full z-20"
      :class="isSidebarOpen ? 'w-64' : 'w-20'"
    >
      <div class="h-16 flex items-center justify-center border-b border-slate-700">
        <div v-if="isSidebarOpen" class="font-bold text-xl tracking-wider text-primary-400">GOALIN CRM</div>
        <div v-else class="font-bold text-xl">G</div>
      </div>

      <nav class="flex-1 py-6 px-3 space-y-2">
        <router-link 
          v-for="item in filteredMenu" 
          :key="item.path"
          :to="item.path"
          class="flex items-center gap-3 px-3 py-3 rounded-lg transition-colors group"
          :class="route.path === item.path ? 'bg-primary text-white' : 'text-slate-400 hover:bg-slate-800 hover:text-white'"
        >
          <component :is="item.icon" class="w-5 h-5" />
          <span v-if="isSidebarOpen" class="text-sm font-medium whitespace-nowrap">{{ item.title }}</span>
          
          <div v-if="!isSidebarOpen" class="absolute left-16 bg-slate-800 text-white text-xs px-2 py-1 rounded opacity-0 group-hover:opacity-100 transition-opacity z-50 pointer-events-none">
            {{ item.title }}
          </div>
        </router-link>
      </nav>

      <div class="p-4 border-t border-slate-700 text-xs text-slate-500 text-center" v-if="isSidebarOpen">
        v1.0.0 Internal
      </div>
    </aside>

    <div class="flex-1 flex flex-col transition-all duration-300" :class="isSidebarOpen ? 'ml-64' : 'ml-20'">
      
      <header class="h-16 bg-white shadow-sm border-b flex items-center justify-between px-6 sticky top-0 z-10">
        <button @click="isSidebarOpen = !isSidebarOpen" class="p-2 hover:bg-gray-100 rounded-lg text-gray-600">
          <Menu class="w-5 h-5" />
        </button>

        <div class="flex items-center gap-4">
          <div class="h-8 w-px bg-gray-200"></div>
          <UserDropdown />
        </div>
      </header>

      <main class="flex-1 p-6 overflow-y-auto">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>