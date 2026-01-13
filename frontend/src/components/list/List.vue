<script>
import { h } from 'vue'

// 1. Thành phần ListItem
export const ListItem = {
    props: {
        onClick: { type: Function, default: null }
    },
    setup(props, { slots }) {
        return () => h(
            'div',
            {
                class: [
                    'flex items-center gap-3 p-4 border-b border-slate-200 last:border-b-0',
                    props.onClick ? 'cursor-pointer hover:bg-slate-50 transition-colors' : ''
                ],
                onClick: props.onClick
            },
            [
                // Avatar slot
                slots.avatar ? h('div', { class: 'flex-shrink-0' }, slots.avatar()) : null,

                // Content Area
                h('div', { class: 'flex-1 min-w-0' }, [
                    h('div', { class: 'font-medium text-slate-900' }, slots.title ? slots.title() : null),
                    slots.description ? h('div', { class: 'text-sm text-slate-600 mt-1' }, slots.description()) : null
                ]),

                // Extra slot
                slots.extra ? h('div', { class: 'flex-shrink-0' }, slots.extra()) : null
            ]
        )
    }
}

// 2. Thành phần CustomList (Vỏ bọc ngoài)
export const CustomList = {
    props: {
        className: { type: String, default: '' },
        bordered: { type: Boolean, default: true }
    },
    setup(props, { slots }) {
        return () => h(
            'div',
            {
                class: [
                    'bg-white rounded-lg overflow-hidden',
                    props.bordered ? 'border border-slate-200' : '',
                    props.className
                ]
            },
            slots.default ? slots.default() : null
        )
    }
}

// Xuất mặc định là danh sách chính
export default CustomList
</script>