<template>
    <div :class="[
        'relative flex shrink-0 overflow-hidden rounded-full bg-[var(--bg-hover)]',
        sizeClasses[size],
        props.class
    ]" data-slot="avatar">
        <img v-if="src && !imageError" :src="src" :alt="alt || name" class="aspect-square h-full w-full object-cover"
            data-slot="avatar-image" @error="handleImageError" />

        <div v-else :class="[
            'flex h-full w-full items-center justify-center rounded-full font-[var(--fw-medium)]',
            // Nếu có tên thì lấy màu random, không thì dùng màu mặc định (bg-hover + text-secondary)
            name ? getRandomColor(name) : 'bg-[var(--bg-hover)] text-[var(--text-secondary)]'
        ]" data-slot="avatar-fallback">
            <span v-if="name">{{ getInitials(name) }}</span>
            <User v-else class="w-1/2 h-1/2" />
        </div>
    </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { User } from 'lucide-vue-next';

const props = defineProps({
    src: { type: String, default: '' },
    alt: { type: String, default: '' },
    name: { type: String, default: '' },
    size: {
        type: String,
        default: 'md',
        validator: (v) => ['sm', 'md', 'lg', 'xl'].includes(v)
    },
    class: { type: String, default: '' }
});

const imageError = ref(false);

watch(() => props.src, () => {
    imageError.value = false;
});

const handleImageError = () => {
    imageError.value = true;
};

const getInitials = (name) => {
    if (!name) return '';
    const parts = name.trim().split(' ');
    if (parts.length === 1) return parts[0][0].toUpperCase();
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
};

// Cập nhật danh sách màu sử dụng CSS Variables
const getRandomColor = (name) => {
    const colors = [
        'bg-[var(--color-primary)] text-[var(--text-white)]', // Primary Blue
        'bg-[var(--color-royal)] text-[var(--text-white)]',   // Royal Purple
        'bg-[var(--color-disc-d)] text-[var(--text-white)]',  // DISC D (Red)
        'bg-[var(--color-disc-i)] text-[var(--text-primary)]', // DISC I (Yellow - chữ màu tối)
        'bg-[var(--color-disc-s)] text-[var(--text-white)]',  // DISC S (Green)
        'bg-[var(--color-disc-c)] text-[var(--text-white)]',  // DISC C (Blue)
    ];
    const hash = name.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0);
    return colors[hash % colors.length];
};

// Cập nhật kích thước font chữ theo variables
const sizeClasses = {
    sm: 'w-8 h-8 text-[var(--text-xs)]',
    md: 'w-10 h-10 text-[var(--text-sm)]',
    lg: 'w-16 h-16 text-[var(--text-lg)]',
    xl: 'w-24 h-24 text-[var(--text-xl)]',
};
</script>