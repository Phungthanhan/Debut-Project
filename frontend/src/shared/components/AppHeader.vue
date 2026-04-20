<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';

import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { useNotificationStore } from '@/modules/notification/stores/notification.store';

import UserDropdown from '@/shared/components/UserDropdown.vue';
import NotificationPopup from '@/modules/notification/components/NotificationPopup.vue';

// ĐÃ SỬA LỖI: Chuyển Document, Trophy, Wallet, Bell về đúng thư viện của Element Plus
import { 
  Menu, Close, ArrowDown, Position, Compass, 
  Bell, Document, Trophy, Wallet 
} from '@element-plus/icons-vue';

// Giữ lại đúng icon của lucide-vue-next
import { GraduationCap, History } from 'lucide-vue-next';

const router = useRouter();

// Store
const authStore = useAuthStore();
const notificationStore = useNotificationStore();
const { unreadCount } = storeToRefs(notificationStore);

// State quản lý hiển thị
const isMobileMenuOpen = ref(false);
const popoverVisibleDesktop = ref(false);
const popoverVisibleMobile = ref(false);

const closeMenu = () => {
  isMobileMenuOpen.value = false;
};
</script>

<template>
  <div>
    <header
      class="fixed top-0 left-0 right-0 bg-white/90 backdrop-blur-md z-40 border-b border-gray-100 shadow-sm transition-all duration-300">
      <div class="container mx-auto px-4 h-20 flex items-center justify-between">

        <router-link to="/" class="flex flex-col items-end justify-center group z-50 h-full">
          <img src="@/assets/images/about/Logo.png" alt="Goalin Logo"
            class="h-10 md:h-12 w-auto object-contain transition-transform duration-300 group-hover:scale-105 origin-bottom-right" />
          <span
            class="text-[9px] md:text-[10px] font-black text-primary tracking-[0.25em] uppercase -mt-1.5 mr-0.5 transition-opacity opacity-90 group-hover:opacity-100">
            Edu
          </span>
        </router-link>

        <nav class="hidden lg:flex items-center gap-8 text-sm font-medium">
          <router-link to="/" class="nav-link" exact-active-class="text-primary font-bold">Trang chủ</router-link>
          <router-link to="/about-us" class="nav-link" active-class="text-primary font-bold">Về chúng tôi</router-link>
          <router-link to="/disc-method" class="nav-link" active-class="text-primary font-bold">DISC Test</router-link>
          <router-link to="/enrollment/packages" class="nav-link" active-class="text-primary font-bold">Khóa
            học</router-link>

          <el-dropdown v-if="authStore.user" trigger="click" popper-class="custom-dropdown">
            <div
              class="nav-link flex items-center gap-1 cursor-pointer outline-none text-slate-600 hover:text-primary transition">
              Góc học tập <el-icon class="mt-0.5">
                <ArrowDown />
              </el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>
                  <router-link to="/enrollment/my-learning"
                    class="flex items-center gap-2 w-full text-slate-700 hover:text-primary">
                    <el-icon>
                      <GraduationCap class="w-4 h-4" />
                    </el-icon> Lớp học của tôi
                  </router-link>
                </el-dropdown-item>
                <el-dropdown-item divided>
                  <span class="text-[10px] font-bold text-gray-400 uppercase ml-2 mb-1 block tracking-wider">Coaching
                    Group</span>
                </el-dropdown-item>
                <el-dropdown-item>
                  <router-link to="/enrollment/coaching-group/orientation"
                    class="flex items-center gap-2 w-full text-slate-700 hover:text-primary">
                    <el-icon>
                      <Compass />
                    </el-icon> Khảo sát định hướng
                  </router-link>
                </el-dropdown-item>
                <el-dropdown-item>
                  <router-link to="/enrollment/coaching-group/waiting-pool"
                    class="flex items-center gap-2 w-full text-slate-700 hover:text-primary">
                    <el-icon>
                      <Position />
                    </el-icon> Trạng thái Bể chờ
                  </router-link>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-dropdown v-if="authStore.user" trigger="click" popper-class="custom-dropdown">
            <div
              class="nav-link flex items-center gap-1 cursor-pointer outline-none text-slate-600 hover:text-primary transition">
              Góc bài test <el-icon class="mt-0.5">
                <ArrowDown />
              </el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>
                  <router-link to="/disc/library"
                    class="flex items-center gap-2 w-full text-slate-700 hover:text-primary">
                    <el-icon>
                      <Document />
                    </el-icon> Thư viện Test
                  </router-link>
                </el-dropdown-item>
                <el-dropdown-item>
                  <router-link to="/disc/my-results"
                    class="flex items-center gap-2 w-full text-slate-700 hover:text-primary">
                    <el-icon>
                      <Trophy />
                    </el-icon> Kết quả của tôi
                  </router-link>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </nav>

        <div class="hidden lg:flex items-center gap-4">
          <template v-if="authStore.isAuthenticated">
            <el-popover
              v-model:visible="popoverVisibleDesktop"
              placement="bottom-end"
              :width="350"
              trigger="click"
              popper-class="!p-0 rounded-xl shadow-xl overflow-hidden"
            >
              <template #reference>
                <div class="mt-1.5 mr-2 outline-none">
                  <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="cursor-pointer">
                    <el-icon
                      :size="22"
                      class="text-slate-500 hover:text-primary transition-colors"
                    >
                      <Bell />
                    </el-icon>
                  </el-badge>
                </div>
              </template>
              
              <NotificationPopup @close="popoverVisibleDesktop = false" />
            </el-popover>

            <UserDropdown />
          </template>

          <div v-else class="flex items-center gap-3">
            <router-link to="/auth/login"
              class="text-sm font-semibold text-slate-600 hover:text-primary px-3 py-2 transition">
              Đăng nhập
            </router-link>
            <router-link to="/auth/register"
              class="text-sm font-bold bg-primary text-white px-5 py-2.5 rounded-full hover:bg-primary-600 shadow-md hover:shadow-lg transition transform hover:-translate-y-0.5">
              Đăng ký ngay
            </router-link>
          </div>
        </div>

        <div class="lg:hidden flex items-center gap-4 z-50">
          <el-popover
            v-if="authStore.isAuthenticated"
            v-model:visible="popoverVisibleMobile"
            placement="bottom-end"
            :width="320"
            trigger="click"
            popper-class="!p-0 rounded-xl shadow-xl overflow-hidden"
          >
            <template #reference>
              <div class="mt-1 outline-none">
                <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="cursor-pointer">
                  <el-icon
                    :size="22"
                    class="text-slate-500 hover:text-primary transition-colors"
                  >
                    <Bell />
                  </el-icon>
                </el-badge>
              </div>
            </template>

            <NotificationPopup @close="popoverVisibleMobile = false" />
          </el-popover>

          <button class="p-2 text-slate-600 hover:text-primary transition-colors"
            @click="isMobileMenuOpen = !isMobileMenuOpen">
            <el-icon :size="28">
              <Menu v-if="!isMobileMenuOpen" />
              <Close v-else />
            </el-icon>
          </button>
        </div>
      </div>
    </header>

    <div v-show="isMobileMenuOpen" class="fixed inset-0 bg-black/20 z-30 lg:hidden backdrop-blur-sm" @click="closeMenu">
    </div>

    <div
      class="fixed top-0 right-0 bottom-0 w-[280px] bg-white z-40 lg:hidden transform transition-transform duration-300 ease-in-out shadow-2xl flex flex-col"
      :class="isMobileMenuOpen ? 'translate-x-0' : 'translate-x-full'">
      <div class="p-6 pt-24 flex-1 overflow-y-auto">
        <nav class="flex flex-col gap-5">
          <router-link to="/" class="mobile-nav-link" @click="closeMenu">Trang chủ</router-link>
          <router-link to="/about-us" class="mobile-nav-link" @click="closeMenu">Về chúng tôi</router-link>
          <router-link to="/disc-method" class="mobile-nav-link" @click="closeMenu">DISC Test</router-link>
          <router-link to="/enrollment/packages" class="mobile-nav-link" @click="closeMenu">Khóa học</router-link>

          <template v-if="authStore.user">
            <div class="h-px bg-gray-100 my-2"></div>
            <div class="text-[10px] font-black text-gray-400 uppercase tracking-widest mb-1">Góc học tập</div>

            <router-link to="/enrollment/my-learning" class="mobile-nav-link flex items-center gap-2"
              @click="closeMenu">
              <el-icon>
                <GraduationCap class="w-5 h-5" />
              </el-icon> Lớp học của tôi
            </router-link>
            <router-link to="/enrollment/coaching-group/orientation" class="mobile-nav-link flex items-center gap-2"
              @click="closeMenu">
              <el-icon>
                <Compass />
              </el-icon> Khảo sát định hướng
            </router-link>
            <router-link to="/enrollment/coaching-group/waiting-pool" class="mobile-nav-link flex items-center gap-2"
              @click="closeMenu">
              <el-icon>
                <Position />
              </el-icon> Bể chờ ghép lớp
            </router-link>
            <router-link to="/wallet" class="mobile-nav-link flex items-center gap-2 text-indigo-600"
              @click="closeMenu">
              <el-icon>
                <Wallet />
              </el-icon> Ví tín dụng
            </router-link>
          </template>
        </nav>

        <div class="flex flex-col gap-3 mt-8 pt-6 border-t border-gray-100" v-if="!authStore.isAuthenticated">
          <router-link to="/auth/login" @click="closeMenu"
            class="w-full text-center py-3 rounded-xl border-2 border-primary text-primary font-bold">
            Đăng nhập
          </router-link>
          <router-link to="/auth/register" @click="closeMenu"
            class="w-full text-center py-3 rounded-xl bg-primary text-white font-bold">
            Đăng ký ngay
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.nav-link {
  color: #475569;
  font-weight: 600;
  transition: color 0.2s ease;
}

.nav-link:hover {
  color: var(--el-color-primary);
}

.mobile-nav-link {
  font-size: 1.05rem;
  font-weight: 700;
  color: #1e293b;
  transition: color 0.2s ease;
}

.mobile-nav-link:hover,
.mobile-nav-link.router-link-active {
  color: var(--el-color-primary);
}

/* Ẩn outline của router-link trong dropdown */
:deep(.custom-dropdown a) {
  text-decoration: none;
  outline: none;
}
</style>