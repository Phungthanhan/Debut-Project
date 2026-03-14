<script setup lang="ts">
import { ref, reactive, watch, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useWorkshopStore, type WorkshopProposal } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';
import { Clock, Video, Link as LinkIcon, FileText, BookOpen, Image as ImageIcon } from 'lucide-vue-next';
const store = useWorkshopStore();
const { feedbackForms } = storeToRefs(store);

const props = defineProps<{ modelValue: boolean; proposal: WorkshopProposal }>();
const emit = defineEmits(['update:modelValue', 'success']);

// 1. Form nhập liệu (Chỉ còn các trường Nội dung/Hình ảnh/Tài liệu)
const form = reactive({
    contentDetail: '',
    thumbnailUrl: '',
    materialsUrl: '',
    feedbackFormId: null as number | null,
});

// 2. State lưu lịch học do Admin cài đặt (Chỉ để hiển thị)
const adminSchedule = reactive({
    startDate: '',
    duration: 0,
    meetingUrl: '',
    isConfirmed: false
});

const loading = ref(false);

onMounted(() => {
    store.fetchActiveFeedbackForms();
});

const workshopFeedbackForms = computed(() => {
    return feedbackForms.value.filter((f: any) => f.appliesTo === 'WORKSHOP' && f.isActive);
});

// 🛠️ HÀM NẠP DỮ LIỆU TỪ PROPOSAL
watch(() => props.proposal, (newVal) => {
    if (newVal) {
        // Nạp dữ liệu form nhập
        form.contentDetail = newVal.outline || '';
        form.thumbnailUrl = newVal.thumbnailUrl || '';
        form.materialsUrl = newVal.materialsUrl || '';
        form.feedbackFormId = newVal.feedbackFormId || null;

        // Nạp dữ liệu thời gian (Do admin trả về từ DTO)
        adminSchedule.startDate = newVal.startDate || '';
        adminSchedule.meetingUrl = newVal.meetingUrl || '';
        adminSchedule.isConfirmed = !!newVal.isInstructorConfirmed;

        // Nạp thời lượng (Backend đã trả sẵn duration từ DTO ở phiên bản trước)
        if (newVal.duration) {
            adminSchedule.duration = newVal.duration;
        } else {
            adminSchedule.duration = 0;
        }
    }
}, { immediate: true });

const handleClose = () => emit('update:modelValue', false);

// 🛠️ XỬ LÝ LƯU NỘI DUNG (KHÔNG GỬI THỜI GIAN LÊN)
const handleSubmit = async () => {
    if (!form.feedbackFormId) return ElMessage.warning("Vui lòng chọn Form đánh giá");

    loading.value = true;
    try {
        const payload = {
            contentDetail: form.contentDetail,
            thumbnailUrl: form.thumbnailUrl,
            materialsUrl: form.materialsUrl,
            feedbackFormId: form.feedbackFormId,
        };

        await store.updateContent(props.proposal.id, payload);
        ElMessage.success("Cập nhật nội dung thành công!");
        emit('success');
        handleClose();
    } catch (e) {
        ElMessage.error("Lỗi cập nhật nội dung.");
    } finally {
        loading.value = false;
    }
};

