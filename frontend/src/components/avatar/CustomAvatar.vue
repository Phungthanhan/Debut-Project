<template>
    <Avatar :class="[sizeClasses[size], props.class]">

        <AvatarImage v-if="src && !imageError" :src="src" :alt="alt || name" @error="handleImageError" />

        <AvatarFallback :class="[
            'flex h-full w-full items-center justify-center rounded-full',
            name ? getRandomColor(name) : 'bg-slate-200 text-slate-600'
        ]">
            <span v-if="name">{{ getInitials(name) }}</span>
            <User v-else class="w-1/2 h-1/2" />
        </AvatarFallback>

    </Avatar>
</template>

<script setup>
import { ref } from 'vue';
import { User } from 'lucide-vue-next';

import Avatar from './Avatar.vue';
import AvatarFallback from './AvatarFallback.vue';
import AvatarImage from './AvatarImage.vue';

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

const handleImageError = () => {
    imageError.value = true;
};

// Lấy chữ cái đầu (VD: Nguyen Van A -> NA)
const getInitials = (name) => {
    if (!name) return '';
    const parts = name.trim().split(' ');
    if (parts.length === 1) return parts[0][0].toUpperCase();
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
};

// Tạo màu nền ngẫu nhiên dựa trên tên để mỗi người dùng có 1 màu riêng cố định
const getRandomColor = (name) => {
    const colors = [
        'bg-blue-600 text-white',
        'bg-indigo-600 text-white',
        'bg-purple-600 text-white',
        'bg-slate-700 text-white',
        'bg-emerald-600 text-white',
        'bg-orange-600 text-white',
    ];
    const hash = name.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0);
    return colors[hash % colors.length];
};

const sizeClasses = {
    sm: 'w-8 h-8 text-xs',
    md: 'w-10 h-10 text-sm',
    lg: 'w-16 h-16 text-lg',
    xl: 'w-24 h-24 text-2xl',
};
</script>