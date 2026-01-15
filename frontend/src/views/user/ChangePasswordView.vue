<!-- <template>
  <div class="max-w-md mx-auto mt-10 p-6 bg-white rounded-[var(--radius-lg)] shadow-sm">
    <h2 class="text-[var(--text-xl)] font-[var(--fw-semibold)] mb-6 text-center">
      Đổi mật khẩu
    </h2>

    <div v-if="isSuccess" class="mb-6">
      <BaseAlert 
        title="Thành công" 
        description="Đổi mật khẩu thành công." 
        class="bg-[var(--color-disc-s-bg)] text-[var(--color-disc-s)] border-[var(--color-disc-s)]"
        :closable="false"
      />
    </div>

    <div v-if="errorMessage" class="mb-6 [&_button]:hidden">
      <BaseAlert 
        title="Lỗi" 
        :description="errorMessage" 
        :closable="false"
        class="border-l-4 border-l-[var(--color-disc-d)]"
      />
    </div>

    <form @submit.prevent="handleChangePassword" class="space-y-5">
      
      <BaseInputPassword 
        v-model="form.oldPassword" 
        label="Mật khẩu hiện tại" 
        placeholder="Nhập mật khẩu cũ"
        required
      />

      <div class="border-t border-gray-100 my-4"></div>

      <BaseInputPassword 
        v-model="form.newPassword" 
        label="Mật khẩu mới" 
        placeholder="Tối thiểu 8 ký tự"
        required
      />

      <BaseInputPassword 
        v-model="confirmPassword" 
        label="Xác nhận mật khẩu mới" 
        placeholder="Nhập lại mật khẩu mới"
        :error="passwordMismatchError"
        required
      />

      <div class="flex gap-3 pt-2">
        <BaseButton 
          type="button" 
          variant="outline" 
          class="flex-1"
          @click="router.back()"
        >
          Hủy
        </BaseButton>
        
        <BaseButton 
          type="submit" 
          variant="default" 
          class="flex-1 bg-[var(--color-primary)] text-white"
          :disabled="isLoading"
        >
           <span v-if="isLoading">Đang lưu...</span>
           <span v-else>Lưu thay đổi</span>
        </BaseButton>
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/utils/request';

// Components
import BaseInputPassword from '@/components/base/BaseInputPassword.vue';
import BaseButton from '@/components/base/BaseButton.vue';
import BaseAlert from '@/components/base/BaseAlert.vue';

const router = useRouter();

const isLoading = ref(false);
const isSuccess = ref(false);
const errorMessage = ref('');
const confirmPassword = ref('');

const form = reactive({
  oldPassword: '',
  newPassword: ''
});

// Validate Client
const passwordMismatchError = computed(() => {
  if (confirmPassword.value && form.newPassword !== confirmPassword.value) {
    return 'Mật khẩu mới không khớp';
  }
  if (form.newPassword && form.oldPassword === form.newPassword) {
    return 'Mật khẩu mới không được trùng mật khẩu cũ';
  }
  return '';
});

