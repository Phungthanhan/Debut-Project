<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useWorkshopStore, type WorkshopProposal } from '@/modules/workshop_management/stores/workshop.store';
import { AlertTriangle, Clock, Video, Link as LinkIcon, BookOpen, Image as ImageIcon, Check, Info } from 'lucide-vue-next';

const store = useWorkshopStore();

const props = defineProps<{ modelValue: boolean; proposal: WorkshopProposal }>();
const emit = defineEmits(['update:modelValue', 'success']);

const form = reactive({
    contentDetail: '',
    thumbnailUrl: '',
    materialsUrl: '',
});

const formRef = ref();

const rules = reactive({
    contentDetail: [
        { max: 2000, message: "Nội dung chi tiết không được vượt quá 2000 ký tự!", trigger: "blur" },
        { pattern: /^[^<>]*$/, message: "Nội dung không được chứa ký tự < hoặc >", trigger: "blur" }
    ],
    materialsUrl: [{ max: 1000, message: "Link tài liệu không được quá 1000 ký tự!", trigger: "blur" }],
    thumbnailUrl: [{ max: 1000, message: "Link ảnh bìa không được quá 1000 ký tự!", trigger: "blur" }]
});

const adminSchedule = reactive({
    startDate: '',
    duration: 0,
    meetingUrl: '',
    isConfirmed: false
});

const loading = ref(false);

const sanitizeText = (text: string) => (text ? text.replace(/[<>]/g, '').trim() : "");

watch(() => props.proposal, (newVal) => {
    if (newVal) {
        form.contentDetail = newVal.outline || '';
        form.thumbnailUrl = newVal.thumbnailUrl || '';
        form.materialsUrl = newVal.materialsUrl || '';
        adminSchedule.startDate = newVal.startDate || '';
        adminSchedule.meetingUrl = newVal.meetingUrl || '';
        adminSchedule.isConfirmed = !!newVal.isInstructorConfirmed;
        adminSchedule.duration = newVal.duration || 0;
    }
}, { immediate: true });

const handleClose = () => emit('update:modelValue', false);

