<script>
import { h, defineComponent, computed } from 'vue'
import {
    AccordionRoot,
    AccordionItem as RadixAccordionItem,
    AccordionHeader,
    AccordionTrigger as RadixAccordionTrigger,
    AccordionContent as RadixAccordionContent
} from 'radix-vue'
import { ChevronDown } from 'lucide-vue-next'
import { cn } from '@/shared/utils/cn' // Đảm bảo đường dẫn đúng

// 1. Accordion Root
export const Accordion = defineComponent({
    name: 'BaseAccordion',
    props: ['class', 'type', 'collapsible', 'defaultValue', 'modelValue'],
    emits: ['update:modelValue'],
    setup(props, { slots, emit }) {
        const delegatedProps = computed(() => {
            const { class: _, ...delegated } = props
            return delegated
        })

        return () => h(AccordionRoot, {
            ...delegatedProps.value,
            class: props.class,
            'data-slot': 'accordion',
            'onUpdate:modelValue': (val) => emit('update:modelValue', val)
        }, slots)
    }
})

// 2. Accordion Item
export const AccordionItem = defineComponent({
    name: 'AccordionItem',
    props: ['class', 'value', 'disabled'],
    setup(props, { slots }) {
        const delegatedProps = computed(() => {
            const { class: _, ...delegated } = props
            return delegated
        })

        return () => h(RadixAccordionItem, {
            ...delegatedProps.value,
            // Sử dụng biến border-color từ variables.css
            class: cn('border-b border-b-[var(--border-color)] last:border-b-0', props.class),
            'data-slot': 'accordion-item'
        }, slots)
    }
})

// 3. Accordion Trigger
export const AccordionTrigger = defineComponent({
    name: 'AccordionTrigger',
    props: ['class'],
    setup(props, { slots }) {
        return () => h(AccordionHeader, { class: 'flex' }, () =>
            h(RadixAccordionTrigger, {
                ...props,
                'data-slot': 'accordion-trigger',
                // Cập nhật style dùng biến CSS
                class: cn(
                    'focus-visible:ring-[var(--color-primary)]/50 flex flex-1 items-start justify-between gap-4 rounded-[var(--radius-md)] py-4 text-left text-[var(--text-sm)] font-[var(--fw-medium)] text-[var(--text-primary)] transition-all outline-none hover:underline focus-visible:ring-[3px] disabled:pointer-events-none disabled:opacity-50 [&[data-state=open]>svg]:rotate-180',
                    props.class
                )
            }, () => [
                slots.default?.(),
                h(ChevronDown, {
                    // Dùng biến text-secondary cho icon
                    class: 'text-[var(--text-secondary)] pointer-events-none size-4 shrink-0 translate-y-0.5 transition-transform duration-200'
                })
            ])
        )
    }
})

// 4. Accordion Content
export const AccordionContent = defineComponent({
    name: 'AccordionContent',
    props: ['class'],
    setup(props, { slots }) {
        return () => h(RadixAccordionContent, {
            'data-slot': 'accordion-content',
            class: 'data-[state=closed]:animate-accordion-up data-[state=open]:animate-accordion-down overflow-hidden text-[var(--text-sm)]'
        }, () => h('div', {
            // Dùng biến text-secondary cho nội dung
            class: cn('pt-0 pb-4 text-[var(--text-secondary)]', props.class)
        }, slots.default?.()))
    }
})

// Xuất mặc định là Accordion Root để có thể import như: import Accordion from '...'
export default Accordion
</script>