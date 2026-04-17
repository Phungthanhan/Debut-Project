<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { AlertTriangle, Clock, Video, Link as LinkIcon, BookOpen, Image as ImageIcon, Info, Plus, Save, Send, Eye, Check } from 'lucide-vue-next';
import { useWorkshopStore } from '@/modules/workshop_management/stores/workshop.store';

const store = useWorkshopStore();
const props = defineProps(['modelValue', 'proposal']);
const emit = defineEmits(['update:modelValue', 'success']);

const form = reactive({
    topic: '',
    description: '',
    thumbnailUrl: '',
    materialsUrl: '',
    contentDetail: '',
});

const adminSchedule = reactive({
    startDate: '',
    duration: 0,
    meetingUrl: '',
    isConfirmed: false
});

const loading = ref(false);
const isEditMode = ref(false);
const formRef = ref();

const urlValidator = (rule: any, value: any, callback: any) => {
    if (!value || value.trim() === '') return callback();
    const strVal = value.trim();
    if (strVal.length > 1000) return callback(new Error("Link không được vượt quá 1000 ký tự!"));
    const urlPattern = /^https?:\/\/[^\s]+$/i;
    if (!urlPattern.test(strVal)) return callback(new Error("Link không hợp lệ (Phải bắt đầu bằng http:// hoặc https://)"));
    callback();
};

const rules = reactive({
    topic: [
        { required: true, message: "Vui lòng nhập tên Workshop!", trigger: "blur" },
        { min: 3, message: "Tên Workshop phải có ít nhất 3 ký tự!", trigger: "blur" },
        { max: 150, message: "Tên Workshop không được quá 150 ký tự!", trigger: "blur" },
        { pattern: /^[\p{L}0-9\s]+$/u, message: "Tên không được chứa ký tự đặc biệt!", trigger: "blur" }
    ],
    description: [
        { required: true, message: "Vui lòng nhập mô tả ngắn!", trigger: "blur" },
        { max: 1000, message: "Mô tả không được vượt quá 1000 ký tự!", trigger: "blur" },
        { pattern: /^[^<>]*$/, message: "Mô tả không được chứa ký tự < hoặc >", trigger: "blur" }
    ],
    contentDetail: [
        { max: 2000, message: "Nội dung chi tiết không được vượt quá 2000 ký tự!", trigger: "blur" },
        { pattern: /^[^<>]*$/, message: "Nội dung không được chứa ký tự < hoặc >", trigger: "blur" }
    ],
    materialsUrl: [{ validator: urlValidator, trigger: "blur" }],
    thumbnailUrl: [{ validator: urlValidator, trigger: "blur" }]
});

const calculatedEndTimeDisplay = computed(() => {
    if (!adminSchedule.startDate || !adminSchedule.duration) return '...';
    const date = new Date(adminSchedule.startDate.replace('T', ' '));
    if (isNaN(date.getTime())) return '...';
    const end = new Date(date.getTime() + adminSchedule.duration * 3600000);
    return end.toLocaleString('vi-VN');
});

const isReadOnly = computed(() => {
    if (!props.proposal) return false;
    const status = props.proposal.status?.toLowerCase() || '';
    return status !== 'draft' && status !== 'rejected';
});

const rejectionReason = computed(() => {
    if (props.proposal?.status?.toLowerCase() === 'rejected') return props.proposal.rejectionReason;
    return null;
});

const dialogTitle = computed(() => {
    if (isReadOnly.value) return 'Chi Tiết Đề Xuất';
    if (isEditMode.value) return 'Cập Nhật Đề Xuất';
    return 'Tạo Đề Xuất Mới';
});

const resetForm = () => {
    Object.assign(form, { topic: '', description: '', thumbnailUrl: '', materialsUrl: '', contentDetail: '' });
    Object.assign(adminSchedule, { startDate: '', duration: 0, meetingUrl: '', isConfirmed: false });
    isEditMode.value = false;
};

watch(() => props.modelValue, (val) => {
    if (val && props.proposal) {
        isEditMode.value = true;
        form.topic = props.proposal.topic || '';
        form.description = props.proposal.description || '';
        form.thumbnailUrl = props.proposal.thumbnailUrl || '';
        form.materialsUrl = props.proposal.materialsUrl || '';
        form.contentDetail = props.proposal.outline || '';
        adminSchedule.startDate = props.proposal.startDate ? props.proposal.startDate.split('.')[0] : '';
        adminSchedule.meetingUrl = props.proposal.meetingUrl || '';
        adminSchedule.isConfirmed = !!props.proposal.isInstructorConfirmed;
        if (props.proposal.startDate && props.proposal.endDate) {
            const s = new Date(props.proposal.startDate.replace('T', ' ')).getTime();
            const e = new Date(props.proposal.endDate.replace('T', ' ')).getTime();
            if (!isNaN(s) && !isNaN(e)) adminSchedule.duration = Math.round(((e - s) / 3600000) * 10) / 10;
        } else {
            adminSchedule.duration = 0;
        }
    } else {
        resetForm();
    }
});