// 🛠️ XỬ LÝ XÁC NHẬN LỊCH DẠY
const handleConfirmSchedule = async () => {
    loading.value = true;
    try {
        await store.confirmSchedule(props.proposal.id);
        ElMessage.success("Đã xác nhận lịch dạy thành công!");
        adminSchedule.isConfirmed = true; // Cập nhật local state ngay lập tức
        emit('success');
    } catch (e) {
        ElMessage.error("Lỗi khi xác nhận lịch dạy.");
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
        width="800px" top="5vh" destroy-on-close>
        <div class="space-y-6 py-2" v-loading="loading">

            <div class="bg-blue-50 p-5 rounded-xl border border-blue-100 shadow-sm relative overflow-hidden">
               <div class="flex justify-between items-center mb-4">
                    <h4 class="font-bold text-blue-700 flex items-center gap-2">
                        <Clock class="w-5 h-5" /> Thông tin Lịch trình (Admin sắp xếp)
                    </h4>

                    <el-button v-permission="'WORKSHOP_CREATE'" v-if="adminSchedule.startDate && !adminSchedule.isConfirmed" type="success" size="small"
                        @click="handleConfirmSchedule">
                        Xác Nhận Lịch Dạy
                    </el-button>

                    <el-tag v-else-if="adminSchedule.isConfirmed" type="success" effect="dark" size="small">
                        Đã xác nhận lịch dạy
                    </el-tag>
                </div>

                <div v-if="adminSchedule.startDate" class="grid grid-cols-2 gap-4 text-sm text-gray-700">
                    <div>
                        <span class="block text-xs font-bold text-gray-500 mb-1">Thời gian bắt đầu dự kiến:</span>
                        <div class="font-medium bg-white p-2 rounded border border-blue-100">
                            {{ new Date(adminSchedule.startDate).toLocaleString('vi-VN') }}
                        </div>
                    </div>
                    <div>
                        <span class="block text-xs font-bold text-gray-500 mb-1">Thời lượng:</span>
                        <div class="font-medium bg-white p-2 rounded border border-blue-100">
                            {{ adminSchedule.duration }} tiếng
                        </div>
                    </div>
                    <div class="col-span-2">
                        <span class="block text-xs font-bold text-gray-500 mb-1">Link Meeting:</span>
                        <div
                            class="font-medium bg-white p-2 rounded border border-blue-100 flex items-center gap-2 break-all">
                            <Video class="w-4 h-4 text-blue-400 shrink-0" />
                            {{ adminSchedule.meetingUrl || 'Chưa cập nhật' }}
                        </div>
                    </div>
                </div>

                <div v-else class="text-sm text-gray-500 italic text-center py-4">
                    Admin chưa xếp lịch cho Workshop này. Bạn hãy kiên nhẫn chờ đợi.
                </div>
            </div>

            <div class="grid grid-cols-2 gap-6">
                <div class="space-y-4">
                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1 flex items-center gap-1">
                            <ImageIcon class="w-4 h-4" /> Link Ảnh bìa
                        </label>
                        <el-input v-model="form.thumbnailUrl" placeholder="Dán link ảnh (VD: https://imgur.com/...)"
                            clearable class="mb-3" />

                        <div v-if="form.thumbnailUrl"
                            class="relative w-full h-32 rounded-lg overflow-hidden border shadow-sm group bg-gray-100">
                            <img :src="form.thumbnailUrl" class="w-full h-full object-cover"
                                @error="handleImageError" />
                            <div
                                class="absolute inset-0 bg-black/40 flex items-start justify-end p-2 opacity-0 group-hover:opacity-100 transition">
                                <el-button type="danger" size="small" circle plain
                                    @click="form.thumbnailUrl = ''">✕</el-button>
                            </div>
                        </div>
                        <div v-else
                            class="w-full h-32 border-2 border-dashed border-gray-300 rounded-lg flex flex-col items-center justify-center text-gray-400 bg-gray-50 transition">
                            <ImageIcon class="w-6 h-6 mb-1 opacity-50" />
                            <span class="text-xs">Chưa có ảnh minh họa</span>
                        </div>

                        <p class="text-xs text-gray-500 mt-2 flex items-center gap-1">
                            Lưu ý: Nên up link ảnh Canva để có chất lượng tốt nhất.
                        </p>
                    </div>
                </div>
                <div class="space-y-4">
                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1 flex items-center gap-1">
                            <LinkIcon class="w-4 h-4" /> Link Tài Liệu
                        </label>
                        <el-input v-model="form.materialsUrl" placeholder="Link Google Drive..." />
                    </div>
                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1 flex items-center gap-1">
                            <FileText class="w-4 h-4 text-indigo-500" /> Form Đánh Giá *
                        </label>
                        <el-select v-model="form.feedbackFormId" placeholder="Chọn form" class="w-full">
                            <el-option v-for="f in workshopFeedbackForms" :key="f.id" :label="f.name" :value="f.id" />
                        </el-select>
                    </div>
                </div>
            </div>

            <div>
                <label class="block text-sm font-bold text-gray-700 mb-1 flex items-center gap-1">
                    <BookOpen class="w-4 h-4 text-emerald-500" /> Nội dung chi tiết
                </label>
                <el-input v-model="form.contentDetail" type="textarea" :rows="6" placeholder="Mô tả giáo trình..." />
            </div>
        </div>

        <template #footer>
            <div class="flex justify-end gap-3 border-t pt-4">
                <el-button @click="handleClose">Đóng</el-button>
                <el-button v-permission="'WORKSHOP_CREATE'" type="primary" :loading="loading" @click="handleSubmit" class="px-8">Lưu Nội Dung</el-button>
            </div>
        </template>
    </el-dialog>
</template>