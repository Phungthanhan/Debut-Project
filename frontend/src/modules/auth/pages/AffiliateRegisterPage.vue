<template>
    <div class="min-h-screen bg-slate-50 flex items-center justify-center p-4">
        <div class="w-full max-w-md">

            <!-- Brand logo -->
            <div class="flex justify-center mb-6">
                <div class="flex items-center gap-2">
                    <div class="w-9 h-9 rounded-xl bg-indigo-600 flex items-center justify-center shadow-md">
                        <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5"
                                d="M13 10V3L4 14h7v7l9-11h-7z" />
                        </svg>
                    </div>
                    <span class="text-xl font-black text-gray-800 tracking-tight">GoalIn</span>
                </div>
            </div>

            <div class="bg-white rounded-2xl shadow-xl shadow-gray-200/60 border border-gray-100 overflow-hidden">
                <!-- Gradient header -->
                <div class="bg-gradient-to-r from-indigo-600 to-blue-500 px-8 py-6 text-center">
                    <h2 class="text-xl font-black text-white mb-1">Trở thành Đối tác GoalIn</h2>
                    <p class="text-indigo-100 text-sm">Cùng lan tỏa tri thức và gia tăng thu nhập không giới hạn.</p>
                </div>

                <!-- Sponsor banner -->
                <div v-if="sponsorInfo" class="bg-indigo-50 px-8 py-3.5 flex items-center gap-3 border-b border-indigo-100">
                    <div class="w-9 h-9 rounded-full bg-indigo-200 flex items-center justify-center text-indigo-700 font-bold text-base shrink-0">
                        {{ sponsorInfo.sponsorName.charAt(0) }}
                    </div>
                    <div>
                        <p class="text-[10px] text-indigo-500 font-semibold uppercase tracking-wider">Người hướng dẫn của bạn</p>
                        <p class="text-indigo-900 font-bold text-sm">{{ sponsorInfo.sponsorName }}</p>
                    </div>
                </div>

                <!-- Form body -->
                <div class="px-8 py-7">
                    <el-form ref="formRef" :model="form" :rules="rules" label-position="top"
                        @keyup.enter="handleRegister" class="space-y-4">

                        <el-form-item prop="fullName" class="!mb-0">
                            <template #label>
                                <div class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-0.5">
                                    Họ và tên <span class="text-red-500">*</span>
                                </div>
                            </template>
                            <el-input v-model="form.fullName" placeholder="Nhập họ và tên thật" size="large" />
                        </el-form-item>

                        <el-form-item prop="email" class="!mb-0">
                            <template #label>
                                <div class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-0.5">
                                    Email <span class="text-red-500">*</span>
                                </div>
                            </template>
                            <el-input v-model="form.email" placeholder="ví dụ: nguyenvan.a@gmail.com" size="large" />
                        </el-form-item>

                        <el-form-item prop="phone" class="!mb-0">
                            <template #label>
                                <div class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-0.5">
                                    Số điện thoại <span class="text-red-500">*</span>
                                </div>
                            </template>
                            <el-input v-model="form.phone" placeholder="Nhập số điện thoại Zalo" size="large" />
                        </el-form-item>

                        <el-form-item prop="password" class="!mb-0">
                            <template #label>
                                <div class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-0.5">
                                    Mật khẩu <span class="text-red-500">*</span>
                                </div>
                            </template>
                            <el-input v-model="form.password" type="password" show-password
                                placeholder="Tạo mật khẩu an toàn" size="large" />
                        </el-form-item>

                        <el-form-item prop="referralCode" class="!mb-0">
                            <template #label>
                                <div class="flex items-center gap-1 text-sm font-semibold text-gray-700 mb-0.5">
                                    Mã giới thiệu <span class="text-red-500">*</span>
                                </div>
                            </template>
                            <el-input v-model="form.referralCode" placeholder="Nhập mã giới thiệu" size="large"
                                :disabled="isReferralLocked" @blur="checkReferralCode">
                                <template #prefix>
                                    <span class="text-base">🎁</span>
                                </template>
                            </el-input>
                            <!-- Xác nhận mã hợp lệ -->
                            <p v-if="sponsorInfo && form.referralCode"
                                class="text-[11px] text-emerald-600 font-semibold mt-1.5 flex items-center gap-1">
                                <svg class="w-3.5 h-3.5 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7" />
                                </svg>
                                Mã hợp lệ – Người giới thiệu: {{ sponsorInfo.sponsorName }}
                            </p>
                            <!-- Cảnh báo mã chưa hợp lệ -->
                            <p v-else-if="!sponsorInfo && form.referralCode && !isValidatingRef"
                                class="text-[11px] text-amber-500 font-medium mt-1.5 flex items-center gap-1">
                                <svg class="w-3.5 h-3.5 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                        d="M12 9v2m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
                                </svg>
                                Vui lòng nhập mã hợp lệ để tiếp tục
                            </p>
                        </el-form-item>

                        <el-button type="primary" size="large" :loading="isLoading" @click="handleRegister"
                            class="w-full !mt-2 !rounded-xl !font-bold !bg-indigo-600 !border-indigo-600 hover:!bg-indigo-700 !shadow-md !shadow-indigo-200">
                            Đăng Ký Trở Thành Đối Tác
                        </el-button>
                    </el-form>

                    <div class="mt-6 pt-5 border-t border-gray-100 text-center">
                        <p class="text-xs text-gray-400">
                            Đã có tài khoản?
                            <router-link to="/auth/login" class="text-indigo-600 font-semibold hover:underline ml-1">
                                Đăng nhập ngay
                            </router-link>
                        </p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { useAuthStore } from '../stores/auth.store';

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const formRef = ref<FormInstance>();

