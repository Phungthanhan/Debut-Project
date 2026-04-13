<script setup>
import { ref, reactive, computed } from 'vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { useRouter } from 'vue-router';
import { optimizeCloudinaryAvatar } from '@/shared/utils/cloudinaryHelper';
import Avatar from '@/shared/components/base/BaseAvatar.vue';
import Button from '@/shared/components/base/BaseButton.vue';
import Skeleton from '@/shared/components/base/BaseSkeleton.vue';

const authStore = useAuthStore();
const loading = ref(false);
const submitting = ref(false);
const showEditModal = ref(false);
const router = useRouter();

// Dữ liệu mock/store (Bạn thay bằng việc gọi store thực tế của student)
const profile = ref({
    fullName: authStore.user?.fullName || '',
    email: authStore.user?.email || '',
    phone: '',
    address: '',
    avatar: authStore.user?.profile?.avatar || '',
    dateOfBirth: '',
    schoolName: '',
    latestDiscType: 'D - Dominance', // Mock data
    status: 'ACTIVE'
});

const editForm = reactive({ fullName: '', phone: '', avatar: '', dateOfBirth: '', schoolName: '' });

const openEditModal = () => {
    editForm.fullName = profile.value.fullName;
    editForm.phone = profile.value.phone;
    editForm.avatar = profile.value.avatar;
    editForm.dateOfBirth = profile.value.dateOfBirth;
    editForm.schoolName = profile.value.schoolName;
    showEditModal.value = true;
};

const handleUpload = async (event) => {
    // Logic upload tương tự Instructor Profile
};

const handleUpdate = async () => {
    submitting.value = true;
    try {
        // GỌI API UPDATE Ở ĐÂY
        profile.value.fullName = editForm.fullName;
        profile.value.phone = editForm.phone;
        profile.value.schoolName = editForm.schoolName;
        profile.value.dateOfBirth = editForm.dateOfBirth;
        showEditModal.value = false;
        alert("Cập nhật thành công!");
    } finally {
        submitting.value = false;
    }
};

const displayAvatarUrl = computed(() => {
    if (profile.value?.avatar) return optimizeCloudinaryAvatar(profile.value.avatar, 150);
    return `https://ui-avatars.com/api/?name=${encodeURIComponent(profile.value?.fullName || 'S')}&background=random&color=fff`;
});
</script>

