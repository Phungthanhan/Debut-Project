<!-- <template>
  <div class="max-w-4xl mx-auto p-6 space-y-6">
    
    <div class="bg-white rounded-[var(--radius-lg)] shadow-sm p-6 flex flex-col md:flex-row items-center md:items-start gap-6">
      
      <div class="relative">
        <el-avatar 
          :size="100" 
          :src="user?.profile?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
          class="border-4 border-[var(--bg-body)] shadow-md"
        />
        <div class="absolute bottom-0 right-0 bg-green-500 w-4 h-4 rounded-full border-2 border-white" title="Online"></div>
      </div>

      <div class="flex-1 text-center md:text-left space-y-2">
        <h1 class="text-[var(--text-2xl)] font-[var(--fw-bold)] text-[var(--text-primary)]">
          {{ user?.fullName }}
        </h1>
        <p class="text-[var(--text-secondary)]">{{ user?.email }}</p>
        
        <div class="flex items-center justify-center md:justify-start gap-2 mt-2">
          <span 
            v-for="role in user?.roles" 
            :key="role"
            :class="[
              'px-3 py-1 rounded-full text-[var(--text-xs)] font-[var(--fw-bold)]',
              role === 'INSTRUCTOR' 
                ? 'bg-[var(--color-royal-bg)] text-[var(--color-royal)]' 
                : 'bg-[var(--color-primary-bg)] text-[var(--color-primary)]'
            ]"
          >
            {{ role === 'INSTRUCTOR' ? 'GIẢNG VIÊN' : 'HỌC VIÊN' }}
          </span>

          <span 
            class="px-3 py-1 rounded-full text-[var(--text-xs)] font-[var(--fw-medium)]"
            :class="user?.status === 'ACTIVE' ? 'bg-[var(--color-disc-s-bg)] text-[var(--color-disc-s)]' : 'bg-gray-100 text-gray-500'"
          >
            {{ user?.status }}
          </span>
        </div>
      </div>

      <div class="flex flex-col gap-2">
        <BaseButton variant="outline" @click="router.push('/user/change-password')">
          Đổi mật khẩu
        </BaseButton>
        <BaseButton variant="ghost" class="text-[var(--color-disc-d)] hover:bg-red-50" @click="handleLogout">
          Đăng xuất
        </BaseButton>
      </div>
    </div>

    <div v-if="authStore.isStudent" class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <div class="bg-white p-6 rounded-[var(--radius-lg)] shadow-sm">
        <h3 class="text-[var(--text-lg)] font-[var(--fw-semibold)] mb-4 text-[var(--color-primary)]">
          Thông tin học tập
        </h3>
        <ul class="space-y-3 text-[var(--text-sm)]">
          <li class="flex justify-between">
            <span class="text-[var(--text-secondary)]">Mã sinh viên:</span>
            <span class="font-medium">{{ user?.profile?.studentCode || 'Chưa cập nhật' }}</span>
          </li>
          <li class="flex justify-between">
            <span class="text-[var(--text-secondary)]">Khóa học đã tham gia:</span>
            <span class="font-medium">0</span>
          </li>
           </ul>
      </div>
      
      <div class="bg-white p-6 rounded-[var(--radius-lg)] shadow-sm flex items-center justify-center border-2 border-dashed border-gray-200">
        <span class="text-gray-400">Biểu đồ tiến độ học tập (Coming Soon)</span>
      </div>
    </div>

    <div v-if="authStore.isInstructor" class="space-y-6">
      <div 
        class="p-4 rounded-[var(--radius-md)] flex items-center gap-3"
        :class="applicationStatusClass"
      >
        <component :is="applicationStatusIcon" class="w-6 h-6" />
        <div>
          <p class="font-bold">Trạng thái hồ sơ: {{ user?.applicationStatus }}</p>
          <p class="text-sm opacity-90">{{ applicationStatusText }}</p>
        </div>
      </div>

      <div class="bg-white p-6 rounded-[var(--radius-lg)] shadow-sm">
        <h3 class="text-[var(--text-lg)] font-[var(--fw-semibold)] mb-4 text-[var(--color-royal)]">
          Thông tin giảng dạy
        </h3>
        <ul class="space-y-3 text-[var(--text-sm)]">
           <li class="flex justify-between border-b pb-2">
            <span class="text-[var(--text-secondary)]">CV/Portfolio:</span>
            <a :href="user?.profile?.cvUrl" target="_blank" class="text-blue-500 hover:underline truncate max-w-[200px]">
              {{ user?.profile?.cvUrl || 'N/A' }}
            </a>
          </li>
          <li class="flex justify-between pt-2">
            <span class="text-[var(--text-secondary)]">Lớp đang dạy:</span>
            <span class="font-medium">0 lớp</span>
          </li>
        </ul>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import BaseButton from '@/components/base/BaseButton.vue';
