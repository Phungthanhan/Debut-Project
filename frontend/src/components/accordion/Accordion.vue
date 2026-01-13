<script>
import { h, defineComponent } from 'vue'
// Đổi tên các import từ thư viện để tránh trùng lặp
import {
    AccordionRoot as RadixAccordionRoot,
    AccordionItem as RadixAccordionItem,
    AccordionHeader as RadixAccordionHeader,
    AccordionTrigger as RadixAccordionTrigger,
    AccordionContent as RadixAccordionContent
} from 'radix-vue'
import { ChevronDown } from 'lucide-vue-next'

// 1. Accordion Root
export const Accordion = defineComponent({
    props: ['class', 'type', 'collapsible', 'defaultValue', 'modelValue'],
    emits: ['update:modelValue'],
    setup(props, { slots, emit }) {
        return () => h(RadixAccordionRoot, {
            ...props,
            class: props.class,
            'data-slot': 'accordion',
            'onUpdate:modelValue': (val) => emit('update:modelValue', val)
        }, slots)
    }
})

// 2. Accordion Item
export const AccordionItem = defineComponent({
    props: ['class', 'value', 'disabled'],
    setup(props, { slots }) {
        return () => h(RadixAccordionItem, {
            ...props,
            class: ['border-b last:border-b-0', props.class],
            'data-slot': 'accordion-item'
        }, slots)
    }
})

// 3. Accordion Trigger
export const AccordionTrigger = defineComponent({
    props: ['class'],
    setup(props, { slots }) {
        return () => h(RadixAccordionHeader, { class: 'flex' }, () =>
            h(RadixAccordionTrigger, {
                ...props,
                'data-slot': 'accordion-trigger',
                class: [
                    'focus-visible:border-ring focus-visible:ring-ring/50 flex flex-1 items-start justify-between gap-4 rounded-md py-4 text-left text-sm font-medium transition-all outline-none hover:underline focus-visible:ring-[3px] disabled:pointer-events-none disabled:opacity-50 [&[data-state=open]>svg]:rotate-180',
                    props.class
                ]
            }, () => [
                slots.default?.(),
                h(ChevronDown, {
                    class: 'text-muted-foreground pointer-events-none size-4 shrink-0 translate-y-0.5 transition-transform duration-200'
                })
            ])
        )
    }
})

// 4. Accordion Content
export const AccordionContent = defineComponent({
    props: ['class'],
    setup(props, { slots }) {
        return () => h(RadixAccordionContent, {
            'data-slot': 'accordion-content',
            class: 'data-[state=closed]:animate-accordion-up data-[state=open]:animate-accordion-down overflow-hidden text-sm'
        }, () => h('div', {
            class: ['pt-0 pb-4', props.class]
        }, slots.default?.()))
    }
})

export default Accordion
</script>