<template>
    <div :class="[
        'relative flex shrink-0 overflow-hidden rounded-full bg-gray-200',
        sizeClasses[size],
        props.class
    ]" data-slot="avatar">
        <img v-if="src && !imageError" :src="src" :alt="alt || name" class="aspect-square h-full w-full object-cover"
            data-slot="avatar-image" @error="handleImageError" />

        <div v-else :class="[
            'flex h-full w-full items-center justify-center rounded-full text-sm font-medium',
            name ? getRandomColor(name) : 'bg-slate-200 text-slate-600'
        ]" data-slot="avatar-fallback">
            <span v-if="name">{{ getInitials(name) }}</span>
            <User v-else class="w-1/2 h-1/2" />
        </div>
    </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { User } from 'lucide-vue-next';

// Định nghĩa Props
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

// State xử lý lỗi ảnh
const imageError = ref(false);

// Reset lỗi khi src thay đổi (để load lại ảnh mới nếu src đổi)
watch(() => props.src, () => {
    imageError.value = false;
});

const handleImageError = () => {
    imageError.value = true;
};

// Logic: Lấy chữ cái đầu (VD: Nguyen Van An -> NA)
const getInitials = (name) => {
    if (!name) return '';
    const parts = name.trim().split(' ');
    if (parts.length === 1) return parts[0][0].toUpperCase();
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
};

// Logic: Tạo màu nền ngẫu nhiên dựa trên tên
const getRandomColor = (name) => {
    const colors = [
        'bg-blue-600 text-white',
        'bg-indigo-600 text-white',
        'bg-purple-600 text-white',
        'bg-slate-700 text-white',
        'bg-emerald-600 text-white',
        'bg-orange-600 text-white',
    ];
    // Tính hash đơn giản từ tên để luôn ra cùng một màu cho một tên
    const hash = name.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0);
    return colors[hash % colors.length];
};

// Mapping kích thước
const sizeClasses = {
    sm: 'w-8 h-8 text-xs',
    md: 'w-10 h-10 text-sm',
    lg: 'w-16 h-16 text-lg',
    xl: 'w-24 h-24 text-2xl',
};
</script>