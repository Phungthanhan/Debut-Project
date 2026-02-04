<template>
  <div>
    <h2 class="text-[var(--text-xl)] font-[var(--fw-semibold)] mb-6 text-center text-[var(--text-primary)]">
      Đăng nhập
    </h2>

    <div v-if="errorMessage" class="mb-6 [&_button]:hidden"> 
      <BaseAlert 
        :title="errorTitle"
        :description="errorMessage"
        :closable="false"
        @close="errorMessage = ''"
      />
    </div>

    <form @submit.prevent="handleLogin" class="space-y-5">
      
      <BaseInput 
        v-model="form.email" 
        label="Email" 
        placeholder="student@example.com" 
        type="email"
        required
      />

      <div class="space-y-1">
        <BaseInputPassword 
          v-model="form.password" 
          label="Mật khẩu" 
          placeholder="Nhập mật khẩu"
          required
        />
        
        <div class="flex justify-end pt-1">
          <router-link 
            to="/auth/forgot-password" 
            class="text-[var(--text-xs)] text-[var(--color-primary)] hover:text-[var(--color-primary-hover)] hover:underline font-[var(--fw-medium)]"
          >
            Quên mật khẩu?
          </router-link>
        </div>
      </div>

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
        <span v-else>Đăng nhập</span>
      </BaseButton>

      <div class="relative flex py-2 items-center">
        <div class="flex-grow border-t border-[var(--border-color)]"></div>
        <span class="flex-shrink-0 mx-4 text-[var(--text-disabled)] text-[var(--text-xs)]">Hoặc</span>
        <div class="flex-grow border-t border-[var(--border-color)]"></div>
      </div>

      <BaseButton 
        type="button" 
        variant="outline" 
        class="w-full gap-2"
        @click="handleGoogleLogin"
      >
        <svg class="w-5 h-5" viewBox="0 0 24 24">
          <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
          <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
          <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.26.81-.58z"/>
          <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
        </svg>
        Đăng nhập bằng Google
      </BaseButton>

    </form>

    <p class="mt-6 text-center text-[var(--text-sm)] text-[var(--text-secondary)]">
      Chưa có tài khoản? 
      <router-link to="/auth/register/student" class="text-[var(--color-accent)] font-[var(--fw-bold)] hover:text-[var(--color-accent-hover)] hover:underline">
        Đăng ký ngay
      </router-link>
    </p>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
// 1. [QUAN TRỌNG] Import thêm useRoute để lấy tham số trên URL
import { useRouter, useRoute } from 'vue-router'; 
import { googleTokenLogin } from 'vue3-google-login';

// Imports Components
import BaseInput from '@/shared/components/base/BaseInput.vue';
import BaseInputPassword from '@/shared/components/base/BaseInputPassword.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import BaseAlert from '@/shared/components/base/BaseAlert.vue';

// Import Store
import { useAuthStore } from '@/modules/auth/stores/auth.store';

const router = useRouter();
const route = useRoute(); // 2. [QUAN TRỌNG] Khởi tạo route
const authStore = useAuthStore();

const isLoading = ref(false);
const errorMessage = ref('');
const errorTitle = ref('Đăng nhập thất bại');

const form = reactive({
  email: '',
  password: ''
});

const handleLogin = async () => {
  isLoading.value = true;
  errorMessage.value = '';
  
  try {
    const res = await authStore.login(form); 
    
    if (res && res.code === 1000) {
      // 3. [SỬA ĐOẠN NÀY] Kiểm tra redirect param
      // Nếu có query ?redirect=/public/disc/invite... thì lấy nó, nếu không thì về '/'
      const redirectPath = (route.query.redirect as string) || '/';
      router.push(redirectPath); 
    } else {
       errorTitle.value = 'Lỗi đăng nhập';
       errorMessage.value = res.message || 'Vui lòng kiểm tra lại thông tin.';
    }
  } catch (error: any) {
    console.error(error);
    errorTitle.value = 'Có lỗi xảy ra';
    errorMessage.value = error.response?.data?.message || error.message || 'Không thể kết nối đến máy chủ.';
  } finally {
    isLoading.value = false;
  }
};

const handleGoogleLogin = () => {
  isLoading.value = true;
  
  googleTokenLogin().then(async (response) => {
    console.log("Google Access Token:", response.access_token);

    try {
      const res = await authStore.loginWithGoogle(response.access_token);
      
      if (res && res.code === 1000) {
        // 4. [SỬA CẢ ĐOẠN NÀY NỮA] Áp dụng logic tương tự cho Google Login
        const redirectPath = (route.query.redirect as string) || '/';
        router.push(redirectPath);
      } else {
        errorMessage.value = res.message || 'Đăng nhập Google thất bại';
      }
    } catch (error: any) {
      console.error(error);
      errorMessage.value = error.response?.data?.message || 'Lỗi kết nối Server';
    } finally {
      isLoading.value = false;
    }
  }).catch((err) => {
    console.error("Popup Google closed or error:", err);
    isLoading.value = false;
  });
};
</script>