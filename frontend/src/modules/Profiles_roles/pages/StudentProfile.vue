<script setup>
import { ref, reactive, computed } from 'vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { useRouter } from 'vue-router';
import { optimizeCloudinaryAvatar } from '@/shared/utils/cloudinaryHelper';
import Avatar from '@/shared/components/base/BaseAvatar.vue';
import Button from '@/shared/components/base/BaseButton.vue';
import Skeleton from '@/shared/components/base/BaseSkeleton.vue';
import { ElMessage } from 'element-plus'; // 🌟 Import ElMessage để thông báo
import axios from 'axios';

const authStore = useAuthStore();
const loading = ref(false);
const submitting = ref(false);
const uploading = ref(false); // Trạng thái khi đang tải ảnh
const showEditModal = ref(false);
const router = useRouter();

// Dữ liệu mock/store (Bạn thay bằng việc gọi API thực tế)
const profile = ref({
    fullName: authStore.user?.fullName || '',
    email: authStore.user?.email || '',
    phone: '',
    address: '',
    avatar: authStore.user?.profile?.avatar || '',
    dateOfBirth: '',
    schoolName: '',
    latestDiscType: 'D - Dominance', 
    status: 'ACTIVE'
});

const editForm = reactive({ fullName: '', phone: '', avatar: '', dateOfBirth: '', schoolName: '' });

const errors = reactive({ fullName: '', phone: '', dateOfBirth: '', schoolName: '' });

const openEditModal = () => {
    editForm.fullName = profile.value.fullName;
    editForm.phone = profile.value.phone;
    editForm.avatar = profile.value.avatar;
    editForm.dateOfBirth = profile.value.dateOfBirth;
    editForm.schoolName = profile.value.schoolName;
    
    // Reset lỗi
    Object.keys(errors).forEach(key => errors[key] = '');
    showEditModal.value = true;
};

// 🌟 HÀM VALIDATE DỮ LIỆU BỌC THÉP
const validateForm = () => {
    let isValid = true;
    Object.keys(errors).forEach(key => errors[key] = ''); // Xóa lỗi cũ

    const nameTrimmed = editForm.fullName.trim();
    if (!nameTrimmed) {
        errors.fullName = 'Họ và tên không được để trống';
        isValid = false;
    } else if (nameTrimmed.length < 2 || nameTrimmed.length > 50) {
        errors.fullName = 'Họ và tên phải từ 2 đến 50 ký tự';
        isValid = false;
    } else if (/[<>]/.test(nameTrimmed)) {
        errors.fullName = 'Họ và tên không được chứa ký tự đặc biệt (<, >)';
        isValid = false;
    }

    const phoneTrimmed = editForm.phone.trim();
    if (phoneTrimmed && !/^(0[3|5|7|8|9])+([0-9]{8})\b/.test(phoneTrimmed) || phoneTrimmed.trim().length >10) {
        errors.phone = 'Số điện thoại chỉ được 10 số (VD: 0912345678)';
        isValid = false;
    }

    if (editForm.schoolName && editForm.schoolName.trim().length > 100) {
        errors.schoolName = 'Tên trường không được vượt quá 100 ký tự';
        isValid = false;
    }

    if (editForm.dateOfBirth) {
        const selectedDate = new Date(editForm.dateOfBirth);
        const today = new Date();
        if (selectedDate > today) {
            errors.dateOfBirth = 'Ngày sinh không được ở tương lai';
            isValid = false;
        }
    }

    return isValid;
};

