<script setup lang="ts">
import { ref, watch, computed } from 'vue';
import { ElDialog } from 'element-plus';
import { CalendarDate, getLocalTimeZone, parseDate, today, DateFormatter } from '@internationalized/date';
import { Calendar as CalendarIcon, Check, X } from "lucide-vue-next"; 
import BaseCalendar from "@/shared/components/base/BaseCalendar.vue"; 

const props = defineProps<{
  modelValue: boolean;
  initialDate?: string;
  minDate?: CalendarDate;
  maxDate?: CalendarDate;
}>();

const emit = defineEmits<{
  (e: 'update:modelValue', val: boolean): void;
  (e: 'confirm', dateStr: string): void;
}>();

const tempDate = ref<CalendarDate | undefined>();
const df = new DateFormatter('vi-VN', { dateStyle: 'full' }); 

const displayDate = computed(() => {
  if (!tempDate.value) return 'Chưa chọn ngày';
  try {
    // Chuyển CalendarDate sang Date object để format
    return df.format(tempDate.value.toDate(getLocalTimeZone()));
  } catch {
    return 'Ngày không hợp lệ';
  }
});

watch(() => props.modelValue, (val) => {
  if (val) {
    try {
      tempDate.value = props.initialDate ? parseDate(props.initialDate) : today(getLocalTimeZone());
    } catch { tempDate.value = today(getLocalTimeZone()); }
  }
});

const handleConfirm = () => {
  if (tempDate.value) emit('confirm', tempDate.value.toString());
  emit('update:modelValue', false);
};
</script>

<template>
  <ElDialog 
    :model-value="modelValue" 
    @update:model-value="(val) => emit('update:modelValue', val)"
    width="400px" 
    :show-close="false" 
    class="date-picker-dialog" 
    append-to-body
    align-center
  >
    <template #header>
        <div class="pt-4 px-4 text-center">
            <div class="w-12 h-12 bg-blue-50 text-blue-600 rounded-full flex items-center justify-center mx-auto mb-3">
                <CalendarIcon class="w-6 h-6" />
            </div>
            <h3 class="text-lg font-bold text-gray-800">Chọn Ngày Học</h3>
            <p class="text-blue-600 font-medium text-sm mt-1 bg-blue-50/50 py-1 px-3 rounded-full inline-block">
                {{ displayDate }}
            </p>
        </div>
    </template>

    <div class="px-6 pb-2 flex justify-center w-full">
      <div class="calendar-wrapper w-full">
          <BaseCalendar 
            v-if="modelValue" 
            v-model="tempDate" 
            class="rounded-xl border border-gray-100 shadow-sm w-full" 
            :locale="'vi-VN'" 
            :min-value="minDate" 
            :max-value="maxDate" 
          />
      </div>
    </div>

    <template #footer>
      <div class="flex justify-between items-center px-6 pb-6 pt-2">
        <button 
            @click="emit('update:modelValue', false)" 
            class="flex items-center gap-2 text-sm font-semibold text-gray-500 hover:text-gray-800 hover:bg-gray-100 px-4 py-2.5 rounded-lg transition-all"
        >
            <X class="w-4 h-4" /> Hủy
        </button>
        <button 
            @click="handleConfirm" 
            class="flex items-center gap-2 text-sm font-bold text-white bg-blue-600 hover:bg-blue-700 active:scale-95 px-6 py-2.5 rounded-lg shadow-md shadow-blue-200 transition-all"
        >
            <Check class="w-4 h-4" /> Xác nhận
        </button>
      </div>
    </template>
  </ElDialog>
</template>

<style scoped>
/* Style cho Modal bo tròn mềm mại */
:deep(.date-picker-dialog) {
    @apply rounded-2xl overflow-hidden !p-0;
    box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}
:deep(.el-dialog__header) {
    margin-right: 0;
    padding: 0;
}
:deep(.el-dialog__body) {
    padding: 10px 0;
}
:deep(.el-dialog__footer) {
    padding: 0;
}

/* --- TÙY CHỈNH BASE CALENDAR (Quan trọng) --- */
/* Vì BaseCalendar là component bên trong, ta dùng :deep() để can thiệp CSS của nó */

/* 1. Ẩn viền thừa nếu có */
:deep(.calendar-wrapper table), :deep(.calendar-wrapper div) {
    border-collapse: separate;
    border-spacing: 2px; /* Tạo khoảng cách giữa các ô ngày */
}

/* 2. Hiệu ứng Hover cho ô ngày (Giả định BaseCalendar dùng thẻ td hoặc button cho ngày) */
:deep(.calendar-wrapper [role="gridcell"]), 
:deep(.calendar-wrapper button) {
    border-radius: 8px; /* Bo tròn ô ngày */
    transition: all 0.2s ease;
    font-weight: 500;
}

/* Khi di chuột vào ô ngày: Đổi màu nền, màu chữ và phóng to nhẹ */
:deep(.calendar-wrapper [role="gridcell"]:hover),
:deep(.calendar-wrapper button:not([disabled]):hover) {
    background-color: #eff6ff !important; /* bg-blue-50 */
    color: #2563eb !important; /* text-blue-600 */
    transform: scale(1.1); /* Phóng to 10% */
    font-weight: bold;
    cursor: pointer;
    box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
    z-index: 10; /* Đưa lên trên */
}

/* Style cho ngày đang được chọn (Selected) */
:deep([aria-selected="true"]), 
:deep(.is-selected) {
    background-color: #2563eb !important; /* Màu xanh chủ đạo */
    color: white !important;
    font-weight: bold;
    box-shadow: 0 4px 10px rgba(37, 99, 235, 0.4);
    transform: scale(1.05);
}
</style>