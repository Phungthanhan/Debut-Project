<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { useRouter } from 'vue-router';
import { optimizeCloudinaryAvatar } from '@/shared/utils/cloudinaryHelper';
import Avatar from '@/shared/components/base/BaseAvatar.vue';
import Button from '@/shared/components/base/BaseButton.vue';
import Skeleton from '@/shared/components/base/BaseSkeleton.vue';
import { ElMessage } from 'element-plus'; 
import { studentService } from "@/modules/Profiles_roles/services/student.service";
import { uploadService } from "@/modules/Profiles_roles/services/upload.service";

const authStore = useAuthStore();
const loading = ref(false);
const submitting = ref(false);
const uploading = ref(false);
const showEditModal = ref(false);
const router = useRouter();

const profile = ref({
    fullName: '',
    email: '',
    phone: '',
    avatar: '',
    dateOfBirth: '',
    schoolName: '',
    targetType: '',
    latestDiscType: 'Chưa có dữ liệu',
    status: 'ACTIVE'
});

const editForm = reactive({ fullName: '', phone: '', avatar: '', dateOfBirth: '', schoolName: '', targetType: '' });
const errors = reactive({ fullName: '', phone: '', dateOfBirth: '', schoolName: '', targetType: '' });

const fetchProfileData = async () => {
    loading.value = true;
    try {
        const res = await studentService.getStudentProfile();
        const data = res.result || res.data || res;
        
        profile.value = {
            ...profile.value,
            fullName: data.fullName || authStore.user?.fullName,
            email: authStore.user?.email,
            phone: data.phone || '',
            avatar: data.avatar || authStore.user?.avatar,
            dateOfBirth: data.dateOfBirth || '',
            schoolName: data.schoolName || '',
            targetType: data.targetType || '',
            status: data.status || 'ACTIVE'
        };
    } catch (error) {
        console.error("Lỗi khi lấy thông tin hồ sơ:", error);
        ElMessage.error("Không thể tải thông tin hồ sơ");
    } finally {
        loading.value = false;
    }
};

onMounted(() => {
    fetchProfileData(); 
    console.log("Dữ liệu User hiện tại:", authStore.user); // Thêm dòng này để kiểm tra
});

