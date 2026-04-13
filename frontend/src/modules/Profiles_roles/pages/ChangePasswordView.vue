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

    <form v-if="!isSuccess" @submit.prevent="handleChangePassword" class="space-y-5">
      
      <BaseInputPassword 
        v-model="form.oldPassword" 
        label="Mật khẩu hiện tại" 
        placeholder="Nhập mật khẩu cũ của bạn"
        :error="oldPasswordError"
        required
      />

      <div class="border-t border-gray-100 my-2"></div>

      <BaseInputPassword 
        v-model="form.newPassword" 
        label="Mật khẩu mới" 
        placeholder="Từ 8 đến 50 ký tự"
        :error="newPasswordError"
        required
      />

      <BaseInputPassword 
        v-model="confirmPassword" 
        label="Xác nhận mật khẩu mới" 
        placeholder="Nhập lại mật khẩu mới"
        :error="confirmPasswordError"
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
          :disabled="isLoading || isFormInvalid"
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
import { reactive, ref, computed, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import request from '@/shared/services/request';
import { ElMessage } from 'element-plus';

// Components
import BaseInputPassword from '@/shared/components/base/BaseInputPassword.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseAlert from '@/shared/components/base/BaseAlert.vue';

const router = useRouter();
const authStore = useAuthStore();

const isLoading = ref(false);
const isSuccess = ref(false);
const confirmPassword = ref('');

const form = reactive({
  oldPassword: '',
  newPassword: ''
});

// Lỗi API trả về cho mật khẩu cũ
const oldPasswordError = ref('');

// Xóa lỗi mật khẩu cũ khi người dùng bắt đầu gõ lại
watch(() => form.oldPassword, () => {
  oldPasswordError.value = '';
});

// --- 1. GUARD: Chặn người dùng Google ---
onMounted(async () => {
  if (!authStore.user) {
    await authStore.fetchUserProfile();
  }
  
  if (authStore.user?.authProvider === 'GOOGLE') {
    ElMessage.warning('Tài khoản liên kết Google không thể đổi mật khẩu.');
    router.push('/profile');
  }
});

// --- 2. VALIDATION ĐỘNG (Real-time) ---

// Validate Mật khẩu mới
const newPasswordError = computed(() => {
  if (!form.newPassword) return '';
  if (form.newPassword.length < 8) return 'Mật khẩu mới phải có ít nhất 8 ký tự.';
  if (form.newPassword.length > 50) return 'Mật khẩu mới không được vượt quá 50 ký tự.';
  if (form.oldPassword && form.newPassword === form.oldPassword) return 'Mật khẩu mới không được trùng với mật khẩu hiện tại.';
  return '';
});

// Validate Xác nhận mật khẩu
const confirmPasswordError = computed(() => {
  if (!confirmPassword.value) return '';
  if (form.newPassword !== confirmPassword.value) return 'Mật khẩu xác nhận không khớp.';
  return '';
});

// Khóa nút Submit nếu form chưa hợp lệ
const isFormInvalid = computed(() => {
  return !!newPasswordError.value || 
         !!confirmPasswordError.value || 
         !form.oldPassword || 
         !form.newPassword || 
         !confirmPassword.value;
});

// --- 3. XỬ LÝ SUBMIT ---
const handleChangePassword = async () => {
  if (isFormInvalid.value) return;

  isLoading.value = true;
  isSuccess.value = false;
  oldPasswordError.value = '';

  try {
    const res: any = await request.post('/auth/change-password', form);

    if (res.code === 1000 || res.code === 200) {
      isSuccess.value = true;
      ElMessage.success('Đổi mật khẩu thành công!');
      // Clear form
      form.oldPassword = '';
      form.newPassword = '';
      confirmPassword.value = '';
    } else {
      // Đẩy lỗi vào thẳng input Mật khẩu cũ
      oldPasswordError.value = res.message || 'Mật khẩu hiện tại không chính xác.';
    }
  } catch (error: any) {
    console.error(error);
    const msg = error.response?.data?.message || 'Có lỗi xảy ra khi kết nối server.';
    ElMessage.error(msg); // Hiển thị lỗi hệ thống bằng Toast (Gọn gàng hơn BaseAlert)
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