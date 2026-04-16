<script setup lang="ts">
import { cva } from "class-variance-authority"
import { computed } from "vue"
import { cn } from "@/shared/utils/cn"

/* ================= TYPES ================= */

type CheckboxVariant = "default" | "error" | "success"

/* ================= CVA ================= */

const checkboxVariants = cva(
  "flex h-4 w-4 shrink-0 items-center justify-center rounded-[var(--radius-sm)] border transition focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[var(--color-primary)] disabled:cursor-not-allowed disabled:opacity-50",
  {
    variants: {
      variant: {
        default: "border-[var(--border-color)] bg-[var(--bg-surface)]",
        error: "border-[var(--color-disc-d)]",
        success: "border-[var(--color-disc-s)]",
      },
      checked: {
        true: "bg-[var(--color-primary)] border-[var(--color-primary)] text-white",
        false: "",
      },
    },
    defaultVariants: {
      variant: "default",
      checked: false,
    },
  }
)

/* ================= PROPS ================= */

const props = defineProps<{
  modelValue?: boolean
  variant?: CheckboxVariant
  label?: string
  disabled?: boolean
  class?: string
}>()

const emit = defineEmits<{
  (e: "update:modelValue", value: boolean): void
}>()

/* ================= COMPUTED ================= */

const isChecked = computed<boolean>(() => !!props.modelValue)

const boxClass = computed(() =>
  cn(
    checkboxVariants({
      variant: props.variant,
      checked: isChecked.value,
    }),
    props.class
  )
)

const toggle = () => {
  if (!props.disabled) {
    emit("update:modelValue", !isChecked.value)
  }
}
</script>

<template>
  <label
    class="inline-flex items-center gap-2"
    :class="disabled ? 'cursor-not-allowed opacity-50' : 'cursor-pointer'"
  >
    <!-- Native input (hidden) -->
    <input
      type="checkbox"
      class="sr-only"
      :checked="isChecked"
      :disabled="disabled"
      @change="toggle"
    />

    <!-- Checkbox box -->
    <span :class="boxClass">
      <svg
        v-if="isChecked"
        class="h-3 w-3"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="3"
        stroke-linecap="round"
        stroke-linejoin="round"
      >
        <polyline points="20 6 9 17 4 12" />
      </svg>
    </span>

    <!-- Label text -->
    <span
      v-if="label"
      class="text-[var(--text-sm)] text-[var(--text-primary)]"
    >
      {{ label }}
    </span>
  </label>
</template>