const handleClose = () => emit('update:modelValue', false);

const sanitizeText = (text: string) => text ? text.replace(/[<>]/g, '').trim() : "";

const getPayload = () => ({
    topic: sanitizeText(form.topic),
    description: sanitizeText(form.description),
    thumbnailUrl: sanitizeText(form.thumbnailUrl),
    materialsUrl: sanitizeText(form.materialsUrl),
    contentDetail: sanitizeText(form.contentDetail)
});

const handleConfirmSchedule = async () => {
    loading.value = true;
    try {
        await store.confirmSchedule(props.proposal.id);
        ElMessage.success("Đã xác nhận lịch dạy thành công!");
        adminSchedule.isConfirmed = true;
        emit('success');
    } catch (e) { ElMessage.error("Lỗi khi xác nhận lịch."); }
    finally { loading.value = false; }
};

const handleCreate = async () => {
    if (!formRef.value || checkDuplicateWorkshop()) return;
    await formRef.value.validate(async (valid: boolean) => {
        if (valid) {
            loading.value = true;
            const success = await store.createProposal(getPayload());
            loading.value = false;
            if (success) { emit('success'); handleClose(); }
        }
    });
};
const handleUpdateDraft = async () => {
    if (!formRef.value || checkDuplicateWorkshop()) return;
    await formRef.value.validate(async (valid: boolean) => {
        if (valid) {
            loading.value = true;
            const success = await store.updateProposal(props.proposal.id, getPayload());
            loading.value = false;
            if (success) { emit('success'); handleClose(); }
        }
    });
};

const handleSubmit = async () => {
    if (!formRef.value || checkDuplicateWorkshop()) return;
    await formRef.value.validate(async (valid: boolean) => {
        if (valid) {
            try {
                await ElMessageBox.confirm('Gửi duyệt đề xuất này? Bạn sẽ không thể chỉnh sửa trong lúc chờ duyệt.', 'Xác nhận gửi duyệt', {
                    confirmButtonText: 'Gửi Duyệt', cancelButtonText: 'Huỷ', type: 'info'
                });
                loading.value = true;
                const updateSuccess = await store.updateProposal(props.proposal.id, getPayload());
                if (!updateSuccess) { loading.value = false; return; }
                const submitSuccess = await store.submitProposal(props.proposal.id);
                loading.value = false;
                if (submitSuccess) { emit('success'); handleClose(); }
            } catch (e) { loading.value = false; }
        }
    });
};
const checkDuplicateWorkshop = () => {
    const list = [...(store.myProposals || []), ...(store.adminProposals || [])];
    
    const isDuplicate = list.some((w: any) => 
        w.topic.trim().toLowerCase() === form.topic.trim().toLowerCase() && 
        w.id !== props.proposal?.id
    );
    if (isDuplicate) {
        ElMessage.warning("Chủ đề Workshop này đã tồn tại!");
    }
    return isDuplicate;
};
</script>

