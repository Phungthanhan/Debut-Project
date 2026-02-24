<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { GoogleLogin } from 'vue3-google-login';

// Import Store
import { useInvitationStore } from '@/modules/user_management/stores/invitation.store';
import { storeToRefs } from 'pinia';

const route = useRoute();
const router = useRouter();
const token = route.query.token as string;

const store = useInvitationStore();
const { verifyingToken, isTokenValid, tokenInfo } = storeToRefs(store);

const form = reactive({ password: '', confirmPassword: '' });
const submitting = ref(false);

onMounted(async () => {
    if (!token) {
        ElMessage.error("Đường dẫn kích hoạt không hợp lệ (Thiếu token)");
        return;
    }
    // Gọi store để check token ngay khi vào trang
    await store.validateInviteToken(token);
});

const handleSubmit = async () => {
    // 1. Validate Rỗng
    if (!form.password || !form.confirmPassword) {
        ElMessage.warning("Vui lòng nhập đầy đủ mật khẩu");
        return;
    }

    // 2. Validate Độ dài (KHÔI PHỤC)
    if (form.password.length < 6) {
        ElMessage.warning("Mật khẩu phải có ít nhất 6 ký tự");
        return;
    }

    // 3. Validate Khớp mật khẩu (KHÔI PHỤC)
    if (form.password !== form.confirmPassword) {
        ElMessage.warning("Mật khẩu nhập lại không khớp");
        return;
    }

    // 4. Gọi Store
    submitting.value = true;
    const success = await store.acceptInvite(token, form.password);

    if (success) {
        // Delay 1.5s để user đọc thông báo rồi mới chuyển trang
        setTimeout(() => router.push('/login'), 1500);
    }
    submitting.value = false;
};

const handleGoogleLogin = async (response: any) => {
    if (response.credential) {
        submitting.value = true;
        const success = await store.acceptInviteGoogle({ token, googleToken: response.credential });
        if (success) {
            router.push('/dashboard');
        }
        submitting.value = false;
    }
};
</script>

<template>
    <div class="min-h-screen flex items-center justify-center bg-gray-100 p-4">
        <div class="bg-white p-8 rounded-xl shadow-lg w-full max-w-md">

            <div v-if="verifyingToken" class="text-center py-10">
                <div class="animate-spin rounded-full h-10 w-10 border-b-2 border-blue-600 mx-auto mb-4"></div>
                <p class="text-gray-500">Đang kiểm tra thông tin lời mời...</p>
            </div>

            <div v-else-if="!isTokenValid" class="text-center">
                <div class="text-5xl mb-4">⚠️</div>
                <h2 class="text-xl font-bold text-gray-800 mb-2">Liên kết không hợp lệ</h2>
                <p class="text-gray-500 mb-6">Lời mời này có thể đã hết hạn, sai đường dẫn hoặc đã được sử dụng trước
                    đó.</p>
                <router-link to="/login" class="text-blue-600 hover:underline font-medium">Quay về trang đăng
                    nhập</router-link>
            </div>

            <div v-else>
                <h1 class="text-2xl font-bold text-center text-gray-800 mb-2">Chào mừng gia nhập!</h1>
                <div class="text-center bg-blue-50 p-3 rounded-lg mb-6 border border-blue-100">
                    <p class="text-sm text-gray-600">Email: <span class="font-bold text-gray-800">{{ tokenInfo?.email
                            }}</span></p>
                    <p class="text-sm text-gray-600">Vai trò: <span class="font-bold text-blue-600">{{ tokenInfo?.role
                            }}</span></p>
                </div>

                <div class="mb-6">
                    <p class="text-xs text-gray-400 text-center mb-3 uppercase font-bold tracking-wider">Kích hoạt nhanh
                        bằng Google</p>
                    <div class="flex justify-center">
                        <GoogleLogin :callback="handleGoogleLogin" />
                    </div>
                </div>

                <div class="relative flex py-2 items-center mb-6">
                    <div class="flex-grow border-t border-gray-200"></div>
                    <span class="flex-shrink-0 mx-4 text-gray-400 text-xs font-bold uppercase">Hoặc tạo mật khẩu</span>
                    <div class="flex-grow border-t border-gray-200"></div>
                </div>

                <form @submit.prevent="handleSubmit" class="space-y-4">
                    <div>
                        <label class="block text-sm font-medium mb-1 text-gray-700">Mật khẩu mới</label>
                        <input v-model="form.password" type="password"
                            class="w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all"
                            placeholder="******" />
                    </div>
                    <div>
                        <label class="block text-sm font-medium mb-1 text-gray-700">Nhập lại mật khẩu</label>
                        <input v-model="form.confirmPassword" type="password"
                            class="w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all"
                            placeholder="******" />
                    </div>

                    <button type="submit" :disabled="submitting"
                        class="w-full bg-blue-600 text-white py-2.5 rounded-lg font-bold hover:bg-blue-700 transition-all shadow-md disabled:opacity-70 disabled:cursor-not-allowed">
                        {{ submitting ? 'Đang kích hoạt...' : 'Hoàn tất kích hoạt' }}
                    </button>
                </form>
            </div>

        </div>
    </div>
</template>