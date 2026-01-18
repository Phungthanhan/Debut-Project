<script setup lang="ts">
interface TextareaProps {
  modelValue: string
  label?: string
  placeholder?: string
  rows?: number
  error?: string
  required?: boolean
  disabled?: boolean
}

const props = withDefaults(defineProps<TextareaProps>(), {
  modelValue: '',
  rows: 4,
  required: false,
  disabled: false,
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()

const handleInput = (event: Event) => {
  const target = event.target
  if (!(target instanceof HTMLTextAreaElement)) return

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

    <!-- Textarea -->
    <textarea
      :value="modelValue"
      :rows="rows"
      :placeholder="placeholder"
      :disabled="disabled"
      @input="handleInput"
      class="w-full rounded-[var(--radius-md)] border bg-[var(--bg-surface)] px-3 py-2
             text-[var(--text-sm)] placeholder:text-[var(--text-disabled)]
             focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2
             disabled:cursor-not-allowed disabled:opacity-50 transition-all duration-200 resize-none"
      :class="error
        ? 'border-[var(--color-disc-d)] focus-visible:ring-[var(--color-disc-d)]'
        : 'border-[var(--border-color)] focus-visible:ring-[var(--color-primary)]'
      "
    />

    <!-- Error -->
    <span
      v-if="error"
      class="text-[var(--text-xs)] text-[var(--color-disc-d)] font-[var(--fw-medium)]"
    >
      {{ error }}
    </span>
  </div>
</template>
