<script setup lang="ts">
interface SwitchProps {
  modelValue: boolean
  label?: string
  disabled?: boolean
  size?: 'sm' | 'md' | 'lg'
}

const props = withDefaults(defineProps<SwitchProps>(), {
  modelValue: false,
  disabled: false,
  size: 'md',
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
}>()

const toggle = () => {
  if (props.disabled) return
  emit('update:modelValue', !props.modelValue)
}
</script>

<template>
  <label class="inline-flex items-center gap-2 cursor-pointer">
    <!-- Switch -->
    <button
      type="button"
      role="switch"
      :aria-checked="modelValue"
      :disabled="disabled"
      @click="toggle"
      class="relative inline-flex shrink-0 rounded-full transition-colors
             focus-visible:outline-none focus-visible:ring-2
             focus-visible:ring-[var(--color-primary)]
             disabled:cursor-not-allowed disabled:opacity-50"
      :class="[
        size === 'sm' ? 'h-4 w-7' : '',
        size === 'md' ? 'h-5 w-9' : '',
        size === 'lg' ? 'h-6 w-11' : '',
        modelValue
          ? 'bg-[var(--color-primary)]'
          : 'bg-[var(--border-color)]'
      ]"
    >
      <!-- Thumb -->
      <span
        class="pointer-events-none absolute top-1/2 -translate-y-1/2 rounded-full
               bg-white shadow transition-transform"
        :class="[
          size === 'sm' ? 'h-3 w-3 left-0.5' : '',
          size === 'md' ? 'h-4 w-4 left-0.5' : '',
          size === 'lg' ? 'h-5 w-5 left-0.5' : '',
          modelValue ? 'translate-x-full' : 'translate-x-0'
        ]"
      />
    </button>

    <!-- Label -->
    <span
      v-if="label"
      class="text-[var(--text-sm)] text-[var(--text-primary)] select-none"
    >
      {{ label }}
    </span>
  </label>
</template>
