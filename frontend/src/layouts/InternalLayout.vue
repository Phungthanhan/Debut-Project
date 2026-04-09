<template>
  <div class="min-h-screen bg-[#F8FAFC] flex font-sans text-gray-800">
    
    <aside 
      class="bg-white transition-all duration-300 flex flex-col fixed h-full z-20 border-r border-gray-100"
      :class="isSidebarOpen ? 'w-64' : 'w-20'"
    >
      <div class="h-20 flex items-center px-6">
        <div v-if="isSidebarOpen" class="flex items-center gap-2">
          <div class="w-8 h-8 rounded-full bg-blue-600 flex items-center justify-center text-white font-bold text-lg">C</div>
          <div class="font-extrabold text-2xl tracking-tight text-gray-900">CRM</div>
        </div>
        <div v-else class="w-8 h-8 rounded-full bg-blue-600 flex items-center justify-center text-white font-bold text-lg mx-auto">C</div>
      </div>

      <nav class="flex-1 py-4 px-4 space-y-1">
        <router-link 
          v-for="item in filteredMenu" 
          :key="item.path"
          :to="item.path"
          class="flex items-center gap-3 px-4 py-3 rounded-lg transition-colors group relative font-medium text-[14px]"
          :class="route.path.startsWith(item.path) ? 'bg-blue-600 text-white shadow-md shadow-blue-500/20' : 'text-gray-500 hover:bg-gray-50 hover:text-gray-900'"
        >
          <component :is="item.icon" class="w-5 h-5 shrink-0" :class="route.path.startsWith(item.path) ? 'text-white' : 'text-gray-400 group-hover:text-gray-600'" />
          <span v-if="isSidebarOpen">{{ item.title }}</span>
        </router-link>
      </nav>
    </aside>

    <div class="flex-1 flex flex-col transition-all duration-300 min-h-screen" :class="isSidebarOpen ? 'ml-64' : 'ml-20'">
      
      <header class="h-20 bg-white shadow-[0_2px_10px_-4px_rgba(0,0,0,0.05)] flex items-center justify-between px-8 sticky top-0 z-10">
        <div class="flex items-center gap-4 w-1/3">
          <button @click="isSidebarOpen = !isSidebarOpen" class="p-2 hover:bg-gray-100 rounded-lg text-gray-500">
            <Menu class="w-5 h-5" />
          </button>
          
          <div class="relative w-full max-w-md hidden md:block">
            <Search class="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
            <input type="text" placeholder="Search Anything..." class="w-full bg-gray-50 border border-gray-100 rounded-lg pl-10 pr-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 transition-all">
          </div>
        </div>

        <div class="flex items-center gap-5">
          <UserDropdown />
        </div>
      </header>

      <main class="flex-1 overflow-hidden">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in"><component :is="Component" /></transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRoute } from 'vue-router';
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { LayoutDashboard, Users, Gift, Menu, Kanban, Search } from 'lucide-vue-next';
import UserDropdown from '@/shared/components/UserDropdown.vue';

const authStore = useAuthStore();
const route = useRoute();
const isSidebarOpen = ref(true);

const menuItems = [
  { title: 'Dashboard', path: '/portal/dashboard', icon: LayoutDashboard, roles: ['ALL'] },
  { title: 'Leads', path: '/portal/kanban', icon: Kanban, roles: ['ADMIN', 'SUPER_ADMIN', 'OFFICE_STAFF'] },
  { title: 'My Referral', path: '/portal/my-referral', icon: Gift, roles: ['ALL'] },
  { title: 'Staff Profile', path: '/portal/staff-profile', icon: Users, roles: ['ALL'] }
];

const filteredMenu = computed(() => menuItems.filter(item => item.roles.includes('ALL') || item.roles.some(r => authStore.user?.roles.includes(r))));
</script>

<style scoped>
/* Giữ nguyên Animation của bạn */
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>