<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Save, UploadCloud, Users, Calendar, Link as IconLink, Download, ArrowLeft, Ban, Lock } from 'lucide-vue-next';

// 👇 IMPORT STORE
import { useWorkshopStore, type WorkshopRules } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';

const route = useRoute();
const router = useRouter();
const workshopId = Number(route.params.id);

const store = useWorkshopStore();
const { currentWorkshop: workshop, loading } = storeToRefs(store);

// Form Model (Local)
const infoForm = reactive({ startDate: '', price: 0 });
const rulesForm = reactive<WorkshopRules>({
    zaloGroupLink: '',
    maxParticipants: 50,
    targetStudentGrades: [],
    conversionCtaLink: ''
});

const gradeOptions = [10, 11, 12];

// --- COMPUTED ---
const isEditable = computed(() => workshop.value?.status?.toUpperCase() === 'DRAFT');
const canPublish = computed(() => !!infoForm.startDate && infoForm.price !== null && infoForm.price !== undefined);

// --- VALIDATE DATE ---
const disabledDate = (time: Date) => {
    return time.getTime() < Date.now() - 8.64e7;
};

// --- ACTIONS ---
const fetchDetail = async () => {
    if (!workshopId || isNaN(workshopId)) return ElMessage.error("Đường dẫn không hợp lệ");
    await store.fetchWorkshopDetail(workshopId);

    if (workshop.value) {
        infoForm.startDate = workshop.value.startDate || '';
        infoForm.price = workshop.value.price || 0;
        if (workshop.value.workshopRules) {
            rulesForm.zaloGroupLink = workshop.value.workshopRules.zaloGroupLink || '';
            rulesForm.maxParticipants = workshop.value.workshopRules.maxParticipants || 50;
            rulesForm.targetStudentGrades = workshop.value.workshopRules.targetStudentGrades || [];
            rulesForm.conversionCtaLink = workshop.value.workshopRules.conversionCtaLink || '';
        }
    }
};

const handleBack = () => router.back();

const saveInfo = async () => {
    if (new Date(infoForm.startDate).getTime() < Date.now() - 8.64e7) {
        ElMessage.error("Ngày bắt đầu không được ở trong quá khứ!");
        return;
    }
    const success = await store.updateWorkshopInfo(workshopId, {
        startDate: infoForm.startDate,
        price: infoForm.price
    });
    if (success) fetchDetail();
};

const saveRules = async () => {
    const success = await store.updateRules(workshopId, rulesForm);
    if (success) fetchDetail();
};

const handlePublish = async () => {
    if (!canPublish.value) {
        ElMessage.warning("Vui lòng nhập Ngày bắt đầu và Giá vé trước khi Publish!");
        return;
    }
    try {
        await ElMessageBox.confirm(
            'Sau khi mở đăng ký, bạn sẽ KHÔNG THỂ CHỈNH SỬA thông tin Workshop nữa. Bạn có chắc chắn?',
            'Xác nhận Mở Đăng Ký',
            { confirmButtonText: 'Mở ngay (Khóa chỉnh sửa)', cancelButtonText: 'Hủy', type: 'warning' }
        );
        await store.publishWorkshop(workshopId);
    } catch { }
};

// 👇 [ĐÃ SỬA] Bắt buộc nhập lý do khi hủy
const handleCancel = async () => {
    try {
        const { value } = await ElMessageBox.prompt('Vui lòng nhập lý do hủy Workshop này', 'Xác nhận Hủy', {
            confirmButtonText: 'Xác nhận Hủy',
            cancelButtonText: 'Quay lại',
            inputType: 'textarea',
            inputPlaceholder: 'Nhập lý do chi tiết...',
            inputPattern: /\S+/, // Regex bắt buộc có ký tự (không được rỗng)
            inputErrorMessage: 'Lý do không được để trống'
        });

        // Gọi Store với lý do
        const success = await store.cancelWorkshop(workshopId, value);

        if (success) {
            router.push({ name: 'admin-workshop-proposals' });
        }
    } catch (e) {
        // User bấm cancel hoặc đóng dialog
    }
};

const handleExport = () => {
    store.exportRegistrations(workshopId);
};

onMounted(fetchDetail);
</script>

