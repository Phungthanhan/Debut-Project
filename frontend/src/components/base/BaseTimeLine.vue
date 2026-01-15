<script>
import { h, defineComponent } from 'vue'
import { CheckCircle2, Circle, Clock } from 'lucide-vue-next'

// CẬP NHẬT: Mapping màu sang Variables
const colorClasses = {
  blue: {
    bg: 'bg-[var(--color-primary)]',
    border: 'border-[var(--color-primary)]',
    text: 'text-[var(--color-primary)]',
    light: 'bg-[var(--color-primary-bg)]',
  },
  purple: {
    bg: 'bg-[var(--color-royal)]',
    border: 'border-[var(--color-royal)]',
    text: 'text-[var(--color-royal)]',
    light: 'bg-[var(--color-royal-bg)]',
  },
  dark: {
    bg: 'bg-[var(--text-primary)]',
    border: 'border-[var(--text-primary)]',
    text: 'text-[var(--text-primary)]',
    light: 'bg-[var(--bg-hover)]',
  },
};

export const TimelineItem = defineComponent({
  props: {
    title: { type: [String, Object], default: '' },
    description: { type: [String, Object], default: '' },
    time: String,
    status: {
      type: String,
      default: 'pending',
      validator: (v) => ['completed', 'current', 'pending'].includes(v)
    },
    color: {
      type: String,
      default: 'blue',
      validator: (v) => ['blue', 'purple', 'dark'].includes(v)
    }
  },
  setup(props, { slots }) {
    const colors = colorClasses[props.color];

    const renderIcon = () => {
      if (slots.icon) return slots.icon();
      if (props.status === 'completed') return h(CheckCircle2, { class: 'w-5 h-5' });
      if (props.status === 'current') return h(Clock, { class: 'w-5 h-5' });
      return h(Circle, { class: 'w-5 h-5' });
    };

    const renderContent = (slotName, propValue) => {
      return slots[slotName] ? slots[slotName]() : propValue;
    };

    return () => h('div', { class: 'group flex gap-4 pb-8 last:pb-0 relative' }, [
      // Line
      h('div', {
        class: 'absolute left-[18px] top-9 bottom-0 w-0.5 bg-[var(--border-color)] -z-10 group-last:hidden'
      }),

      // Icon Container
      h('div', {
        class: [
          'flex-shrink-0 w-10 h-10 rounded-full flex items-center justify-center transition-colors',
          props.status === 'completed' ? `${colors.bg} text-[var(--text-white)]` :
            props.status === 'current' ? `${colors.light} ${colors.text}` :
              'bg-[var(--bg-hover)] text-[var(--text-disabled)]'
        ]
      }, [renderIcon()]),

      // Content
      h('div', { class: 'flex-1 pt-1' }, [
        h('div', { class: 'flex items-start justify-between gap-4' }, [
          h('div', { class: 'font-[var(--fw-medium)] text-[var(--text-primary)]' }, renderContent('title', props.title)),
          props.time ? h('div', { class: 'text-[var(--text-sm)] text-[var(--text-secondary)] flex-shrink-0' }, props.time) : null
        ]),
        (slots.description || props.description)
          ? h('div', { class: 'text-[var(--text-sm)] text-[var(--text-secondary)] mt-1' }, renderContent('description', props.description))
          : null
      ])
    ]);
  }
});

export const Timeline = defineComponent({
  props: {
    class: String
  },
  setup(props, { slots }) {
    return () => h('div', {
      class: ['space-y-0', props.class]
    }, slots.default?.());
  }
});

export default Timeline;
</script>