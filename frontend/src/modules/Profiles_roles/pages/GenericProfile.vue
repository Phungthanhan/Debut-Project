<template>
  <div class="max-w-4xl mx-auto p-6 space-y-6">
    
    <div class="bg-white rounded-[var(--radius-lg)] shadow-sm p-6 flex flex-col md:flex-row items-center md:items-start gap-6">
      
      <div class="relative flex flex-col items-center">
        <div class="relative group cursor-pointer" @click="triggerFileInput">
          <el-avatar 
            :size="100" 
            :src="previewAvatar || user?.profile?.avatar || displayAvatarUrl"
            class="border-4 border-[var(--bg-body)] shadow-md group-hover:opacity-80 transition-opacity"
          />
          <div class="absolute inset-0 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity bg-black/40 rounded-full">
            <el-icon class="text-white text-3xl"><Camera /></el-icon>
          </div>
          <div v-if="!previewAvatar" class="absolute bottom-1 right-1 bg-green-500 w-4 h-4 rounded-full border-2 border-white"></div>
        </div>
        
        <input type="file" ref="fileInput" class="hidden" accept="image/*" @change="handleFileChange" />

        <div v-if="previewAvatar" class="flex gap-2 mt-3">
          <el-button type="primary" size="small" @click="handleSaveAvatar" :loading="isSavingAvatar" class="!rounded-full font-bold">
            <el-icon class="mr-1"><Check /></el-icon> Lưu
          </el-button>
          <el-button size="small" @click="cancelAvatarChange" :disabled="isSavingAvatar" class="!rounded-full">
            <el-icon class="mr-1"><Close /></el-icon> Hủy
          </el-button>
        </div>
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
            :class="user?.status === 'ACTIVE' || user?.status === 'active' ? 'bg-[var(--color-disc-s-bg)] text-[var(--color-disc-s)]' : 'bg-gray-100 text-gray-500'"
          >
            {{ user?.status || 'ACTIVE' }}
          </span>
        </div>
      </div>

      <div class="flex flex-col gap-3 min-w-[220px]">
        
        <BaseButton 
          v-if="!isSocialUser" 
          variant="outline" 
          class="w-full justify-center"
          @click="goToChangePassword" 
        >
          <el-icon class="mr-2"><Lock /></el-icon>
          Đổi mật khẩu
        </BaseButton>

       <div 
  v-else 
  class="px-4 py-2 border border-blue-100 bg-blue-50 text-blue-600 rounded-[var(--radius-md)] flex items-center justify-center gap-2 text-sm cursor-help select-none"
  title="Tài khoản liên kết Google không cần mật khẩu. Hãy quản lý bảo mật tại tài khoản Google của bạn."
>
  <svg class="w-4 h-4 shrink-0" viewBox="0 0 24 24">
    <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
    <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
    <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.26.81-.58z"/>
    <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
  </svg>
  <span class="font-medium">Đã liên kết Google</span>
</div>

        <BaseButton 
          variant="outline" 
          class="w-full justify-center text-orange-600 border-orange-200 hover:bg-orange-50" 
          @click="handleLogoutOtherDevices"
        >
          <el-icon class="mr-2"><Monitor /></el-icon>
          Đăng xuất thiết bị khác
        </BaseButton>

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
          <el-icon><User /></el-icon> Thông tin cá nhân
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

    <div class="bg-white rounded-[var(--radius-lg)] shadow-sm overflow-hidden">
      <div class="bg-gray-50/50 p-6 border-b border-gray-100">
        <h3 class="text-sm font-bold text-gray-700 uppercase tracking-wider flex items-center gap-2">
          <el-icon><Key /></el-icon> Thông tin hệ thống & Bảo mật
        </h3>
      </div>
      <div class="p-6 grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-4 text-sm">
        <div class="p-4 rounded-lg border border-gray-100">
            <p class="text-gray-500 mb-1">Lần đăng nhập cuối</p>
            <p class="font-bold text-gray-800">{{ formatDate(user?.lastLoginAt) }}</p>
        </div>
        <div class="p-4 rounded-lg border border-gray-100">
            <p class="text-gray-500 mb-1">Ngày đổi mật khẩu gần nhất</p>
            <p class="font-bold text-gray-800">{{ formatDate(user?.passwordSetAt) }}</p>
        </div>
        <div class="p-4 rounded-lg border border-gray-100">
            <p class="text-gray-500 mb-1">Ngày tạo tài khoản</p>
            <p class="font-bold text-gray-800">{{ formatDate(user?.createdAt) }}</p>
        </div>
        <div class="p-4 rounded-lg border border-gray-100">
            <p class="text-gray-500 mb-1">Yêu cầu đổi mật khẩu</p>
            <p class="font-bold" :class="user?.mustChangePassword ? 'text-red-600' : 'text-green-600'">
                {{ user?.mustChangePassword ? 'Có (Cần đổi ngay)' : 'Không' }}
            </p>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import { Lock, SwitchButton, User, CircleCheck, Warning, Clock, Trophy, Monitor, Key, Camera, Check, Close } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '@/shared/services/request'; // Thêm request để gọi API logout thiết bị khác
