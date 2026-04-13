<template>
    <div class="w-full">
        <!-- Header -->
        <div class="text-center mb-7">
            <h2 class="text-xl font-bold text-gray-800">Đăng ký Học viên</h2>
            <p class="text-sm text-gray-400 mt-1">Bắt đầu hành trình chinh phục tri thức cùng GoalIn</p>
        </div>

        <!-- Error alert -->
        <div v-if="errorMessage" class="flex items-start gap-3 p-3.5 rounded-xl bg-red-50 border border-red-200 mb-5">
            <svg class="w-4 h-4 text-red-500 shrink-0 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M12 9v2m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
            </svg>
            <div>
                <p class="text-sm font-semibold text-red-700">Đăng ký thất bại</p>
                <p class="text-xs text-red-500 mt-0.5">{{ errorMessage }}</p>
            </div>
        </div>

        <!-- Success alert -->
        <div v-if="isSuccess" class="flex items-start gap-3 p-3.5 rounded-xl bg-emerald-50 border border-emerald-200 mb-5">
            <svg class="w-4 h-4 text-emerald-500 shrink-0 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            <div>
                <p class="text-sm font-semibold text-emerald-700">Đăng ký thành công!</p>
                <p class="text-xs text-emerald-600 mt-0.5">Tài khoản đã được tạo. Vui lòng đăng nhập để tiếp tục.</p>
            </div>
        </div>

        <!-- Form -->
        <form v-if="!isSuccess" @submit.prevent="handleRegister" class="space-y-4">
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Họ và tên <span class="text-red-500">*</span>
                </label>
                <BaseInput v-model="form.fullName" placeholder="Ví dụ: Nguyễn Văn A" required />
            </div>
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Email <span class="text-red-500">*</span>
                </label>
                <BaseInput v-model="form.email" type="email" placeholder="student@example.com" required />
            </div>
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Số điện thoại <span class="text-red-500">*</span>
                </label>
                <BaseInput v-model="form.phone" type="tel" placeholder="0912..." required />
            </div>
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Mật khẩu <span class="text-red-500">*</span>
                </label>
                <BaseInputPassword v-model="form.password" placeholder="Tối thiểu 6 ký tự" required />
            </div>
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Nhập lại mật khẩu <span class="text-red-500">*</span>
                </label>
                <BaseInputPassword v-model="confirmPassword" placeholder="Xác nhận mật khẩu"
                    :error="passwordMismatchError" required />
            </div>

            <BaseButton type="submit" variant="primary" class="w-full !rounded-xl !h-11 !font-bold !bg-indigo-600 !border-indigo-600 hover:!bg-indigo-700 !shadow-md !shadow-indigo-200 !mt-2"
                :disabled="isLoading">
                <span v-if="isLoading" class="flex items-center gap-2">
                    <svg class="animate-spin h-4 w-4" fill="none" viewBox="0 0 24 24">
                        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
                        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
                    </svg>
                    Đang đăng ký...
                </span>
                <span v-else>Đăng ký ngay</span>
            </BaseButton>
        </form>

        <div v-else class="mt-2">
            <BaseButton class="w-full !rounded-xl !h-11 !font-bold !bg-indigo-600 !border-indigo-600"
                @click="router.push('/auth/login')">
                Đến trang Đăng nhập
            </BaseButton>
        </div>

        <!-- Footer links -->
        <div class="mt-6 pt-5 border-t border-gray-100 space-y-2.5 text-center">
            <p class="text-xs text-gray-400">
                Đã có tài khoản?
                <router-link to="/auth/login" class="text-indigo-600 font-semibold hover:underline ml-1">Đăng nhập</router-link>
            </p>
        </div>
    </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/shared/services/request';
import BaseInput from '@/shared/components/base/BaseInput.vue';
import BaseInputPassword from '@/shared/components/base/BaseInputPassword.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const router = useRouter();
const isLoading = ref(false);
const isSuccess = ref(false);
const errorMessage = ref('');
const confirmPassword = ref('');

const form = reactive({ fullName: '', email: '', phone: '', password: '' });

const passwordMismatchError = computed(() => {
    if (confirmPassword.value && form.password !== confirmPassword.value) return 'Mật khẩu nhập lại không khớp';
    return '';
});

const handleRegister = async () => {
    if (form.password !== confirmPassword.value) return;
    isLoading.value = true;
    errorMessage.value = '';
    try {
        const res: any = await request.post('/auth/register/student', form);
        if (res.code === 1000) isSuccess.value = true;
        else errorMessage.value = res.message || 'Đăng ký thất bại.';
    } catch (error: any) {
        errorMessage.value = error.response?.data?.message || 'Lỗi kết nối đến hệ thống.';
    } finally { isLoading.value = false; }
};
</script>
