<template>
  <div>
    <h2 class="text-[var(--text-xl)] font-[var(--fw-semibold)] mb-2 text-center text-[var(--color-royal)]">
      Đăng ký Giảng viên
    </h2>
    <p class="text-center text-[var(--text-secondary)] mb-6 text-[var(--text-sm)]">
      Chia sẻ kiến thức, lan tỏa giá trị cùng cộng đồng GoalIn
    </p>

    <div v-if="errorMessage" class="mb-6 [&_button]:hidden">
      <BaseAlert 
        title="Gửi hồ sơ thất bại" 
        :description="errorMessage" 
        :closable="false"
        class="border-l-4 border-l-[var(--color-disc-d)]"
      />
    </div>

    <div v-if="isSuccess" class="mb-6 [&_button]:hidden">
      <BaseAlert 
        title="Hồ sơ đã được gửi!" 
        description="Cảm ơn bạn đã đăng ký. Chúng tôi sẽ xem xét hồ sơ và liên hệ lại qua email trong thời gian sớm nhất."
        class="border-[var(--color-disc-s)] bg-[var(--color-disc-s-bg)] text-[var(--color-disc-s)]"
      />
    </div>

    <form v-if="!isSuccess" @submit.prevent="handleRegister" class="space-y-4">
      
      <BaseInput 
        v-model="form.fullName" 
        label="Họ và tên" 
        placeholder="Ví dụ: Trần Văn B" 
        required
      />
      
      <BaseInput 
        v-model="form.email" 
        label="Email liên hệ" 
        type="email" 
        placeholder="teacher@example.com" 
        required
      />
      
      <BaseInput 
        v-model="form.phone" 
        label="Số điện thoại" 
        placeholder="0912..." 
        required
        type="tel"
      />

      <div class="relative">
        <BaseInput 
          v-model="form.cvUrl" 
          label="Link Hồ sơ năng lực (CV/Portfolio)" 
          placeholder="https://drive.google.com/..." 
          required
          type="url"
        >
          <template #suffix>
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-[var(--text-disabled)]"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"></path><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"></path></svg>
          </template>
        </BaseInput>
        <p class="text-[11px] text-[var(--text-disabled)] mt-1 italic">
          * Vui lòng đảm bảo đường dẫn có quyền truy cập công khai.
        </p>
      </div>
      
      <BaseInputPassword 
        v-model="form.password" 
        label="Mật khẩu" 
        placeholder="Tối thiểu 8 ký tự"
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
        variant="royal" 
        class="w-full mt-4"
        :disabled="isLoading"
      >
        <span v-if="isLoading" class="flex items-center gap-2">
          <svg class="animate-spin h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
          </svg>
          Gửi hồ sơ đăng ký
        </span>
        <span v-else>Gửi hồ sơ đăng ký</span>
      </BaseButton>
    </form>

    <div class="mt-6 text-center space-y-2">
      <p class="text-[var(--text-sm)] text-[var(--text-secondary)]">
        Đã có tài khoản? 
        <router-link to="/auth/login" class="text-[var(--color-primary)] font-[var(--fw-bold)] hover:underline">
          Đăng nhập
        </router-link>
      </p>

      <p class="text-[var(--text-sm)] text-[var(--text-secondary)] pt-2 border-t border-[var(--border-color)]">
        Bạn là người học? 
        <router-link to="/auth/register/student" class="text-[var(--color-primary)] font-[var(--fw-bold)] hover:underline">
          Đăng ký Học viên
        </router-link>
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/shared/services/request';

// Components
import BaseInput from '@/shared/components/base/BaseInput.vue';
import BaseInputPassword from '@/shared/components/base/BaseInputPassword.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseAlert from '@/shared/components/base/BaseAlert.vue';

const router = useRouter();

// State
const isLoading = ref(false);
const isSuccess = ref(false); // Trạng thái gửi hồ sơ thành công
const errorMessage = ref('');
const confirmPassword = ref('');

const form = reactive({
  fullName: '',
  email: '',
  phone: '',
  cvUrl: '',
  password: ''
});

// Validate Password Match
const passwordMismatchError = computed(() => {
  if (confirmPassword.value && form.password !== confirmPassword.value) {
    return 'Mật khẩu không khớp';
  }
  return '';
});

const handleRegister = async () => {
  if (form.password !== confirmPassword.value) return;

  isLoading.value = true;
  errorMessage.value = '';

  try {
    // API: POST /auth/register/instructor
    const res: any = await request.post('/auth/register/instructor', form);

    if (res.code === 1000) {
      isSuccess.value = true;
      // Không redirect tự động vì user cần đọc thông báo chờ duyệt
    } else {
      errorMessage.value = res.message || 'Đăng ký thất bại.';
    }
  } catch (error: any) {
    console.error(error);
    errorMessage.value = error.response?.data?.message || 'Có lỗi xảy ra, vui lòng thử lại.';
  } finally {
    isLoading.value = false;
  }
};
</script>