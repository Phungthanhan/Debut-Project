<script setup lang="ts">
import { ref, reactive, onMounted, watch, computed } from 'vue';
import { ElMessage, ElMessageBox, type UploadProps } from 'element-plus';
import { Plus, AlertTriangle } from 'lucide-vue-next'; // Thêm icon AlertTriangle

// IMPORT STORE
import { useWorkshopStore } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';

const store = useWorkshopStore();
const { feedbackForms } = storeToRefs(store);

const props = defineProps(['modelValue', 'proposal']);
const emit = defineEmits(['update:modelValue', 'success']);

const form = reactive({
    topic: '',
    description: '',
    thumbnailUrl: '',
    materialsUrl: '',
    contentDetail: '',
    feedbackFormId: null as number | null
});

const loading = ref(false);
const uploadLoading = ref(false);
const isEditMode = ref(false);

const isReadOnly = computed(() => {
    if (!props.proposal) return false;
    const status = props.proposal.status ? props.proposal.status.toLowerCase() : '';
    return status !== 'draft' && status !== 'rejected';
});

// Computed để lấy lý do từ chối an toàn
const rejectionReason = computed(() => {
    if (props.proposal && props.proposal.status?.toLowerCase() === 'rejected') {
        return props.proposal.rejectionReason;
    }
    return null;
});

const workshopFeedbackForms = computed(() => {
    return feedbackForms.value.filter((f: any) => f.appliesTo === 'WORKSHOP' && f.isActive);
});

// ... (Các hàm helper, watch, upload giữ nguyên như cũ) ...

const resetForm = () => {
    form.topic = ''; form.description = ''; form.thumbnailUrl = ''; form.materialsUrl = ''; form.contentDetail = ''; form.feedbackFormId = null;
    isEditMode.value = false;
};

onMounted(() => {
    store.fetchActiveFeedbackForms();
});

watch(() => props.modelValue, (val) => {
    if (val && props.proposal) {
        isEditMode.value = true;
        form.topic = props.proposal.topic;
        form.description = props.proposal.description;
        form.thumbnailUrl = props.proposal.thumbnailUrl;
        form.materialsUrl = props.proposal.materialsUrl;
        form.contentDetail = props.proposal.outline;
        form.feedbackFormId = props.proposal.feedbackFormId || props.proposal.feedbackForm?.id || null;
    } else {
        resetForm();
    }
});

const handleClose = () => emit('update:modelValue', false);

const handleAvatarUpload: UploadProps['beforeUpload'] = async (rawFile) => {
    if (isReadOnly.value) return false;
    if (rawFile.size / 1024 / 1024 > 2) { ElMessage.error('Ảnh không quá 2MB!'); return false; }
    uploadLoading.value = true;
    try {
        const url = await store.uploadImage(rawFile);
        form.thumbnailUrl = url;
        ElMessage.success('Upload ảnh thành công');
    } catch (e) { } finally { uploadLoading.value = false; }
    return false;
};

const handleCreate = async () => {
    if (!form.topic || !form.description) return ElMessage.warning("Vui lòng nhập chủ đề và mô tả");
    loading.value = true;
    const success = await store.createProposal(form);
    loading.value = false;
    if (success) { emit('success'); handleClose(); }
};

const handleUpdateDraft = async () => {
    loading.value = true;
    const success = await store.updateProposal(props.proposal.id, form);
    loading.value = false;
    if (success) { emit('success'); handleClose(); }
};

