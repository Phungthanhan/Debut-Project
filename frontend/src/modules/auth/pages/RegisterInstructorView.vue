<template>
    <div class="w-full">
        <!-- Header -->
        <div class="text-center mb-7">
            <h2 class="text-xl font-bold text-gray-800">Đăng ký Giảng viên</h2>
            <p class="text-sm text-gray-400 mt-1">Chia sẻ kiến thức, lan tỏa giá trị cùng cộng đồng GoalIn</p>
        </div>

        <!-- Error alert -->
        <div v-if="errorMessage" class="flex items-start gap-3 p-3.5 rounded-xl bg-red-50 border border-red-200 mb-5">
            <svg class="w-4 h-4 text-red-500 shrink-0 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M12 9v2m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
            </svg>
            <div>
                <p class="text-sm font-semibold text-red-700">Gửi hồ sơ thất bại</p>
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
                <p class="text-sm font-semibold text-emerald-700">Hồ sơ đã được gửi!</p>
                <p class="text-xs text-emerald-600 mt-0.5">Cảm ơn bạn đã đăng ký. Chúng tôi sẽ xem xét hồ sơ và liên hệ lại qua email trong thời gian sớm nhất.</p>
            </div>
        </div>

        <!-- Form -->
        <form v-if="!isSuccess" @submit.prevent="handleRegister" class="space-y-4">
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Họ và tên <span class="text-red-500">*</span>
                </label>
                <BaseInput v-model="form.fullName" placeholder="Ví dụ: Trần Văn B" required />
            </div>
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Email liên hệ <span class="text-red-500">*</span>
                </label>
                <BaseInput v-model="form.email" type="email" placeholder="teacher@example.com" required />
            </div>
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Số điện thoại <span class="text-red-500">*</span>
                </label>
                <BaseInput v-model="form.phone" type="tel" placeholder="0912..." required />
            </div>
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Link Hồ sơ năng lực (CV/Portfolio) <span class="text-red-500">*</span>
                </label>
                <BaseInput v-model="form.cvUrl" placeholder="https://drive.google.com/..." type="url" required>
                    <template #suffix>
                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none"
                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
                            class="text-gray-400">
                            <path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71" />
                            <path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71" />
                        </svg>
                    </template>
                </BaseInput>
                <p class="text-[11px] text-gray-400 mt-1.5 italic">
                    * Vui lòng đảm bảo đường dẫn có quyền truy cập công khai.
                </p>
            </div>
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Mật khẩu <span class="text-red-500">*</span>
                </label>
                <BaseInputPassword v-model="form.password" placeholder="Tối thiểu 8 ký tự" required />
            </div>
            <div>
                <label class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-1.5">
                    Nhập lại mật khẩu <span class="text-red-500">*</span>
                </label>
                <BaseInputPassword v-model="confirmPassword" placeholder="Xác nhận mật khẩu"
                    :error="passwordMismatchError" required />
            </div>

            <BaseButton type="submit" variant="primary"
                class="w-full !rounded-xl !h-11 !font-bold !bg-indigo-600 !border-indigo-600 hover:!bg-indigo-700 !shadow-md !shadow-indigo-200 !mt-2"
                :disabled="isLoading">
                <span v-if="isLoading" class="flex items-center gap-2">
                    <svg class="animate-spin h-4 w-4" fill="none" viewBox="0 0 24 24">
                        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
                        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
                    </svg>
                    Đang gửi hồ sơ...
                </span>
                <span v-else>Gửi hồ sơ đăng ký</span>
            </BaseButton>
        </form>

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

const form = reactive({ fullName: '', email: '', phone: '', cvUrl: '', password: '' });

const passwordMismatchError = computed(() => {
    if (confirmPassword.value && form.password !== confirmPassword.value) return 'Mật khẩu không khớp';
    return '';
});

const handleRegister = async () => {
    if (form.password !== confirmPassword.value) return;
    isLoading.value = true;
    errorMessage.value = '';
    try {
        const res: any = await request.post('/auth/register/instructor', form);
        if (res.code === 1000) isSuccess.value = true;
        else errorMessage.value = res.message || 'Đăng ký thất bại.';
    } catch (error: any) {
        errorMessage.value = error.response?.data?.message || 'Có lỗi xảy ra, vui lòng thử lại.';
    } finally { isLoading.value = false; }
};
</script>