import { lecturerService } from '@/modules/Profiles_roles/services/Instructor.service';

const router = useRouter();
const authStore = useAuthStore();
const user = computed<any>(() => authStore.user);
const fileInput = ref<HTMLInputElement | null>(null);
const previewAvatar = ref<string | null>(null);
const selectedFile = ref<File | null>(null);
const isSavingAvatar = ref(false);

const triggerFileInput = () => {
  fileInput.value?.click();
};
const displayAvatarUrl = computed(() => {
    return `https://ui-avatars.com/api/?name=${encodeURIComponent(user.value?.fullName || 'User')}&background=random&color=fff`;
});

// Thêm hàm này để tự động chuyển hướng dựa trên Role
const goToChangePassword = () => {
    router.push({ name: 'admin-change-password' });
};

// Format ngày tháng từ GenericProfile
const formatDate = (dateStr: string | undefined) => {
    if (!dateStr) return 'Chưa có thông tin';
    return new Date(dateStr).toLocaleString('vi-VN');
};

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files[0]) {
    const file = target.files[0];
    
    // Validate ảnh
    const isImage = file.type.startsWith('image/');
    const isLt5M = file.size / 1024 / 1024 < 5; // Tối đa 5MB

    if (!isImage) {
      ElMessage.error('Avatar phải là định dạng ảnh!');
      return;
    }
    if (!isLt5M) {
      ElMessage.error('Kích thước ảnh không được vượt quá 5MB!');
      return;
    }

    selectedFile.value = file;
    previewAvatar.value = URL.createObjectURL(file); // Hiển thị ảnh tạm thời
  }
};

const cancelAvatarChange = () => {
  previewAvatar.value = null;
  selectedFile.value = null;
  if (fileInput.value) fileInput.value.value = ''; // Reset input file
};

const handleSaveAvatar = async () => {
  if (!selectedFile.value) return;
  isSavingAvatar.value = true;
  
  try {
    const formData = new FormData();
    formData.append('file', selectedFile.value);

    // 1. Sử dụng service uploadFile của bạn [cite: 1748-1749]
    const uploadRes: any = await lecturerService.uploadFile(formData);
    const avatarUrl = uploadRes.result || uploadRes.url || uploadRes.data?.url;

    // 2. Sử dụng service updateProfile của bạn [cite: 1749]
    // Gửi payload chứa đường link ảnh mới
    await lecturerService.updateProfile({ avatar: avatarUrl });

    ElMessage.success('Cập nhật ảnh đại diện thành công!'); 
    
    // Cập nhật lại thông tin user trong store [cite: 1750]
    await authStore.fetchUserProfile();
    
    // 3. Thoát ra luôn (Chuyển hướng về trang trước đó) [cite: 1751]
    router.back();

  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Có lỗi xảy ra khi lưu ảnh đại diện!'); 
  } finally {
    isSavingAvatar.value = false;
  }
};

const isSocialUser = computed(() => {
  return user.value?.authProvider === 'GOOGLE';
});

const statusStyles = computed(() => {
  const status = user.value?.applicationStatus;
  
  if (status === 'APPROVED') {
    return { bg: 'bg-green-50 border border-green-100', text: 'text-green-600', icon: CircleCheck, desc: 'Hồ sơ đã được duyệt. Bạn có thể tạo khóa học.' };
  }
  if (status === 'REJECTED') {
    return { bg: 'bg-red-50 border border-red-100', text: 'text-red-600', icon: Warning, desc: 'Hồ sơ chưa đạt yêu cầu.' };
  }
  return { bg: 'bg-yellow-50 border border-yellow-100', text: 'text-yellow-600', icon: Clock, desc: 'Đang chờ Admin xét duyệt.' };
});

onMounted(async () => {
  await authStore.fetchUserProfile();
});

const handleLogout = async () => {
  await authStore.logout();
  router.push('/auth/login');
};

// Xử lý đăng xuất thiết bị khác
const handleLogoutOtherDevices = async () => {
  try {
    await ElMessageBox.confirm(
      'Hành động này sẽ đăng xuất tài khoản của bạn khỏi tất cả các trình duyệt và thiết bị khác. Bạn có chắc chắn muốn tiếp tục?',
      'Đăng xuất thiết bị khác',
      { confirmButtonText: 'Đồng ý', cancelButtonText: 'Hủy', type: 'warning' }
    );
    
    // Gọi API (Bạn cần thay endpoint này bằng đường dẫn thực tế trên BE của bạn nếu có)
    const res: any = await request.post('/auth/logout-other-devices');
    
    if (res.code === 1000 || res.code === 200) {
      ElMessage.success('Đã đăng xuất thành công khỏi các thiết bị khác.');
    } else {
      ElMessage.warning(res.message || 'Có lỗi xảy ra, vui lòng thử lại.');
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('Không thể kết nối đến máy chủ.');
    }
  }
};
</script>