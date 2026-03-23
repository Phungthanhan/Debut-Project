<script setup lang="ts">
import { ref, reactive, onMounted, watch, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, AlertTriangle, Clock, Video, Link as LinkIcon, BookOpen, Calendar, Image as ImageIcon, Info } from 'lucide-vue-next';import { useWorkshopStore } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';

const store = useWorkshopStore();
const { feedbackForms } = storeToRefs(store);

const props = defineProps(['modelValue', 'proposal']);
const emit = defineEmits(['update:modelValue', 'success']);

// 1. Form Model cho thông tin Giảng viên nhập
const form = reactive({
    topic: '',
    description: '',
    thumbnailUrl: '',
    materialsUrl: '',
    contentDetail: '',
    feedbackFormId: null as number | null,
});

// 2. State hiển thị Lịch do Admin xếp (Chỉ đọc)
const adminSchedule = reactive({
    startDate: '',
    duration: 0,
    meetingUrl: '',
    isConfirmed: false
});

const loading = ref(false);
const uploadLoading = ref(false);
const isEditMode = ref(false);

// 🛠️ HÀM TÍNH TOÁN NGÀY KẾT THÚC ĐỂ HIỂN THỊ
const calculateEndString = (startStr: string, durationHours: number) => {
    if (!startStr || !durationHours) return null;
    const date = new Date(startStr.replace('T', ' '));
    if (isNaN(date.getTime())) return null;
    const endDate = new Date(date.getTime() + (durationHours * 60 * 60 * 1000));
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${endDate.getFullYear()}-${pad(endDate.getMonth() + 1)}-${pad(endDate.getDate())}T${pad(endDate.getHours())}:${pad(endDate.getMinutes())}:${pad(endDate.getSeconds())}`;
};

const calculatedEndTimeDisplay = computed(() => {
    const endStr = calculateEndString(adminSchedule.startDate, adminSchedule.duration);
    if (!endStr) return '...';
    return new Date(endStr.replace('T', ' ')).toLocaleString('vi-VN');
});

const isReadOnly = computed(() => {
    if (!props.proposal) return false;
    const status = props.proposal.status ? props.proposal.status.toLowerCase() : '';
    return status !== 'draft' && status !== 'rejected';
});

const rejectionReason = computed(() => {
    if (props.proposal && props.proposal.status?.toLowerCase() === 'rejected') {
        return props.proposal.rejectionReason;
    }
    return null;
});

const workshopFeedbackForms = computed(() => {
    return feedbackForms.value.filter((f: any) => f.appliesTo === 'WORKSHOP' && f.isActive);
});

const resetForm = () => {
    form.topic = ''; form.description = ''; form.thumbnailUrl = ''; form.materialsUrl = '';
    form.contentDetail = ''; form.feedbackFormId = null;
    adminSchedule.startDate = ''; adminSchedule.duration = 0; adminSchedule.meetingUrl = ''; adminSchedule.isConfirmed = false;
    isEditMode.value = false;
};

onMounted(() => {
    store.fetchActiveFeedbackForms();
});

// NẠP DỮ LIỆU KHI MỞ MODAL
watch(() => props.modelValue, (val) => {
    if (val && props.proposal) {
        isEditMode.value = true;
        // Nạp data form
        form.topic = props.proposal.topic || '';
        form.description = props.proposal.description || '';
        form.thumbnailUrl = props.proposal.thumbnailUrl || '';
        form.materialsUrl = props.proposal.materialsUrl || '';
        form.contentDetail = props.proposal.outline || '';
        form.feedbackFormId = props.proposal.feedbackFormId || props.proposal.feedbackForm?.id || null;

        // Nạp data lịch của Admin
        adminSchedule.startDate = props.proposal.startDate ? props.proposal.startDate.split('.')[0] : '';
        adminSchedule.meetingUrl = props.proposal.meetingUrl || '';
        adminSchedule.isConfirmed = !!props.proposal.isInstructorConfirmed;

        // Tính thời lượng
        if (props.proposal.startDate && props.proposal.endDate) {
            const s = new Date(props.proposal.startDate.replace('T', ' ')).getTime();
            const e = new Date(props.proposal.endDate.replace('T', ' ')).getTime();
            if (!isNaN(s) && !isNaN(e)) {
                const diff = (e - s) / 3600000;
                adminSchedule.duration = Math.round(diff * 10) / 10;
            }
        } else {
            adminSchedule.duration = 0;
        }
    } else {
        resetForm();
    }
});

const handleClose = () => emit('update:modelValue', false);

// Hàm xử lý xác nhận lịch dạy
const handleConfirmSchedule = async () => {
    loading.value = true;
    try {
        await store.confirmSchedule(props.proposal.id);
        ElMessage.success("Đã xác nhận lịch dạy thành công!");
        adminSchedule.isConfirmed = true; // Cập nhật local state
        emit('success');
    } catch (e) {
        ElMessage.error("Lỗi khi xác nhận lịch.");
    } finally {
        loading.value = false;
    }
};

const getPayload = () => {
    return { ...form }; // Chỉ gửi data form, KHÔNG gửi ngày giờ lên Backend
};

const handleCreate = async () => {
    if (!form.topic || !form.description) return ElMessage.warning("Vui lòng nhập chủ đề và mô tả");
    if (!form.feedbackFormId) return ElMessage.warning("Vui lòng chọn Form đánh giá");

    loading.value = true;
    const success = await store.createProposal(getPayload());
    loading.value = false;
    if (success) { emit('success'); handleClose(); }
};

const handleUpdateDraft = async () => {
    loading.value = true;
    const success = await store.updateProposal(props.proposal.id, getPayload());
    loading.value = false;
    if (success) { emit('success'); handleClose(); }
};

const handleSubmit = async () => {
    if (!form.feedbackFormId) return ElMessage.warning("Vui lòng chọn Form Đánh Giá trước khi gửi!");
    if (!form.topic || !form.description) return ElMessage.warning("Vui lòng nhập đủ chủ đề và mô tả");

    try {
        await ElMessageBox.confirm('Gửi duyệt đề xuất này? Bạn sẽ không thể chỉnh sửa trong lúc chờ duyệt.', 'Xác nhận', { confirmButtonText: 'Gửi Duyệt', type: 'info' });

        loading.value = true;
        const updateSuccess = await store.updateProposal(props.proposal.id, getPayload());

        if (!updateSuccess) {
            loading.value = false;
            return;
        }

        const submitSuccess = await store.submitProposal(props.proposal.id);
        loading.value = false;

        if (submitSuccess) {
            emit('success');
            handleClose();
        }
    } catch (e) {
        loading.value = false;
    }
};
</script>

<template>
    <el-dialog :model-value="modelValue" @update:model-value="handleClose"
        :title="isReadOnly ? 'Chi Tiết Đề Xuất' : (isEditMode ? 'Cập nhật Đề Xuất' : 'Tạo Đề Xuất Mới')" width="850px"
        top="5vh" destroy-on-close>

        <div class="space-y-5 py-2" v-loading="loading">

            <div v-if="rejectionReason" class="bg-red-50 border border-red-200 rounded-lg p-4 flex items-start gap-3">
                <AlertTriangle class="w-5 h-5 text-red-600 shrink-0 mt-0.5" />
                <div>
                    <h4 class="font-bold text-red-700 text-sm mb-1">Đề xuất này đã bị từ chối</h4>
                    <p class="text-sm text-red-600">{{ rejectionReason }}</p>
                </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div class="space-y-4">
                    <div>
                        <label class="block text-sm font-bold mb-1 text-gray-700">Chủ đề Workshop <span
                                class="text-red-500">*</span></label>
                        <el-input v-model="form.topic" placeholder="VD: Nhập môn AI..." :disabled="isReadOnly" />
                    </div>

                    <div>
                        <label class="block text-sm font-bold mb-1 text-gray-700">Mô tả ngắn <span
                                class="text-red-500">*</span></label>
                        <el-input v-model="form.description" type="textarea" :rows="4"
                            placeholder="Mô tả mục tiêu, đối tượng..." :disabled="isReadOnly" />
                    </div>

                    <div>
                        <label class="block text-sm font-bold mb-1 text-gray-700">Form Đánh Giá <span
                                class="text-red-500">*</span></label>
                        <el-select v-model="form.feedbackFormId" placeholder="Chọn form đánh giá" class="w-full"
                            :disabled="isReadOnly">
                            <el-option v-for="f in workshopFeedbackForms" :key="f.id" :label="f.name" :value="f.id" />
                        </el-select>
                    </div>
                </div>

                <div class="space-y-4">
                    <div class="bg-blue-50 p-4 rounded-xl border border-blue-100 space-y-3 relative overflow-hidden">
                        <div class="flex justify-between items-center mb-1">
                            <h4 class="font-bold text-blue-700 flex items-center gap-2 text-sm">
                                <Clock class="w-4 h-4" /> Lịch Trình (Admin sắp xếp)
                            </h4>

                            <el-button v-if="adminSchedule.startDate && !adminSchedule.isConfirmed" type="success"
                                size="small" @click="handleConfirmSchedule">
                                Xác Nhận Lịch Dạy
                            </el-button>

                            <el-tag v-else-if="adminSchedule.isConfirmed" type="success" effect="dark" size="small">
                                Đã xác nhận
                            </el-tag>
                        </div>

                        <div v-if="adminSchedule.startDate" class="space-y-3">
                            <div class="grid grid-cols-2 gap-3 text-sm text-gray-700">
                                <div>
                                    <span class="block text-xs font-bold text-gray-500 mb-1">Bắt đầu:</span>
                                    <div class="font-medium bg-white p-2 rounded border border-blue-100">
                                        {{ new Date(adminSchedule.startDate.replace('T', ' ')).toLocaleString('vi-VN')
                                        }}
                                    </div>
                                </div>
                                <div>
                                    <span class="block text-xs font-bold text-gray-500 mb-1">Thời lượng:</span>
                                    <div class="font-medium bg-white p-2 rounded border border-blue-100">
                                        {{ adminSchedule.duration }} tiếng
                                    </div>
                                </div>
                            </div>

                            <div>
                                <span class="block text-xs font-bold text-gray-500 mb-1">Link Meeting:</span>
                                <div
                                    class="font-medium bg-white p-2 rounded border border-blue-100 flex items-center gap-2 break-all text-sm">
                                    <Video class="w-4 h-4 text-blue-400 shrink-0" />
                                    {{ adminSchedule.meetingUrl || 'Chưa cập nhật' }}
                                </div>
                            </div>
                        </div>

                        <div v-else class="text-sm text-gray-500 italic py-2">
                            Admin chưa xếp lịch cho Workshop này. Bạn chỉ cần gửi nội dung đề xuất.
                        </div>
                    </div>

                    <div>
                        <label class="block text-sm font-bold mb-1 text-gray-700 flex items-center gap-1">
                            <ImageIcon class="w-4 h-4" /> Link Ảnh bìa
                        </label>

                        <el-input v-model="form.thumbnailUrl" placeholder="Dán link ảnh (VD: https://imgur.com/...)"
                            :disabled="isReadOnly" class="mb-3" clearable />

                        <div v-if="form.thumbnailUrl"
                            class="relative w-full h-32 rounded-lg overflow-hidden border shadow-sm group bg-gray-100">
                            <img :src="form.thumbnailUrl" alt="Lỗi tải ảnh. Vui lòng kiểm tra lại link!"
                                class="w-full h-full object-cover text-xs text-center text-gray-400" />

                            <div v-if="!isReadOnly"
                                class="absolute inset-0 bg-black/40 flex items-start justify-end p-2 opacity-0 group-hover:opacity-100 transition">
                                <el-button type="danger" size="small" circle plain @click="form.thumbnailUrl = ''">
                                    ✕
                                </el-button>
                            </div>
                        </div>

                        <div v-else
                            class="w-full h-32 border-2 border-dashed border-gray-300 rounded-lg flex flex-col items-center justify-center text-gray-400 bg-gray-50 transition">
                            <ImageIcon class="w-6 h-6 mb-1 opacity-50" />
                            <span class="text-xs">Chưa có ảnh minh họa</span>
                        </div>

                        <p class="text-xs text-gray-500 mt-2 flex items-center gap-1">
                            <Info class="w-3 h-3 inline-block" /> Lưu ý: Nên up link ảnh Canva để có chất lượng tốt
                            nhất.
                        </p>
                    </div>
                </div>
            </div>

            <div class="grid grid-cols-2 gap-5">
                <div class="col-span-2">
                    <label class="block text-sm font-bold mb-1 text-gray-700 flex items-center gap-1">
                        <LinkIcon class="w-4 h-4" /> Link Tài Liệu
                    </label>
                    <el-input v-model="form.materialsUrl" :disabled="isReadOnly" placeholder="Link drive tài liệu..." />
                </div>
                <div class="col-span-2">
                    <label class="block text-sm font-bold mb-1 text-gray-700 flex items-center gap-1">
                        <BookOpen class="w-4 h-4 text-emerald-500" /> Giáo trình chi tiết
                    </label>
                    <el-input v-model="form.contentDetail" type="textarea" :rows="6" :disabled="isReadOnly"
                        placeholder="Nội dung chi tiết..." />
                </div>
            </div>
        </div>

        <template #footer>
            <div class="flex justify-end gap-3 pt-4 border-t">
                <el-button @click="handleClose">{{ isReadOnly ? 'Đóng' : 'Hủy' }}</el-button>

                <template v-if="!isReadOnly">
                    <template v-if="!isEditMode">
                        <el-button v-permission="'WORKSHOP_CREATE'" type="primary" @click="handleCreate" :loading="loading">＋ Tạo Đề Xuất</el-button>
                    </template>
                    <template v-else>
                        <el-button v-permission="'WORKSHOP_CREATE'" @click="handleUpdateDraft" :loading="loading" plain type="primary">💾 Lưu Cập Nhật</el-button>
                        <el-button v-permission="'WORKSHOP_CREATE'" type="success" @click="handleSubmit" :loading="loading">🚀 Gửi Duyệt</el-button>
                    </template>
                </template>
            </div>
        </template>
    </el-dialog>
</template>

<style scoped>
.avatar-uploader .el-upload {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
    border-color: var(--el-color-primary);
}
</style>