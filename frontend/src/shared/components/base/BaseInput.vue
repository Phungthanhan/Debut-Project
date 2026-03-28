<script setup lang="ts">
interface InputProps {
  modelValue?: string | number | null;
  label?: string;
  placeholder?: string;
  type?: string;
  error?: string;
  required?: boolean;
  disabled?: boolean;
}

const props = withDefaults(defineProps<InputProps>(), {
  type: "text",
  modelValue: "",
  required: false,
  disabled: false,
});

const emit = defineEmits<{
  (e: "update:modelValue", value: string | number | null | undefined): void;
}>();

const handleInput = (event: Event) => {
  const target = event.target as HTMLInputElement;
  emit("update:modelValue", target.value);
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
        @input="handleInput"
        class="flex h-10 w-full rounded-[var(--radius-md)] border bg-[var(--bg-surface)] px-3 py-2 text-[var(--text-sm)] ring-offset-background file:border-0 file:bg-transparent file:text-sm file:font-medium placeholder:text-[var(--text-disabled)] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50 transition-all duration-200"
        :class="[
          error
            ? 'border-red-500 focus-visible:ring-red-500' /* Sửa viền thành màu đỏ khi lỗi */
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
