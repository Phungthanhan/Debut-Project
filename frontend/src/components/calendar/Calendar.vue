<script setup lang="ts">
import { computed } from 'vue';
import { ChevronLeft, ChevronRight } from 'lucide-vue-next';
import { DatePicker } from 'v-calendar';
import 'v-calendar/dist/style.css';


interface CalendarProps {
  modelValue?: any;
  className?: string;
  showOutsideDays?: boolean;
}

const props = withDefaults(defineProps<CalendarProps>(), {
  showOutsideDays: true,
});

const emit = defineEmits(['update:modelValue']);

// Tùy chỉnh các class để khớp hoàn toàn với Shadcn UI
const calendarAttributes = computed(() => [
  {
    key: 'today',
    highlight: {
      class: 'bg-accent text-accent-foreground',
    },
    dates: new Date(),
  },
]);
</script>

<template>
  <div :class="['p-3', props.className]">
    <DatePicker
      :model-value="modelValue"
      @update:model-value="val => emit('update:modelValue', val)"
      :show-outside-days="showOutsideDays"
      borderless
      transparent
      trim-weeks
      class="shadcn-calendar"
    >
     

      </DatePicker>
  </div>
</template>

<style lang="css">
/* Ghi đè style của v-calendar để giống hệt Shadcn React */
.shadcn-calendar .vc-container {
  @apply border-none font-sans;
}

.shadcn-calendar .vc-header {
  @apply flex justify-center pt-1 relative items-center w-full mb-4;
}

.shadcn-calendar .vc-title {
  @apply text-sm font-medium bg-transparent border-none p-0;
}

.shadcn-calendar .vc-weeks {
  @apply w-full border-collapse space-x-1;
}

.shadcn-calendar .vc-weekday {
  @apply text-muted-foreground rounded-md w-8 font-normal text-[0.8rem] h-8 flex items-center justify-center;
}

.shadcn-calendar .vc-day {
  @apply size-8 p-0 font-normal relative text-center text-sm focus-within:relative focus-within:z-20;
}

.shadcn-calendar .vc-day-content {
  @apply size-8 p-0 font-normal flex items-center justify-center rounded-md transition-colors hover:bg-accent hover:text-accent-foreground;
}

.shadcn-calendar .vc-highlight {
  @apply bg-primary text-primary-foreground rounded-md !important;
}

.shadcn-calendar .vc-day-content.vc-focusable:focus {
  @apply bg-primary text-primary-foreground;
}

.shadcn-calendar .vc-day.is-not-in-month .vc-day-content {
  @apply text-muted-foreground opacity-50;
}
</style>