<script setup lang="ts">
import { provide, reactive } from "vue";

/**
 * FORM CONTEXT TYPE
 */
export interface FormContext {
  errors: Record<string, string>;
  setError: (name: string, message: string) => void;
  clearError: (name: string) => void;
  clearAllErrors: () => void;
}

/**
 * FORM STATE
 */
const formState = reactive<FormContext>({
  errors: {},

  setError(name, message) {
    this.errors[name] = message;
  },

  clearError(name) {
    delete this.errors[name];
  },

  clearAllErrors() {
    Object.keys(this.errors).forEach((key) => delete this.errors[key]);
  },
});

/**
 * PROVIDE CONTEXT
 */
provide("BaseForm", formState);

/**
 * EMITS
 */
const emit = defineEmits<{
  (e: "submit"): void;
}>();

/**
 * SUBMIT HANDLER
 */
function handleSubmit(event: Event) {
  event.preventDefault();
  emit("submit");
}
</script>

<template>
  <form
    class="space-y-[var(--spacing-4)]"
    @submit="handleSubmit"
  >
    <slot />
  </form>
</template>