// 🌟 FIX 2: Gộp toàn bộ Validate vào đây cho chuẩn mực
const validateField = (field) => {
    switch (field) {
        case 'fullName':
            const nameRegex = /^[a-zA-ZÀ-ỹ\s]+$/;
            if (!editForm.fullName) errors.fullName = "Họ và tên không được để trống";
            else if (editForm.fullName.trim().length < 6) errors.fullName = "Họ tên phải từ 6 ký tự trở lên";
            else if (editForm.fullName.trim().length > 50) errors.fullName = "Họ tên không được quá 50 ký tự";
            else if (!nameRegex.test(editForm.fullName)) errors.fullName = "Họ tên không được chứa số/ký tự đặc biệt";
            else errors.fullName = "";
            break;
            
        case 'phone':
            const phoneRegex = /^(0|84)(3|5|7|8|9)([0-9]{8})$/;
            // Đã cập nhật: Bắt buộc không được để trống
            if (!editForm.phone) {
                errors.phone = "Số điện thoại không được để trống";
            } else if (!phoneRegex.test(editForm.phone)) {
                errors.phone = "SĐT không hợp lệ (Ví dụ: 0912345678)";
            } else {
                errors.phone = "";
            }
            break;
            
        case 'schoolName':
            const specialCharRegex = /[!@#$%^&*()_+={}\[\]:;"'<>?|\\]/;
            if (editForm.schoolName && editForm.schoolName.length > 100) errors.schoolName = "Tối đa 100 ký tự";
            else if (specialCharRegex.test(editForm.schoolName)) errors.schoolName = "Trường học chứa ký tự không hợp lệ";
            else errors.schoolName = "";
            break;
            
        case 'dateOfBirth':
            if (!editForm.dateOfBirth) {
                errors.dateOfBirth = "Ngày sinh không được để trống";
            } else {
                const selectedDate = new Date(editForm.dateOfBirth);
                const today = new Date();
                
                let age = today.getFullYear() - selectedDate.getFullYear();
                const m = today.getMonth() - selectedDate.getMonth();
                if (m < 0 || (m === 0 && today.getDate() < selectedDate.getDate())) {
                    age--;
                }

                if (selectedDate > today) {
                    errors.dateOfBirth = "Ngày sinh không được lớn hơn hiện tại";
                } else if (age < 14) {
                    errors.dateOfBirth = "Bạn phải từ đủ 14 tuổi trở lên";
                } else {
                    errors.dateOfBirth = "";
                }
            }
            break;
            
        case 'targetType':
            if (editForm.targetType && editForm.targetType.length > 200) {
                errors.targetType = "Mục tiêu không quá 200 ký tự";
            } else {
                errors.targetType = "";
            }
            break;
    }
};
const removeAvatar = () => {
    editForm.avatar = ''; 
};

const openEditModal = () => {
    editForm.fullName = profile.value.fullName;
    editForm.phone = profile.value.phone;
    editForm.avatar = profile.value.avatar;
    editForm.dateOfBirth = profile.value.dateOfBirth;
    editForm.schoolName = profile.value.schoolName;
    editForm.targetType = profile.value.targetType;
    // Reset toàn bộ lỗi khi mở Modal
    Object.keys(errors).forEach(key => errors[key] = '');
    showEditModal.value = true;
};


const validateForm = () => {
    Object.keys(errors).forEach(field => validateField(field));
    return !Object.values(errors).some(error => error !== '');
};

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
        
        const res = await uploadService.uploadFile(formData);
        
        // SỬA TẠI ĐÂY: Ưu tiên lấy link từ trường message
        const uploadedUrl = res?.message || res?.data?.message || res?.result || res?.data?.result || res?.url;
        
        if (uploadedUrl && typeof uploadedUrl === 'string' && uploadedUrl.startsWith('http')) {
            editForm.avatar = uploadedUrl;
            ElMessage.success('Tải ảnh lên thành công!'); 
        } else {
            ElMessage.error('Không nhận được link ảnh từ server!');
        }
    } catch (error) {
        console.error("Lỗi Upload chi tiết:", error);
        ElMessage.error('Lỗi khi tải ảnh lên! Hãy kiểm tra console.');
    } finally {
        uploading.value = false;
        event.target.value = ''; 
    }
};

const handleUpdate = async () => {
    if (!validateForm()) {
        ElMessage.warning("Vui lòng kiểm tra lại thông tin!");
        return;
    }

    submitting.value = true;
    try {
        await studentService.updateProfile(editForm);
        ElMessage.success("Cập nhật thành công!");
        await fetchProfileData(); 
        showEditModal.value = false;
    } catch (error) {
        ElMessage.error("Lỗi cập nhật: " + (error.response?.data?.message || "Server Error"));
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
    return `https://ui-avatars.com/api/?name=${encodeURIComponent(editForm.fullName || profile.value.fullName || 'S')}&background=random&color=fff`;
});
</script>

