<script setup lang="ts">
import { computed } from 'vue';

interface DatepickerProps {
  modelValue?: string | Date | [Date, Date] | [string, string] | null;
  label?: string;
  placeholder?: string;
  type?: 'date' | 'datetime' | 'daterange' | 'datetimerange';
  error?: string;
  required?: boolean;
  disabled?: boolean;
  format?: string;
  valueFormat?: string;
  disableTimeTravel?: boolean; // Cờ kích hoạt luật cấm du hành thời gian
}

const props = withDefaults(defineProps<DatepickerProps>(), {
  type: "datetime",
  required: false,
  disabled: false,
  format: "DD/MM/YYYY HH:mm",
  valueFormat: "YYYY-MM-DDTHH:mm:ss",
  disableTimeTravel: true, // Mặc định luôn bật luật chặn ngày
});

const emit = defineEmits<{
  (e: "update:modelValue", value: any): void;
}>();

// LUẬT CẤM DU HÀNH THỜI GIAN
const disabledDate = (time: Date) => {
  // Nếu là chọn range (khoảng ngày) hoặc bị tắt cờ -> Cho phép chọn tự do
  if (!props.disableTimeTravel || props.type.includes('range')) {
    return false;
  }
  
  const today = new Date();
  today.setHours(0, 0, 0, 0); // Đặt mốc 0h sáng nay
  
  const threeMonthsLater = new Date();
  threeMonthsLater.setMonth(threeMonthsLater.getMonth() + 3);
  
  // Trả về true (Vô hiệu hóa) nếu thời gian nhỏ hơn hôm nay HOẶC lớn hơn 3 tháng sau
  return time.getTime() < today.getTime() || time.getTime() > threeMonthsLater.getTime();
};

const internalValue = computed({
  get: () => props.modelValue,
  set: (val) => emit("update:modelValue", val)
});
</script>

<template>
  <div class="flex flex-col gap-1.5 w-full base-datepicker-wrapper">
    <label
      v-if="label"
      class="text-[var(--text-sm)] font-[var(--fw-medium)] text-[var(--text-primary)]"
    >
      {{ label }}
      <span v-if="required" class="text-red-500 ml-1">*</span>
    </label>

    <div class="relative w-full">
      <el-date-picker
        v-model="internalValue"
        :type="type"
        :placeholder="placeholder || 'Chọn thời gian'"
        :start-placeholder="type.includes('range') ? 'Từ ngày' : ''"
        :end-placeholder="type.includes('range') ? 'Đến ngày' : ''"
        :format="format"
        :value-format="valueFormat"
        :disabled="disabled"
        :disabled-date="disabledDate"
        class="!w-full"
        :class="[
          error ? '!border-red-500' : ''
        ]"
      />
    </div>

    <span
      v-if="error"
      class="text-[var(--text-xs)] text-red-500 font-[var(--fw-medium)] mt-1"
    >
      {{ error }}
    </span>
  </div>
</template>

<style scoped>
/* Ghi đè CSS của Element Plus để khớp với Base Input */
.base-datepicker-wrapper :deep(.el-input__wrapper) {
  width: 100%;
  height: 2.5rem; /* h-10 */
  border-radius: var(--radius-md);
  background-color: var(--bg-surface);
  box-shadow: 0 0 0 1px var(--border-color) inset;
  transition: all 0.2s;
}

.base-datepicker-wrapper :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--border-color) inset;
}

.base-datepicker-wrapper :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px var(--color-primary) inset;
}

</style>