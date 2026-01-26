<script setup>
import { ref, onMounted, computed, reactive } from 'vue';
import request from '@/shared/services/request';

// Import components
import Avatar from '@/shared/components/base/BaseAvatar.vue';
import Badge from '@/shared/components/base/BaseBadge.vue';
import Button from '@/shared/components/base/BaseButton.vue';
import Skeleton from '@/shared/components/base/BaseSkeleton.vue';

const profile = ref(null);
const loading = ref(true);
const error = ref(null);

// --- 1. FETCH DATA ---
const fetchProfile = async () => {
    try {
        loading.value = true;
        const res = await request.get('/lecturer/profile');

        let rawData = res.data || res;
        if (rawData.data) rawData = rawData.data;
        profile.value = rawData;

        // Đảm bảo certificates luôn là mảng
        if (!Array.isArray(profile.value.certificates)) {
            profile.value.certificates = [];
        }

    } catch (err) {
        console.error("Lỗi:", err);
        error.value = "Không thể tải hồ sơ.";
    } finally {
        loading.value = false;
    }
};

onMounted(() => {
    fetchProfile();
});

// Logic màu Badge
const badgeVariant = computed(() => {
    if (!profile.value?.status) return 'default';
    const map = { 'ACTIVE': 'success', 'PENDING': 'warning', 'SUSPENDED': 'danger' };
    return map[profile.value.status.toUpperCase()] || 'default';
});

const statusText = computed(() => {
    if (!profile.value?.status) return 'Chưa xác định';
    const map = { 'ACTIVE': 'Đang hoạt động', 'PENDING': 'Chờ duyệt', 'SUSPENDED': 'Đang tạm khóa' };
    return map[profile.value.status.toUpperCase()] || profile.value.status;
});

// --- 2. LOGIC UPDATE & VALIDATE ---
const showEditModal = ref(false);
const submitting = ref(false);
const isUploading = ref(false);

const editForm = reactive({
    fullName: '', phone: '', address: '', cvUrl: '', avatar: '', certificates: []
});

const errors = reactive({
    fullName: '', phone: '', address: '', cvUrl: ''
});

const openEditModal = () => {
    if (profile.value) {
        editForm.fullName = profile.value.fullName || '';
        editForm.phone = profile.value.phone || '';
        editForm.address = profile.value.address || '';
        editForm.cvUrl = profile.value.cvUrl || '';
        editForm.avatar = profile.value.avatar || '';
        // Deep clone certificates
        editForm.certificates = JSON.parse(JSON.stringify(profile.value.certificates || []));

        // Reset lỗi
        Object.keys(errors).forEach(key => errors[key] = '');
        showEditModal.value = true;
    }
};

const validateForm = () => {
    let isValid = true;
    Object.keys(errors).forEach(key => errors[key] = '');

    if (!editForm.fullName || editForm.fullName.trim().length < 6) {
        errors.fullName = 'Họ tên phải từ 6 ký tự trở lên';
        isValid = false;
    }

    const phoneRegex = /(84|0[3|5|7|8|9])+([0-9]{8})\b/g;
    if (!editForm.phone || !phoneRegex.test(editForm.phone)) {
        errors.phone = 'Số điện thoại không đúng định dạng VN';
        isValid = false;
    }

    if (!editForm.address || editForm.address.trim() === '') {
        errors.address = 'Địa chỉ không được để trống';
        isValid = false;
    }

    return isValid;
};

