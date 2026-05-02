<template>
    <div class="w-full">
        <div class="text-center mb-7">
            <h2 class="text-xl font-bold text-gray-800">Chào mừng trở lại! 👋</h2>
            <p class="text-sm text-gray-400 mt-1">Nhập thông tin bên dưới để truy cập vào Goalin.</p>
        </div>

        <el-form ref="ruleFormRef" :model="loginForm" :rules="rules" label-position="top"
            @keyup.enter="handleLogin(ruleFormRef)" @submit.prevent class="space-y-4">

            <div v-if="errorMessage" class="flex items-start gap-3 p-3.5 rounded-xl bg-red-50 border border-red-200">
                <svg class="w-4 h-4 text-red-500 shrink-0 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M12 9v2m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
                </svg>
                <p class="text-sm text-red-700">{{ errorMessage }}</p>
            </div>

            <el-form-item prop="email" class="!mb-0">
                <template #label>
                    <span class="text-sm font-semibold text-gray-700">Email</span>
                </template>
                <el-input v-model="loginForm.email" placeholder="admin@goalin.com" :prefix-icon="Message" />
            </el-form-item>

            <el-form-item prop="password" class="!mb-0">
                <template #label>
                    <span class="text-sm font-semibold text-gray-700">Mật khẩu</span>
                </template>
                <el-input v-model="loginForm.password" type="password" placeholder="••••••••"
                    show-password :prefix-icon="Lock" />
            </el-form-item>

            <div class="flex items-center justify-between">
                <el-checkbox v-model="loginForm.remember">
                    <span class="text-xs text-gray-500">Ghi nhớ đăng nhập</span>
                </el-checkbox>
                <router-link :to="{ name: 'forgot-password' }"
                    class="text-xs font-semibold text-indigo-600 hover:underline">
                    Quên mật khẩu?
                </router-link>
            </div>

            <el-button type="primary" native-type="button" :loading="isLoading"
                class="!w-full !h-11 !rounded-xl !font-bold !text-sm !bg-indigo-600 !border-indigo-600 hover:!bg-indigo-700 !shadow-md !shadow-indigo-200"
                @click="handleLogin(ruleFormRef)">
                {{ isLoading ? 'Đang xử lý...' : 'Đăng nhập' }}
            </el-button>

            <div class="flex items-center gap-3">
                <div class="flex-1 h-px bg-gray-100" />
                <span class="text-xs text-gray-400 font-medium uppercase tracking-wider">Hoặc</span>
                <div class="flex-1 h-px bg-gray-100" />
            </div>

            <button type="button" :disabled="isGoogleLoading" @click="handleGoogleLogin"
                class="w-full flex items-center justify-center gap-2.5 h-11 rounded-xl border border-gray-200 text-sm font-semibold text-gray-700 bg-white hover:bg-gray-50 transition shadow-sm disabled:opacity-60">
                <img v-if="!isGoogleLoading"
                    src="https://www.gstatic.com/firebasejs/ui/2.0.0/images/auth/google.svg"
                    alt="Google" class="w-4 h-4" />
                <svg v-else class="animate-spin w-4 h-4 text-gray-400" fill="none" viewBox="0 0 24 24">
                    <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
                    <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
                </svg>
                Đăng nhập bằng Google
            </button>
        </el-form>

        <div class="mt-6 pt-5 border-t border-gray-100">
            <p class="text-xs text-center text-gray-400 mb-3">
                Chưa có tài khoản? Chọn vai trò để đăng ký
            </p>
            <div class="grid grid-cols-3 gap-2">
                <router-link to="/auth/register/student"
                    class="register-role-card group hover:border-blue-300 hover:bg-blue-50/60">
                    <span class="text-xl mb-1">🎓</span>
                    <span class="text-xs font-bold text-gray-700 group-hover:text-blue-700 leading-tight">Học viên</span>
                    <span class="text-[10px] text-gray-400 leading-tight">Tham gia học</span>
                </router-link>

                <router-link to="/auth/register/instructor"
                    class="register-role-card group hover:border-violet-300 hover:bg-violet-50/60">
                    <span class="text-xl mb-1">📚</span>
                    <span class="text-xs font-bold text-gray-700 group-hover:text-violet-700 leading-tight">Giảng viên</span>
                    <span class="text-[10px] text-gray-400 leading-tight">Chia sẻ kiến thức</span>
                </router-link>

                <router-link to="/auth/register-affiliate"
                    class="register-role-card group hover:border-indigo-300 hover:bg-indigo-50/60">
                    <span class="text-xl mb-1">🤝</span>
                    <span class="text-xs font-bold text-gray-700 group-hover:text-indigo-700 leading-tight">Đối tác</span>
                    <span class="text-[10px] text-gray-400 leading-tight">Cộng tác viên</span>
                </router-link>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter, useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { Message, Lock } from "@element-plus/icons-vue";