const handleSubmit = async () => {
    if (!formRef.value) return;

    const urlPattern = /^(https?:\/\/)?([\da-z\.-]+)\.([a-z\.]{2,6})([\/\w \.-]*)*\/?$/;
    if (form.thumbnailUrl && !urlPattern.test(form.thumbnailUrl)) return ElMessage.warning("Link ảnh bìa không đúng định dạng URL!");
    if (form.materialsUrl && !urlPattern.test(form.materialsUrl)) return ElMessage.warning("Link tài liệu không đúng định dạng URL!");

    await formRef.value.validate(async (valid: boolean) => {
        if (valid) {
            loading.value = true;
            try {
                const payload = {
                    contentDetail: sanitizeText(form.contentDetail),
                    thumbnailUrl: sanitizeText(form.thumbnailUrl),
                    materialsUrl: sanitizeText(form.materialsUrl),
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
        }
    });
};

const handleConfirmSchedule = async () => {
    loading.value = true;
    try {
        await store.confirmSchedule(props.proposal.id);
        ElMessage.success("Đã xác nhận lịch dạy thành công!");
        adminSchedule.isConfirmed = true;
        emit('success');
    } catch (e) {
        ElMessage.error("Lỗi khi xác nhận lịch dạy.");
    } finally {
        loading.value = false;
    }
};

const isReadOnly = computed(() => {
    if (!props.proposal) return false;
    const status = props.proposal.status?.toLowerCase() || '';
    return status !== 'draft' && status !== 'rejected';
});
</script>

<template>
    <el-dialog :model-value="modelValue" @update:model-value="handleClose" width="820px" top="5vh" destroy-on-close
        :show-close="false" class="content-modal">

        <!-- Header tuỳ chỉnh -->
        <template #header>
            <div class="flex items-center justify-between px-6 py-5 border-b border-gray-100">
                <div class="flex items-center gap-2.5">
                    <div class="p-2 bg-blue-100 rounded-lg text-blue-600">
                        <BookOpen class="w-5 h-5" />
                    </div>
                    <div>
                        <p class="text-lg font-bold text-gray-800 leading-tight">Cập Nhật Nội Dung Workshop</p>
                        <p class="text-xs text-gray-400 mt-0.5">Chỉnh sửa thông tin và xác nhận lịch dạy</p>
                    </div>
                </div>
                <button @click="handleClose"
                    class="p-1.5 rounded-lg hover:bg-gray-100 text-gray-400 transition">
                    <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                </button>
            </div>
        </template>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="px-6 py-5 space-y-5"
            v-loading="loading">

            <!-- Lịch trình Workshop -->
            <div class="rounded-xl border p-5 transition"
                :class="adminSchedule.isConfirmed ? 'bg-emerald-50/60 border-emerald-200' : 'bg-blue-50/60 border-blue-200'">

                <div class="flex justify-between items-start gap-3 mb-4">
                    <div class="flex items-center gap-2.5">
                        <div class="p-1.5 rounded-lg"
                            :class="adminSchedule.isConfirmed ? 'bg-emerald-100 text-emerald-600' : 'bg-blue-100 text-blue-600'">
                            <Clock class="w-5 h-5" />
                        </div>
                        <div>
                            <h4 class="font-bold text-sm"
                                :class="adminSchedule.isConfirmed ? 'text-emerald-700' : 'text-blue-700'">
                                Lịch trình Workshop
                            </h4>
                            <p class="text-xs text-gray-400">Do Admin sắp xếp</p>
                        </div>
                    </div>

                    <!-- Nút xác nhận lịch -->
                    <button v-permission="'WORKSHOP_CREATE'"
                        v-if="adminSchedule.startDate && !adminSchedule.isConfirmed"
                        @click="handleConfirmSchedule"
                        class="inline-flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-semibold text-white bg-emerald-500 hover:bg-emerald-600 shadow-sm shadow-emerald-100 transition shrink-0">
                        <Check class="w-4 h-4 shrink-0" />
                        Xác Nhận Lịch Dạy
                    </button>

                    <!-- Badge đã xác nhận -->
                    <span v-else-if="adminSchedule.isConfirmed"
                        class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-bold bg-emerald-100 text-emerald-700">
                        <svg class="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 20 20">
                            <path fill-rule="evenodd"
                                d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z"
                                clip-rule="evenodd" />
                        </svg>
                        Đã xác nhận lịch dạy
                    </span>
                </div>

                <!-- Có lịch -->
                <div v-if="adminSchedule.startDate" class="grid grid-cols-2 gap-3">
                    <div>
                        <p class="text-xs font-semibold text-gray-500 mb-1 uppercase tracking-wide">Thời gian bắt đầu</p>
                        <div class="flex items-center gap-2 bg-white px-3 py-2.5 rounded-lg border border-blue-100 text-sm font-medium text-gray-700">
                            <svg class="w-4 h-4 text-blue-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                            </svg>
                            {{ new Date(adminSchedule.startDate).toLocaleString('vi-VN') }}
                        </div>
                    </div>
                    <div>
                        <p class="text-xs font-semibold text-gray-500 mb-1 uppercase tracking-wide">Thời lượng</p>
                        <div class="flex items-center gap-2 bg-white px-3 py-2.5 rounded-lg border border-blue-100 text-sm font-medium text-gray-700">
                            <Clock class="w-4 h-4 text-blue-400 shrink-0" />
                            {{ adminSchedule.duration }} tiếng
                        </div>
                    </div>
                    <div class="col-span-2">
                        <p class="text-xs font-semibold text-gray-500 mb-1 uppercase tracking-wide">Link Meeting</p>
                        <div class="flex items-center gap-2 bg-white px-3 py-2.5 rounded-lg border border-blue-100 text-sm text-blue-600 break-all">
                            <Video class="w-4 h-4 text-blue-400 shrink-0" />
                            {{ adminSchedule.meetingUrl || 'Chưa cập nhật' }}
                        </div>
                    </div>
                </div>

                <!-- Chưa có lịch -->
                <div v-else
                    class="flex items-center gap-3 py-3 px-4 bg-white/70 rounded-lg border border-blue-100 text-sm text-gray-500 italic">
                    <Info class="w-5 h-5 text-blue-300 shrink-0" />
                    Admin chưa xếp lịch cho Workshop này. Bạn hãy kiên nhẫn chờ đợi.
                </div>
            </div>

            <!-- Ảnh bìa + Tài liệu -->
            <div class="grid grid-cols-2 gap-5">

                <!-- Ảnh bìa -->
                <div>
                    <div class="flex items-center gap-1.5 mb-1.5">
                        <ImageIcon class="w-4 h-4 text-gray-400 shrink-0" />
                        <span class="text-sm font-semibold text-gray-700">Ảnh bìa Workshop</span>
                        <span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span>
                    </div>

                    <el-form-item prop="thumbnailUrl" class="!mb-0">
                        <el-input v-model="form.thumbnailUrl" placeholder="Dán link ảnh trực tiếp..."
                            :disabled="isReadOnly" size="default" clearable maxlength="1000" />
                    </el-form-item>

                    <!-- Preview ảnh -->
                    <div v-if="form.thumbnailUrl"
                        class="relative mt-2 w-full h-32 rounded-xl overflow-hidden border border-gray-200 shadow-sm group bg-gray-100">
                        <el-image :src="form.thumbnailUrl" class="w-full h-full" fit="contain">
                            <template #error>
                                <div
                                    class="flex flex-col items-center justify-center h-full w-full bg-red-50 text-red-500 p-2 text-center">
                                    <AlertTriangle class="w-6 h-6 mb-1" />
                                    <span class="text-xs font-bold">Lỗi hiển thị ảnh!</span>
                                    <span class="text-[10px]">Link này không phải file ảnh trực tiếp.</span>
                                </div>
                            </template>
                        </el-image>
                        <div v-if="!isReadOnly"
                            class="absolute inset-0 bg-black/40 flex items-start justify-end p-2 opacity-0 group-hover:opacity-100 transition">
                            <button @click="form.thumbnailUrl = ''"
                                class="w-6 h-6 rounded-full bg-white/90 text-red-500 text-xs font-bold flex items-center justify-center hover:bg-red-100 transition">
                                ✕
                            </button>
                        </div>
                    </div>

                    <!-- Placeholder -->
                    <div v-else
                        class="mt-2 w-full h-32 border-2 border-dashed border-gray-200 rounded-xl flex flex-col items-center justify-center text-gray-300 bg-gray-50">
                        <ImageIcon class="w-6 h-6 mb-1.5" />
                        <span class="text-xs">Chưa có ảnh bìa</span>
                    </div>

                    <p class="text-[11px] text-gray-400 mt-2 flex items-start gap-1 italic">
                        <Info class="w-3.5 h-3.5 shrink-0 mt-0.5" />
                        Tải ảnh lên Imgur/Drive. Link hợp lệ kết thúc bằng .jpg, .png hoặc là direct link.
                    </p>
                </div>

                <!-- Tài liệu -->
                <div>
                    <div class="flex items-center gap-1.5 mb-1.5">
                        <LinkIcon class="w-4 h-4 text-gray-400 shrink-0" />
                        <span class="text-sm font-semibold text-gray-700">Link Tài Liệu</span>
                        <span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span>
                    </div>

                    <el-form-item prop="materialsUrl" class="!mb-0">
                        <el-input v-model="form.materialsUrl" :disabled="isReadOnly"
                            placeholder="Link Google Drive, Notion, OneDrive..." size="default" maxlength="1000" />
                    </el-form-item>

                    <!-- Preview card tài liệu -->
                    <a v-if="form.materialsUrl" :href="form.materialsUrl" target="_blank"
                        class="mt-3 flex items-center gap-2.5 px-3 py-2.5 rounded-xl border border-blue-100 bg-blue-50/60 hover:bg-blue-100/60 transition group">
                        <div class="p-1.5 bg-blue-100 rounded-lg text-blue-500 shrink-0">
                            <LinkIcon class="w-4 h-4" />
                        </div>
                        <div class="min-w-0">
                            <p class="text-xs font-semibold text-blue-700 truncate">Mở tài liệu</p>
                            <p class="text-[10px] text-gray-400 truncate">{{ form.materialsUrl }}</p>
                        </div>
                    </a>

                    <p class="text-[11px] text-gray-400 mt-2 flex items-start gap-1 italic">
                        <Info class="w-3.5 h-3.5 shrink-0 mt-0.5" />
                        Nhớ mở quyền "Bất kỳ ai có liên kết" để học viên xem được.
                    </p>
                </div>
            </div>

            <!-- Nội dung chi tiết -->
            <div>
                <div class="flex items-center gap-1.5 mb-1.5">
                    <BookOpen class="w-4 h-4 text-emerald-500 shrink-0" />
                    <span class="text-sm font-semibold text-gray-700">Nội dung chi tiết</span>
                    <span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span>
                </div>
                <el-form-item prop="contentDetail" class="!mb-0">
                    <el-input v-model="form.contentDetail" type="textarea" :rows="6"
                        placeholder="Mô tả giáo trình, các chủ đề sẽ được dạy trong workshop..."
                        maxlength="2000" show-word-limit />
                </el-form-item>
            </div>

        </el-form>

        <!-- Footer -->
        <template #footer>
            <div class="px-6 py-4 border-t border-gray-100 bg-gray-50/50 flex justify-end gap-2.5">
                <button @click="handleClose"
                    class="px-5 py-2 rounded-lg text-sm font-semibold text-gray-600 bg-white border border-gray-200 hover:bg-gray-50 transition">
                    Đóng
                </button>
                <button v-permission="'WORKSHOP_CREATE'" @click="handleSubmit" :disabled="loading"
                    class="px-5 py-2 rounded-lg text-sm font-semibold text-white bg-blue-600 hover:bg-blue-700 shadow-md shadow-blue-100 transition disabled:opacity-50 flex items-center gap-2">
                    <svg class="w-4 h-4 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7H5a2 2 0 00-2 2v9a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-3m-1 4l-3 3m0 0l-3-3m3 3V4" />
                    </svg>
                    Lưu Nội Dung
                </button>
            </div>
        </template>
    </el-dialog>
</template>

<style scoped>
:deep(.content-modal .el-dialog) {
    @apply rounded-2xl overflow-hidden;
}
:deep(.el-dialog__header) {
    padding: 0 !important;
    margin-right: 0 !important;
}
:deep(.el-dialog__body) {
    padding: 0 !important;
}
:deep(.el-dialog__footer) {
    padding: 0 !important;
}

:deep(.el-form-item__label::before),
:deep(.el-form-item__label::after) {
    display: none !important;
}
</style>
