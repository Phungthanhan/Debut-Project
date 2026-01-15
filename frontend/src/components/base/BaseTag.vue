<template>
    <span :class="[
        'inline-flex items-center gap-1.5 rounded-[var(--radius-sm)] border font-[var(--fw-medium)] transition-colors',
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
import { X } from 'lucide-vue-next';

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

const emit = defineEmits(['close']);

const emitClose = (event) => {
    if (props.onClose) {
        props.onClose(event);
    }
    emit('close', event);
};

// CẬP NHẬT: Mapping sử dụng Variables
const variantClasses = {
    // Blue: Dùng màu DISC-C (Xanh dương)
    blue: 'bg-[var(--color-disc-c-bg)] text-[var(--color-disc-c)] border-[var(--color-disc-c)]/20',

    // Purple: Dùng màu Royal (Tím)
    purple: 'bg-[var(--color-royal-bg)] text-[var(--color-royal)] border-[var(--color-royal)]/20',

    // Dark: Dùng màu Text Primary (Đen/Xám đậm)
    dark: 'bg-[var(--bg-hover)] text-[var(--text-primary)] border-[var(--border-color)]',

    // Light: Dùng màu nền trắng
    light: 'bg-[var(--bg-surface)] text-[var(--text-secondary)] border-[var(--border-color)]',
};

// Cập nhật font size từ variables
const sizeClasses = {
    sm: 'text-[var(--text-xs)] px-2 py-0.5',
    md: 'text-[var(--text-sm)] px-2.5 py-1',
    lg: 'text-[var(--text-base)] px-3 py-1.5',
};
</script>