// Logic Upload File (Chung cho Avatar & CV)
const handleUpload = async (event, type) => {
    const file = event.target.files[0];
    if (!file) return;

    // 1. Validate Size (< 5MB)
    if (file.size > 5 * 1024 * 1024) {
        alert("File quá lớn! Dung lượng tối đa là 5MB.");
        return;
    }

    // 2. Validate Loại file (Chặn JSON)
    const fileName = file.name.toLowerCase();
    if (fileName.endsWith('.json') || file.type === 'application/json') {
        alert("Không được phép upload file JSON!");
        return;
    }

    if (type === 'avatar' && !file.type.match('image.*')) {
        alert("Vui lòng chọn file ảnh!");
        return;
    }

    isUploading.value = true;
    const formData = new FormData();
    formData.append('file', file);

    try {
        // Gọi API Upload
        const res = await request.post('/files', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        });

        // ✅ SỬA LỖI Ở ĐÂY: Dùng Optional Chaining (?.) để tránh crash nếu res.data undefined
        // Ưu tiên res.url (nếu interceptor trả về body trực tiếp)
        // Sau đó mới check res.data.url (nếu trả về axios response chuẩn)
        const uploadedUrl = res?.url || res?.data?.url; 

        if (!uploadedUrl) {
            console.error("Response upload không hợp lệ:", res);
            alert("Lỗi: Server không trả về đường dẫn file.");
            return;
        }

        if (type === 'avatar') {
            editForm.avatar = uploadedUrl;
        } else {
            editForm.cvUrl = uploadedUrl;
            errors.cvUrl = ''; // Xóa lỗi nếu có
        }
    } catch (e) {
        console.error("Lỗi upload:", e);
        alert("Lỗi upload file. Vui lòng thử lại.");
    } finally {
        isUploading.value = false;
        // Reset input file để có thể chọn lại file cũ nếu muốn
        event.target.value = null; 
    }
};

const addCertificate = () => {
    editForm.certificates.push({ name: '', issuer: '', year: '' });
};

const removeCertificate = (index) => {
    editForm.certificates.splice(index, 1);
};

const handleUpdate = async () => {
    if (!validateForm()) return;

    try {
        submitting.value = true;

        const cleanCertificates = editForm.certificates.filter(c => c.name && c.name.trim() !== '');

        const payload = {
            fullName: editForm.fullName,
            phone: editForm.phone,
            address: editForm.address,
            cvUrl: editForm.cvUrl,
            avatar: editForm.avatar,
            certificates: cleanCertificates
        };

        await request.put('/lecturer/profile', payload);

        await fetchProfile();
        showEditModal.value = false;
        alert("Cập nhật thành công!");

    } catch (err) {
        console.error(err);
        alert("Lỗi cập nhật. Vui lòng kiểm tra lại thông tin.");
    } finally {
        submitting.value = false;
    }
};
</script>

