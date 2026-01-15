<script>
import { h } from 'vue'

// 1. Thành phần ListItem
export const ListItem = {
    props: {
        // Thêm props title và description để hỗ trợ truyền string trực tiếp
        title: { type: [String, Object], default: '' },
        description: { type: [String, Object], default: '' },
        onClick: { type: Function, default: null }
    },
    setup(props, { slots }) {
        // Helper: Ưu tiên Slot -> Nếu không có thì hiển thị Prop
        const renderContent = (slotName, propValue) => {
            return slots[slotName] ? slots[slotName]() : propValue
        }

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
                    // Title: Hỗ trợ cả Slot và Prop
                    h('div', { class: 'font-medium text-slate-900' }, renderContent('title', props.title)),

                    // Description: Hỗ trợ cả Slot và Prop (chỉ render nếu có dữ liệu)
                    (slots.description || props.description)
                        ? h('div', { class: 'text-sm text-slate-600 mt-1' }, renderContent('description', props.description))
                        : null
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
        className: { type: String, default: '' }, // React dùng className
        class: { type: String, default: '' },     // Vue dùng class
        bordered: { type: Boolean, default: true }
    },
    setup(props, { slots }) {
        return () => h(
            'div',
            {
                class: [
                    'bg-white rounded-lg overflow-hidden',
                    props.bordered ? 'border border-slate-200' : '',
                    // Gộp cả props.className (từ React convert sang) và props.class (chuẩn Vue)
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