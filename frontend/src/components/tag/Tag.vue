<template>
    <span :class="[
        'inline-flex items-center gap-1.5 rounded-md border font-medium transition-colors',
        variantClasses[variant],
        sizeClasses[size],
        props.class
    ]">
        <slot />

        <button v-if="onClose" type="button" @click="emitClose"
            class="hover:opacity-70 transition-opacity focus:outline-none">
            <X :class="size === 'sm' ? 'w-3 h-3' : 'w-4 h-4'" />
        </button>
    </span>
</template>

<script setup>
import { X } from 'lucide-vue-next'; // Sử dụng thư viện cho Vue

// Định nghĩa props với giá trị mặc định (giống TagProps)
const props = defineProps({
    variant: {
        type: String,
        default: 'blue',
        validator: (value) => ['blue', 'purple', 'dark', 'light'].includes(value)
    },
    size: {
        type: String,
        default: 'md',
        validator: (value) => ['sm', 'md', 'lg'].includes(value)
    },
    onClose: {
        type: Function,
        default: null
    },
    class: {
        type: String,
        default: ''
    }
});

// Định nghĩa emits để báo hiệu sự kiện đóng cho component cha
const emit = defineEmits(['close']);

const emitClose = (event) => {
    if (props.onClose) {
        props.onClose(event);
    }
    emit('close', event);
};

// Mapping các class Tailwind
const variantClasses = {
    blue: 'bg-blue-100 text-blue-800 border-blue-200',
    purple: 'bg-purple-100 text-purple-800 border-purple-200',
    dark: 'bg-slate-100 text-slate-800 border-slate-200',
    light: 'bg-white text-slate-700 border-slate-300',
};

const sizeClasses = {
    sm: 'text-xs px-2 py-0.5',
    md: 'text-sm px-2.5 py-1',
    lg: 'text-base px-3 py-1.5',
};
</script>