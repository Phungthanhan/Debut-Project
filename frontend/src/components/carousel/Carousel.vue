<script>
import { h, defineComponent, ref, provide, useContext, onMounted, watch, computed } from 'vue'
import emblaCarouselVue from 'embla-carousel-vue'
import { ArrowLeft, ArrowRight } from 'lucide-vue-next'
import { Button } from './button' // Đảm bảo đường dẫn Button.vue đúng

export const Carousel = defineComponent({
    props: {
        opts: Object,
        plugins: Array,
        orientation: { type: String, default: 'horizontal' },
        class: String
    },
    setup(props, { slots, emit }) {
        const [carouselRef, api] = emblaCarouselVue({
            ...props.opts,
            axis: props.orientation === 'horizontal' ? 'x' : 'y',
        }, props.plugins)

        const canScrollPrev = ref(false)
        const canScrollNext = ref(false)

        const onSelect = (api) => {
            if (!api) return
            canScrollPrev.value = api.canScrollPrev()
            canScrollNext.value = api.canScrollNext()
        }

        const scrollPrev = () => api.value?.scrollPrev()
        const scrollNext = () => api.value?.scrollNext()

        onMounted(() => {
            if (!api.value) return
            onSelect(api.value)
            api.value.on('reInit', onSelect)
            api.value.on('select', onSelect)
        })

        provide('carouselContext', {
            carouselRef,
            orientation: computed(() => props.orientation),
            scrollPrev,
            scrollNext,
            canScrollPrev,
            canScrollNext
        })

        return () => h('div', {
            class: ['relative', props.class],
            role: 'region',
            'aria-roledescription': 'carousel'
        }, slots.default?.())
    }
})

export const CarouselContent = defineComponent({
    props: { class: String },
    setup(props, { slots }) {
        const context = inject('carouselContext')
        return () => h('div', {
            ref: context.carouselRef,
            class: 'overflow-hidden'
        }, [
            h('div', {
                class: [
                    'flex',
                    context.orientation.value === 'horizontal' ? '-ml-4' : '-mt-4 flex-col',
                    props.class
                ]
            }, slots.default?.())
        ])
    }
})

export const CarouselItem = defineComponent({
    props: { class: String },
    setup(props, { slots }) {
        const context = inject('carouselContext')
        return () => h('div', {
            class: [
                'min-w-0 shrink-0 grow-0 basis-full',
                context.orientation.value === 'horizontal' ? 'pl-4' : 'pt-4',
                props.class
            ]
        }, slots.default?.())
    }
})

export default Carousel
</script>