// 🌟 HÀM UPLOAD ẢNH
const handleUpload = async (event) => {
    const file = event.target.files[0];
    if (!file) return;

    if (!file.type.startsWith('image/')) {
        ElMessage.warning('Vui lòng chọn file hình ảnh hợp lệ!');
        return;
    }
    if (file.size > 5 * 1024 * 1024) {
        ElMessage.warning('Kích thước ảnh tối đa là 5MB!');
        return;
    }

    uploading.value = true;
    try {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('folder', 'avatars');

        const token = localStorage.getItem("accessToken") || localStorage.getItem("token");
        const res = await axios.post('http://localhost:8080/api/v1/files/upload', formData, {
            headers: {
                'Content-Type': 'multipart/form-data',
                Authorization: `Bearer ${token}`
            }
        });

        const uploadedUrl = res.data?.result || res.data?.message || res.data;
        if (uploadedUrl && typeof uploadedUrl === 'string' && uploadedUrl.startsWith('http')) {
            editForm.avatar = uploadedUrl;
            ElMessage.success('Tải ảnh lên thành công!');
        } else {
            ElMessage.error('Không nhận được link ảnh từ server!');
        }
    } catch (error) {
        ElMessage.error('Lỗi khi tải ảnh lên!');
    } finally {
        uploading.value = false;
        event.target.value = ''; // Reset input file để chọn lại ảnh nếu cần
    }
};

// 🌟 HÀM CẬP NHẬT VÀ ĐÓNG MODAL
const handleUpdate = async () => {
    if (!validateForm()) return; // Dừng lại nếu Validate xịt

    submitting.value = true;
    try {
        // TODO: GỌI API UPDATE Ở ĐÂY (Vd: await StudentService.updateProfile(editForm);)

        // Cập nhật lại giao diện ngay lập tức
        profile.value.fullName = editForm.fullName;
        profile.value.phone = editForm.phone;
        profile.value.schoolName = editForm.schoolName;
        profile.value.dateOfBirth = editForm.dateOfBirth;
        if (editForm.avatar) profile.value.avatar = editForm.avatar;
        
        // Tắt modal và báo thành công
        showEditModal.value = false;
        ElMessage.success("Lưu thay đổi thành công!");
    } catch (error) {
        ElMessage.error("Đã xảy ra lỗi khi lưu thay đổi!");
    } finally {
        submitting.value = false;
    }
};

const displayAvatarUrl = computed(() => {
    if (profile.value?.avatar) return optimizeCloudinaryAvatar(profile.value.avatar, 150);
    return `https://ui-avatars.com/api/?name=${encodeURIComponent(profile.value?.fullName || 'S')}&background=random&color=fff`;
});

const previewAvatarUrl = computed(() => {
    if (editForm.avatar) return optimizeCloudinaryAvatar(editForm.avatar, 150);
    return displayAvatarUrl.value;
});
</script>

