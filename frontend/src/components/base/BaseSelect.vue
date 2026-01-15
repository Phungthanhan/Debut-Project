<script setup lang="ts">
interface SelectProps {
  modelValue: string | number
  label?: string
  placeholder?: string
  error?: string
  required?: boolean
  disabled?: boolean
}

const props = withDefaults(defineProps<SelectProps>(), {
  modelValue: '',
  required: false,
  disabled: false,
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: string | number): void
}>()

const handleChange = (event: Event) => {
  const target = event.target
  if (!(target instanceof HTMLSelectElement)) return

  emit('update:modelValue', target.value)
}
</script>

<template>
  <div class="flex flex-col gap-1.5 w-full">
    <!-- Label -->
    <label
      v-if="label"
      class="text-[var(--text-sm)] font-[var(--fw-medium)] text-[var(--text-primary)]"
    >
      {{ label }}
      <span v-if="required" class="text-[var(--color-disc-d)]">*</span>
    </label>

    <!-- Select wrapper -->
    <div class="relative">
      <select
        :value="modelValue"
        :disabled="disabled"
        @change="handleChange"
        class="flex h-10 w-full appearance-none rounded-[var(--radius-md)] border
               bg-[var(--bg-surface)] px-3 py-2 pr-10 text-[var(--text-sm)]
               text-[var(--text-primary)]
               focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2
               disabled:cursor-not-allowed disabled:opacity-50 transition-all duration-200"
        :class="error
          ? 'border-[var(--color-disc-d)] focus-visible:ring-[var(--color-disc-d)]'
          : 'border-[var(--border-color)] focus-visible:ring-[var(--color-primary)]'
        "
      >
        <!-- Placeholder -->
        <option
          v-if="placeholder"
          disabled
          value=""
        >
          {{ placeholder }}
        </option>

        <!-- Options -->
        <slot />
      </select>

      <!-- Chevron icon -->
      <span
        class="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2
               text-[var(--text-disabled)] text-xs"
      >
        ▼
      </span>
    </div>

    <!-- Error -->
    <span
      v-if="error"
      class="text-[var(--text-xs)] text-[var(--color-disc-d)] font-[var(--fw-medium)]"
    >
      {{ error }}
    </span>
  </div>
</template>
