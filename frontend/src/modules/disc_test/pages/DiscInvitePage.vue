<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useDiscClientStore } from '../stores/disc.store';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import {
    Message,
    VideoPlay,
    OfficeBuilding,
    Warning
} from '@element-plus/icons-vue';

const route = useRoute();
const router = useRouter();
const store = useDiscClientStore();
const authStore = useAuthStore();

const token = route.params.token as string;

onMounted(() => {
    if (token) {
        store.checkInviteToken(token);
    }
});

const handleStartInvite = async () => {
    // 1. Nếu chưa login -> Bắt login trước
    if (!authStore.accessToken) {
        router.push({
            path: '/auth/login',
            query: { redirect: route.fullPath }
        });
        return;
    }

    // 2. Nếu đã login -> Chuyển sang trang Hướng dẫn (Intro)
    // Truyền token qua query để trang sau có thể lấy lại
    if (store.inviteInfo?.template) {
        router.push({ 
            name: 'DiscInstruction', 
            params: { id: store.inviteInfo.template.id.toString() },
            query: { inviteToken: token } // Gửi kèm token mời
        });
    }
};
</script>

<template>
    <div class="min-h-screen bg-gray-50 flex flex-col justify-center py-12 sm:px-6 lg:px-8">

        <div v-if="store.loading" class="text-center">
            <el-spinner class="text-3xl text-blue-600" />
            <p class="mt-4 text-gray-500">Đang kiểm tra lời mời...</p>
        </div>

        <div v-else-if="!store.inviteInfo" class="sm:mx-auto sm:w-full sm:max-w-md text-center">
            <div class="bg-white py-8 px-4 shadow sm:rounded-lg sm:px-10">
                <el-icon class="text-red-500 text-5xl mb-4">
                    <Warning />
                </el-icon>
                <h2 class="text-xl font-bold text-gray-900">Liên kết không hợp lệ</h2>
                <p class="mt-2 text-gray-600">
                    Lời mời này có thể đã hết hạn hoặc không tồn tại. Vui lòng liên hệ người gửi để kiểm tra lại.
                </p>
                <el-button class="mt-6" @click="router.push('/')">Về trang chủ</el-button>
            </div>
        </div>

        <div v-else class="sm:mx-auto sm:w-full sm:max-w-2xl">

            <div class="bg-gradient-to-r from-blue-600 to-indigo-700 h-3 rounded-t-xl w-full"></div>

            <div class="bg-white shadow-xl rounded-b-xl overflow-hidden">
                <div class="px-4 py-8 sm:p-10">

                    <div class="text-center mb-8">
                        <div class="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-blue-100 mb-4">
                            <el-icon class="text-blue-600 text-3xl">
                                <Message />
                            </el-icon>
                        </div>
                        <h2 class="text-3xl font-extrabold text-gray-900">
                            Bạn nhận được một lời mời!
                        </h2>
                        <p class="mt-2 text-lg text-gray-600">
                            Mời tham gia bài đánh giá năng lực & tính cách DISC
                        </p>
                    </div>

                    <div class="bg-blue-50 rounded-lg p-6 border border-blue-100 mb-8">
                        <div class="flex flex-col gap-4">

                            <div v-if="store.inviteInfo.companyName" class="flex items-start gap-3">
                                <el-icon class="text-blue-500 mt-1">
                                    <OfficeBuilding />
                                </el-icon>
                                <div>
                                    <span class="text-xs text-gray-500 uppercase font-bold block">Đơn vị tổ chức</span>
                                    <span class="font-bold text-gray-800 text-lg">{{ store.inviteInfo.companyName
                                        }}</span>
                                </div>
                            </div>

                            <div class="flex items-start gap-3">
                                <el-icon class="text-blue-500 mt-1">
                                    <VideoPlay />
                                </el-icon>
                                <div>
                                    <span class="text-xs text-gray-500 uppercase font-bold block">Nội dung bài
                                        test</span>
                                    <span class="font-bold text-gray-800 text-lg">{{ store.inviteInfo.template.title
                                        }}</span>
                                    <p class="text-sm text-gray-600 mt-1">{{ store.inviteInfo.template.description }}
                                    </p>
                                </div>
                            </div>

                            <div class="flex items-center gap-3 pt-4 border-t border-blue-200 mt-2">

                                <template v-if="store.inviteInfo.template.price === 0">
                                    <span class="bg-green-100 text-green-800 text-xs font-bold px-3 py-1 rounded-full">
                                        Miễn phí 100%
                                    </span>
                                    <span class="text-sm text-gray-500 line-through">
                                        200.000 ₫ </span>
                                </template>

                                <template v-else>
                                    <el-icon class="text-gray-500">
                                        <Money />
                                    </el-icon>
                                    <div>
                                        <span class="text-xs text-gray-500 uppercase font-bold block">Phí mở khóa báo
                                            cáo</span>
                                        <span class="font-bold text-red-600 text-lg">
                                            {{ new Intl.NumberFormat('vi-VN', {
                                                style: 'currency', currency: 'VND'
                                            }).format(store.inviteInfo.template.price) }}
                                        </span>
                                        <p class="text-xs text-gray-400 mt-0.5">
                                            (Bạn có thể làm bài miễn phí, phí này chỉ áp dụng khi xem báo cáo chi tiết)
                                        </p>
                                    </div>
                                </template>

                            </div>

                        </div>
                    </div>

                    <div class="space-y-4">
                        <el-button type="primary" size="large"
                            class="w-full !h-12 !text-lg !font-bold !rounded-lg shadow-md hover:shadow-lg transition-all"
                            :loading="store.submitting" @click="handleStartInvite">
                            {{ authStore.accessToken ? 'Bắt đầu làm bài ngay' : 'Đăng nhập để nhận lời mời' }}
                        </el-button>

                        <p class="text-center text-xs text-gray-400">
                            Bằng việc bắt đầu, bạn đồng ý chia sẻ kết quả bài làm với đơn vị tổ chức.
                        </p>
                    </div>

                </div>
            </div>
        </div>
    </div>
</template>