const handleSubmit = async () => {
    if (!form.feedbackFormId) return ElMessage.warning("Vui lòng chọn Form Đánh Giá trước khi gửi!");
    try {
        await ElMessageBox.confirm('Gửi duyệt đề xuất này? Bạn sẽ không thể chỉnh sửa trong lúc chờ duyệt.', 'Xác nhận', { confirmButtonText: 'Gửi Duyệt', type: 'info' });

        loading.value = true;
        const updateSuccess = await store.updateProposal(props.proposal.id, form);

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
        :title="isReadOnly ? 'Chi Tiết Đề Xuất' : (isEditMode ? 'Cập nhật Đề Xuất' : 'Tạo Đề Xuất Mới')" width="800px"
        top="5vh">

        <div class="space-y-5 py-2" v-loading="loading">

            <div v-if="rejectionReason" class="bg-red-50 border border-red-200 rounded-lg p-4 flex items-start gap-3">
                <AlertTriangle class="w-5 h-5 text-red-600 shrink-0 mt-0.5" />
                <div>
                    <h4 class="font-bold text-red-700 text-sm mb-1">Đề xuất này đã bị từ chối</h4>
                    <p class="text-sm text-red-600">{{ rejectionReason }}</p>
                </div>
            </div>

            <div>
                <label class="block text-sm font-bold mb-1 text-gray-700">Chủ đề Workshop <span
                        class="text-red-500">*</span></label>
                <el-input v-model="form.topic" placeholder="VD: Nhập môn AI..." size="large" :disabled="isReadOnly" />
            </div>

            <div class="grid grid-cols-2 gap-5">
                <div>
                    <label class="block text-sm font-bold mb-1 text-gray-700">Ảnh bìa (Thumbnail)</label>
                    <el-upload class="avatar-uploader" action="#" :show-file-list="false"
                        :before-upload="handleAvatarUpload" :disabled="isReadOnly">
                        <div v-if="form.thumbnailUrl" class="relative w-full h-32 rounded-lg overflow-hidden border">
                            <img :src="form.thumbnailUrl" class="w-full h-full object-cover" />
                            <div v-if="!isReadOnly"
                                class="absolute inset-0 bg-black/40 flex items-center justify-center opacity-0 hover:opacity-100 transition text-white text-xs">
                                Thay đổi</div>
                        </div>
                        <div v-else
                            class="w-full h-32 border-2 border-dashed border-gray-300 rounded-lg flex flex-col items-center justify-center text-gray-400 hover:border-blue-500 hover:text-blue-500 transition cursor-pointer bg-gray-50">
                            <Plus v-if="!uploadLoading" class="w-6 h-6 mb-1" />
                            <span v-if="!uploadLoading" class="text-xs">Tải ảnh lên</span>
                            <span v-else class="text-xs">Đang tải...</span>
                        </div>
                    </el-upload>
                </div>
                <div>
                    <label class="block text-sm font-bold mb-1 text-gray-700">Mô tả ngắn <span
                            class="text-red-500">*</span></label>
                    <el-input v-model="form.description" type="textarea" :rows="5"
                        placeholder="Mô tả mục tiêu, đối tượng..." :disabled="isReadOnly" />
                </div>
            </div>

            <div class="grid grid-cols-2 gap-5">
                <div>
                    <label class="block text-sm font-bold mb-1 text-gray-700">Form Đánh Giá (Feedback) <span
                            class="text-red-500">*</span></label>
                    <el-select v-model="form.feedbackFormId" placeholder="Chọn form đánh giá" class="w-full"
                        :disabled="isReadOnly">
                        <el-option v-for="f in workshopFeedbackForms" :key="f.id" :label="f.name" :value="f.id" />
                    </el-select>
                </div>

                <div>
                    <label class="block text-sm font-bold mb-1 text-gray-700">Link Tài Liệu</label>
                    <el-input v-model="form.materialsUrl" :disabled="isReadOnly" />
                </div>
            </div>

            <div>
                <label class="block text-sm font-bold mb-1 text-gray-700">Giáo trình chi tiết</label>
                <el-input v-model="form.contentDetail" type="textarea" :rows="6" :disabled="isReadOnly" />
            </div>
        </div>

        <template #footer>
            <div class="flex justify-end gap-3 pt-4 border-t">
                <el-button @click="handleClose">{{ isReadOnly ? 'Đóng' : 'Hủy' }}</el-button>

                <template v-if="!isReadOnly">
                    <template v-if="!isEditMode">
                        <el-button type="primary" @click="handleCreate" :loading="loading">＋ Tạo Đề Xuất</el-button>
                    </template>
                    <template v-else>
                        <el-button @click="handleUpdateDraft" :loading="loading" plain type="primary">💾 Lưu Cập
                            Nhật</el-button>
                        <el-button type="success" @click="handleSubmit" :loading="loading">🚀 Gửi Duyệt</el-button>
                    </template>
                </template>
            </div>
        </template>
    </el-dialog>
</template>