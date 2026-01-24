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

      <el-button class="btn-google" @click="handleGoogleLogin">
        <img
          src="https://upload.wikimedia.org/wikipedia/commons/5/53/Google_%22G%22_Logo.svg"
          alt="G"
          class="google-icon"
        />
        Đăng nhập bằng Google
      </el-button>
    </el-form>

    <p class="register-text">
      Bạn chưa có tài khoản?
      <router-link to="/register" class="register-link"
        >Đăng ký ngay</router-link
      >
    </p>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter, useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { Message, Lock } from "@element-plus/icons-vue";
import { useAuthStore } from '@/modules/system_governance/stores/auth';

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();
const ruleFormRef = ref<FormInstance>();
const isLoading = ref(false);
const errorMessage = ref("");

const loginForm = reactive({
  email: "",
  password: "",
  remember: false,
});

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

const handleLogin = async (formEl: FormInstance | undefined) => {
  console.log("👉 1. Bắt đầu ấn nút đăng nhập"); // LOG BƯỚC 1

  if (!formEl) return;

  await formEl.validate(async (valid) => {
    if (valid) {
      console.log("👉 2. Validate Form OK -> Chuẩn bị gọi API"); // LOG BƯỚC 2
      isLoading.value = true;
      errorMessage.value = "";

      try {
        // BƯỚC 3: LOGIN
        console.log("👉 3. Đang gọi API Login...");
        await authStore.login({
          email: loginForm.email,
          password: loginForm.password,
        });
        console.log("✅ 3.1 Login thành công! Token đã về.");

        // BƯỚC 4: LẤY USER INFO
        console.log("👉 4. Đang gọi API lấy User Profile...");
        await authStore.fetchUserProfile();
        console.log("✅ 4.1 Lấy User Profile thành công!");

        // --- BƯỚC 5: SOI DỮ LIỆU QUAN TRỌNG NHẤT ---
        console.log("🔥🔥🔥 DỮ LIỆU USER TỪ BACKEND 🔥🔥🔥");
        // Log user để kiểm tra role nhận được
        console.log(JSON.stringify(authStore.user, null, 2));
        // ---------------------------------------------

        ElMessage.success("Đăng nhập thành công!");

        // BƯỚC 6: CHUYỂN HƯỚNG
        const redirectPath = route.query.redirect as string;
        if (redirectPath) {
          router.push(redirectPath);
          return;
        }

        const userRoles = authStore.user?.roles || [];
        const rolesString = JSON.stringify(userRoles).toUpperCase();
        console.log("👉 6. Roles User đang có:", rolesString);

        if (rolesString.includes("SUPER_ADMIN")) {
          console.log("🚀 Chuyển hướng -> SUPER ADMIN");
          router.push("/super-admin/referrals");
        } else {
          console.log("🚗 Chuyển hướng -> USER THƯỜNG");
          router.push("/");
        }
      } catch (error: any) {
        // NẾU CODE NHẢY VÀO ĐÂY -> CÓ LỖI TỪ API
        console.error("❌ LỖI XẢY RA Ở BƯỚC TRÊN:", error);
        errorMessage.value = "Đăng nhập thất bại. Vui lòng kiểm tra lại.";
      } finally {
        isLoading.value = false;
      }
    } else {
      console.log("❌ Validate Form thất bại");
    }
  });
};

const handleGoogleLogin = () => {
  ElMessage.info("Tính năng đang phát triển...");
};
</script>

<style scoped>
/* =========================================
   STYLE THEO DESIGN SYSTEM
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