import { CircleCheck, Clock, Warning } from '@element-plus/icons-vue';

const router = useRouter();
const authStore = useAuthStore();

// User data lấy từ Store (đã được fetch khi login)
const user = computed(() => authStore.user);

// Fetch lại data khi vào trang để đảm bảo mới nhất
onMounted(() => {
  authStore.fetchUserProfile();
});

// Logic hiển thị trạng thái hồ sơ giảng viên
const applicationStatusClass = computed(() => {
  const status = user.value?.applicationStatus;
  if (status === 'APPROVED') return 'bg-[var(--color-disc-s-bg)] text-[var(--color-disc-s)]';
  if (status === 'REJECTED') return 'bg-[var(--color-disc-d-bg)] text-[var(--color-disc-d)]';
  return 'bg-[var(--color-disc-i-bg)] text-[var(--color-disc-i)]'; // Pending
});

const applicationStatusIcon = computed(() => {
  const status = user.value?.applicationStatus;
  if (status === 'APPROVED') return CircleCheck;
  if (status === 'REJECTED') return Warning;
  return Clock;
});

const applicationStatusText = computed(() => {
  const status = user.value?.applicationStatus;
  if (status === 'APPROVED') return 'Hồ sơ của bạn đã được duyệt. Bạn có thể bắt đầu tạo khóa học.';
  if (status === 'REJECTED') return 'Hồ sơ chưa đạt yêu cầu. Vui lòng liên hệ quản trị viên.';
  return 'Hồ sơ đang chờ Admin xét duyệt.';
});

