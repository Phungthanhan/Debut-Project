<script setup>
import { ref, computed } from 'vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import Avatar from '@/shared/components/base/BaseAvatar.vue';
import Button from '@/shared/components/base/BaseButton.vue';

const authStore = useAuthStore();
const user = computed(() => authStore.user || {});

const displayAvatarUrl = computed(() => {
    return `https://ui-avatars.com/api/?name=${encodeURIComponent(user.value?.fullName || 'Admin')}&background=random&color=fff`;
});

const formatDate = (dateStr) => {
    if (!dateStr) return 'Chưa có thông tin';
    return new Date(dateStr).toLocaleString('vi-VN');
};
</script>

<template>
    <div class="max-w-3xl mx-auto p-6 min-h-screen bg-[var(--bg-body)]">
        <h1 class="text-2xl font-bold text-gray-800 mb-6">Quản trị Tài khoản</h1>

        <div class="bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden mb-6">
            <div class="p-6 flex flex-col md:flex-row items-center gap-6 border-b border-gray-100">
                <Avatar :src="displayAvatarUrl" size="xl" class="border-4 border-gray-50 shadow-sm" />
                <div class="text-center md:text-left flex-1">
                    <h2 class="text-xl font-bold text-gray-800">{{ user.fullName || 'Tài khoản Quản trị' }}</h2>
                    <p class="text-gray-500 font-medium">{{ user.email }}</p>
                    <div class="mt-2 flex items-center justify-center md:justify-start gap-2">
                        <span class="px-2.5 py-1 bg-green-100 text-green-700 text-xs font-bold rounded-md uppercase border border-green-200">
                            {{ user.status === 'ACTIVE' ? 'Đang hoạt động' : user.status }}
                        </span>
                        <span class="px-2.5 py-1 bg-gray-100 text-gray-700 text-xs font-bold rounded-md border border-gray-200">
                            Vai trò: {{ user.roles?.join(', ') || 'N/A' }}
                        </span>
                    </div>
                </div>
            </div>

            <div class="p-6 bg-gray-50/50">
                <h3 class="text-sm font-bold text-gray-700 uppercase mb-4 tracking-wider">Thông tin hệ thống</h3>
                <div class="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
                    <div class="bg-white p-4 rounded-lg border border-gray-200 shadow-sm">
                        <p class="text-gray-500 mb-1">Lần đăng nhập cuối</p>
                        <p class="font-bold text-gray-800">{{ formatDate(user.lastLoginAt) }}</p>
                    </div>
                    <div class="bg-white p-4 rounded-lg border border-gray-200 shadow-sm">
                        <p class="text-gray-500 mb-1">Ngày đổi mật khẩu gần nhất</p>
                        <p class="font-bold text-gray-800">{{ formatDate(user.passwordSetAt) }}</p>
                    </div>
                    <div class="bg-white p-4 rounded-lg border border-gray-200 shadow-sm">
                        <p class="text-gray-500 mb-1">Ngày tạo tài khoản</p>
                        <p class="font-bold text-gray-800">{{ formatDate(user.createdAt) }}</p>
                    </div>
                    <div class="bg-white p-4 rounded-lg border border-gray-200 shadow-sm">
                        <p class="text-gray-500 mb-1">Yêu cầu đổi mật khẩu</p>
                        <p class="font-bold" :class="user.mustChangePassword ? 'text-red-600' : 'text-green-600'">
                            {{ user.mustChangePassword ? 'Có (Cần đổi ngay)' : 'Không' }}
                        </p>
                    </div>
                </div>
            </div>
        </div>

        <div class="flex justify-end gap-3">
            <Button variant="outline" class="text-gray-600 border-gray-300">Đăng xuất thiết bị khác</Button>
            <Button class="bg-gray-800 text-white hover:bg-black">Đổi mật khẩu</Button>
        </div>
    </div>
</template>