const handleChangePassword = async () => {
  // Validate trước khi gọi API
  if (passwordMismatchError.value) return;

  isLoading.value = true;
  errorMessage.value = '';
  isSuccess.value = false;

  try {
    // API: POST /auth/change-password
    // Header Authorization đã được request.ts tự động gắn
    const res: any = await request.post('/auth/change-password', form);

    if (res.code === 1000) {
      isSuccess.value = true;
      // Reset form
      form.oldPassword = '';
      form.newPassword = '';
      confirmPassword.value = '';
    } else {
      // Xử lý lỗi nghiệp vụ (VD: Sai pass cũ)
      errorMessage.value = res.message || 'Đổi mật khẩu thất bại.';
    }
  } catch (error: any) {
    console.error(error);
    errorMessage.value = error.response?.data?.message || 'Lỗi hệ thống.';
  } finally {
    isLoading.value = false;
  }
};
</script> -->
<template>
  <div class="max-w-md mx-auto mt-10 p-6 bg-white rounded-[var(--radius-lg)] shadow-sm">
    <h2 class="text-[var(--text-xl)] font-[var(--fw-semibold)] mb-6 text-center text-[var(--text-primary)]">
      Đổi mật khẩu
    </h2>

    <div v-if="isSuccess" class="mb-6 animate-fade-in">
      <BaseAlert 
        title="Thành công" 
        description="Mật khẩu đã được cập nhật. Vui lòng sử dụng mật khẩu mới cho lần đăng nhập sau." 
        class="bg-[var(--color-disc-s-bg)] text-[var(--color-disc-s)] border-[var(--color-disc-s)]"
        :closable="false"
      />
    </div>

    <div v-if="errorMessage" class="mb-6 [&_button]:hidden">
      <BaseAlert 
        title="Không thể đổi mật khẩu" 
        :description="errorMessage" 
        :closable="false"
        class="border-l-4 border-l-[var(--color-disc-d)]"
      />
    </div>

    <form v-if="!isSuccess" @submit.prevent="handleChangePassword" class="space-y-5">
      
      <BaseInputPassword 
        v-model="form.oldPassword" 
        label="Mật khẩu hiện tại" 
        placeholder="Nhập mật khẩu cũ của bạn"
        required
      />

      <div class="border-t border-gray-100 my-2"></div>

      <BaseInputPassword 
        v-model="form.newPassword" 
        label="Mật khẩu mới" 
        placeholder="Tối thiểu 8 ký tự"
        required
      />

      <BaseInputPassword 
        v-model="confirmPassword" 
        label="Xác nhận mật khẩu mới" 
        placeholder="Nhập lại mật khẩu mới"
        :error="passwordMismatchError"
        required
      />

      <div class="flex gap-3 pt-4">
        <BaseButton 
          type="button" 
          variant="outline" 
          class="flex-1"
          @click="router.back()"
        >
          Hủy bỏ
        </BaseButton>
        
        <BaseButton 
          type="submit" 
          variant="default" 
          class="flex-1 bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] text-white"
          :disabled="isLoading || !!passwordMismatchError"
        >
           <span v-if="isLoading" class="flex items-center gap-2 justify-center">
             <span class="animate-spin h-4 w-4 border-2 border-white border-t-transparent rounded-full"></span>
             Đang lưu...
           </span>
           <span v-else>Lưu thay đổi</span>
        </BaseButton>
      </div>
    </form>

    <div v-else class="mt-4">
      <BaseButton class="w-full" @click="router.push('/profile')">
        Quay lại hồ sơ
      </BaseButton>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import request from '@/utils/request';
import { ElMessage } from 'element-plus'; // Dùng notification nhỏ nếu cần

// Components
import BaseInputPassword from '@/components/base/BaseInputPassword.vue';
import BaseButton from '@/components/base/BaseButton.vue';
import BaseAlert from '@/components/base/BaseAlert.vue';

const router = useRouter();
const authStore = useAuthStore();

const isLoading = ref(false);
const isSuccess = ref(false);
const errorMessage = ref('');
const confirmPassword = ref('');

const form = reactive({
  oldPassword: '',
  newPassword: ''
});

// --- 1. GUARD: Chặn người dùng Google truy cập trang này ---
onMounted(async () => {
  // Đảm bảo data mới nhất
  if (!authStore.user) {
    await authStore.fetchUserProfile();
  }
  
  // Nếu là Google User -> Đá về trang Profile ngay lập tức
  if (authStore.user?.authProvider === 'GOOGLE') {
    ElMessage.warning('Tài khoản liên kết Google không thể đổi mật khẩu.');
    router.push('/profile');
  }
});

// --- Validation Client ---
const passwordMismatchError = computed(() => {
  if (confirmPassword.value && form.newPassword !== confirmPassword.value) {
    return 'Mật khẩu xác nhận không khớp.';
  }
  if (form.newPassword && form.oldPassword === form.newPassword) {
    return 'Mật khẩu mới không được trùng với mật khẩu hiện tại.';
  }
  if (form.newPassword && form.newPassword.length < 8) {
    return 'Mật khẩu mới phải có ít nhất 8 ký tự.';
  }
  return '';
});

// --- Handle Submit ---
const handleChangePassword = async () => {
  if (passwordMismatchError.value) return;

  isLoading.value = true;
  errorMessage.value = '';
  isSuccess.value = false;

  try {
    const res: any = await request.post('/auth/change-password', form);

    if (res.code === 1000) {
      isSuccess.value = true;
      // Clear form
      form.oldPassword = '';
      form.newPassword = '';
      confirmPassword.value = '';
    } else {
      errorMessage.value = res.message || 'Mật khẩu cũ không chính xác.';
    }
  } catch (error: any) {
    console.error(error);
    errorMessage.value = error.response?.data?.message || 'Có lỗi xảy ra khi kết nối server.';
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>