<script setup lang="ts">
import { computed, inject } from "vue";

interface FormContext {
  errors: Record<string, string>;
}

const form = inject<FormContext | null>("BaseForm", null);

const props = withDefaults(
  defineProps<{
    for?: string;
    required?: boolean;
    disabled?: boolean;
    customClass?: string;
  }>(),
  {
    required: false,
    disabled: false,
  }
);

const hasError = computed(() => {
  if (!props.for || !form) return false;
  return Boolean(form.errors?.[props.for]);
});

const labelClass = computed(() => [
  "block mb-[var(--spacing-1)] text-[var(--text-sm)] font-[var(--fw-medium)]",
  props.disabled ? "opacity-50 cursor-not-allowed" : "",
  hasError.value
    ? "text-[var(--color-disc-d)]"
    : "text-[var(--text-primary)]",
  props.customClass ?? "",
]);
</script>

<template>
  <label
    :for="for"
    :class="labelClass"
  >
    <slot />
    <span
      v-if="required"
      class="ml-1 text-[var(--color-disc-d)]"
    >
      *
    </span>
  </label>
</template>