<template>
    <div class="relative min-h-screen overflow-hidden bg-gradient-to-br from-[#eefbff] via-white to-[#fff7ed] px-4 py-8 sm:px-6 lg:px-8">

        <div class="pointer-events-none absolute right-0 top-0 h-96 w-96 rounded-full bg-gradient-to-br from-orange-100/80 to-transparent blur-3xl"></div>
        <div class="pointer-events-none absolute bottom-10 left-1/2 h-80 w-80 -translate-x-1/2 rounded-full bg-blue-100/60 blur-3xl"></div>

        <div class="relative mx-auto max-w-6xl">
            <div v-if="loading" class="rounded-[32px] border border-white/70 bg-white/80 p-8 shadow-xl shadow-blue-100/50 backdrop-blur">
                <div class="flex flex-col items-center gap-4 md:flex-row md:items-start">
                    <Skeleton class="h-28 w-28 rounded-full" />
                    <div class="w-full flex-1 space-y-3">
                        <Skeleton class="h-8 w-2/3 rounded-full" />
                        <Skeleton class="h-4 w-1/2 rounded-full" />
                        <Skeleton class="h-24 w-full rounded-3xl" />
                    </div>
                </div>
            </div>

            <div v-else class="overflow-hidden rounded-[36px] border border-white/80 bg-white/85 shadow-2xl shadow-blue-100/70 backdrop-blur-xl">
                <div class="relative isolate px-6 pb-10 pt-8 sm:px-10 lg:px-12 lg:pb-12">
                    <div class="absolute inset-0 -z-10 bg-gradient-to-br from-cyan-50 via-white to-blue-50"></div>
                    <div class="absolute -left-20 top-4 -z-10 hidden h-72 w-72 rounded-full border-[38px] border-cyan-200/50 md:block"></div>
                    <div class="absolute right-8 top-8 -z-10 h-32 w-32 rounded-full bg-orange-100/80 blur-2xl"></div>

                    <div class="flex flex-col gap-8 lg:flex-row lg:items-center lg:justify-between">
                        <div class="max-w-3xl">
                            <p class="mb-3 text-xs font-black uppercase tracking-[0.45em] text-cyan-700">Student Profile</p>
                            <h1 class="text-4xl font-black leading-tight tracking-tight text-slate-900 sm:text-5xl lg:text-6xl">
                                Hồ sơ của bạn
                            </h1>
                            <p class="mt-5 max-w-2xl text-base font-medium leading-8 text-slate-600 sm:text-lg">
                                Theo dõi thông tin cá nhân, mục tiêu học tập và dữ liệu định hướng để mỗi buổi tư vấn phù hợp hơn với hành trình phát triển của bạn.
                            </p>
                        </div>

                        <div class="flex flex-col gap-3 sm:flex-row lg:flex-col xl:flex-row">
                            <Button v-if="authStore.user?.authProvider !== 'GOOGLE'" variant="outline" size="sm" class="!rounded-2xl border-orange-200 bg-white/80 px-5 py-3 font-bold text-orange-600 shadow-sm hover:bg-orange-50" @click="router.push({ name: 'student-change-password' })">
                                Đổi mật khẩu
                            </Button>
                            <Button v-else variant="outline" size="sm" class="!rounded-2xl border-slate-200 bg-white/70 px-5 py-3 font-bold text-slate-400" title="Tài khoản liên kết Google không sử dụng tính năng này">
                                Đổi mật khẩu Google
                            </Button>
                            <Button variant="outline" size="sm" class="!rounded-2xl border-blue-200 bg-blue-600 px-5 py-3 font-bold text-white shadow-lg shadow-blue-200 hover:bg-blue-700" @click="openEditModal">
                                Chỉnh sửa hồ sơ
                            </Button>
                        </div>
                    </div>

                    <div class="mt-10 grid gap-6 lg:grid-cols-[360px_1fr]">
                        <div class="rounded-[32px] border border-white bg-white/90 p-6 shadow-xl shadow-blue-100/60">
                            <div class="flex flex-col items-center text-center">
                                <div class="relative">
                                    <div class="absolute -inset-3 rounded-full bg-gradient-to-br from-cyan-200 to-blue-300 opacity-70 blur"></div>
                                    <Avatar :src="displayAvatarUrl" :alt="profile.fullName" size="xl" class="relative h-32 w-32 border-4 border-white bg-white object-cover shadow-xl" />
                                </div>
                                <h2 class="mt-6 text-2xl font-black text-slate-900">{{ profile.fullName || 'Học viên GoalIn' }}</h2>
                                <p class="mt-2 text-sm font-semibold text-slate-500">{{ profile.email }}</p>

                                <div class="mt-5 flex flex-wrap items-center justify-center gap-2">
                                    <span class="rounded-full border border-emerald-200 bg-emerald-50 px-4 py-1.5 text-xs font-black uppercase tracking-wide text-emerald-700">Học viên</span>
                                    <span v-if="profile.latestDiscType" class="rounded-full border border-indigo-200 bg-indigo-50 px-4 py-1.5 text-xs font-black uppercase tracking-wide text-indigo-700">DISC: {{ profile.latestDiscType }}</span>
                                </div>
                            </div>

                            <div class="mt-7 rounded-[26px] bg-gradient-to-br from-slate-900 to-blue-900 p-5 text-white shadow-lg shadow-blue-100">
                                <p class="text-xs font-black uppercase tracking-[0.28em] text-cyan-200">Growth Journey</p>
                                <h3 class="mt-3 text-xl font-black">Sẵn sàng cho buổi định hướng tiếp theo</h3>
                                <p class="mt-3 text-sm leading-6 text-blue-100">Cập nhật hồ sơ giúp mentor hiểu bạn nhanh hơn và đưa ra lộ trình phù hợp hơn.</p>
                            </div>
                        </div>

                        <div class="grid gap-5 md:grid-cols-2">
                            <div class="rounded-[30px] border border-blue-100 bg-white/90 p-6 shadow-lg shadow-blue-100/40 transition hover:-translate-y-1 hover:shadow-xl">
                                <div class="mb-5 flex items-center justify-between gap-4">
                                    <div>
                                        <p class="text-xs font-black uppercase tracking-[0.24em] text-blue-500">Liên hệ</p>
                                        <h3 class="mt-2 text-xl font-black text-slate-900">Thông tin cá nhân</h3>
                                    </div>
                                    <div class="flex h-12 w-12 items-center justify-center rounded-2xl bg-blue-50 text-blue-600">
                                        <svg class="h-6 w-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 12a4 4 0 10-8 0 4 4 0 008 0zm0 0v1.5a2.5 2.5 0 005 0V12a9 9 0 10-9 9m4.5-1.206A8.959 8.959 0 0112 21" /></svg>
                                    </div>
                                </div>
                                <div class="space-y-4">
                                    <div class="rounded-2xl bg-slate-50 p-4">
                                        <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Email</p>
                                        <p class="mt-1 break-all font-bold text-slate-800">{{ profile.email || 'Chưa cập nhật' }}</p>
                                    </div>
                                    <div class="rounded-2xl bg-slate-50 p-4">
                                        <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Số điện thoại</p>
                                        <p class="mt-1 font-bold text-slate-800">{{ profile.phone || 'Chưa cập nhật' }}</p>
                                    </div>
                                    <div class="rounded-2xl bg-slate-50 p-4">
                                        <p class="text-xs font-bold uppercase tracking-wider text-slate-400">Ngày sinh</p>
                                        <p class="mt-1 font-bold text-slate-800">{{ profile.dateOfBirth ? new Date(profile.dateOfBirth).toLocaleDateString('vi-VN') : 'Chưa cập nhật' }}</p>
                                    </div>
                                </div>
                            </div>

                            <div class="rounded-[30px] border border-cyan-100 bg-white/90 p-6 shadow-lg shadow-cyan-100/40 transition hover:-translate-y-1 hover:shadow-xl">
                                <div class="mb-5 flex items-center justify-between gap-4">
                                    <div>
                                        <p class="text-xs font-black uppercase tracking-[0.24em] text-cyan-600">Định hướng</p>
                                        <h3 class="mt-2 text-xl font-black text-slate-900">Học tập & mục tiêu</h3>
                                    </div>
                                    <div class="flex h-12 w-12 items-center justify-center rounded-2xl bg-cyan-50 text-cyan-600">
                                        <svg class="h-6 w-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.746 0 3.332.477 4.5 1.253v13C19.832 18.477 18.246 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" /></svg>
                                    </div>
                                </div>
                                <div class="space-y-4">
                                    <div class="rounded-2xl bg-gradient-to-br from-cyan-50 to-blue-50 p-4">
                                        <p class="text-xs font-bold uppercase tracking-wider text-cyan-600">Trường học / Công tác</p>
                                        <p class="mt-1 font-bold text-slate-800">{{ profile.schoolName || 'Chưa cập nhật' }}</p>
                                    </div>
                                    <div class="rounded-2xl bg-gradient-to-br from-cyan-50 to-blue-50 p-4">
                                        <p class="text-xs font-bold uppercase tracking-wider text-cyan-600">Mục tiêu học tập</p>
                                        <p class="mt-1 font-bold leading-6 text-slate-800">{{ profile.targetType || 'Chưa thiết lập mục tiêu' }}</p>
                                    </div>
                                    <div class="rounded-2xl bg-gradient-to-br from-indigo-50 to-purple-50 p-4">
                                        <p class="text-xs font-bold uppercase tracking-wider text-indigo-600">Kết quả DISC gần nhất</p>
                                        <p class="mt-1 font-bold text-slate-800">{{ profile.latestDiscType || 'Chưa có dữ liệu' }}</p>
                                    </div>
                                </div>
                            </div>

                            <div class="md:col-span-2 rounded-[30px] border border-orange-100 bg-gradient-to-br from-white via-orange-50/70 to-cyan-50 p-6 shadow-lg shadow-orange-100/40">
                                <div class="flex flex-col gap-5 md:flex-row md:items-center md:justify-between">
                                    <div class="max-w-2xl">
                                        <p class="text-xs font-black uppercase tracking-[0.28em] text-orange-500">Booking Orientation</p>
                                        <h3 class="mt-2 text-2xl font-black text-slate-900">Hoàn thiện hồ sơ để buổi tư vấn chính xác hơn</h3>
                                        <p class="mt-3 text-sm font-medium leading-7 text-slate-600">Thông tin trường học, mục tiêu và DISC giúp hệ thống gợi ý nội dung định hướng phù hợp với năng lực, tính cách và kế hoạch phát triển của bạn.</p>
                                    </div>
                                    <Button variant="outline" class="!rounded-2xl border-blue-200 bg-white px-6 py-3 font-black text-blue-700 shadow-sm hover:bg-blue-50" @click="openEditModal">
                                        Cập nhật ngay
                                    </Button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div v-if="showEditModal" class="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/55 p-4 backdrop-blur-md">
            <div class="flex max-h-[92vh] w-full max-w-2xl flex-col overflow-hidden rounded-[32px] border border-white/70 bg-white shadow-2xl shadow-slate-900/20">
                <div class="relative overflow-hidden border-b border-blue-100 px-6 py-5 sm:px-8">
                    <div class="absolute inset-0 bg-gradient-to-r from-cyan-50 via-white to-orange-50"></div>
                    <div class="relative flex items-start justify-between gap-4">
                        <div>
                            <p class="text-xs font-black uppercase tracking-[0.28em] text-blue-500">Profile Update</p>
                            <h3 class="mt-2 text-2xl font-black text-slate-900">Cập nhật hồ sơ học viên</h3>
                            <p class="mt-1 text-sm font-medium text-slate-500">Giữ thông tin chính xác để nhận định hướng phù hợp hơn.</p>
                        </div>
                        <button @click="showEditModal = false" class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-white text-slate-400 shadow-sm transition hover:bg-red-50 hover:text-red-500">×</button>
                    </div>
                </div>
                
                <div class="space-y-5 overflow-y-auto p-6 sm:p-8">
                    <div class="flex flex-col items-center rounded-[28px] border border-blue-100 bg-gradient-to-br from-blue-50 to-cyan-50 p-6">
                        <div class="relative w-fit">
                            <div class="relative h-28 w-28 cursor-pointer overflow-hidden rounded-full border-4 border-white bg-white shadow-xl group">
                                <img :src="previewAvatarUrl" class="h-full w-full object-cover" />
                                <label class="absolute inset-0 flex cursor-pointer flex-col items-center justify-center bg-slate-950/55 text-white opacity-0 transition-opacity group-hover:opacity-100">
                                    <span class="text-xs font-black uppercase tracking-wider">Tải ảnh</span>
                                    <input type="file" accept="image/*" class="hidden" @change="handleUpload" :disabled="uploading">
                                </label>
                            </div>
                            
                            <button 
                                v-if="editForm.avatar" 
                                @click="removeAvatar" 
                                type="button"
                                title="Xóa ảnh" 
                                class="absolute right-0 top-0 z-10 flex h-8 w-8 items-center justify-center rounded-full border border-red-100 bg-white text-red-500 shadow-md transition hover:scale-110 hover:bg-red-50"
                            >
                                ×
                            </button>
                        </div>

                        <p v-if="uploading" class="mt-3 animate-pulse text-xs font-bold text-blue-600">Đang tải ảnh lên...</p>
                        <p v-else class="mt-3 text-xs font-bold uppercase tracking-wider text-slate-400">Click vào ảnh để thay đổi</p>
                    </div>

                    <div>
                        <label class="mb-2 block text-sm font-black text-slate-700">Họ và tên <span class="text-red-500">*</span></label>
                        <input v-model="editForm.fullName" @input="validateField('fullName')" :class="{'border-red-500 focus:border-red-500 ring-red-100': errors.fullName}" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 font-semibold text-slate-800 outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50" placeholder="Nhập họ và tên của bạn...">
                        <p v-if="errors.fullName" class="mt-1 text-xs font-semibold text-red-500">{{ errors.fullName }}</p>
                    </div>

                    <div class="grid gap-4 sm:grid-cols-2">
                        <div>
                            <label class="mb-2 block text-sm font-black text-slate-700">Số điện thoại <span class="text-red-500">*</span></label>
                            <input 
                                v-model="editForm.phone" 
                                @input="validateField('phone')"
                                :class="{'border-red-500 focus:border-red-500 ring-red-100 focus:ring-red-50': errors.phone}" 
                                class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 font-semibold text-slate-800 outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50" 
                                placeholder="09xxx..."
                            >
                            <p v-if="errors.phone" class="mt-1 text-xs font-semibold text-red-500">{{ errors.phone }}</p>
                        </div>
                        
                        <div>
                            <label class="mb-2 block text-sm font-black text-slate-700">Ngày sinh <span class="text-red-500">*</span></label>
                            <el-date-picker
                                v-model="editForm.dateOfBirth"
                                type="date"
                                placeholder="Chọn ngày sinh..."
                                format="DD/MM/YYYY"
                                value-format="YYYY-MM-DD"
                                @change="validateField('dateOfBirth')"
                                style="width: 100%;"
                                class="!h-[50px] !rounded-2xl custom-datepicker"
                                :class="{'!border-red-500': errors.dateOfBirth}"
                            />
                            <p v-if="errors.dateOfBirth" class="mt-1 text-xs font-semibold text-red-500">{{ errors.dateOfBirth }}</p>
                        </div>
                       
                        <div>
                            <label class="mb-2 block text-sm font-black text-slate-700">Trường học / Nơi công tác</label>
                            <input v-model="editForm.schoolName" @input="validateField('schoolName')" :class="{'border-red-500 focus:border-red-500 ring-red-100': errors.schoolName}" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 font-semibold text-slate-800 outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50" placeholder="VD: Đại học Quốc Gia...">
                            <p v-if="errors.schoolName" class="mt-1 text-xs font-semibold text-red-500">{{ errors.schoolName }}</p>
                        </div>
                        
                        <div>
                            <label class="mb-2 block text-sm font-black text-slate-700">Mục tiêu cá nhân</label>
                            <input v-model="editForm.targetType" @input="validateField('targetType')" :class="{'border-red-500 focus:border-red-500 ring-red-100': errors.targetType}" class="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 font-semibold text-slate-800 outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-50" placeholder="VD: Định hướng nghề nghiệp, chọn ngành...">
                            <p v-if="errors.targetType" class="mt-1 text-xs font-semibold text-red-500">{{ errors.targetType }}</p>
                        </div>
                    </div>
                </div>

                <div class="flex justify-end gap-3 border-t border-slate-100 bg-slate-50 px-6 py-5 sm:px-8">
                    <Button variant="outline" @click="showEditModal = false" class="!rounded-2xl px-5 font-bold">Hủy</Button>
                    <Button @click="handleUpdate" :loading="submitting" class="!rounded-2xl bg-blue-600 px-6 font-black text-white shadow-lg shadow-blue-200 hover:bg-blue-700">Lưu thay đổi</Button>
                </div>
            </div>
        </div>
    </div>
</template>