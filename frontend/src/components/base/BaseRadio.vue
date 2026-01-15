<script setup lang="ts">
import { computed } from "vue"

/* =========================
   PROPS & EMITS
========================= */
const props = defineProps<{
  modelValue?: string | number
  value: string | number
  label?: string
  size?: "sm" | "md"
  disabled?: boolean
  class?: string
}>()

const emit = defineEmits<{
  (e: "update:modelValue", value: string | number): void
}>()

/* =========================
   COMPUTED
========================= */
const checked = computed(() => props.modelValue === props.value)

const sizeClass = computed(() => {
  switch (props.size) {
    case "sm":
      return "h-4 w-4"
    default:
      return "h-5 w-5"
  }
})

const radioClass = computed(() => {
  let base =
    "flex items-center justify-center rounded-full border transition"

  if (checked.value) {
    base +=
      " border-[var(--color-primary)] bg-[var(--color-primary)]"
  } else {
    base += " border-[var(--border-color)] bg-white"
  }

  if (props.disabled) {
    base += " opacity-50 cursor-not-allowed"
  } else {
    base += " cursor-pointer"
  }

  if (props.class) {
    base += ` ${props.class}`
  }

  return base
})

/* =========================
   METHODS
========================= */
function select() {
  if (props.disabled) return
  emit("update:modelValue", props.value)
}
</script>

<template>
  <label class="inline-flex items-center gap-2">
    <button
      type="button"
      role="radio"
      :aria-checked="checked"
      :disabled="disabled"
      :class="[radioClass, sizeClass]"
      @click="select"
    >
      <span
        v-if="checked"
        class="h-2 w-2 rounded-full bg-white"
      />
    </button>

    <span
      v-if="label"
      class="text-[var(--text-sm)] text-[var(--text-primary)]"
    >
      {{ label }}
    </span>
  </label>
</template>
