<script setup lang="ts">
import { ref, reactive, watch, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useWorkshopStore, type WorkshopProposal } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';

const store = useWorkshopStore();
const { feedbackForms } = storeToRefs(store); // Lấy list form từ store

const props = defineProps<{ modelValue: boolean; proposal: WorkshopProposal }>();
const emit = defineEmits(['update:modelValue', 'success']);

const form = reactive({
    contentDetail: '',
    thumbnailUrl: '',
    materialsUrl: '',
    feedbackFormId: null as number | null // Thêm trường này
});
const loading = ref(false);

// 👇 [MỚI] Fetch feedback forms khi mount
onMounted(() => {
    store.fetchActiveFeedbackForms();
});

// 👇 [MỚI] Computed lọc form Workshop
const workshopFeedbackForms = computed(() => {
    return feedbackForms.value.filter((f: any) => f.appliesTo === 'WORKSHOP' && f.isActive);
});

watch(() => props.proposal, (newVal) => {
    if (newVal) {
        form.contentDetail = newVal.outline || '';
        form.thumbnailUrl = newVal.thumbnailUrl || '';
        form.materialsUrl = newVal.materialsUrl || '';
        form.feedbackFormId = newVal.feedbackFormId || null; // Map giá trị cũ
    }
}, { immediate: true });

const handleClose = () => emit('update:modelValue', false);

const handleSubmit = async () => {
    loading.value = true;
    try {
        await store.updateContent(props.proposal.id, {
            contentDetail: form.contentDetail,
            thumbnailUrl: form.thumbnailUrl,
            materialsUrl: form.materialsUrl,
            feedbackFormId: form.feedbackFormId // Gửi kèm ID form
        });
        ElMessage.success("Cập nhật nội dung thành công!");
        emit('success');
        handleClose();
    } catch (e) {
        ElMessage.error("Lỗi cập nhật.");
    } finally {
        loading.value = false;
    }
};

const handleImageError = (e: Event) => {
    (e.target as HTMLImageElement).src = 'https://placehold.co/600x400?text=No+Image';
};
</script>

<template>
    <el-dialog :model-value="modelValue" @update:model-value="handleClose" title="Cập Nhật Nội Dung Workshop"
        width="700px">
        <div class="space-y-4 py-2" v-loading="loading">
            <div>
                <label class="block text-sm font-bold mb-1 text-gray-700">Ảnh Bìa (URL)</label>
                <el-input v-model="form.thumbnailUrl" placeholder="https://..." />

                <div v-if="form.thumbnailUrl" class="mt-2 h-32 w-full bg-gray-100 rounded-lg overflow-hidden border">
                    <img :src="form.thumbnailUrl" class="w-full h-full object-cover" alt="Preview"
                        @error="handleImageError" />
                </div>
            </div>

            <div class="grid grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-bold mb-1 text-gray-700">Link Tài Liệu</label>
                    <el-input v-model="form.materialsUrl" placeholder="https://drive.google.com..." />
                </div>

                <div>
                    <label class="block text-sm font-bold mb-1 text-gray-700">Form Đánh Giá</label>
                    <el-select v-model="form.feedbackFormId" placeholder="Chọn form đánh giá" class="w-full">
                        <el-option v-for="f in workshopFeedbackForms" :key="f.id" :label="f.name" :value="f.id" />
                    </el-select>
                </div>
            </div>

            <div>
                <label class="block text-sm font-bold mb-1 text-gray-700">Giáo trình / Nội dung chi tiết</label>
                <el-input v-model="form.contentDetail" type="textarea" :rows="8"
                    placeholder="Soạn thảo nội dung chi tiết buổi học tại đây..." />
            </div>
        </div>

        <template #footer>
            <div class="flex justify-end gap-2">
                <el-button @click="handleClose">Đóng</el-button>
                <el-button type="primary" :loading="loading" @click="handleSubmit">Lưu Thay Đổi</el-button>
            </div>
        </template>
    </el-dialog>
</template>