<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from "vue";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { useRouter } from "vue-router";
import { 
  LogOut, User as UserIcon, Heart, Gift, BarChart2, ChevronDown, LayoutDashboard 
} from "lucide-vue-next";

const authStore = useAuthStore();
const router = useRouter();
const isOpen = ref(false);
const dropdownRef = ref<HTMLElement | null>(null);

const isInternalUser = computed(() => {
  const roles = authStore.user?.roles || [];
  return roles.includes("SUPER_ADMIN") || 
         roles.includes("ADMIN") || 
         roles.includes("OFFICE_STAFF") || 
         roles.includes("INSTRUCTOR");   
});

const handleLogout = async () => {
  await authStore.logout();
  router.push("/auth/login");
};

const closeDropdown = (e: MouseEvent) => {
  if (dropdownRef.value && !dropdownRef.value.contains(e.target as Node)) {
    isOpen.value = false;
  }
};

onMounted(() => document.addEventListener("click", closeDropdown));
onUnmounted(() => document.removeEventListener("click", closeDropdown));
</script>

<template>
  <div class="relative" ref="dropdownRef">
    <button 
      @click="isOpen = !isOpen"
      class="flex items-center gap-3 group focus:outline-none"
    >
      <div class="text-right hidden sm:block">
        <p class="text-sm font-bold text-slate-700 leading-tight group-hover:text-primary transition">
          {{ authStore.user?.fullName }}
        </p>
        <p class="text-[10px] text-muted-foreground uppercase tracking-wider">
          {{ isInternalUser ? 'Quản trị / GV' : 'Học viên' }}
        </p>
      </div>

      <div class="relative">
        <div class="w-10 h-10 rounded-full bg-slate-100 border border-slate-200 flex items-center justify-center overflow-hidden transition ring-2 ring-transparent group-hover:ring-primary/20">
          <img v-if="authStore.user?.avatar" :src="authStore.user.avatar" class="w-full h-full object-cover" />
          <UserIcon v-else class="w-5 h-5 text-slate-400" />
        </div>
        <div class="absolute -bottom-1 -right-1 bg-white rounded-full p-0.5 shadow-sm border border-slate-100">
          <ChevronDown class="w-3 h-3 text-slate-400" />
        </div>
      </div>
    </button>

    <transition
      enter-active-class="transition ease-out duration-200"
      enter-from-class="opacity-0 translate-y-1"
      enter-to-class="opacity-100 translate-y-0"
      leave-active-class="transition ease-in duration-150"
      leave-from-class="opacity-100 translate-y-0"
      leave-to-class="opacity-0 translate-y-1"
    >
      <div 
        v-if="isOpen"
        class="absolute right-0 top-full mt-3 w-64 bg-white border border-slate-100 rounded-xl shadow-xl py-2 z-50 transform origin-top-right"
      >
        <div class="px-4 py-3 border-b border-slate-100 sm:hidden">
          <p class="font-bold text-gray-800 truncate">{{ authStore.user?.fullName }}</p>
          <p class="text-xs text-gray-500 truncate">{{ authStore.user?.email }}</p>
        </div>

        <div class="py-1">
          <router-link to="/profile" class="flex items-center gap-3 px-4 py-2.5 text-sm text-slate-600 hover:bg-slate-50 hover:text-primary transition" @click="isOpen = false">
            <UserIcon class="w-4 h-4" /> Hồ sơ cá nhân
          </router-link>

          <router-link to="/enrollment/my-learning" class="flex items-center gap-3 px-4 py-2.5 text-sm text-slate-600 hover:bg-slate-50 hover:text-primary transition" @click="isOpen = false">
            <Heart class="w-4 h-4" /> Lớp học của tôi
          </router-link>
          
          <div class="my-1 border-t border-slate-100"></div>
          
          <template v-if="isInternalUser">
            <router-link 
              to="/portal/dashboard" 
              class="flex items-center gap-3 px-4 py-2.5 text-sm font-medium text-slate-600 hover:bg-slate-50 hover:text-primary transition"
              @click="isOpen = false"
            >
              <LayoutDashboard class="w-4 h-4" /> CRM Nội bộ
            </router-link>

            <router-link 
              to="/portal/my-referral" 
              class="flex items-center gap-3 px-4 py-2.5 text-sm font-medium text-purple-600 bg-purple-50/50 hover:bg-purple-100 transition"
              @click="isOpen = false"
            >
              <BarChart2 class="w-4 h-4" /> Thống kê Giới thiệu
            </router-link>
          </template>

          <router-link 
            v-else
            to="/enrollment/referral" 
            active-class="text-primary font-bold bg-slate-50" 
            class="flex items-center gap-3 px-4 py-2.5 text-sm text-slate-600 hover:bg-slate-50 hover:text-primary transition"
            @click="isOpen = false"
          >
            <Gift class="w-4 h-4 text-orange-500" /> 
            <span>Giới thiệu nhận quà</span>
          </router-link>
          
        </div>

        <div class="h-px bg-slate-100 my-1 mx-4"></div>
        
        <button @click="handleLogout" class="w-full text-left px-4 py-2.5 text-sm text-red-500 hover:bg-red-50 transition flex items-center gap-3">
          <LogOut class="w-4 h-4" /> Đăng xuất
        </button>
      </div>
    </transition>
  </div>
</template>