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
    >
      <el-form-item label="Email" prop="email">
        <el-input 
          v-model="loginForm.email" 
          placeholder="vi-du@goalin.com"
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
        class="btn-submit" 
        :loading="isLoading"
        @click="handleLogin(ruleFormRef)"
      >
        Đăng nhập
      </el-button>

      <div class="separator">
        <span class="line"></span>
        <span class="text">Hoặc</span>
        <span class="line"></span>
      </div>

      <el-button class="btn-google" @click="handleGoogleLogin">
        <img src="https://upload.wikimedia.org/wikipedia/commons/5/53/Google_%22G%22_Logo.svg" alt="G" class="google-icon" />
        Đăng nhập bằng Google
      </el-button>
    </el-form>

    <p class="register-text">
      Bạn chưa có tài khoản? 
      <router-link to="/register" class="register-link">Đăng ký ngay</router-link>
    </p>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Message, Lock } from '@element-plus/icons-vue' // Nhớ cài: npm install @element-plus/icons-vue

// --- 1. STATE & CONFIG ---
const router = useRouter()
const ruleFormRef = ref<FormInstance>()
const isLoading = ref(false)

// Dữ liệu Form
const loginForm = reactive({
  email: '',
  password: '',
  remember: false
})

// --- 2. VALIDATION RULES (Luật kiểm tra dữ liệu) ---
const rules = reactive<FormRules>({
  email: [
    { required: true, message: 'Vui lòng nhập email', trigger: 'blur' },
    { type: 'email', message: 'Email không đúng định dạng', trigger: 'blur' }
  ],
  password: [
    { required: true, message: 'Vui lòng nhập mật khẩu', trigger: 'blur' },
    { min: 6, message: 'Mật khẩu phải từ 6 ký tự trở lên', trigger: 'blur' }
  ]
})

// --- 3. ACTIONS (Xử lý sự kiện) ---

// Xử lý đăng nhập
const handleLogin = async (formEl: FormInstance | undefined) => {
  if (!formEl) return
  
  // Kiểm tra Validate
  await formEl.validate((valid) => {
    if (valid) {
      isLoading.value = true
      
      // Giả lập gọi API (Sau này thay bằng Pinia Auth Store)
      setTimeout(() => {
        isLoading.value = false
        ElMessage.success('Đăng nhập thành công!')
        router.push('/') // Chuyển hướng về trang chủ
      }, 1500)
    } 
  })
}

// Xử lý Google Login
const handleGoogleLogin = () => {
  ElMessage.info('Tính năng đang phát triển...')
}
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
/* Ghi đè CSS của Element Plus để khớp với Design System */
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
  box-shadow: 0 0 0 1px var(--color-primary) inset !important; /* Focus màu Xanh Primary */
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
  margin-left: 0 !important; /* Fix lỗi margin trái của Element Plus */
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