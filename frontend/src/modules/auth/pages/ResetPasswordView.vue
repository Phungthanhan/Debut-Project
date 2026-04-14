<template>
  <div class="auth-panel">
    <div class="mb-6 text-center">
      <div class="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-[var(--color-primary-bg)] text-[var(--color-primary)] shadow-sm">
        <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><rect width="18" height="11" x="3" y="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
      </div>
      <h2 class="mb-2 text-center text-[var(--text-xl)] font-[var(--fw-semibold)] text-[var(--text-primary)]">
        Đặt lại mật khẩu
      </h2>
    </div>

    <div v-if="!token && !isSuccess" class="mt-6 text-center">
      <BaseAlert 
        title="Liên kết không hợp lệ" 
        description="Đường dẫn này thiếu mã xác thực (token). Vui lòng kiểm tra lại email hoặc gửi yêu cầu mới." 
        :closable="false"
        class="mb-4 border-l-4 border-l-[var(--color-disc-d)]"
      />
      <router-link to="/auth/forgot-password" class="font-[var(--fw-medium)] text-[var(--color-primary)] hover:underline">
        Gửi lại yêu cầu quên mật khẩu
      </router-link>
    </div>

    <div v-else-if="!isSuccess">
      <p class="mx-auto mb-6 max-w-sm text-center text-[var(--text-sm)] leading-6 text-[var(--text-secondary)]">
        Vui lòng nhập mật khẩu mới cho tài khoản của bạn.
      </p>

      <div v-if="errorMessage" class="mb-6 [&_button]:hidden">
        <BaseAlert 
          title="Không thể đặt lại mật khẩu" 
          :description="errorMessage" 
          :closable="false"
          class="border-l-4 border-l-[var(--color-disc-d)]"
        />
      </div>

      <form @submit.prevent="handleReset" class="space-y-5">
        <BaseInputPassword 
          v-model="password" 
          label="Mật khẩu mới" 
          placeholder="Tối thiểu 8 ký tự"
          required
        />

        <BaseInputPassword 
          v-model="confirmPassword" 
          label="Xác nhận mật khẩu mới" 
          placeholder="Nhập lại mật khẩu trên"
          :error="passwordMismatchError"
          required
        />

        <BaseButton 
          type="submit" 
          variant="default" 
          class="mt-2 w-full !h-11 !rounded-xl shadow-lg shadow-blue-500/20"
          :disabled="isLoading"
        >
          <span v-if="isLoading" class="flex items-center gap-2">
            <svg class="animate-spin h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            Đang xử lý...
          </span>
          <span v-else>Đổi mật khẩu</span>
        </BaseButton>
      </form>

      <div class="mt-6 border-t border-slate-100 pt-5 text-center">
        <router-link to="/auth/login" class="text-[var(--text-sm)] text-[var(--text-secondary)] hover:text-[var(--color-primary)]">
          ← Quay lại đăng nhập
        </router-link>
      </div>
    </div>

    <div v-else class="animate-fade-in space-y-6 pt-4 text-center">
      <div class="flex justify-center">
        <div class="flex h-20 w-20 items-center justify-center rounded-full bg-[var(--color-disc-s-bg)] text-[var(--color-disc-s)] shadow-sm ring-8 ring-[var(--color-disc-s-bg)]/40">
          <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
        </div>
      </div>

      <div class="space-y-2">
        <h3 class="text-[var(--text-lg)] font-[var(--fw-semibold)] text-[var(--color-disc-s)]">
          Đổi mật khẩu thành công!
        </h3>
        <p class="mx-auto max-w-sm text-[var(--text-sm)] leading-6 text-[var(--text-secondary)]">
          Mật khẩu của bạn đã được cập nhật. Bây giờ bạn có thể đăng nhập bằng mật khẩu mới.
        </p>
      </div>

      <BaseButton 
        class="w-full !h-11 !rounded-xl bg-[var(--color-primary)] text-white shadow-lg shadow-blue-500/20 hover:bg-[var(--color-primary-hover)]"
        @click="router.push('/auth/login')"
      >
        Đăng nhập ngay
      </BaseButton>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import request from '@/shared/services/request';

import BaseInputPassword from '@/shared/components/base/BaseInputPassword.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseAlert from '@/shared/components/base/BaseAlert.vue';

const route = useRoute();
const router = useRouter();

const token = ref<string>('');
const password = ref('');
const confirmPassword = ref('');
const isLoading = ref(false);
const isSuccess = ref(false);
const errorMessage = ref('');

onMounted(() => {
  const queryToken = route.query.token;
  if (queryToken && typeof queryToken === 'string') {
    token.value = queryToken;
  }
});

const passwordMismatchError = computed(() => {
  if (confirmPassword.value && password.value !== confirmPassword.value) {
    return 'Mật khẩu nhập lại không khớp';
  }
  return '';
});

const handleReset = async () => {
  if (!token.value) {
    errorMessage.value = 'Không tìm thấy mã xác thực (Token).';
    return;
  }
  if (password.value !== confirmPassword.value) {
    return;
  }

  isLoading.value = true;
  errorMessage.value = '';

  try {
    const res: any = await request.post('/auth/reset-password', {
      token: token.value,
      newPassword: password.value
    });

    if (res.code === 1000) {
      isSuccess.value = true;
    } else {
      errorMessage.value = res.message || 'Mã xác thực không hợp lệ hoặc đã hết hạn.';
    }
  } catch (error: any) {
    console.error(error);
    errorMessage.value = error.response?.data?.message || 'Có lỗi xảy ra. Vui lòng thử lại đường dẫn khác.';
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
.auth-panel {
  border-radius: 24px;
}

.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>