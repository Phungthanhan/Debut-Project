<script setup>
import { h, ref, computed, onMounted, onUnmounted } from 'vue';
import {
    Clock, Users, ChevronLeft, ChevronRight,
    ChevronDown, ChevronUp, Star
} from 'lucide-vue-next';
import Badge from './BaseBadge.vue';
import CustomAvatar from './BaseAvatar.vue';

const renderCard = (tag, dataSlot, defaultClass, props, slots) => {
    return h(
        tag,
        {
            ...props,
            'data-slot': dataSlot,
            class: [defaultClass, props.class]
        },
        slots.default ? slots.default() : null
    )
}

const Card = (props, { slots }) => renderCard('div', 'card', 'bg-[var(--bg-surface)] text-[var(--text-primary)] flex flex-col gap-6 rounded-[var(--radius-lg)] border border-[var(--border-color)] shadow-[var(--shadow-sm)]', props, slots)
const CardHeader = (props, { slots }) => renderCard('div', 'card-header', '@container/card-header grid auto-rows-min grid-rows-[auto_auto] items-start gap-1.5 px-6 pt-6 has-data-[slot=card-action]:grid-cols-[1fr_auto] [.border-b]:pb-6', props, slots)
const CardContent = (props, { slots }) => renderCard('div', 'card-content', 'px-6 [&:last-child]:pb-6', props, slots)
const CardFooter = (props, { slots }) => renderCard('div', 'card-footer', 'flex items-center px-6 pb-6 [.border-t]:pt-6', props, slots)

// --- PHẦN 2: LOGIC CARD ---
const props = defineProps({
    // THÊM PROP NÀY ĐỂ PHÂN LOẠI CARD
    type: { type: String, default: 'default' }, 
    variant: { type: String, default: 'shadow' },
    class: { type: String, default: '' },
    
    // Các props của Course
    title: String,
    description: String,
    image: [String, Array],
    price: Number,
    originalPrice: Number,
    rating: { type: Number, default: 0 },
    reviewCount: { type: Number, default: 0 },
    instructor: {
        type: Object,
        default: () => ({ name: '', avatar: '', title: '' })
    },
    category: String,
    duration: String,
    students: Number,
    level: String,
    fullDescription: String
});

defineEmits(['click']);

const currentImageIndex = ref(0);
const isExpanded = ref(false);

const images = computed(() => {
    if (!props.image) return ['/placeholder-image.jpg'];
    return Array.isArray(props.image) ? props.image : [props.image];
});

const hasDiscount = computed(() => props.originalPrice && props.originalPrice > props.price);
const discountPercent = computed(() => hasDiscount.value
    ? Math.round(((props.originalPrice - props.price) / props.originalPrice) * 100)
    : 0);

let interval;
onMounted(() => {
    if (images.value.length > 1) {
        interval = setInterval(() => {
            currentImageIndex.value = (currentImageIndex.value + 1) % images.value.length;
        }, 5000);
    }
});
onUnmounted(() => clearInterval(interval));

const handlePrevImage = () => {
    currentImageIndex.value = (currentImageIndex.value - 1 + images.value.length) % images.value.length;
};
const handleNextImage = () => {
    currentImageIndex.value = (currentImageIndex.value + 1) % images.value.length;
};

const formatPrice = (amount) => {
    if (amount === undefined || amount === null || isNaN(amount)) return '0 ₫';
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);
};

const formatNumber = (num) => {
    if (!num) return '0';
    return num >= 1000 ? `${(num / 1000).toFixed(1)}K` : num.toString();
};
</script>