<template>
    <div class="p-6 bg-gray-50 min-h-screen" v-loading="loading">
        <div class="flex justify-between items-start mb-6" v-if="workshop">

            <div class="flex items-center gap-4">
                <button @click="handleBack"
                    class="p-2 rounded-full hover:bg-white hover:shadow transition text-gray-600">
                    <ArrowLeft class="w-6 h-6" />
                </button>

                <div>
                    <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                        {{ workshop.title }}
                        <Lock v-if="!isEditable" class="w-5 h-5 text-gray-400" />
                    </h1>
                    <div class="flex gap-3 mt-2">
                        <el-tag
                            :type="workshop.status === 'open' ? 'success' : (workshop.status === 'cancelled' ? 'danger' : 'info')"
                            effect="dark">
                            {{ workshop.status?.toUpperCase() }}
                        </el-tag>
                        <span class="text-gray-500 text-sm mt-1">ID: #{{ workshop.id }}</span>
                    </div>
                </div>
            </div>

            <div class="flex gap-3">
                <button @click="handleExport"
                    class="flex items-center gap-2 px-4 py-2 bg-white border border-gray-300 rounded hover:bg-gray-50 transition">
                    <Download class="w-4 h-4" /> Xuất DS
                </button>

                <button v-if="workshop.status !== 'cancelled'" @click="handleCancel"
                    class="flex items-center gap-2 px-4 py-2 bg-red-50 text-red-600 border border-red-100 rounded hover:bg-red-100 transition font-medium">
                    <Ban class="w-4 h-4" /> Hủy Workshop
                </button>

                <button v-if="isEditable" @click="handlePublish" :disabled="!canPublish" :class="[
                    'flex items-center gap-2 px-6 py-2 rounded text-white font-bold shadow-lg transition',
                    canPublish ? 'bg-green-600 hover:bg-green-700 shadow-green-200 cursor-pointer' : 'bg-gray-400 cursor-not-allowed shadow-none opacity-70'
                ]" :title="!canPublish ? 'Vui lòng nhập Ngày bắt đầu trước khi mở đăng ký' : ''">
                    <UploadCloud class="w-4 h-4" /> MỞ ĐĂNG KÝ
                </button>
            </div>
        </div>

        <div v-if="!isEditable && workshop" class="mb-6 p-4 rounded-lg flex items-center gap-3 border"
            :class="workshop.status === 'cancelled' ? 'bg-red-50 border-red-100 text-red-700' : 'bg-blue-50 border-blue-100 text-blue-700'">
            <Lock class="w-5 h-5" />
            <span class="font-medium">
                Workshop đang ở trạng thái <b>{{ workshop.status?.toUpperCase() }}</b>. Thông tin đã bị khóa và không
                thể chỉnh sửa.
            </span>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6" v-if="workshop">
            <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100 relative overflow-hidden">
                <div v-if="!isEditable" class="absolute inset-0 bg-gray-50/30 z-10 pointer-events-none"></div>

                <h3 class="font-bold text-lg mb-4 flex items-center gap-2 text-blue-600">
                    <Calendar class="w-5 h-5" /> Thông Tin Triển Khai
                </h3>

                <div v-if="isEditable && !canPublish"
                    class="mb-4 p-3 bg-yellow-50 text-yellow-700 text-sm rounded border border-yellow-100 flex gap-2">
                    ⚠️ Vui lòng cập nhật <b>Ngày bắt đầu</b> và <b>Giá vé</b> để có thể Mở đăng ký.
                </div>

                <div class="space-y-4">
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Ngày bắt đầu <span
                                class="text-red-500">*</span></label>
                        <el-date-picker v-model="infoForm.startDate" type="datetime" placeholder="Chọn ngày giờ"
                            class="!w-full" size="large" format="DD/MM/YYYY HH:mm" :disabled="!isEditable"
                            :disabled-date="disabledDate" />
                    </div>
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Giá vé tham dự (VNĐ)</label>
                        <el-input-number v-model="infoForm.price" :min="0" :step="50000" class="!w-full" size="large"
                            :disabled="!isEditable" />
                    </div>

                    <button v-if="isEditable" @click="saveInfo"
                        class="mt-2 w-full py-2 bg-blue-50 text-blue-600 font-bold rounded hover:bg-blue-100 transition flex justify-center gap-2">
                        <Save class="w-4 h-4" /> Lưu Thông Tin
                    </button>
                </div>
            </div>

            <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100 relative overflow-hidden">
                <div v-if="!isEditable" class="absolute inset-0 bg-gray-50/30 z-10 pointer-events-none"></div>

                <h3 class="font-bold text-lg mb-4 flex items-center gap-2 text-purple-600">
                    <Users class="w-5 h-5" /> Cấu Hình Phễu (Rules)
                </h3>
                <div class="space-y-4">
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Link nhóm Zalo (Giữ chân)</label>
                        <el-input v-model="rulesForm.zaloGroupLink" placeholder="https://zalo.me/g/..." size="large"
                            :disabled="!isEditable">
                            <template #prefix>
                                <IconLink class="w-4 h-4" />
                            </template>
                        </el-input>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">Max Participants</label>
                            <el-input-number v-model="rulesForm.maxParticipants" :min="1" class="!w-full" size="large"
                                :disabled="!isEditable" />
                        </div>
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-1">Khối lớp mục tiêu</label>
                            <el-select v-model="rulesForm.targetStudentGrades" multiple placeholder="Chọn khối"
                                size="large" class="!w-full" :disabled="!isEditable">
                                <el-option v-for="g in gradeOptions" :key="g" :label="'Lớp ' + g" :value="g" />
                            </el-select>
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-1">Link chuyển đổi (CTA)</label>
                        <el-input v-model="rulesForm.conversionCtaLink" placeholder="Link bán hàng cuối phễu..."
                            size="large" :disabled="!isEditable" />
                    </div>

                    <button v-if="isEditable" @click="saveRules"
                        class="mt-2 w-full py-2 bg-purple-50 text-purple-600 font-bold rounded hover:bg-purple-100 transition flex justify-center gap-2">
                        <Save class="w-4 h-4" /> Lưu Quy Tắc
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>