<template>
    <div class="max-w-4xl mx-auto p-6 min-h-screen bg-[var(--bg-body)]">

        <div v-if="loading" class="bg-white rounded-lg p-8 flex flex-col items-center shadow-sm">
            <Skeleton class="w-24 h-24 rounded-full mb-4" />
            <Skeleton class="h-8 w-48 mb-2" />
            <Skeleton class="h-6 w-24" />
        </div>

        <div v-else-if="error" class="text-center mt-10 p-6 bg-white rounded shadow">
            <p class="text-red-500 font-medium mb-4">{{ error }}</p>
            <Button @click="fetchProfile">Thử lại</Button>
        </div>

        <div v-else-if="profile"
            class="bg-[var(--bg-surface)] rounded-[var(--radius-lg)] border border-[var(--border-color)] shadow-[var(--shadow-md)] overflow-hidden">

            <div class="bg-[var(--color-primary-bg)] px-8 pt-10 pb-16 flex flex-col items-center relative text-center">
                <div class="absolute top-4 right-4">
                    <Button variant="ghost" size="sm" class="text-[var(--color-primary)] hover:bg-white/50"
                        @click="openEditModal">
                        <span class="mr-2">✎</span> Chỉnh sửa
                    </Button>
                </div>

                <Avatar
                    :src="profile.avatar || `https://ui-avatars.com/api/?name=${encodeURIComponent(profile.fullName)}&background=random&color=fff`"
                    :alt="profile.fullName" size="xl"
                    class="border-4 border-[var(--bg-surface)] shadow-sm mb-4 bg-white object-cover" />

                <h1 class="text-2xl font-bold text-[var(--color-royal)] mb-2">{{ profile.fullName }}</h1>

                <div class="flex items-center justify-center gap-2">
                    <Badge :variant="badgeVariant" class="uppercase tracking-wider font-semibold">{{ statusText }}
                    </Badge>

                    <div class="flex items-center gap-1 bg-white px-2 py-0.5 rounded-full border border-yellow-200">
                        <span class="text-yellow-500">⭐</span>
                        <span class="font-bold text-sm">{{ Number(profile.rating || 0).toFixed(1) }}</span>
                    </div>
                </div>
            </div>

            <div class="px-8 py-8">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
                    <div class="space-y-6">
                        <h3 class="text-lg font-semibold text-[var(--text-primary)] border-b pb-2">Thông tin liên hệ
                        </h3>
                        <div class="flex items-start gap-3">
                            <div
                                class="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 shrink-0">
                                ✉️</div>
                            <div>
                                <p class="text-xs text-gray-500 font-bold uppercase">Email</p>
                                <p class="font-medium break-all">{{ profile.email }}</p>
                            </div>
                        </div>
                        <div class="flex items-start gap-3">
                            <div
                                class="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 shrink-0">
                                📱</div>
                            <div>
                                <p class="text-xs text-gray-500 font-bold uppercase">Số điện thoại</p>
                                <p class="font-medium">{{ profile.phone || 'Chưa cập nhật' }}</p>
                            </div>
                        </div>
                        <div class="flex items-start gap-3">
                            <div
                                class="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 shrink-0">
                                📍</div>
                            <div>
                                <p class="text-xs text-gray-500 font-bold uppercase">Địa chỉ</p>
                                <p class="font-medium">{{ profile.address || 'Chưa cập nhật' }}</p>
                            </div>
                        </div>
                    </div>

                    <div class="space-y-6">
                        <h3 class="text-lg font-semibold text-[var(--text-primary)] border-b pb-2">Hồ sơ chuyên môn</h3>
                        <div v-if="profile.certificates && profile.certificates.length > 0" class="space-y-3">
                            <div v-for="(cert, idx) in profile.certificates" :key="idx"
                                class="p-3 bg-[var(--bg-body)] rounded border border-[var(--border-color)] flex gap-3">
                                <div class="text-[var(--color-royal)] text-xl">🎓</div>
                                <div>
                                    <p class="font-bold text-[var(--text-primary)]">{{ cert.name }}</p>
                                    <p class="text-xs text-[var(--text-secondary)] mt-1">
                                        <span v-if="cert.issuer">{{ cert.issuer }}</span>
                                        <span v-if="cert.year"> • {{ cert.year }}</span>
                                    </p>
                                </div>
                            </div>
                        </div>
                        <div v-else class="text-gray-400 italic text-sm">Chưa có thông tin bằng cấp.</div>

                        <div class="pt-4 border-t flex items-center gap-3">
                            <div
                                class="w-8 h-8 rounded-full bg-purple-100 flex items-center justify-center text-purple-600 shrink-0">
                                📎</div>
                            <div>
                                <p class="text-xs text-gray-500 font-bold uppercase">CV Online</p>
                                <a v-if="profile.cvUrl" :href="profile.cvUrl" target="_blank"
                                    class="text-blue-600 font-medium hover:underline flex items-center gap-1 break-all">
                                    Mở liên kết CV ↗
                                </a>
                                <span v-else class="text-sm text-gray-400 italic">Chưa cập nhật link CV</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div v-if="showEditModal"
            class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm">
            <div class="bg-white rounded-lg shadow-xl w-full max-w-lg overflow-hidden flex flex-col max-h-[90vh]">
                <div class="px-6 py-4 border-b flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-lg text-gray-800">Cập nhật hồ sơ</h3>
                    <button @click="showEditModal = false" class="text-gray-400 hover:text-red-500 text-xl">✕</button>
                </div>

                <div class="p-6 space-y-5 overflow-y-auto">
                    <div class="space-y-4">

                        <div class="flex flex-col items-center gap-3 mb-4">
                            <img :src="editForm.avatar || 'https://via.placeholder.com/150'"
                                class="w-24 h-24 rounded-full object-cover border border-gray-300 shadow-sm" />
                            <div class="relative overflow-hidden">
                                <button
                                    class="bg-gray-100 hover:bg-gray-200 text-gray-700 px-3 py-1 rounded text-sm font-medium transition-colors">
                                    {{ isUploading ? 'Đang tải...' : '📷 Đổi ảnh đại diện' }}
                                </button>
                                <input type="file" @change="(e) => handleUpload(e, 'avatar')"
                                    class="absolute inset-0 opacity-0 cursor-pointer" accept="image/*" />
                            </div>
                        </div>

                        <div>
                            <label class="block text-sm font-medium mb-1">Họ và tên <span
                                    class="text-red-500">*</span></label>
                            <input v-model="editForm.fullName" type="text"
                                class="w-full px-3 py-2 border rounded outline-none focus:border-blue-500"
                                :class="{ 'border-red-500': errors.fullName }">
                            <p v-if="errors.fullName" class="text-red-500 text-xs mt-1">{{ errors.fullName }}</p>
                        </div>

                        <div class="grid grid-cols-2 gap-4">
                            <div>
                                <label class="block text-sm font-medium mb-1">Số điện thoại <span
                                        class="text-red-500">*</span></label>
                                <input v-model="editForm.phone" type="text"
                                    class="w-full px-3 py-2 border rounded outline-none focus:border-blue-500"
                                    :class="{ 'border-red-500': errors.phone }">
                                <p v-if="errors.phone" class="text-red-500 text-xs mt-1">{{ errors.phone }}</p>
                            </div>
                            <div>
                                <label class="block text-sm font-medium mb-1">Địa chỉ <span
                                        class="text-red-500">*</span></label>
                                <input v-model="editForm.address" type="text"
                                    class="w-full px-3 py-2 border rounded outline-none focus:border-blue-500"
                                    :class="{ 'border-red-500': errors.address }">
                                <p v-if="errors.address" class="text-red-500 text-xs mt-1">{{ errors.address }}</p>
                            </div>
                        </div>

                        <div>
                            <label class="block text-sm font-medium mb-1">CV (PDF/Word)</label>
                            <div class="flex items-center gap-2 mt-1">
                                <div class="flex-1 px-3 py-2 border rounded bg-gray-50 text-sm text-gray-600 truncate">
                                    {{ editForm.cvUrl ? editForm.cvUrl.split('/').pop() : 'Chưa có file CV' }}
                                </div>
                                <div class="relative">
                                    <button
                                        class="bg-blue-50 text-blue-600 px-4 py-2 rounded text-sm font-bold border border-blue-100 hover:bg-blue-100">
                                        {{ isUploading ? '...' : 'Upload' }}
                                    </button>
                                    <input type="file" @change="(e) => handleUpload(e, 'cv')"
                                        class="absolute inset-0 opacity-0 cursor-pointer" accept=".pdf,.doc,.docx" />
                                </div>
                            </div>
                            <p v-if="errors.cvUrl" class="text-red-500 text-xs mt-1">{{ errors.cvUrl }}</p>
                            <a v-if="editForm.cvUrl" :href="editForm.cvUrl" target="_blank"
                                class="text-xs text-blue-500 mt-1 hover:underline">Xem file hiện tại</a>
                        </div>
                    </div>

                    <hr>

                    <div class="space-y-3">
                        <div class="flex justify-between items-center">
                            <h4 class="text-xs font-bold text-gray-500 uppercase">Bằng cấp</h4>
                            <button @click="addCertificate"
                                class="text-xs text-blue-600 font-bold bg-blue-50 px-2 py-1 rounded">+ Thêm</button>
                        </div>

                        <div v-for="(cert, idx) in editForm.certificates" :key="idx"
                            class="flex gap-2 items-start bg-gray-50 p-2 rounded border">
                            <div class="flex-1 space-y-2">
                                <input v-model="cert.name" placeholder="Tên bằng cấp"
                                    class="w-full px-2 py-1 border rounded text-sm">
                                <div class="flex gap-2">
                                    <input v-model="cert.issuer" placeholder="Nơi cấp"
                                        class="w-2/3 px-2 py-1 border rounded text-xs">
                                    <input v-model="cert.year" placeholder="Năm"
                                        class="w-1/3 px-2 py-1 border rounded text-xs">
                                </div>
                            </div>
                            <button @click="removeCertificate(idx)" class="text-gray-400 hover:text-red-500">✕</button>
                        </div>
                    </div>
                </div>

                <div class="px-6 py-4 bg-gray-50 flex justify-end gap-3 border-t">
                    <Button variant="ghost" @click="showEditModal = false">Hủy bỏ</Button>
                    <Button @click="handleUpdate" :disabled="submitting || isUploading">
                        {{ submitting ? 'Đang lưu...' : 'Lưu thay đổi' }}
                    </Button>
                </div>
            </div>
        </div>

    </div>
</template>