<script setup lang="ts">
import { ref } from 'vue';
import BaseInput from '@/shared/components/base/BaseInput.vue';

// Kế thừa props giống hệt BaseInput (trừ type)
interface Props {
  modelValue: string;
  label?: string;
  placeholder?: string;
  error?: string;
  required?: boolean;
}

defineProps<Props>();
defineEmits(['update:modelValue']);

const showPassword = ref(false);

const toggleShow = () => {
  showPassword.value = !showPassword.value;
};
</script>

<template>
  <div class="relative w-full">
    <BaseInput
      :model-value="modelValue"
      :label="label"
      :placeholder="placeholder"
      :error="error"
      :required="required"
      :type="showPassword ? 'text' : 'password'"
      @update:modelValue="$emit('update:modelValue', $event)"
    >
      <template #suffix>
        <button 
          type="button"
          @click="toggleShow" 
          class="text-[var(--text-disabled)] hover:text-[var(--text-secondary)] focus:outline-none transition-colors"
          tabindex="-1"
        >
          <svg v-if="showPassword" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24"/>
            <path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68"/>
            <path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7c.44 0 .87-.03 1.28-.09"/>
            <line x1="2" x2="22" y1="2" y2="22"/>
          </svg>
          
          <svg v-else xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z"/>
            <circle cx="12" cy="12" r="3"/>
          </svg>
        </button>
      </template>
    </BaseInput>
  </div>
</template>