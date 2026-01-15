<script setup>
import { h, ref, onMounted, onUnmounted, computed, watch } from 'vue';
import emblaCarouselVue from 'embla-carousel-vue';
import { ChevronLeft, ChevronRight } from 'lucide-vue-next';
import { Button } from './ui/button'; // Đảm bảo đường dẫn Button đúng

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

// Embla logic
const [carouselRef, api] = emblaCarouselVue({ loop: true });
const currentSlide = ref(0);
const isPaused = ref(false);
let timer = null;

const onSelect = () => {
    if (!api.value) return;
    currentSlide.value = api.value.selectedScrollSnap();
};

const goToNext = () => {
    if (api.value) api.value.scrollNext();
};

const goToPrevious = () => {
    if (api.value) api.value.scrollPrev();
};

const goToSlide = (index) => {
    if (api.value) api.value.scrollTo(index);
};

const startAutoPlay = () => {
    if (!props.autoPlay || props.slides.length <= 1) return;
    stopAutoPlay();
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

// Helper classes
const getTextAlignment = (position) => {
    const map = { left: 'text-left items-start', right: 'text-right items-end', center: 'text-center items-center' };
    return map[position] || map.center;
};
const getTextColorClass = (color) => color === 'dark' ? 'text-gray-900' : 'text-white';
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
                                :class="['text-sm md:text-base uppercase tracking-wider font-medium', getTextColorClass(slide.textColor)]">
                                {{ slide.subtitle }}
                            </p>
                            <h2 v-if="slide.title"
                                :class="['text-3xl md:text-5xl lg:text-6xl font-bold drop-shadow-lg leading-tight', getTextColorClass(slide.textColor)]">
                                {{ slide.title }}
                            </h2>
                            <p v-if="slide.description"
                                :class="['text-base md:text-lg lg:text-xl drop-shadow-md opacity-90', getTextColorClass(slide.textColor)]">
                                {{ slide.description }}
                            </p>
                            <div v-if="showButtons && slide.buttonText" class="pt-4">
                                <Button size="lg"
                                    class="bg-white text-gray-900 hover:bg-gray-100 shadow-lg font-bold px-8 py-6 h-auto text-lg"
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
                @click="goToPrevious">
                <ChevronLeft class="w-6 h-6" />
            </Button>
            <Button variant="ghost"
                class="absolute right-4 top-1/2 -translate-y-1/2 z-30 bg-black/30 text-white hover:bg-black/50 backdrop-blur-sm opacity-0 group-hover:opacity-100 transition-opacity w-12 h-12 rounded-full p-0"
                @click="goToNext">
                <ChevronRight class="w-6 h-6" />
            </Button>
        </template>

        <div v-if="showIndicators && slides.length > 1"
            class="absolute bottom-6 left-1/2 -translate-x-1/2 z-30 flex gap-2">
            <button v-for="(_, index) in slides" :key="index" @click="goToSlide(index)"
                :class="['h-2 rounded-full transition-all duration-300', index === currentSlide ? 'bg-white w-8' : 'bg-white/50 w-2 hover:bg-white/75']" />
        </div>

        <div v-if="slides.length > 1"
            class="absolute top-6 right-6 z-30 bg-black/30 text-white px-3 py-1 rounded-full text-sm backdrop-blur-sm">
            {{ currentSlide + 1 }} / {{ slides.length }}
        </div>
    </div>
</template>