<template>
    <div v-if="type === 'default'" 
        :class="[
            'bg-[var(--bg-surface)] text-[var(--text-primary)] rounded-[var(--radius-lg)] overflow-hidden',
            variant === 'shadow' ? 'border border-[var(--border-color)] shadow-sm' : 'border-2 shadow-none transition-all',
            props.class
        ]" 
        @click="$emit('click')">
        <slot />
    </div>

    <Card v-else-if="type === 'course'" 
        class="group cursor-pointer overflow-hidden transition-all duration-300 hover:shadow-[var(--shadow-lg)]"
        @click="$emit('click')">
        
        <CardHeader class="p-0 relative">
            <div class="relative aspect-video overflow-hidden bg-[var(--bg-hover)]">
                <img :src="images[currentImageIndex]" :alt="title"
                    class="w-full h-full object-cover transition-transform duration-300 group-hover:scale-105" />

                <Badge v-if="category" variant="outline"
                    class="absolute top-3 left-3 bg-[var(--bg-surface)]/90 text-[var(--text-primary)]">
                    {{ category }}
                </Badge>

                <Badge v-if="hasDiscount" variant="destructive" class="absolute top-3 right-3">
                    -{{ discountPercent }}%
                </Badge>

                <Badge v-if="level" variant="default" class="absolute bottom-3 left-3 opacity-90">
                    {{ level }}
                </Badge>

                <template v-if="images.length > 1">
                    <button type="button" @click.stop="handlePrevImage"
                        class="absolute flex items-center justify-center left-2 top-1/2 -translate-y-1/2 bg-black/50 text-white hover:bg-black/70 opacity-0 group-hover:opacity-100 transition-opacity rounded-full w-8 h-8 p-0 border-0 cursor-pointer z-10">
                        <ChevronLeft class="w-4 h-4" />
                    </button>

                    <button type="button" @click.stop="handleNextImage"
                        class="absolute flex items-center justify-center right-2 top-1/2 -translate-y-1/2 bg-black/50 text-white hover:bg-black/70 opacity-0 group-hover:opacity-100 transition-opacity rounded-full w-8 h-8 p-0 border-0 cursor-pointer z-10">
                        <ChevronRight class="w-4 h-4" />
                    </button>
                </template>
            </div>
        </CardHeader>

        <CardContent class="p-4 space-y-3">
            <div>
                <h3 class="line-clamp-2 min-h-[3rem] font-[var(--fw-bold)] text-[var(--text-primary)] group-hover:text-[var(--color-primary)] transition-colors">
                    {{ title }}
                </h3>
                <div v-if="description" class="mt-1">
                    <p :class="['text-[var(--text-sm)] text-[var(--text-secondary)]', !isExpanded && 'line-clamp-2']">
                        {{ isExpanded && fullDescription ? fullDescription : description }}
                    </p>
                    <button v-if="fullDescription && fullDescription !== description"
                        @click.stop="isExpanded = !isExpanded"
                        class="mt-1 flex items-center text-[var(--text-xs)] font-[var(--fw-semibold)] text-[var(--color-primary)] hover:text-[var(--color-primary-hover)] bg-transparent border-0 cursor-pointer p-0">
                        {{ isExpanded ? 'Thu gọn' : 'Xem thêm' }}
                        <ChevronUp v-if="isExpanded" class="w-3 h-3 ml-1" />
                        <ChevronDown v-else class="w-3 h-3 ml-1" />
                    </button>
                </div>
            </div>

            <div class="flex items-center gap-4 text-[var(--text-xs)] text-[var(--text-secondary)]">
                <div v-if="duration" class="flex items-center gap-1">
                    <Clock :size="14" />
                    <span>{{ duration }}</span>
                </div>
                <div v-if="students" class="flex items-center gap-1">
                    <Users :size="14" />
                    <span>{{ formatNumber(students) }}</span>
                </div>
            </div>

            <div class="flex items-center gap-1.5">
                <div class="flex text-[var(--color-disc-i)]">
                    <Star v-for="i in 5" :key="i" :size="14"
                        :fill="i <= Math.round(rating) ? 'currentColor' : 'none'" />
                </div>
                <span class="text-[var(--text-xs)] font-[var(--fw-bold)] text-[var(--text-primary)]">
                    {{ rating.toFixed(1) }}
                </span>
                <span v-if="reviewCount" class="text-[var(--text-xs)] text-[var(--text-disabled)]">
                    ({{ formatNumber(reviewCount) }})
                </span>
            </div>

            <div class="flex items-center gap-2 pt-2 border-t border-[var(--border-color)]">
                <CustomAvatar :src="instructor.avatar" :name="instructor.name" size="sm" />
                <div class="flex-1 min-w-0">
                    <p class="text-[var(--text-xs)] font-[var(--fw-medium)] truncate text-[var(--text-primary)]">
                        {{ instructor.name }}
                    </p>
                    <p v-if="instructor.title" class="text-[10px] text-[var(--text-secondary)] truncate">
                        {{ instructor.title }}
                    </p>
                </div>
            </div>
        </CardContent>

        <CardFooter class="p-4 pt-0">
            <div class="flex items-baseline gap-2">
                <span class="text-[var(--text-lg)] font-[var(--fw-bold)] text-[var(--text-primary)]">
                    {{ formatPrice(price) }}
                </span>
                <span v-if="hasDiscount" class="text-[var(--text-xs)] text-[var(--text-disabled)] line-through">
                    {{ formatPrice(originalPrice) }}
                </span>
            </div>
        </CardFooter>
    </Card>
</template>