import { googleTokenLogin } from 'vue3-google-login';
import { useAuthStore } from '@/modules/system_governance/stores/auth';

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();
const ruleFormRef = ref<FormInstance>();

const isLoading = ref(false);
const isGoogleLoading = ref(false);
const errorMessage = ref("");

const loginForm = reactive({ email: "", password: "", remember: false });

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

// 🌟 ĐÃ SỬA: Hàm xử lý điều hướng sau đăng nhập
const handleAuthSuccess = async () => {
    try {
        await authStore.fetchUserProfile();
        ElMessage.success("Đăng nhập thành công!");
        
        // 1. Ưu tiên kiểm tra biến redirect trên URL trước
        const redirectPath = route.query.redirect as string;
        
        if (redirectPath) {
            // Dùng decodeURIComponent để giải mã URL an toàn (phòng trường hợp URL chứa query params khác)
            router.push(decodeURIComponent(redirectPath));
            return; // Dừng hàm tại đây, không chạy xuống logic phân quyền bên dưới nữa
        }

        // 2. Nếu không có redirect (khách tự vào trang login), tiến hành phân quyền theo Role
        const userRoles = authStore.user?.roles || [];
        if (userRoles.includes("SUPER_ADMIN")) router.push("/super-admin/dashboard");
        else if (userRoles.includes("INSTRUCTOR")) router.push({ name: "InstructorDashboard" });
        else if (userRoles.includes("STUDENT")) router.push("/enrollment");
        else if (userRoles.includes("OFFICE_ADMIN")) router.push("/admin/dashboard");
        else if (userRoles.includes("NHAN_VIEN_1")) router.push("/admin/dashboard");
        else if (userRoles.includes("OFFICE_STAFF")) router.push("/admin/dashboard");
        else router.push("/portal/dashboard");
    } catch { router.push("/portal/dashboard"); }
};

const handleLogin = async (formEl: FormInstance | undefined) => {
    if (!formEl) return;
    await formEl.validate(async (valid) => {
        if (valid) {
            isLoading.value = true;
            errorMessage.value = "";
            try {
                await authStore.login({ email: loginForm.email, password: loginForm.password });
                await handleAuthSuccess();
            } catch (error: any) {
                console.log(error)
                errorMessage.value = error.response?.data?.message || "Đăng nhập thất bại. Vui lòng kiểm tra lại.";
            } finally { isLoading.value = false; }
        }
    });
};

const handleGoogleLogin = () => {
    isGoogleLoading.value = true;
    errorMessage.value = "";
    googleTokenLogin().then(async (response) => {
        try {
            const res = await authStore.loginWithGoogle(response.access_token);
            if (res?.code === 1000) await handleAuthSuccess();
            else errorMessage.value = res?.message || 'Đăng nhập Google thất bại';
        } catch (error: any) {
            errorMessage.value = error.response?.data?.message || 'Lỗi kết nối Server với Google';
        } finally { isGoogleLoading.value = false; }
    }).catch(() => { isGoogleLoading.value = false; });
};
</script>

<style scoped>
/* Input style */
:deep(.el-input__wrapper) {
    border-radius: 0.75rem;
    padding: 8px 12px;
    box-shadow: 0 0 0 1px #e5e7eb inset;
    transition: box-shadow 0.2s;
}
:deep(.el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 1px #6366f1 inset, 0 0 0 3px rgb(99 102 241 / 0.08) !important;
}
:deep(.el-form-item__label) {
    padding-bottom: 4px !important;
}

/* Register role cards */
.register-role-card {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 2px;
    padding: 12px 8px;
    border-radius: 12px;
    border: 1px solid #f3f4f6;
    background-color: #f9fafb;
    text-align: center;
    cursor: pointer;
    transition: all 0.2s ease;
    text-decoration: none;
}
.register-role-card:hover {
    transform: translateY(-1px);
    box-shadow: 0 2px 8px rgb(0 0 0 / 0.06);
}
</style>