<template>
  <div
    class="goalin-star-rating"
    :class="{ interactive: interactive, disabled: props.disabled }"
  >
    <div
      role="slider"
      :aria-label="ariaLabel"
      :aria-valuemin="0"
      :aria-valuemax="props.max"
      :aria-valuenow="value"
      :tabindex="interactive ? 0 : -1"
      @keydown="onKeydown"
      @focus="focused = true"
      @blur="focused = false"
    >
      <template v-for="(star, index) in stars" :key="index">
        <!-- mỗi star-wrapper có mousemove để tính half/whole preview -->
        <span
          class="star-wrapper"
          :data-index="index"
          @click="onClick(hoverIndex !== null ? hoverIndex : index + 1)"
          @mouseenter="onEnter(index)"
          @mouseleave="onLeave"
          @mousemove="onMouseMove($event, index)"
          :aria-hidden="true"
        >
          <svg
            class="star"
            viewBox="0 0 24 24"
            :style="{ width: size + 'px', height: size + 'px' }"
          >
            <defs>
              <!-- dùng uid để tránh trùng id trong DOM -->
              <linearGradient :id="`grad-${uid}-${index}`" x1="0" x2="1">
                <stop offset="0%" :stop-color="fillColor" />
                <stop
                  :offset="fillPercent(index) + '%'"
                  :stop-color="fillColor"
                />
                <stop
                  :offset="fillPercent(index) + '%'"
                  :stop-color="emptyColor"
                />
                <stop offset="100%" :stop-color="emptyColor" />
              </linearGradient>
            </defs>
            <path
              :fill="`url(#grad-${uid}-${index})`"
              d="M12 .587l3.668 7.431L23.4 9.75l-5.7 5.56L19.7 24 12 20.017 4.3 24l1.994-8.69L.6 9.75l7.732-1.732z"
            />
          </svg>
        </span>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, getCurrentInstance } from "vue";

/* ---------- props + emits ---------- */
const props = defineProps({
  modelValue: { type: Number, default: 0 },
  max: { type: Number, default: 5 },
  step: { type: Number, default: 1 }, // set 0.5 for half-star support
  size: { type: Number, default: 24 },
  fillColor: { type: String, default: "#0B69FF" },
  emptyColor: { type: String, default: "#E6E9F0" },
  readonly: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue", "change", "hover"]);

/* ---------- local state ---------- */
const value = ref(props.modelValue);
const hoverIndex = ref(null); // can be fractional (e.g. 2.5) for half-star preview
const focused = ref(false);

/* ---------- sync modelValue from outside ---------- */
watch(
  () => props.modelValue,
  (v) => {
    value.value = v;
  }
);

/* ---------- helpers ---------- */
const interactive = computed(() => !props.readonly && !props.disabled);
const stars = computed(() => Array.from({ length: props.max }));
const ariaLabel = computed(() => `${value.value} trên ${props.max} sao`);

// unique id for gradients (avoid using _uid directly)
const uid = getCurrentInstance()?.uid ?? Math.random().toString(36).slice(2);

/* displayedValue = hover preview if any, otherwise the real value */
const displayedValue = computed(() =>
  hoverIndex.value !== null ? hoverIndex.value : value.value
);

function fillPercent(index) {
  // index is 0-based; starNumber e.g. 1..max
  const starNumber = index + 1;
  const v = displayedValue.value;
  const full = Math.floor(v);
  if (starNumber <= full) return 100;
  if (starNumber - 1 < v && v < starNumber) return (v - (starNumber - 1)) * 100;
  return 0;
}

function quantize(v, step) {
  // ensure numeric rounding to step (support e.g. 0.5)
  const k = 1 / step;
  return Math.round(v * k) / k;
}

/* ---------- interactions ---------- */
function onClick(clickedValue) {
  if (!interactive.value) return;
  const newVal = quantize(clickedValue, props.step);
  value.value = newVal;
  emit("update:modelValue", newVal);
  emit("change", newVal);
  // clear hover after click to show the real value
  hoverIndex.value = null;
  emit("hover", null);
}

function onEnter(index) {
  if (!interactive.value) return;
  // default whole-star on enter; mousemove will refine to half
  hoverIndex.value = index + 1;
  emit("hover", hoverIndex.value);
}

function onLeave() {
  if (!interactive.value) return;
  hoverIndex.value = null;
  emit("hover", null);
}

function onMouseMove(e, index) {
  if (!interactive.value) return;
  // find the star-wrapper element and its rect
  const target = e.currentTarget; // the span.star-wrapper
  const rect = target.getBoundingClientRect();
  const x = e.clientX - rect.left;
  const half = rect.width / 2;
  // if step supports halves (step <= 0.5) compute half/whole; otherwise whole only
  if (props.step <= 0.5) {
    hoverIndex.value = x <= half ? index + 0.5 : index + 1;
  } else {
    hoverIndex.value = index + 1;
  }
  emit("hover", hoverIndex.value);
}

function onKeydown(e) {
  if (!interactive.value) return;
  if (e.key === "ArrowRight" || e.key === "ArrowUp") {
    e.preventDefault();
    const newV = Math.min(
      props.max,
      quantize(value.value + props.step, props.step)
    );
    value.value = newV;
    emit("update:modelValue", newV);
    emit("change", newV);
  } else if (e.key === "ArrowLeft" || e.key === "ArrowDown") {
    e.preventDefault();
    const newV = Math.max(0, quantize(value.value - props.step, props.step));
    value.value = newV;
    emit("update:modelValue", newV);
    emit("change", newV);
  } else if (e.key === "Home") {
    e.preventDefault();
    value.value = 0;
    emit("update:modelValue", 0);
    emit("change", 0);
  } else if (e.key === "End") {
    e.preventDefault();
    value.value = props.max;
    emit("update:modelValue", props.max);
    emit("change", props.max);
  }
}
</script>

<style scoped>
.goalin-star-rating {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}
.star {
  filter: drop-shadow(0 2px 6px rgba(11, 105, 255, 0.08));
  transition: transform 0.12s ease;
  display: block;
}
.star-wrapper {
  cursor: pointer;
  display: inline-flex;
  line-height: 0;
  user-select: none;
}
.goalin-star-rating .star-wrapper:hover .star {
  transform: translateY(-3px) scale(1.05);
}
.goalin-star-rating.disabled .star-wrapper {
  cursor: not-allowed;
  opacity: 0.6;
}
</style>
