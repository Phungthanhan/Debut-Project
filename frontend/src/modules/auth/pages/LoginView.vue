<template>
  <div class="login-view">
    <div class="login-header">
      <h2 class="title">Chào mừng trở lại! 👋</h2>
      <p class="subtitle">Nhập thông tin bên dưới để truy cập vào Goalin.</p>
    </div>

    <el-form
      ref="ruleFormRef"
      :model="loginForm"
      :rules="rules"
      class="login-form"
      label-position="top"
      size="large"
      @keyup.enter="handleLogin(ruleFormRef)"
      @submit.prevent
    >
      <el-alert
        v-if="errorMessage"
        :title="errorMessage"
        type="error"
        show-icon
        :closable="false"
        style="margin-bottom: 20px"
      />

      <el-form-item label="Email" prop="email">
        <el-input
          v-model="loginForm.email"
          placeholder="admin@goalin.com"
          :prefix-icon="Message"
        />
      </el-form-item>

      <el-form-item label="Mật khẩu" prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          placeholder="••••••••"
          show-password
          :prefix-icon="Lock"
        />
      </el-form-item>

      <div class="form-actions">
        <el-checkbox v-model="loginForm.remember" label="Ghi nhớ đăng nhập" />
        <a href="#" class="forgot-password">Quên mật khẩu?</a>
      </div>

      <el-button
        type="primary"
        native-type="button"
        class="btn-submit"
        :loading="isLoading"
        @click="handleLogin(ruleFormRef)"
      >
        {{ isLoading ? "Đang xử lý..." : "Đăng nhập" }}
      </el-button>

      <div class="separator">
        <span class="line"></span>
        <span class="text">Hoặc</span>
        <span class="line"></span>
      </div>

      <el-button class="btn-google" @click="handleGoogleLogin" :loading="isGoogleLoading">
        <img
          v-if="!isGoogleLoading"
          src="https://upload.wikimedia.org/wikipedia/commons/5/53/Google_%22G%22_Logo.svg"
          alt="G"
          class="google-icon"
        />
        Đăng nhập bằng Google
      </el-button>
    </el-form>

    <p class="register-text">
      Bạn chưa có tài khoản?
      <router-link to="/register" class="register-link">
        Đăng ký ngay
      </router-link>
    </p>
  </div>
</template>