<template>
    <el-dialog :model-value="modelValue" @update:model-value="handleClose"
        width="870px" top="5vh" destroy-on-close :show-close="false" class="workshop-request-modal">

        <!-- Custom header -->
        <template #header>
            <div class="flex items-center justify-between px-6 py-5 border-b border-gray-100">
                <div class="flex items-center gap-2.5">
                    <div class="p-2 rounded-lg"
                        :class="isReadOnly ? 'bg-gray-100 text-gray-500' : isEditMode ? 'bg-blue-100 text-blue-600' : 'bg-emerald-100 text-emerald-600'">
                        <Eye v-if="isReadOnly" class="w-5 h-5" />
                        <Save v-else-if="isEditMode" class="w-5 h-5" />
                        <Plus v-else class="w-5 h-5" />
                    </div>
                    <div>
                        <p class="text-lg font-bold text-gray-800 leading-tight">{{ dialogTitle }}</p>
                        <p class="text-xs text-gray-400 mt-0.5">
                            <template v-if="!isEditMode">Điền thông tin để gửi đề xuất Workshop mới</template>
                            <template v-else-if="isReadOnly">Xem chi tiết đề xuất đã được phê duyệt</template>
                            <template v-else>Cập nhật thông tin và gửi lại đề xuất Workshop</template>
                        </p>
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

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top"
            class="px-6 py-5 space-y-5" v-loading="loading">

            <!-- Rejection banner -->
            <div v-if="rejectionReason"
                class="flex items-start gap-3 p-4 rounded-xl bg-red-50 border border-red-200">
                <AlertTriangle class="w-5 h-5 text-red-500 shrink-0 mt-0.5" />
                <div>
                    <h4 class="font-bold text-red-700 text-sm mb-1">Đề xuất này đã bị từ chối</h4>
                    <p class="text-sm text-red-600">{{ rejectionReason }}</p>
                </div>
            </div>

            <!-- 2-column grid -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-5">

                <!-- LEFT: thông tin chính -->
                <div class="space-y-4">

                    <!-- Chủ đề Workshop -->
                    <el-form-item prop="topic" class="!mb-0">
                        <template #label>
                            <div class="flex items-center gap-1.5 mb-0.5">
                                <svg class="w-4 h-4 text-gray-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 20l4-16m2 16l4-16M6 9h14M4 15h14" />
                                </svg>
                                <span class="text-sm font-semibold text-gray-700">Chủ đề Workshop</span>
                                <span class="text-red-500 font-bold text-sm leading-none">*</span>
                            </div>
                        </template>
                        <el-input v-model="form.topic" placeholder="VD: Nhập môn AI với Python..."
                            :disabled="isReadOnly" size="default" maxlength="150" show-word-limit />
                    </el-form-item>

                    <!-- Mô tả ngắn -->
                    <el-form-item prop="description" class="!mb-0">
                        <template #label>
                            <div class="flex items-center gap-1.5 mb-0.5">
                                <svg class="w-4 h-4 text-gray-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h10M4 18h14" />
                                </svg>
                                <span class="text-sm font-semibold text-gray-700">Mô tả ngắn</span>
                                <span class="text-red-500 font-bold text-sm leading-none">*</span>
                            </div>
                        </template>
                        <el-input v-model="form.description" type="textarea" :rows="4"
                            placeholder="Mô tả mục tiêu, đối tượng học viên phù hợp..."
                            :disabled="isReadOnly" maxlength="1000" show-word-limit />
                    </el-form-item>

                    <!-- Link tài liệu -->
                    <el-form-item prop="materialsUrl" class="!mb-0">
                        <template #label>
                            <div class="flex items-center gap-1.5 mb-0.5">
                                <LinkIcon class="w-4 h-4 text-blue-500 shrink-0" />
                                <span class="text-sm font-semibold text-gray-700">Link Tài Liệu</span>
                                <span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span>
                            </div>
                        </template>
                        <el-input v-model="form.materialsUrl" :disabled="isReadOnly"
                            placeholder="https://drive.google.com/..." size="default" maxlength="1000" />
                        <p class="text-[11px] text-gray-400 mt-1.5 flex items-start gap-1 italic">
                            <Info class="w-3.5 h-3.5 shrink-0 mt-0.5" />
                            Dán link Google Drive, Notion, OneDrive... Nhớ mở quyền "Bất kỳ ai có liên kết".
                        </p>
                        <a v-if="form.materialsUrl" :href="form.materialsUrl" target="_blank"
                            class="mt-2 flex items-center gap-2 px-3 py-2 rounded-lg border border-blue-100 bg-blue-50/60 hover:bg-blue-100/60 transition">
                            <div class="p-1 bg-blue-100 rounded-md text-blue-500 shrink-0">
                                <LinkIcon class="w-3.5 h-3.5" />
                            </div>
                            <p class="text-xs font-semibold text-blue-700 truncate">{{ form.materialsUrl }}</p>
                        </a>
                    </el-form-item>
                </div>

                <!-- RIGHT: lịch trình + ảnh bìa -->
                <div class="space-y-4">

                    <!-- Schedule block -->
                    <div class="rounded-xl border p-4 transition"
                        :class="adminSchedule.isConfirmed ? 'bg-emerald-50/60 border-emerald-200' : 'bg-blue-50/60 border-blue-200'">

                        <div class="flex justify-between items-start mb-3">
                            <div class="flex items-center gap-2">
                                <div class="p-1.5 rounded-lg"
                                    :class="adminSchedule.isConfirmed ? 'bg-emerald-100 text-emerald-600' : 'bg-blue-100 text-blue-600'">
                                    <Clock class="w-4 h-4" />
                                </div>
                                <div>
                                    <h4 class="font-bold text-xs"
                                        :class="adminSchedule.isConfirmed ? 'text-emerald-700' : 'text-blue-700'">
                                        Lịch Trình Workshop
                                    </h4>
                                    <p class="text-[10px] text-gray-400">Do Admin sắp xếp</p>
                                </div>
                            </div>

                            <button v-permission="'WORKSHOP_CREATE'"
                                v-if="adminSchedule.startDate && !adminSchedule.isConfirmed"
                                @click="handleConfirmSchedule"
                                class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold text-white bg-emerald-500 hover:bg-emerald-600 shadow-sm transition shrink-0">
                                <Check class="w-3.5 h-3.5 shrink-0" /> Xác nhận lịch
                            </button>

                            <span v-else-if="adminSchedule.isConfirmed"
                                class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[10px] font-bold bg-emerald-100 text-emerald-700">
                                <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
                                    <path fill-rule="evenodd"
                                        d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z"
                                        clip-rule="evenodd" />
                                </svg>
                                Đã xác nhận
                            </span>
                        </div>

                        <!-- Có lịch -->
                        <div v-if="adminSchedule.startDate" class="space-y-2">
                            <div class="grid grid-cols-2 gap-2">
                                <div>
                                    <p class="text-[10px] font-semibold text-gray-400 uppercase mb-1">Bắt đầu</p>
                                    <div class="flex items-center gap-1.5 bg-white px-2.5 py-2 rounded-lg border border-blue-100 text-xs font-medium text-gray-700">
                                        <svg class="w-3.5 h-3.5 text-blue-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                                        </svg>
                                        {{ new Date(adminSchedule.startDate.replace('T', ' ')).toLocaleString('vi-VN') }}
                                    </div>
                                </div>
                                <div>
                                    <p class="text-[10px] font-semibold text-gray-400 uppercase mb-1">Thời lượng</p>
                                    <div class="flex items-center gap-1.5 bg-white px-2.5 py-2 rounded-lg border border-blue-100 text-xs font-medium text-gray-700">
                                        <Clock class="w-3.5 h-3.5 text-blue-400 shrink-0" />
                                        {{ adminSchedule.duration }} tiếng
                                    </div>
                                </div>
                            </div>
                            <div>
                                <p class="text-[10px] font-semibold text-gray-400 uppercase mb-1">Link Meeting</p>
                                <div class="flex items-center gap-1.5 bg-white px-2.5 py-2 rounded-lg border border-blue-100 text-xs text-blue-600 break-all">
                                    <Video class="w-3.5 h-3.5 text-blue-400 shrink-0" />
                                    {{ adminSchedule.meetingUrl || 'Chưa cập nhật' }}
                                </div>
                            </div>
                        </div>

                        <!-- Chưa có lịch -->
                        <div v-else class="flex items-center gap-2 text-xs text-gray-500 italic py-1">
                            <Info class="w-3.5 h-3.5 text-blue-300 shrink-0" />
                            Admin chưa xếp lịch. Bạn chỉ cần gửi nội dung đề xuất.
                        </div>
                    </div>

                    <!-- Ảnh bìa -->
                    <div>
                        <div class="flex items-center gap-1.5 mb-1.5">
                            <ImageIcon class="w-4 h-4 text-orange-500 shrink-0" />
                            <span class="text-sm font-semibold text-gray-700">Ảnh bìa Workshop</span>
                            <span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span>
                        </div>

                        <el-form-item prop="thumbnailUrl" class="!mb-0">
                            <el-input v-model="form.thumbnailUrl"
                                placeholder="https://imgur.com/..."
                                :disabled="isReadOnly" size="default" clearable maxlength="1000" />
                        </el-form-item>

                        <div v-if="form.thumbnailUrl"
                            class="mt-3 p-4 bg-slate-50/80 rounded-2xl flex flex-col items-center justify-center border border-dashed border-slate-200 group">
                            
                            <span class="text-[10px] font-bold text-slate-400 mb-2 uppercase tracking-wider">
                                Xem trước ảnh bìa
                            </span>
                            
                            <div class="relative w-full h-32 rounded-xl overflow-hidden shadow-sm">
                                <el-image :src="form.thumbnailUrl" class="w-full h-full hover:scale-105 transition-transform duration-500" fit="cover">
                                    <template #error>
                                        <div class="flex flex-col items-center justify-center h-full bg-red-50 border border-red-100 text-red-500 p-2">
                                            <AlertTriangle class="w-5 h-5 mb-1 opacity-80" />
                                            <span class="text-[11px] text-center font-bold">Link không phải ảnh trực tiếp</span>
                                        </div>
                                    </template>
                                </el-image>

                                <div v-if="!isReadOnly"
                                    class="absolute inset-0 bg-slate-900/40 backdrop-blur-[2px] flex items-center justify-center opacity-0 group-hover:opacity-100 transition-all duration-300">
                                    <button @click.prevent="form.thumbnailUrl = ''"
                                        class="px-3 py-1.5 rounded-lg bg-red-500 text-white text-xs font-bold shadow-lg hover:bg-red-600 hover:scale-105 transition-all flex items-center gap-1.5">
                                        ✕ Xóa ảnh
                                    </button>
                                </div>
                            </div>
                        </div>

                        <div v-else
                            class="mt-3 w-full h-24 border border-dashed border-slate-300 rounded-2xl flex flex-col items-center justify-center text-slate-400 bg-slate-50/50 hover:bg-slate-50 transition-colors">
                            <ImageIcon class="w-6 h-6 mb-1.5 opacity-50" />
                            <span class="text-xs font-medium">Chưa có ảnh bìa</span>
                        </div>

                        <p class="text-[11px] text-gray-400 mt-1.5 flex items-start gap-1 italic">
                            <Info class="w-3.5 h-3.5 shrink-0 mt-0.5" />
                            Link hợp lệ kết thúc bằng .jpg, .png hoặc là direct link từ Imgur/Drive.
                        </p>
                    </div>
                </div>
            </div>

            <!-- Giáo trình chi tiết – full width -->
            <div>
                <div class="flex items-center gap-1.5 mb-1.5">
                    <BookOpen class="w-4 h-4 text-emerald-500 shrink-0" />
                    <span class="text-sm font-semibold text-gray-700">Giáo trình chi tiết</span>
                    <span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span>
                </div>
                <el-form-item prop="contentDetail" class="!mb-0">
                    <el-input v-model="form.contentDetail" type="textarea" :rows="5" :disabled="isReadOnly"
                        placeholder="Mô tả các phần mục, timeline dự kiến, kỹ năng học viên đạt được..."
                        maxlength="2000" show-word-limit />
                </el-form-item>
            </div>

        </el-form>

        <!-- Footer -->
        <template #footer>
            <div class="px-6 py-4 border-t border-gray-100 bg-gray-50/50 flex justify-end gap-2.5">
                <button @click="handleClose"
                    class="px-5 py-2 rounded-lg text-sm font-semibold text-gray-600 bg-white border border-gray-200 hover:bg-gray-50 transition">
                    {{ isReadOnly ? 'Đóng' : 'Hủy' }}
                </button>

                <template v-if="!isReadOnly">
                    <!-- Tạo mới -->
                    <button v-if="!isEditMode" v-permission="'WORKSHOP_CREATE'" @click="handleCreate" :disabled="loading"
                        class="inline-flex items-center gap-2 px-5 py-2 rounded-lg text-sm font-semibold text-white bg-emerald-600 hover:bg-emerald-700 shadow-md shadow-emerald-100 transition disabled:opacity-50">
                        <Plus class="w-4 h-4 shrink-0" /> Tạo Đề Xuất
                    </button>

                    <template v-if="isEditMode">
                        <!-- Lưu cập nhật -->
                        <button v-permission="'WORKSHOP_CREATE'" @click="handleUpdateDraft" :disabled="loading"
                            class="inline-flex items-center gap-2 px-5 py-2 rounded-lg text-sm font-semibold text-blue-600 bg-blue-50 border border-blue-200 hover:bg-blue-100 transition disabled:opacity-50">
                            <Save class="w-4 h-4 shrink-0" /> Lưu Cập Nhật
                        </button>
                        <!-- Gửi duyệt -->
                        <button v-permission="'WORKSHOP_CREATE'" @click="handleSubmit" :disabled="loading"
                            class="inline-flex items-center gap-2 px-5 py-2 rounded-lg text-sm font-semibold text-white bg-blue-600 hover:bg-blue-700 shadow-md shadow-blue-100 transition disabled:opacity-50">
                            <Send class="w-4 h-4 shrink-0" /> Gửi Duyệt
                        </button>
                    </template>
                </template>
            </div>
        </template>
    </el-dialog>
</template>

<style scoped>
:deep(.workshop-request-modal .el-dialog) {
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
