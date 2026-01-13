<script>
import { h, defineComponent } from 'vue'
import { CheckCircle2, Circle, Clock } from 'lucide-vue-next'

const colorClasses = {
  blue: {
    bg: 'bg-blue-600',
    border: 'border-blue-600',
    text: 'text-blue-600',
    light: 'bg-blue-100',
  },
  purple: {
    bg: 'bg-purple-600',
    border: 'border-purple-600',
    text: 'text-purple-600',
    light: 'bg-purple-100',
  },
  dark: {
    bg: 'bg-slate-900',
    border: 'border-slate-900',
    text: 'text-slate-900',
    light: 'bg-slate-100',
  },
};

// 1. Thành phần TimelineItem
export const TimelineItem = defineComponent({
  props: {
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
      // Ưu tiên icon truyền qua slot
      if (slots.icon) return slots.icon();
      
      if (props.status === 'completed') return h(CheckCircle2, { class: 'w-5 h-5' });
      if (props.status === 'current') return h(Clock, { class: 'w-5 h-5' });
      return h(Circle, { class: 'w-5 h-5' });
    };

    return () => h('div', { class: 'flex gap-4 pb-8 last:pb-0 relative' }, [
      // Line
      h('div', { 
        class: 'absolute left-[18px] top-9 bottom-0 w-0.5 bg-slate-200 -z-10 last:hidden' 
      }),

      // Icon Container
      h('div', {
        class: [
          'flex-shrink-0 w-10 h-10 rounded-full flex items-center justify-center transition-colors',
          props.status === 'completed' ? `${colors.bg} text-white` : 
          props.status === 'current' ? `${colors.light} ${colors.text}` : 
          'bg-slate-100 text-slate-400'
        ]
      }, [renderIcon()]),

      // Content
      h('div', { class: 'flex-1 pt-1' }, [
        h('div', { class: 'flex items-start justify-between gap-4' }, [
          h('div', { class: 'font-medium text-slate-900' }, slots.title?.()),
          props.time ? h('div', { class: 'text-sm text-slate-500 flex-shrink-0' }, props.time) : null
        ]),
        slots.description ? h('div', { class: 'text-sm text-slate-600 mt-1' }, slots.description()) : null
      ])
    ]);
  }
});

// 2. Thành phần Timeline (Vỏ bọc chính)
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