<script setup lang="ts">
<<<<<<< HEAD
import { reactive, ref } from 'vue';
// 1. [QUAN TRỌNG] Import thêm useRoute để lấy tham số trên URL
import { useRouter, useRoute } from 'vue-router'; 
=======
import { reactive, ref } from "vue";
import { useRouter, useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { Message, Lock } from "@element-plus/icons-vue";

// Import từ File 1 (Quan trọng để chạy OAuth)
>>>>>>> origin/feature/enrollment
import { googleTokenLogin } from 'vue3-google-login';

// Import Store (Dùng path của File 2)
import { useAuthStore } from '@/modules/system_governance/stores/auth';

const router = useRouter();
<<<<<<< HEAD
const route = useRoute(); // 2. [QUAN TRỌNG] Khởi tạo route
const authStore = useAuthStore();

const isLoading = ref(false);
const errorMessage = ref('');
const errorTitle = ref('Đăng nhập thất bại');
=======
const route = useRoute();
const authStore = useAuthStore();
const ruleFormRef = ref<FormInstance>();
>>>>>>> origin/feature/enrollment

// State
const isLoading = ref(false);
const isGoogleLoading = ref(false); // Thêm loading riêng cho Google
const errorMessage = ref("");

const loginForm = reactive({
  email: "",
  password: "",
  remember: false,
});

// Validate rules từ File 2
const rules = reactive<FormRules>({
  email: [
    { required: true, message: "Vui lòng nhập email", trigger: "blur" },
    { type: "email", message: "Email không đúng định dạng", trigger: "blur" },
  ],
  password: [
    { required: true, message: "Vui lòng nhập mật khẩu", trigger: "blur" },
    { min: 6, message: "Mật khẩu phải từ 6 ký tự trở lên", trigger: "blur" },
  ],
});

/**
 * Hàm xử lý chung sau khi Login thành công (Dùng cho cả Normal và Google)
 * Logic này lấy từ File 2 để đảm bảo redirect đúng role.
 */
const handleAuthSuccess = async () => {
  try {
    // Lấy User Info
    console.log("👉 Đang gọi API lấy User Profile...");
    await authStore.fetchUserProfile();
    
<<<<<<< HEAD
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

=======
    ElMessage.success("Đăng nhập thành công!");

    // Check redirect param từ URL trước
    const redirectPath = route.query.redirect as string;
    if (redirectPath) {
      router.push(redirectPath);
      return;
    }

    // Check Role để redirect
    const userRoles = authStore.user?.roles || [];
    const rolesString = JSON.stringify(userRoles).toUpperCase();
    console.log("👉 Roles User đang có:", rolesString);

    if (rolesString.includes("SUPER_ADMIN")) {
      console.log("🚀 Chuyển hướng -> SUPER ADMIN");
      router.push("/super-admin/referrals");
    } else {
      console.log("🚗 Chuyển hướng -> USER THƯỜNG");
      router.push("/");
    }
  } catch (error) {
    console.error("Lỗi khi fetch profile hoặc redirect:", error);
    // Vẫn cho vào trang chủ nếu lỗi fetch profile nhưng đã có token
    router.push("/"); 
  }
};

/**
 * LOGIC 1: Đăng nhập thường (Giữ nguyên logic File 2)
 */
const handleLogin = async (formEl: FormInstance | undefined) => {
  if (!formEl) return;

  await formEl.validate(async (valid) => {
    if (valid) {
      isLoading.value = true;
      errorMessage.value = "";

      try {
        await authStore.login({
          email: loginForm.email,
          password: loginForm.password,
        });
        
        // Gọi hàm xử lý thành công chung
        await handleAuthSuccess();

      } catch (error: any) {
        console.error("Login Error:", error);
        errorMessage.value = error.response?.data?.message || "Đăng nhập thất bại. Vui lòng kiểm tra lại.";
      } finally {
        isLoading.value = false;
      }
    }
  });
};

/**
 * LOGIC 2: Đăng nhập Google (Lấy logic File 1 nhúng vào đây)
 */
>>>>>>> origin/feature/enrollment
const handleGoogleLogin = () => {
  isGoogleLoading.value = true;
  errorMessage.value = "";
  
<<<<<<< HEAD
  googleTokenLogin().then(async (response) => {
    console.log("Google Access Token:", response.access_token);

    try {
=======
  // Hàm mở Popup chọn tài khoản Google
  googleTokenLogin().then(async (response) => {
    // response.access_token chính là chuỗi "ya29..."
    console.log("Google Access Token:", response.access_token);

    try {
      // Gọi Store để gửi token về Backend 
      // (Lưu ý: Store ở File 2 phải có action loginWithGoogle giống logic store File 1)
>>>>>>> origin/feature/enrollment
      const res = await authStore.loginWithGoogle(response.access_token);
      
      // Kiểm tra response (Logic File 1)
      if (res && res.code === 1000) {
<<<<<<< HEAD
        // 4. [SỬA CẢ ĐOẠN NÀY NỮA] Áp dụng logic tương tự cho Google Login
        const redirectPath = (route.query.redirect as string) || '/';
        router.push(redirectPath);
=======
        // Nếu thành công -> Gọi hàm xử lý điều hướng chung (Logic File 2)
        await handleAuthSuccess();
>>>>>>> origin/feature/enrollment
      } else {
        errorMessage.value = res.message || 'Đăng nhập Google thất bại';
      }
    } catch (error: any) {
      console.error(error);
      errorMessage.value = error.response?.data?.message || 'Lỗi kết nối Server với Google';
    } finally {
      isGoogleLoading.value = false;
    }
  }).catch((err) => {
    console.error("Popup Google closed or error:", err);
    isGoogleLoading.value = false;
  });
};
</script>

<style scoped>
/* =========================================
   STYLE CỦA FILE 2 (ELEMENT PLUS DESIGN)
   Giữ nguyên để đảm bảo đẹp
   ========================================= */

.login-view {
  width: 100%;
}

/* --- Header --- */
.login-header {
  text-align: center;
  margin-bottom: var(--spacing-8);
}
.title {
  font-size: var(--text-2xl);
  font-weight: var(--fw-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-2);
}
.subtitle {
  font-size: var(--text-base);
  color: var(--text-secondary);
}

/* --- Form Adjustments --- */
:deep(.el-form-item__label) {
  font-weight: var(--fw-medium);
  color: var(--text-primary);
}
:deep(.el-input__wrapper) {
  border-radius: var(--radius-md);
  padding: 8px 12px;
  box-shadow: 0 0 0 1px var(--border-color) inset;
}
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--color-primary) inset !important;
}

/* --- Actions Area --- */
.form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-6);
}
.forgot-password {
  font-size: var(--text-sm);
  color: var(--color-primary);
  font-weight: var(--fw-medium);
  text-decoration: none;
}
.forgot-password:hover {
  text-decoration: underline;
}

/* --- Buttons --- */
.btn-submit {
  width: 100%;
  height: 44px;
  font-size: var(--text-base);
  font-weight: var(--fw-bold);
  border-radius: var(--radius-md);
  background-color: var(--color-primary);
  border-color: var(--color-primary);
}
.btn-submit:hover {
  background-color: var(--color-primary-hover);
  border-color: var(--color-primary-hover);
}

.btn-google {
  width: 100%;
  height: 44px;
  font-size: var(--text-base);
  font-weight: var(--fw-medium);
  border-radius: var(--radius-md);
  margin-left: 0 !important;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-2);
}
.google-icon {
  width: 18px;
  height: 18px;
}

/* --- Separator --- */
.separator {
  display: flex;
  align-items: center;
  margin: var(--spacing-6) 0;
  color: var(--text-disabled);
}
.line {
  flex: 1;
  height: 1px;
  background-color: var(--border-color);
}
.text {
  padding: 0 var(--spacing-3);
  font-size: var(--text-xs);
  font-weight: var(--fw-medium);
  text-transform: uppercase;
}

/* --- Footer Register Link --- */
.register-text {
  text-align: center;
  margin-top: var(--spacing-8);
  font-size: var(--text-sm);
  color: var(--text-secondary);
}
.register-link {
  color: var(--color-primary);
  font-weight: var(--fw-bold);
  text-decoration: none;
  margin-left: var(--spacing-1);
}
.register-link:hover {
  text-decoration: underline;
}
</style>