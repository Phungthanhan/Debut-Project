<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
// Đảm bảo đường dẫn import service đúng với dự án của bạn
import { InvitationService } from '@/modules/admin/services/invitation.service';
import { ElMessage } from 'element-plus';
import { GoogleLogin, decodeCredential } from 'vue3-google-login';

const route = useRoute();
const router = useRouter();
const token = route.query.token;

const isValid = ref(false);
const isLoading = ref(true);
const email = ref('');
const roleName = ref('');
const form = ref({ password: '', confirmPassword: '' });

// 1. Kiểm tra Token ngay khi vào trang
onMounted(async () => {
    if (!token) {
        ElMessage.error('Đường dẫn không hợp lệ (thiếu token)');
        isLoading.value = false;
        return;
    }

    try {
        const res = await InvitationService.validateToken(token);
        // Xử lý dữ liệu trả về linh hoạt (phòng trường hợp interceptor đã bóc data hoặc chưa)
        const data = res.data || res;

        if (data.valid) {
            email.value = data.email;
            roleName.value = data.role;
            isValid.value = true;
        } else {
            throw new Error(data.message || 'Token không hợp lệ');
        }

    } catch (e) {
        console.error("Lỗi validate:", e);
        ElMessage.error(e.response?.data?.message || 'Lời mời không hợp lệ hoặc đã hết hạn');
        isValid.value = false;
    } finally {
        isLoading.value = false;
    }
});

// 2. Xử lý khi bấm nút Google Login
const handleGoogleLogin = async (response) => {
    console.log("👉 Google Response:", response);

    // Kiểm tra xem có Token (credential) không
    if (response.credential) {
        try {
            // Giải mã Token để lấy thông tin user
            const userData = decodeCredential(response.credential);
            console.log("✅ User Info:", userData);

            // Gọi API Backend
            await InvitationService.acceptGoogle({
                token: token,
                googleIdToken: response.credential,
                googleEmail: userData.email,
                fullName: userData.name,
                avatarUrl: userData.picture,
                googleId: userData.sub
            });

            ElMessage.success('Kích hoạt tài khoản thành công! Đang chuyển hướng...');

            setTimeout(() => {
                router.push('/auth/login');
            }, 1500);

        } catch (e) {
            console.error(e);
            ElMessage.error(e.response?.data?.message || 'Email Google không khớp với lời mời!');
        }
    } else {
        // Trường hợp lỗi (Ví dụ: người dùng tắt popup hoặc Google trả về Code)
        ElMessage.error("Đăng nhập thất bại. Vui lòng thử lại!");
    }
};

// 3. Xử lý khi tạo Mật khẩu thủ công
const handleSubmit = async () => {
    if (form.value.password !== form.value.confirmPassword) {
        ElMessage.warning('Mật khẩu xác nhận không khớp!');
        return;
    }
    if (form.value.password.length < 6) {
        ElMessage.warning('Mật khẩu phải có ít nhất 6 ký tự');
        return;
    }

    try {
        await InvitationService.accept({
            token: token,
            password: form.value.password
        });

        ElMessage.success('Tạo tài khoản thành công! Đang chuyển hướng...');
        setTimeout(() => router.push('/auth/login'), 1500);

    } catch (e) {
        console.error(e);
        ElMessage.error(e.response?.data?.message || 'Có lỗi xảy ra khi tạo tài khoản.');
    }
};
</script>

<template>
    <div class="min-h-screen bg-gray-50 flex items-center justify-center p-4 font-sans">
        <div class="bg-white p-8 rounded-xl shadow-lg w-full max-w-md">

            <div v-if="isLoading" class="text-center py-10">
                <div class="animate-spin rounded-full h-10 w-10 border-b-2 border-blue-600 mx-auto mb-4"></div>
                <p class="text-gray-500">Đang kiểm tra thông tin lời mời...</p>
            </div>

            <div v-else-if="!isValid" class="text-center py-6">
                <div class="inline-flex items-center justify-center w-16 h-16 rounded-full bg-red-100 mb-4">
                    <span class="text-red-500 text-3xl font-bold">✕</span>
                </div>
                <h3 class="text-xl font-bold text-gray-800 mb-2">Lời mời không hợp lệ</h3>
                <p class="text-gray-600 mb-6">Liên kết này có thể đã hết hạn hoặc đã được sử dụng.</p>
                <el-button type="primary" class="w-full" @click="router.push('/')">Về trang chủ</el-button>
            </div>

            <div v-else>
                <div class="text-center mb-6">
                    <h2 class="text-2xl font-bold text-gray-800">Kích hoạt tài khoản</h2>
                    <p class="text-sm text-gray-500 mt-1">Chào mừng bạn đến với hệ thống GoalIn</p>
                </div>

                <div class="bg-blue-50 border border-blue-100 p-4 rounded-lg mb-6 text-sm">
                    <div class="flex flex-col gap-1">
                        <p><span class="text-gray-500">Email:</span> <span class="font-medium text-gray-900">{{ email
                                }}</span></p>
                        <p><span class="text-gray-500">Vai trò:</span> <span
                                class="font-bold text-blue-600 uppercase">{{ roleName }}</span></p>
                    </div>
                </div>

                <div class="mb-6">
                    <p class="text-xs text-gray-500 text-center mb-3">Cách nhanh nhất (Khuyên dùng)</p>

                    <div class="flex justify-center">
                        <GoogleLogin :callback="handleGoogleLogin" />
                    </div>
                </div>

                <div class="relative flex py-2 items-center mb-6">
                    <div class="flex-grow border-t border-gray-200"></div>
                    <span class="flex-shrink-0 mx-4 text-gray-400 text-xs uppercase">Hoặc tạo mật khẩu</span>
                    <div class="flex-grow border-t border-gray-200"></div>
                </div>

                <el-form label-position="top" @submit.prevent="handleSubmit">
                    <el-form-item label="Mật khẩu mới">
                        <el-input v-model="form.password" type="password" show-password
                            placeholder="Nhập mật khẩu (tối thiểu 6 ký tự)" size="large" />
                    </el-form-item>
                    <el-form-item label="Nhập lại mật khẩu">
                        <el-input v-model="form.confirmPassword" type="password" show-password
                            placeholder="Xác nhận mật khẩu" size="large" />
                    </el-form-item>

                    <el-button type="primary" class="w-full !h-11 !text-base !font-medium mt-2" @click="handleSubmit">
                        Hoàn tất kích hoạt
                    </el-button>
                </el-form>
            </div>

        </div>
    </div>
</template>