<template>
    <div class="max-w-4xl mx-auto p-6 min-h-screen bg-[var(--bg-body)]">
        <div v-if="loading" class="bg-white rounded-lg p-8 flex flex-col items-center shadow-sm">
            <Skeleton class="w-24 h-24 rounded-full mb-4" />
        </div>

        <div v-else class="bg-[var(--bg-surface)] rounded-[var(--radius-lg)] border border-[var(--border-color)] shadow-[var(--shadow-md)] overflow-hidden">
            <div class="bg-gradient-to-r from-blue-50 to-indigo-50 px-8 pt-10 pb-16 flex flex-col items-center relative text-center border-b border-blue-100">
                <div class="absolute top-4 right-4 flex gap-2">
                    <Button v-if="authStore.user?.authProvider !== 'GOOGLE'" variant="outline" size="sm" class="text-orange-600 border-orange-200 hover:bg-orange-50" @click="router.push({ name: 'student-change-password' })">
                        <span class="mr-2">🔒</span> Đổi mật khẩu
                    </Button>
                    <Button v-else variant="outline" size="sm" class="text-gray-400 border-gray-200 bg-gray-50 cursor-not-allowed" title="Tài khoản liên kết Google không sử dụng tính năng này">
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
                        <div><p class="text-xs text-gray-500 font-bold uppercase">Ngày sinh</p><p class="font-medium text-gray-800">{{ profile.dateOfBirth ? new Date(profile.dateOfBirth).toLocaleDateString('vi-VN') : 'Chưa cập nhật' }}</p></div>
                    </div>
                </div>
            </div>
        </div>

        <div v-if="showEditModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm">
            <div class="bg-white rounded-2xl shadow-2xl w-full max-w-lg overflow-hidden flex flex-col max-h-[90vh]">
                <div class="px-6 py-4 border-b flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-lg text-gray-800">Cập nhật hồ sơ</h3>
                    <button @click="showEditModal = false" class="text-gray-400 hover:text-red-500 text-xl font-bold transition">✕</button>
                </div>
                
                <div class="p-6 space-y-4 overflow-y-auto">
                    <div class="flex flex-col items-center mb-6">
                        <div class="relative group cursor-pointer w-24 h-24 rounded-full overflow-hidden border-4 border-blue-50 shadow-md">
                            <img :src="previewAvatarUrl" class="w-full h-full object-cover" />
                            <label class="absolute inset-0 bg-black/50 flex flex-col items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity cursor-pointer text-white">
                                <span class="text-xl mb-1">📷</span>
                                <span class="text-[10px] font-bold uppercase tracking-wider">Tải ảnh</span>
                                <input type="file" accept="image/*" class="hidden" @change="handleUpload" :disabled="uploading">
                            </label>
                        </div>
                        <p v-if="uploading" class="text-xs text-blue-500 font-semibold mt-2 animate-pulse">Đang tải ảnh lên...</p>
                        <p v-else class="text-[10px] text-gray-400 font-medium mt-2 uppercase tracking-wider">Click vào ảnh để thay đổi</p>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Họ và tên <span class="text-red-500">*</span></label>
                        <input v-model="editForm.fullName" :class="{'border-red-500 focus:border-red-500 ring-red-100': errors.fullName}" class="w-full px-3 py-2.5 border border-gray-200 rounded-xl focus:border-blue-500 focus:ring-4 focus:ring-blue-50 transition outline-none" placeholder="Nhập họ và tên của bạn...">
                        <p v-if="errors.fullName" class="text-xs text-red-500 mt-1 font-medium">{{ errors.fullName }}</p>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Số điện thoại</label>
                            <input v-model="editForm.phone" :class="{'border-red-500 focus:border-red-500 ring-red-100': errors.phone}" class="w-full px-3 py-2.5 border border-gray-200 rounded-xl focus:border-blue-500 focus:ring-4 focus:ring-blue-50 transition outline-none" placeholder="VD: 0912345678">
                            <p v-if="errors.phone" class="text-xs text-red-500 mt-1 font-medium">{{ errors.phone }}</p>
                        </div>
                        <div>
                            <label class="block text-sm font-bold text-gray-700 mb-1">Ngày sinh</label>
                            <input type="date" v-model="editForm.dateOfBirth" :class="{'border-red-500 focus:border-red-500 ring-red-100': errors.dateOfBirth}" class="w-full px-3 py-2.5 border border-gray-200 rounded-xl focus:border-blue-500 focus:ring-4 focus:ring-blue-50 transition outline-none text-gray-700">
                            <p v-if="errors.dateOfBirth" class="text-xs text-red-500 mt-1 font-medium">{{ errors.dateOfBirth }}</p>
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Trường học / Nơi công tác</label>
                        <input v-model="editForm.schoolName" :class="{'border-red-500 focus:border-red-500 ring-red-100': errors.schoolName}" class="w-full px-3 py-2.5 border border-gray-200 rounded-xl focus:border-blue-500 focus:ring-4 focus:ring-blue-50 transition outline-none" placeholder="Nhập tên trường học...">
                        <p v-if="errors.schoolName" class="text-xs text-red-500 mt-1 font-medium">{{ errors.schoolName }}</p>
                    </div>
                </div>

                <div class="px-6 py-4 bg-gray-50 flex justify-end gap-3 border-t border-gray-200">
                    <Button variant="outline" @click="showEditModal = false" class="!rounded-xl px-5">Hủy</Button>
                    <Button @click="handleUpdate" :loading="submitting" class="!rounded-xl bg-blue-600 hover:bg-blue-700 text-white font-bold shadow-md px-6">Lưu thay đổi</Button>
                </div>
            </div>
        </div>
    </div>
</template>