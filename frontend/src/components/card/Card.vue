<script>
import { h } from 'vue'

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

export const Card = {
    props: ['class'],
    setup: (props, { slots }) => () => renderCard('div', 'card', 'bg-card text-card-foreground flex flex-col gap-6 rounded-xl border shadow-sm', props, slots)
}

export const CardHeader = {
    props: ['class'],
    setup: (props, { slots }) => () => renderCard('div', 'card-header', '@container/card-header grid auto-rows-min grid-rows-[auto_auto] items-start gap-1.5 px-6 pt-6 has-data-[slot=card-action]:grid-cols-[1fr_auto] [.border-b]:pb-6', props, slots)
}

export const CardTitle = {
    props: ['class'],
    setup: (props, { slots }) => () => renderCard('h4', 'card-title', 'leading-none font-semibold text-lg', props, slots)
}

export const CardDescription = {
    props: ['class'],
    setup: (props, { slots }) => () => renderCard('p', 'card-description', 'text-muted-foreground text-sm', props, slots)
}

export const CardContent = {
    props: ['class'],
    setup: (props, { slots }) => () => renderCard('div', 'card-content', 'px-6 [&:last-child]:pb-6', props, slots)
}

export const CardFooter = {
    props: ['class'],
    setup: (props, { slots }) => () => renderCard('div', 'card-footer', 'flex items-center px-6 pb-6 [.border-t]:pt-6', props, slots)
}

export default Card
</script>