<template>
    <div class="max-w-4xl mx-auto p-6 min-h-screen bg-[var(--bg-body)]">
        <div v-if="loading" class="bg-white rounded-lg p-8 flex flex-col items-center shadow-sm">
            <Skeleton class="w-24 h-24 rounded-full mb-4" />
        </div>

        <div v-else
            class="bg-[var(--bg-surface)] rounded-[var(--radius-lg)] border border-[var(--border-color)] shadow-[var(--shadow-md)] overflow-hidden">
            
            <div class="bg-gradient-to-r from-blue-50 to-indigo-50 px-8 pt-10 pb-16 flex flex-col items-center relative text-center border-b border-blue-100">
                <div class="absolute top-4 right-4 flex gap-2">
                    <Button 
                        v-if="authStore.user?.authProvider !== 'GOOGLE'"
                        variant="outline" 
                        size="sm" 
                        class="text-orange-600 border-orange-200 hover:bg-orange-50" 
                        @click="router.push({ name: 'student-change-password' })"
                    >
                        <span class="mr-2">🔒</span> Đổi mật khẩu
                    </Button>

                    <Button 
                        v-else
                        variant="outline" 
                        size="sm" 
                        class="text-gray-400 border-gray-200 bg-gray-50 cursor-not-allowed" 
                        title="Tài khoản liên kết Google không sử dụng tính năng này"
                    >
                        <span class="mr-2">🔒</span> Đổi mật khẩu (Google)
                    </Button>
                    
                    <Button variant="outline" size="sm" class="text-blue-600 border-blue-200 hover:bg-blue-100" @click="openEditModal">
                        <span class="mr-2">✎</span> Chỉnh sửa
                    </Button>
                </div>

                <Avatar :src="displayAvatarUrl" :alt="profile.fullName" size="xl" class="border-4 border-white shadow-md mb-4 bg-white object-cover" />
                <h1 class="text-2xl font-bold text-gray-800 mb-2">{{ profile.fullName }}</h1>
                
                <div class="flex items-center gap-2">
                    <span class="px-3 py-1 bg-emerald-100 text-emerald-700 text-xs font-bold rounded-full border border-emerald-200 uppercase">Học viên</span>
                    <span v-if="profile.latestDiscType" class="px-3 py-1 bg-purple-100 text-purple-700 text-xs font-bold rounded-full border border-purple-200">
                        DISC: {{ profile.latestDiscType }}
                    </span>
                </div>
            </div>

            <div class="px-8 py-8 grid grid-cols-1 md:grid-cols-2 gap-8 bg-white">
                <div class="space-y-6">
                    <h3 class="text-lg font-semibold text-gray-800 border-b pb-2">Thông tin liên hệ</h3>
                    <div class="flex items-start gap-3">
                        <div class="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 shrink-0">✉️</div>
                        <div><p class="text-xs text-gray-500 font-bold uppercase">Email</p><p class="font-medium text-gray-800">{{ profile.email }}</p></div>
                    </div>
                    <div class="flex items-start gap-3">
                        <div class="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 shrink-0">📱</div>
                        <div><p class="text-xs text-gray-500 font-bold uppercase">Số điện thoại</p><p class="font-medium text-gray-800">{{ profile.phone || 'Chưa cập nhật' }}</p></div>
                    </div>
                </div>

                <div class="space-y-6">
                    <h3 class="text-lg font-semibold text-gray-800 border-b pb-2">Thông tin học vấn</h3>
                    <div class="flex items-start gap-3">
                        <div class="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600 shrink-0">🏫</div>
                        <div><p class="text-xs text-gray-500 font-bold uppercase">Trường học</p><p class="font-medium text-gray-800">{{ profile.schoolName || 'Chưa cập nhật' }}</p></div>
                    </div>
                    <div class="flex items-start gap-3">
                        <div class="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600 shrink-0">🎂</div>
                        <div><p class="text-xs text-gray-500 font-bold uppercase">Ngày sinh</p><p class="font-medium text-gray-800">{{ profile.dateOfBirth || 'Chưa cập nhật' }}</p></div>
                    </div>
                </div>
            </div>
        </div>

        <div v-if="showEditModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm">
            <div class="bg-white rounded-lg shadow-xl w-full max-w-lg overflow-hidden flex flex-col max-h-[90vh]">
                <div class="px-6 py-4 border-b flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-lg text-gray-800">Cập nhật hồ sơ học viên</h3>
                    <button @click="showEditModal = false" class="text-gray-400 hover:text-red-500 text-xl">✕</button>
                </div>
                <div class="p-6 space-y-4 overflow-y-auto">
                    <div><label class="block text-sm font-medium mb-1">Họ và tên</label><input v-model="editForm.fullName" class="w-full px-3 py-2 border rounded focus:border-blue-500"></div>
                    <div class="grid grid-cols-2 gap-4">
                        <div><label class="block text-sm font-medium mb-1">Số điện thoại</label><input v-model="editForm.phone" class="w-full px-3 py-2 border rounded focus:border-blue-500"></div>
                        <div><label class="block text-sm font-medium mb-1">Ngày sinh</label><input type="date" v-model="editForm.dateOfBirth" class="w-full px-3 py-2 border rounded focus:border-blue-500"></div>
                    </div>
                    <div><label class="block text-sm font-medium mb-1">Tên trường đang học</label><input v-model="editForm.schoolName" class="w-full px-3 py-2 border rounded focus:border-blue-500"></div>
                </div>
                <div class="px-6 py-4 bg-gray-50 flex justify-end gap-3 border-t">
                    <Button variant="ghost" @click="showEditModal = false">Hủy</Button>
                    <Button @click="handleUpdate" :disabled="submitting" class="bg-blue-600 text-white hover:bg-blue-700">Lưu thay đổi</Button>
                </div>
            </div>
        </div>
    </div>
</template>