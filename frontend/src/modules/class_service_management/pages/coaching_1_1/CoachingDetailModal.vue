<script setup lang="ts">
import { computed } from 'vue';
import { ElDialog, ElButton, ElTag, ElTable, ElTableColumn } from 'element-plus';
import { Calendar, Clock, Video, AlignLeft, Link as LinkIcon } from 'lucide-vue-next';
import type { CoachingSession } from "@/modules/class_service_management/stores/coaching.store";

const props = defineProps<{
    modelValue: boolean;
    sessionData?: CoachingSession;
}>();

const emit = defineEmits<{ (e: 'update:modelValue', val: boolean): void; }>();
const handleClose = () => emit('update:modelValue', false);

// Helper format ngày giờ
const formatDate = (dateStr?: string) => {
    if (!dateStr) return '';
    // Format: Thứ 2, 01/01/2024
    return new Date(dateStr).toLocaleDateString('vi-VN', { weekday: 'short', year: 'numeric', month: '2-digit', day: '2-digit' });
};

const formatTime = (dateStr?: string) => {
    if (!dateStr) return '';
    return new Date(dateStr).toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
};

// Lấy danh sách slots
const slots = computed(() => (props.sessionData as any)?.slots || []);

// Map màu sắc cho trạng thái để hiển thị trên header tag
const statusColorMap: Record<string, string> = {
    'CONFIRMED': 'primary',
    'COMPLETED': 'success',
    'SCHEDULED': 'warning',
    'CANCELED': 'danger',
    'DRAFT': 'info'
};

const statusLabelMap: Record<string, string> = {
    'CONFIRMED': 'Đã xác nhận',
    'COMPLETED': 'Hoàn thành',
    'SCHEDULED': 'Đã xếp lịch',
    'CANCELED': 'Đã hủy',
    'DRAFT': 'Nháp'
};
</script>

<template>
    <ElDialog :model-value="modelValue" @update:model-value="handleClose" width="850px" append-to-body destroy-on-close
        class="coaching-detail-modal">
        <template #header>
            <div class="flex items-center gap-3">
                <span class="el-dialog__title">Chi tiết Phiên Coaching</span>
                <ElTag v-if="sessionData?.status" :type="statusColorMap[sessionData.status] as any" effect="dark"
                    size="small" class="font-bold">
                    {{ statusLabelMap[sessionData.status] || sessionData.status }}
                </ElTag>
            </div>
        </template>

        <div v-if="sessionData" class="space-y-8">
            <div
                class="bg-indigo-50/60 p-5 rounded-xl border border-indigo-100 grid grid-cols-1 md:grid-cols-2 gap-6 text-sm shadow-sm">
                <div class="space-y-4">
                    <div>
                        <div class="flex items-center gap-2 text-indigo-800 font-semibold mb-1">
                            <AlignLeft class="w-4 h-4" /> Chủ đề chính
                        </div>
                        <span class="text-gray-900 text-base font-medium block pl-6">{{ sessionData.title }}</span>
                    </div>

                    <div>
                        <div class="flex items-center gap-2 text-indigo-800 font-semibold mb-1">
                            <LinkIcon class="w-4 h-4" /> Link họp chung (Mặc định)
                        </div>
                        <div class="pl-6">
                            <a v-if="sessionData.meetingLink" :href="sessionData.meetingLink" target="_blank"
                                class="inline-flex items-center gap-1 text-blue-600 hover:text-blue-700 hover:underline bg-white px-3 py-1.5 rounded-md border border-blue-100 transition-colors">
                                <Video class="w-4 h-4 text-blue-500" />
                                <span class="truncate max-w-[250px]">{{ sessionData.meetingLink }}</span>
                            </a>
                            <span v-else class="text-gray-400 italic pl-2">Chưa có link mặc định</span>
                        </div>
                    </div>
                </div>

                <div class="md:border-l md:border-indigo-200 md:pl-6">
                    <div class="flex items-center gap-2 text-indigo-800 font-semibold mb-1">
                        Ghi chú / Mô tả
                    </div>
                    <div class="bg-white/70 p-3 rounded-lg border border-indigo-50 min-h-[80px]">
                        <p class="whitespace-pre-line text-gray-700 leading-relaxed">{{ sessionData.description ||
                            'Không có ghi chú thêm.' }}</p>
                    </div>
                </div>
            </div>

            <div>
                <h3 class="text-lg font-bold text-gray-800 mb-4 flex items-center gap-2 pb-2 border-b border-gray-100">
                    <Calendar class="w-5 h-5 text-indigo-600" />
                    Lịch trình chi tiết
                    <span class="text-sm font-normal text-gray-500">({{ slots.length }} buổi)</span>
                </h3>

                <ElTable :data="slots" border stripe style="width: 100%" empty-text="Chưa có lịch chi tiết"
                    :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: '600' }"
                    class="rounded-lg overflow-hidden border-gray-200 shadow-sm">
                    <ElTableColumn label="Ngày học" width="160">
                        <template #default="{ row }">
                            <span class="font-medium text-gray-700">{{ formatDate(row.startTime) }}</span>
                        </template>
                    </ElTableColumn>

                    <ElTableColumn label="Thời gian" width="170">
                        <template #default="{ row }">
                            <div class="flex items-center gap-2 text-gray-600 bg-gray-50 px-2 py-1 rounded-md w-fit">
                                <Clock class="w-4 h-4 text-indigo-400" />
                                <span class="font-medium">{{ formatTime(row.startTime) }}</span>
                                <span class="text-gray-400">-</span>
                                <span class="font-medium">{{ formatTime(row.endTime) }}</span>
                            </div>
                        </template>
                    </ElTableColumn>

                    <ElTableColumn prop="topic" label="Nội dung / Chủ đề buổi học" min-width="220">
                        <template #default="{ row }">
                            <span class="text-gray-800">{{ row.topic || '—' }}</span>
                        </template>
                    </ElTableColumn>

                    <ElTableColumn label="Vào lớp" width="100" align="center">
                        <template #default="{ row }">
                            <ElTooltip content="Mở link phòng họp" placement="top">
                                <a v-if="row.meetingLink" :href="row.meetingLink" target="_blank"
                                    class="inline-flex p-2 rounded-full bg-blue-50 text-blue-600 hover:bg-blue-100 hover:text-blue-700 hover:scale-110 transition-all cursor-pointer">
                                    <Video class="w-5 h-5" />
                                </a>
                                <span v-else class="text-gray-300 cursor-not-allowed"><Video class="w-5 h-5" /></span>
                            </ElTooltip>
                        </template>
                    </ElTableColumn>
                </ElTable>
            </div>
        </div>

        <template #footer>
            <div class="flex justify-end">
                <ElButton plain @click="handleClose">Đóng lại</ElButton>
            </div>
        </template>
    </ElDialog>
</template>

<style scoped>
/* Tùy chỉnh một chút cho modal để trông mềm mại hơn */
:deep(.el-dialog.coaching-detail-modal) {
    @apply rounded-2xl overflow-hidden;
}

:deep(.el-dialog__header) {
    @apply py-4 px-6 border-b border-gray-100 bg-white;
    margin-right: 0 !important;
    /* Fix lỗi nút X bị lệch */
}

:deep(.el-dialog__body) {
    @apply p-6 bg-white;
}

:deep(.el-dialog__footer) {
    @apply py-4 px-6 border-t border-gray-100 bg-gray-50/50;
}
</style>