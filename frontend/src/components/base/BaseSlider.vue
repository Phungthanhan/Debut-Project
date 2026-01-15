<script setup lang="ts">
import { computed } from 'vue'

/* =========================
   PROPS & EMITS
========================= */
interface SliderProps {
  modelValue: number
  min?: number
  max?: number
  step?: number
  disabled?: boolean
  label?: string
  showValue?: boolean
}

const props = withDefaults(defineProps<SliderProps>(), {
  min: 0,
  max: 100,
  step: 1,
  disabled: false,
  showValue: false,
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: number): void
}>()

/* =========================
   LOGIC
========================= */
const percentage = computed(() => {
  const range = props.max - props.min
  if (range <= 0) return 0
  return ((props.modelValue - props.min) / range) * 100
})

const handleInput = (event: Event) => {
  const target = event.target as HTMLInputElement
  emit('update:modelValue', Number(target.value))
}
</script>

<template>
  <div class="w-full space-y-2">
    <!-- Label -->
    <div
      v-if="label"
      class="flex justify-between text-[var(--text-sm)]"
    >
      <span class="text-[var(--text-primary)]">
        {{ label }}
      </span>

      <span
        v-if="showValue"
        class="text-[var(--text-secondary)]"
      >
        {{ modelValue }}
      </span>
    </div>

    <!-- Slider -->
    <div class="relative w-full">
      <!-- Track -->
      <div
        class="relative h-2 w-full rounded-full bg-[var(--border-color)]"
        :class="disabled ? 'opacity-50' : ''"
      >
        <!-- Active range -->
        <div
          class="absolute left-0 top-0 h-full rounded-full bg-[var(--color-primary)]"
          :style="{ width: percentage + '%' }"
        />
      </div>

      <!-- Input -->
      <input
        type="range"
        class="absolute top-1/2 left-0 w-full -translate-y-1/2
               appearance-none bg-transparent cursor-pointer
               focus:outline-none"
        :min="min"
        :max="max"
        :step="step"
        :value="modelValue"
        :disabled="disabled"
        @input="handleInput"
      />
    </div>
  </div>
</template>

<style scoped>
/* =========================
   RANGE THUMB STYLING
========================= */

/* Chrome / Edge */
input[type='range']::-webkit-slider-thumb {
  -webkit-appearance: none;
  height: 20px;
  width: 20px;
  border-radius: 9999px;
  background: white;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
  cursor: pointer;
}

/* Firefox */
input[type='range']::-moz-range-thumb {
  height: 20px;
  width: 20px;
  border-radius: 9999px;
  background: white;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
  cursor: pointer;
}
</style>
