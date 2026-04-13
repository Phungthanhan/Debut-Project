<template>
  <div class="auth-panel">
    <div class="mb-6 text-center">
      <div class="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-[var(--color-primary-bg)] text-[var(--color-primary)] shadow-sm">
        <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M4 4h16v16H4z"/><path d="m22 6-10 7L2 6"/></svg>
      </div>
      <h2 class="mb-2 text-center text-[var(--text-xl)] font-[var(--fw-semibold)] text-[var(--text-primary)]">
        Quên mật khẩu?
      </h2>
      
      <p v-if="!isSuccess" class="mx-auto max-w-sm text-center text-[var(--text-sm)] leading-6 text-[var(--text-secondary)]">
        Nhập email đã đăng ký của bạn, chúng tôi sẽ gửi hướng dẫn đặt lại mật khẩu.
      </p>
    </div>

    <div v-if="errorMessage" class="mb-6 [&_button]:hidden">
      <BaseAlert 
        title="Có lỗi xảy ra" 
        :description="errorMessage" 
        :closable="false"
        class="border-l-4 border-l-[var(--color-disc-d)]"
      />
    </div>

    <form v-if="!isSuccess" @submit.prevent="handleSubmit" class="space-y-5">
      <BaseInput 
        v-model="email" 
        label="Email" 
        type="email" 
        placeholder="Nhập email của bạn" 
        required
        :disabled="isLoading"
      />

      <BaseButton 
        type="submit" 
        variant="default" 
        class="w-full !h-11 !rounded-xl shadow-lg shadow-blue-500/20"
        :disabled="isLoading"
      >
        <span v-if="isLoading" class="flex items-center gap-2">
          <svg class="animate-spin h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
          </svg>
          Đang gửi yêu cầu...
        </span>
        <span v-else>Gửi hướng dẫn</span>
      </BaseButton>
    </form>

    <div v-else class="animate-fade-in space-y-6 text-center">
      <div class="flex justify-center">
        <div class="flex h-20 w-20 items-center justify-center rounded-full bg-[var(--color-primary-bg)] text-[var(--color-primary)] shadow-sm ring-8 ring-[var(--color-primary-bg)]/40">
          <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="20" height="16" x="2" y="4" rx="2"/><path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"/></svg>
        </div>
      </div>

      <div class="space-y-2">
        <h3 class="text-[var(--text-lg)] font-[var(--fw-semibold)] text-[var(--color-disc-s)]">
          Đã gửi yêu cầu
        </h3>
        <p class="mx-auto max-w-sm text-[var(--text-sm)] leading-6 text-[var(--text-secondary)]">
          Nếu email <strong>{{ email }}</strong> tồn tại trong hệ thống, bạn sẽ nhận được một liên kết đặt lại mật khẩu trong ít phút.
        </p>
        <p class="text-[var(--text-xs)] text-[var(--text-disabled)] italic">
          (Vui lòng kiểm tra cả hòm thư Spam/Rác)
        </p>
      </div>

      <BaseButton 
        variant="outline" 
        class="w-full !h-11 !rounded-xl"
        @click="router.push('/auth/login')"
      >
        Quay lại đăng nhập
      </BaseButton>
    </div>

    <div v-if="!isSuccess" class="mt-6 border-t border-slate-100 pt-5 text-center">
      <router-link 
        to="/auth/login" 
        class="flex items-center justify-center gap-2 text-[var(--text-sm)] text-[var(--text-secondary)] transition-colors hover:text-[var(--color-primary)]"
      >
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m15 18-6-6 6-6"/></svg>
        Quay lại đăng nhập
      </router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/shared/services/request';

import BaseInput from '@/shared/components/base/BaseInput.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseAlert from '@/shared/components/base/BaseAlert.vue';

const router = useRouter();

const email = ref('');
const isLoading = ref(false);
const isSuccess = ref(false);
const errorMessage = ref('');

const handleSubmit = async () => {
  if (!email.value) return;

  isLoading.value = true;
  errorMessage.value = '';

  try {
    const res: any = await request.post('/auth/forgot-password', { email: email.value });

    if (res.code === 1000) {
      isSuccess.value = true;
    } else {
      errorMessage.value = res.message || 'Có lỗi xảy ra, vui lòng thử lại.';
    }
  } catch (error: any) {
    console.error(error);
    errorMessage.value = error.response?.data?.message || 'Lỗi kết nối đến hệ thống.';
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