const isLoading = ref(false);
const isValidatingRef = ref(false);
const sponsorInfo = ref<{ sponsorName: string; sponsorRank: string } | null>(null);
const isReferralLocked = ref(false);

const form = reactive({ fullName: '', email: '', phone: '', password: '', referralCode: '' });

const rules = reactive<FormRules>({
    fullName: [{ required: true, message: 'Vui lòng nhập họ tên', trigger: 'blur' }],
    email: [
        { required: true, message: 'Vui lòng nhập email', trigger: 'blur' },
        { type: 'email', message: 'Email không đúng định dạng', trigger: 'blur' }
    ],
    password: [
        { required: true, message: 'Vui lòng tạo mật khẩu', trigger: 'blur' },
        { min: 6, message: 'Mật khẩu tối thiểu 6 ký tự', trigger: 'blur' }
    ],
    referralCode: [{ required: true, message: 'Mã giới thiệu là bắt buộc', trigger: 'blur' }]
});

const checkReferralCode = async () => {
    if (!form.referralCode) { sponsorInfo.value = null; return; }
    isValidatingRef.value = true;
    try {
        sponsorInfo.value = await authStore.resolveReferralCode(form.referralCode);
    } finally { isValidatingRef.value = false; }
};

const handleRegister = async () => {
    if (!formRef.value) return;
    await formRef.value.validate(async (valid) => {
        if (valid) {
            if (!sponsorInfo.value) { ElMessage.warning('Mã giới thiệu không hợp lệ. Vui lòng kiểm tra lại!'); return; }
            isLoading.value = true;
            try {
                const isSuccess = await authStore.registerAffiliate(form);
                if (isSuccess) router.push('/auth/login');
            } finally { isLoading.value = false; }
        }
    });
};

onMounted(() => {
    const refCodeFromUrl = route.query.ref as string;
    if (refCodeFromUrl) { form.referralCode = refCodeFromUrl; isReferralLocked.value = true; checkReferralCode(); }
});
</script>

<style scoped>
:deep(.el-input__wrapper) {
    border-radius: 0.75rem;
    box-shadow: 0 0 0 1px #e5e7eb inset;
    transition: box-shadow 0.2s;
}
:deep(.el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 1px #6366f1 inset, 0 0 0 3px rgb(99 102 241 / 0.08) !important;
}
:deep(.el-form-item__label) {
    padding-bottom: 4px !important;
}
:deep(.el-form-item__label::before),
:deep(.el-form-item__label::after) {
    display: none !important;
}
</style>
