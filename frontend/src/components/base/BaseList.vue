<script>
import { h } from 'vue'

export const ListItem = {
    props: {
        title: { type: [String, Object], default: '' },
        description: { type: [String, Object], default: '' },
        onClick: { type: Function, default: null }
    },
    setup(props, { slots }) {
        const renderContent = (slotName, propValue) => {
            return slots[slotName] ? slots[slotName]() : propValue
        }

        return () => h(
            'div',
            {
                class: [
                    // Cập nhật border color và hover bg
                    'flex items-center gap-3 p-4 border-b border-[var(--border-color)] last:border-b-0',
                    props.onClick ? 'cursor-pointer hover:bg-[var(--bg-hover)] transition-colors' : ''
                ],
                onClick: props.onClick
            },
            [
                slots.avatar ? h('div', { class: 'flex-shrink-0' }, slots.avatar()) : null,

                h('div', { class: 'flex-1 min-w-0' }, [
                    // Cập nhật text color
                    h('div', { class: 'font-[var(--fw-medium)] text-[var(--text-primary)]' }, renderContent('title', props.title)),

                    (slots.description || props.description)
                        ? h('div', { class: 'text-[var(--text-sm)] text-[var(--text-secondary)] mt-1' }, renderContent('description', props.description))
                        : null
                ]),

                slots.extra ? h('div', { class: 'flex-shrink-0' }, slots.extra()) : null
            ]
        )
    }
}

export const CustomList = {
    props: {
        className: { type: String, default: '' },
        class: { type: String, default: '' },
        bordered: { type: Boolean, default: true }
    },
    setup(props, { slots }) {
        return () => h(
            'div',
            {
                class: [
                    'bg-[var(--bg-surface)] rounded-[var(--radius-md)] overflow-hidden',
                    props.bordered ? 'border border-[var(--border-color)]' : '',
                    props.className,
                    props.class
                ]
            },
            slots.default ? slots.default() : null
        )
    }
}

export default CustomList
</script>