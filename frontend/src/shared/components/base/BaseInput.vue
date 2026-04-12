<script setup lang="ts">
interface InputProps {
  modelValue?: string | number | null;
  label?: string;
  placeholder?: string;
  type?: string;
  error?: string;
  required?: boolean;
  disabled?: boolean;
  min?: number | string;
  max?: number | string;
  preventNegative?: boolean; // Luật cấm số âm
}

const props = withDefaults(defineProps<InputProps>(), {
  type: "text",
  modelValue: "",
  required: false,
  disabled: false,
  preventNegative: true, // Mặc định luôn chặn số âm
});

const emit = defineEmits<{
  (e: "update:modelValue", value: string | number | null | undefined): void;
  (e: "blur", event: FocusEvent): void;
}>();

const handleInput = (event: Event) => {
  const target = event.target as HTMLInputElement;
  let val = target.value;

  // 1. LUẬT ANTI-XSS: Tự động loại bỏ các ký tự có nguy cơ tạo thẻ HTML/Script
  if (props.type === "text" || props.type === "textarea") {
    val = val.replace(/[<>]/g, "");
    // Ghi đè lại giá trị hiển thị trên input nếu người dùng cố tình gõ < >
    if (val !== target.value) {
      target.value = val;
    }
  }

  // 2. LUẬT CẤM SỐ ÂM: Tự động reset về 0 nếu gõ số âm
  if (props.type === "number" && props.preventNegative) {
    if (Number(val) < 0) {
      val = "0";
      target.value = "0";
    }
  }

  // Ép kiểu về number nếu type="number" để v-model nhận đúng định dạng
  const emittedValue =
    props.type === "number" && val !== "" ? Number(val) : val;
  emit("update:modelValue", emittedValue);
};
</script>

<template>
  <div class="flex flex-col gap-1.5 w-full">
    <label
      v-if="label"
      class="text-[var(--text-sm)] font-[var(--fw-medium)] text-[var(--text-primary)]"
    >
      {{ label }}
      <span v-if="required" class="text-red-500 ml-1">*</span>
    </label>

    <div class="relative">
      <input
        :type="type"
        :value="modelValue"
        :placeholder="placeholder"
        :disabled="disabled"
        :min="
          type === 'number' && preventNegative
            ? min !== undefined
              ? min
              : 0
            : min
        "
        :max="max"
        @input="handleInput"
        @blur="emit('blur', $event)"
        class="flex h-10 w-full rounded-[var(--radius-md)] border bg-[var(--bg-surface)] px-3 py-2 text-[var(--text-sm)] ring-offset-background file:border-0 file:bg-transparent file:text-sm file:font-medium placeholder:text-[var(--text-disabled)] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50 transition-all duration-200"
        :class="[
          error
            ? 'border-red-500 focus-visible:ring-red-500'
            : 'border-[var(--border-color)] focus-visible:ring-[var(--color-primary)]',
        ]"
      />

      <div v-if="$slots.suffix" class="absolute right-3 top-2.5">
        <slot name="suffix" />
      </div>
    </div>

    <span
      v-if="error"
      class="text-[var(--text-xs)] text-red-500 font-[var(--fw-medium)] mt-1"
    >
      {{ error }}
    </span>
  </div>
</template>
