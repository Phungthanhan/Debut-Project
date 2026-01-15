<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import emblaCarouselVue from 'embla-carousel-vue';
import { ChevronLeft, ChevronRight } from 'lucide-vue-next';
import Button from './BaseButton.vue';

const props = defineProps({
    slides: { type: Array, default: () => [] },
    autoPlay: { type: Boolean, default: true },
    autoPlayInterval: { type: Number, default: 5000 },
    showText: { type: Boolean, default: true },
    showButtons: { type: Boolean, default: true },
    showNavigation: { type: Boolean, default: true },
    showIndicators: { type: Boolean, default: true },
    height: { type: String, default: '500px' }
});

const [carouselRef, api] = emblaCarouselVue({ loop: true });
const currentSlide = ref(0);
const isPaused = ref(false);
let timer = null;

const onSelect = () => {
    if (!api.value) return;
    currentSlide.value = api.value.selectedScrollSnap();
};

const manualAction = (action) => {
    action();
    if (props.autoPlay) startAutoPlay(); // Reset lại đếm ngược để tránh bị trôi slide ngay sau khi click
};

const goToNext = () => api.value?.scrollNext();
const goToPrevious = () => api.value?.scrollPrev();
const goToSlide = (index) => api.value?.scrollTo(index);

const startAutoPlay = () => {
    if (!props.autoPlay || props.slides.length <= 1) return;
    stopAutoPlay(); // Xóa timer cũ trước khi tạo mới
    timer = setInterval(() => {
        if (!isPaused.value) goToNext();
    }, props.autoPlayInterval);
};

const stopAutoPlay = () => {
    if (timer) clearInterval(timer);
};

onMounted(() => {
    if (api.value) {
        api.value.on('select', onSelect);
        startAutoPlay();
    }
});

onUnmounted(() => {
    stopAutoPlay();
    if (api.value) api.value.off('select', onSelect);
});

const getTextAlignment = (position) => {
    const map = { left: 'text-left items-start', right: 'text-right items-end', center: 'text-center items-center' };
    return map[position] || map.center;
};

const getTextColorClass = (color) => color === 'dark' ? 'text-[var(--text-primary)]' : 'text-[var(--text-white)]';

const handleButtonClick = (slide) => {
    if (slide.onButtonClick) slide.onButtonClick();
    else if (slide.buttonLink) window.location.href = slide.buttonLink;
};
</script>

<template>
    <div class="relative w-full overflow-hidden group" :style="{ height: height }" @mouseenter="isPaused = true"
        @mouseleave="isPaused = false">

        <div ref="carouselRef" class="w-full h-full overflow-hidden">
            <div class="flex h-full">
                <div v-for="(slide, index) in slides" :key="slide.id" class="relative min-w-0 flex-[0_0_100%] h-full">
                    <img :src="slide.image" :alt="slide.title || `Slide ${index + 1}`"
                        class="w-full h-full object-cover" />

                    <div v-if="showText && (slide.title || slide.subtitle || slide.description)"
                        class="absolute inset-0 bg-gradient-to-t from-black/60 via-black/20 to-transparent" />

                    <div v-if="showText" :class="[
                        'absolute inset-0 flex flex-col justify-center px-8 md:px-16 lg:px-24 z-20',
                        getTextAlignment(slide.textPosition || 'center')
                    ]">
                        <div class="max-w-3xl space-y-4">
                            <p v-if="slide.subtitle"
                                :class="['text-[var(--text-sm)] md:text-[var(--text-base)] uppercase tracking-wider font-[var(--fw-medium)]', getTextColorClass(slide.textColor)]">
                                {{ slide.subtitle }}
                            </p>
                            <h2 v-if="slide.title"
                                :class="['text-[var(--text-2xl)] md:text-[3rem] lg:text-[4rem] font-[var(--fw-bold)] drop-shadow-lg leading-tight', getTextColorClass(slide.textColor)]">
                                {{ slide.title }}
                            </h2>
                            <p v-if="slide.description"
                                :class="['text-[var(--text-base)] md:text-[var(--text-lg)] lg:text-[var(--text-xl)] drop-shadow-md opacity-90', getTextColorClass(slide.textColor)]">
                                {{ slide.description }}
                            </p>
                            <div v-if="showButtons && slide.buttonText" class="pt-4">
                                <Button size="lg"
                                    class="bg-[var(--bg-surface)] text-[var(--text-primary)] hover:bg-[var(--bg-hover)] shadow-[var(--shadow-lg)] font-[var(--fw-bold)] px-8 py-6 h-auto text-[var(--text-lg)]"
                                    @click.stop="handleButtonClick(slide)">
                                    {{ slide.buttonText }}
                                </Button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <template v-if="showNavigation && slides.length > 1">
            <Button variant="ghost"
                class="absolute left-4 top-1/2 -translate-y-1/2 z-30 bg-black/30 text-white hover:bg-black/50 backdrop-blur-sm opacity-0 group-hover:opacity-100 transition-opacity w-12 h-12 rounded-full p-0"
                @click="manualAction(goToPrevious)">
                <ChevronLeft class="w-6 h-6" />
            </Button>
            <Button variant="ghost"
                class="absolute right-4 top-1/2 -translate-y-1/2 z-30 bg-black/30 text-white hover:bg-black/50 backdrop-blur-sm opacity-0 group-hover:opacity-100 transition-opacity w-12 h-12 rounded-full p-0"
                @click="manualAction(goToNext)">
                <ChevronRight class="w-6 h-6" />
            </Button>
        </template>

        <div v-if="showIndicators && slides.length > 1"
            class="absolute bottom-6 left-1/2 -translate-x-1/2 z-30 flex gap-2">
            <button v-for="(_, index) in slides" :key="index" @click="manualAction(() => goToSlide(index))"
                :class="['h-2 rounded-full transition-all duration-300', index === currentSlide ? 'bg-white w-8' : 'bg-white/50 w-2 hover:bg-white/75']" />
        </div>
    </div>
</template>