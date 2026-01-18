<template>
  <div>
    <h2 class="text-[var(--text-xl)] font-[var(--fw-semibold)] mb-2 text-center text-[var(--text-primary)]">
      Đăng ký Học viên
    </h2>
    <p class="text-center text-[var(--text-secondary)] mb-6 text-[var(--text-sm)]">
      Bắt đầu hành trình chinh phục tri thức cùng GoalIn
    </p>

    <div v-if="errorMessage" class="mb-6 [&_button]:hidden">
      <BaseAlert 
        title="Đăng ký thất bại" 
        :description="errorMessage" 
        :closable="false"
        class="border-l-4 border-l-[var(--color-disc-d)]"
      />
    </div>

    <div v-if="isSuccess" class="mb-6 [&_button]:hidden">
      <BaseAlert 
        title="Đăng ký thành công!" 
        description="Tài khoản đã được tạo. Vui lòng đăng nhập để tiếp tục."
        class="border-[var(--color-disc-s)] bg-[var(--color-disc-s-bg)] text-[var(--color-disc-s)]"
      />
    </div>

    <form v-if="!isSuccess" @submit.prevent="handleRegister" class="space-y-4">
      
      <BaseInput 
        v-model="form.fullName" 
        label="Họ và tên" 
        placeholder="Ví dụ: Nguyễn Văn A" 
        required
      />
      
      <BaseInput 
        v-model="form.email" 
        label="Email" 
        type="email" 
        placeholder="student@example.com" 
        required
      />
      
      <BaseInput 
        v-model="form.phone" 
        label="Số điện thoại" 
        placeholder="0912..." 
        required
        type="tel"
      />
      
      <BaseInputPassword 
        v-model="form.password" 
        label="Mật khẩu" 
        placeholder="Tối thiểu 6 ký tự"
        required
      />

      <BaseInputPassword 
        v-model="confirmPassword" 
        label="Nhập lại mật khẩu" 
        placeholder="Xác nhận mật khẩu"
        :error="passwordMismatchError"
        required
      />

      <BaseButton 
        type="submit" 
        variant="default" 
        class="w-full mt-2 bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)]"
        :disabled="isLoading"
      >
        <span v-if="isLoading" class="flex items-center gap-2">
          <svg class="animate-spin h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
          </svg>
          Đăng ký tài khoản
        </span>
        <span v-else>Đăng ký ngay</span>
      </BaseButton>
    </form>

    <div v-else class="mt-4">
      <BaseButton 
        class="w-full" 
        @click="router.push('/auth/login')"
      >
        Đến trang Đăng nhập
      </BaseButton>
    </div>

    <div class="mt-6 text-center space-y-2">
      <p class="text-[var(--text-sm)] text-[var(--text-secondary)]">
        Đã có tài khoản? 
        <router-link to="/auth/login" class="text-[var(--color-primary)] font-[var(--fw-bold)] hover:underline">
          Đăng nhập
        </router-link>
      </p>
      
      <p class="text-[var(--text-sm)] text-[var(--text-secondary)] pt-2 border-t border-[var(--border-color)]">
        Bạn muốn trở thành Giảng viên? 
        <router-link to="/auth/register/instructor" class="text-[var(--color-royal)] font-[var(--fw-bold)] hover:underline">
          Đăng ký Giảng viên
        </router-link>
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/shared/services/request'; // Import file request của bạn

// Components
import BaseInput from '@/shared/components/base/BaseInput.vue';
import BaseInputPassword from '@/shared/components/base/BaseInputPassword.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseAlert from '@/shared/components/base/BaseAlert.vue';

const router = useRouter();

// State
const isLoading = ref(false);
const isSuccess = ref(false);
const errorMessage = ref('');
const confirmPassword = ref('');

const form = reactive({
  fullName: '',
  email: '',
  phone: '',
  password: ''
});

// Validation: Check trùng password
const passwordMismatchError = computed(() => {
  if (confirmPassword.value && form.password !== confirmPassword.value) {
    return 'Mật khẩu nhập lại không khớp';
  }
  return '';
});

// Handle Register
const handleRegister = async () => {
  // Validate cơ bản
  if (form.password !== confirmPassword.value) {
    return; // Đã hiển thị lỗi ở computed property
  }

  isLoading.value = true;
  errorMessage.value = '';

  try {
    // API Payload: { email, password, fullName, phone }
    const res: any = await request.post('/auth/register/student', form);

    if (res.code === 1000) {
      isSuccess.value = true;
      // Có thể tự động chuyển trang sau 2s nếu muốn
      // setTimeout(() => router.push('/auth/login'), 2000);
    } else {
      errorMessage.value = res.message || 'Đăng ký thất bại.';
    }
  } catch (error: any) {
    console.error(error);
    errorMessage.value = error.response?.data?.message || 'Lỗi kết nối đến hệ thống.';
  } finally {
    isLoading.value = false;
  }
};
</script>