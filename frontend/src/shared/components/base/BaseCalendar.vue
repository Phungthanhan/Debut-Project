<script setup lang="ts">
import { computed, type HTMLAttributes } from 'vue'
import {
  CalendarRoot,
  type CalendarRootEmits,
  type CalendarRootProps,
  CalendarCell,
  CalendarCellTrigger,
  CalendarGrid,
  CalendarGridBody,
  CalendarGridHead,
  CalendarGridRow,
  CalendarHeadCell,
  CalendarHeader,
  CalendarHeading,
  CalendarNext, // SỬA: Đổi tên từ CalendarNextTrigger
  CalendarPrev, // SỬA: Đổi tên từ CalendarPrevTrigger
} from 'radix-vue'
import { ChevronLeft, ChevronRight } from 'lucide-vue-next'
import { cn } from '@/shared/utils/cn' // Đảm bảo đường dẫn đúng
import { buttonVariants } from './BaseButton.vue' // Đảm bảo đường dẫn đúng

const props = defineProps<CalendarRootProps & { class?: HTMLAttributes['class'] }>()

const emits = defineEmits<CalendarRootEmits>()

const delegatedProps = computed(() => {
  const { class: _, ...delegated } = props
  return delegated
})
</script>

<template>
  <CalendarRoot
    v-slot="{ grid, weekDays }"
    :class="cn('p-3', props.class)"
    v-bind="delegatedProps"
    @update:model-value="(v) => emits('update:modelValue', v)"
  >
    <CalendarHeader class="flex justify-center pt-1 relative items-center w-full">
      <CalendarHeading class="text-sm font-medium" />
      
      <CalendarPrev
        :class="cn(
          buttonVariants({ variant: 'outline' }),
          'h-7 w-7 bg-transparent p-0 opacity-50 hover:opacity-100 absolute left-1'
        )"
      >
        <ChevronLeft class="h-4 w-4" />
      </CalendarPrev>

      <CalendarNext
        :class="cn(
          buttonVariants({ variant: 'outline' }),
          'h-7 w-7 bg-transparent p-0 opacity-50 hover:opacity-100 absolute right-1'
        )"
      >
        <ChevronRight class="h-4 w-4" />
      </CalendarNext>
    </CalendarHeader>

    <div class="flex flex-col sm:flex-row space-y-4 sm:space-x-4 sm:space-y-0 mt-4">
      <CalendarGrid v-for="month in grid" :key="month.value.toString()" class="w-full border-collapse space-y-1">
        <CalendarGridHead>
          <CalendarGridRow class="flex">
            <CalendarHeadCell
              v-for="day in weekDays"
              :key="day"
              class="text-muted-foreground rounded-md w-9 font-normal text-[0.8rem]"
            >
              {{ day }}
            </CalendarHeadCell>
          </CalendarGridRow>
        </CalendarGridHead>

        <CalendarGridBody class="grid">
          <CalendarGridRow v-for="(weekDates, index) in month.rows" :key="index" class="flex w-full mt-2">
            <CalendarCell
              v-for="weekDate in weekDates"
              :key="weekDate.toString()"
              :date="weekDate"
              :class="cn(
                'relative p-0 text-center text-sm focus-within:relative focus-within:z-20',
                'data-[selected]:bg-accent data-[selected]:text-accent-foreground',
                'data-[outside]:text-muted-foreground data-[outside]:opacity-50',
                props.modelValue && Array.isArray(props.modelValue) 
                  ? '[&:has([data-selected])]:rounded-r-md [&:has([data-selected][data-selection-start])]:rounded-l-md first:[&:has([data-selected])]:rounded-l-md last:[&:has([data-selected])]:rounded-r-md' 
                  : '[&:has([data-selected])]:rounded-md'
              )"
            >
              <CalendarCellTrigger
                :day="weekDate"
                :month="month.value"
                :class="cn(
                  buttonVariants({ variant: 'ghost' }),
                  'h-9 w-9 p-0 font-normal aria-selected:opacity-100',
                  'data-[selected]:bg-primary data-[selected]:text-primary-foreground data-[selected]:hover:bg-primary data-[selected]:hover:text-primary-foreground data-[selected]:focus:bg-primary data-[selected]:focus:text-primary-foreground',
                  'data-[today]:bg-accent data-[today]:text-accent-foreground',
                  'data-[disabled]:text-muted-foreground data-[disabled]:opacity-50',
                  'data-[outside]:text-muted-foreground data-[outside]:opacity-50 data-[outside]:aria-selected:bg-accent/50 data-[outside]:aria-selected:text-muted-foreground data-[outside]:aria-selected:opacity-30'
                )"
              />
            </CalendarCell>
          </CalendarGridRow>
        </CalendarGridBody>
      </CalendarGrid>
    </div>
  </CalendarRoot>
</template>