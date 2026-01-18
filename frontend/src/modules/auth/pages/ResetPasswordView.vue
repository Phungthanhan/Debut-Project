<template>
  <div>
    <h2 class="text-[var(--text-xl)] font-[var(--fw-semibold)] mb-2 text-center text-[var(--text-primary)]">
      Đặt lại mật khẩu
    </h2>

    <div v-if="!token && !isSuccess" class="text-center mt-6">
      <BaseAlert 
        title="Liên kết không hợp lệ" 
        description="Đường dẫn này thiếu mã xác thực (token). Vui lòng kiểm tra lại email hoặc gửi yêu cầu mới." 
        :closable="false"
        class="border-l-4 border-l-[var(--color-disc-d)] mb-4"
      />
      <router-link to="/auth/forgot-password" class="text-[var(--color-primary)] font-[var(--fw-medium)] hover:underline">
        Gửi lại yêu cầu quên mật khẩu
      </router-link>
    </div>

    <div v-else-if="!isSuccess">
      <p class="text-center text-[var(--text-secondary)] mb-6 text-[var(--text-sm)]">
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

      <form @submit.prevent="handleReset" class="space-y-4">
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
          class="w-full mt-2"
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

      <div class="mt-6 text-center">
        <router-link to="/auth/login" class="text-[var(--text-sm)] text-[var(--text-secondary)] hover:text-[var(--color-primary)]">
          ← Quay lại đăng nhập
        </router-link>
      </div>
    </div>

    <div v-else class="text-center space-y-6 animate-fade-in pt-4">
      <div class="flex justify-center">
        <div class="w-16 h-16 bg-[var(--color-disc-s-bg)] rounded-full flex items-center justify-center text-[var(--color-disc-s)]">
          <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
        </div>
      </div>

      <div class="space-y-2">
        <h3 class="text-[var(--text-lg)] font-[var(--fw-semibold)] text-[var(--color-disc-s)]">
          Đổi mật khẩu thành công!
        </h3>
        <p class="text-[var(--text-sm)] text-[var(--text-secondary)]">
          Mật khẩu của bạn đã được cập nhật. Bây giờ bạn có thể đăng nhập bằng mật khẩu mới.
        </p>
      </div>

      <BaseButton 
        class="w-full bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] text-white"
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

// Components
import BaseInputPassword from '@/shared/components/base/BaseInputPassword.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseAlert from '@/shared/components/base/BaseAlert.vue';

const route = useRoute();
const router = useRouter();

// State
const token = ref<string>('');
const password = ref('');
const confirmPassword = ref('');
const isLoading = ref(false);
const isSuccess = ref(false);
const errorMessage = ref('');

// Lấy token từ URL ngay khi vào trang
onMounted(() => {
  const queryToken = route.query.token;
  if (queryToken && typeof queryToken === 'string') {
    token.value = queryToken;
  }
  // Nếu không có token, giao diện sẽ hiện thông báo lỗi (nhờ v-if="!token")
});

// Validation
const passwordMismatchError = computed(() => {
  if (confirmPassword.value && password.value !== confirmPassword.value) {
    return 'Mật khẩu nhập lại không khớp';
  }
  return '';
});

const handleReset = async () => {
  // Validate Client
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
    // API Payload: { token, newPassword }
    // Lưu ý: Key của API là "newPassword" theo tài liệu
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
    // Xử lý lỗi 400 Bad Request từ API (Token invalid/expired)
    errorMessage.value = error.response?.data?.message || 'Có lỗi xảy ra. Vui lòng thử lại đường dẫn khác.';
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
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>