const handleLogout = async () => {
  await authStore.logout();
  router.push('/auth/login');
};
</script> -->
<template>
  <div class="max-w-4xl mx-auto p-6 space-y-6">
    
    <div class="bg-white rounded-[var(--radius-lg)] shadow-sm p-6 flex flex-col md:flex-row items-center md:items-start gap-6">
      
      <div class="relative">
        <el-avatar 
          :size="100" 
          :src="user?.profile?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
          class="border-4 border-[var(--bg-body)] shadow-md"
        />
        <div class="absolute bottom-1 right-1 bg-green-500 w-4 h-4 rounded-full border-2 border-white"></div>
      </div>

      <div class="flex-1 text-center md:text-left space-y-2">
        <h1 class="text-[var(--text-2xl)] font-[var(--fw-bold)] text-[var(--text-primary)]">
          {{ user?.fullName }}
        </h1>
        <p class="text-[var(--text-secondary)]">{{ user?.email }}</p>
        
        <div class="flex items-center justify-center md:justify-start gap-2 mt-2 flex-wrap">
          <span 
            v-for="role in user?.roles" 
            :key="role"
            :class="[
              'px-3 py-1 rounded-full text-[var(--text-xs)] font-[var(--fw-bold)]',
              role === 'INSTRUCTOR' 
                ? 'bg-[var(--color-royal-bg)] text-[var(--color-royal)]' 
                : 'bg-[var(--color-primary-bg)] text-[var(--color-primary)]'
            ]"
          >
            {{ role === 'INSTRUCTOR' ? 'GIẢNG VIÊN' : 'HỌC VIÊN' }}
          </span>

          <span 
            class="px-3 py-1 rounded-full text-[var(--text-xs)] font-[var(--fw-medium)] uppercase"
            :class="user?.status === 'active' ? 'bg-[var(--color-disc-s-bg)] text-[var(--color-disc-s)]' : 'bg-gray-100 text-gray-500'"
          >
            {{ user?.status }}
          </span>
        </div>
      </div>

      <div class="flex flex-col gap-3 min-w-[200px]">
        
        <BaseButton 
          v-if="!isSocialUser" 
          variant="outline" 
          class="w-full justify-center"
          @click="router.push('/user/change-password')"
        >
          <el-icon class="mr-2"><Lock /></el-icon>
          Đổi mật khẩu
        </BaseButton>

        <div 
          v-else 
          class="px-4 py-2 border border-blue-100 bg-blue-50 text-blue-600 rounded-[var(--radius-md)] flex items-center justify-center gap-2 text-sm cursor-default select-none"
          title="Tài khoản đăng nhập qua Google"
        >
          <svg class="w-4 h-4" viewBox="0 0 24 24">
            <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
            <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
            <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.26.81-.58z"/>
            <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
          </svg>
          Đã liên kết Google
        </div>

        <BaseButton 
          variant="ghost" 
          class="w-full justify-center text-[var(--color-disc-d)] hover:bg-red-50 hover:text-red-600" 
          @click="handleLogout"
        >
          <el-icon class="mr-2"><SwitchButton /></el-icon>
          Đăng xuất
        </BaseButton>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      
      <div class="bg-white p-6 rounded-[var(--radius-lg)] shadow-sm h-full">
        <h3 class="text-[var(--text-lg)] font-[var(--fw-semibold)] mb-4 flex items-center gap-2">
          <el-icon><User /></el-icon> Thông tin chi tiết
        </h3>
        <ul class="space-y-4 text-[var(--text-sm)]">
          <li class="flex justify-between border-b border-gray-100 pb-2">
            <span class="text-[var(--text-secondary)]">Số điện thoại</span>
            <span class="font-medium">{{ user?.profile?.phone || 'Chưa cập nhật' }}</span>
          </li>
          
          <li v-if="authStore.isStudent" class="flex justify-between border-b border-gray-100 pb-2">
            <span class="text-[var(--text-secondary)]">Mã sinh viên</span>
            <span class="font-medium">{{ user?.profile?.studentCode || 'N/A' }}</span>
          </li>

          <li v-if="authStore.isInstructor" class="flex justify-between border-b border-gray-100 pb-2">
             <span class="text-[var(--text-secondary)]">CV/Portfolio</span>
             <a :href="user?.profile?.cvUrl" target="_blank" class="text-blue-500 hover:underline truncate max-w-[150px]">
                Xem liên kết
             </a>
          </li>
        </ul>
      </div>

      <div v-if="authStore.isInstructor" class="bg-white p-6 rounded-[var(--radius-lg)] shadow-sm h-full flex flex-col justify-center">
        <div 
          class="p-4 rounded-[var(--radius-md)] flex items-start gap-4"
          :class="statusStyles.bg"
        >
          <el-icon :class="['text-2xl mt-1', statusStyles.text]"><component :is="statusStyles.icon" /></el-icon>
          <div>
            <p :class="['font-bold text-base', statusStyles.text]">Hồ sơ: {{ user?.applicationStatus }}</p>
            <p class="text-sm mt-1 opacity-90 text-gray-600">{{ statusStyles.desc }}</p>
          </div>
        </div>
      </div>

      <div v-if="authStore.isStudent" class="bg-white p-6 rounded-[var(--radius-lg)] shadow-sm h-full flex items-center justify-center border-2 border-dashed border-gray-100">
        <div class="text-center text-gray-400">
          <el-icon class="text-4xl mb-2"><Trophy /></el-icon>
          <p>Thống kê khóa học sẽ hiển thị ở đây</p>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import BaseButton from '@/components/base/BaseButton.vue';
import { Lock, SwitchButton, User, CircleCheck, Warning, Clock, Trophy } from '@element-plus/icons-vue';

const router = useRouter();
const authStore = useAuthStore();
const user = computed(() => authStore.user);

// 1. Logic phân biệt Auth Provider
// Dựa trên field authProvider mà bạn vừa thêm ở Backend
const isSocialUser = computed(() => {
  return user.value?.authProvider === 'GOOGLE';
});

// 2. Logic hiển thị style cho trạng thái Instructor
const statusStyles = computed(() => {
  const status = user.value?.applicationStatus;
  
  if (status === 'APPROVED') {
    return {
      bg: 'bg-green-50 border border-green-100',
      text: 'text-green-600',
      icon: CircleCheck,
      desc: 'Hồ sơ đã được duyệt. Bạn có thể tạo khóa học.'
    };
  }
  if (status === 'REJECTED') {
    return {
      bg: 'bg-red-50 border border-red-100',
      text: 'text-red-600',
      icon: Warning,
      desc: 'Hồ sơ chưa đạt yêu cầu.'
    };
  }
  // Pending
  return {
    bg: 'bg-yellow-50 border border-yellow-100',
    text: 'text-yellow-600',
    icon: Clock,
    desc: 'Đang chờ Admin xét duyệt.'
  };
});

onMounted(async () => {
  await authStore.fetchUserProfile();
});

const handleLogout = async () => {
  await authStore.logout();
  router.push('/auth/login');
};
</script>