<template>
  <button
    :class="['slot', `slot--${state}`]"
    :disabled="state === 'disabled' || state === 'reserved' || isPast"
    @click="$emit('toggle', slot)"
    @mouseenter="$emit('hover', slot)"
    role="button"
    :aria-pressed="selected"
  >
    <div class="time">{{ label }}</div>
    <div class="meta" v-if="showMeta">{{ metaText }}</div>
  </button>
</template>

<script setup>
const props = defineProps({
  slot: { type: Object, required: true }, // { start: ISO, end: ISO }
  state: { type: String, default: "available" }, // available, selected, reserved, disabled, past
  selected: { type: Boolean, default: false },
  label: { type: String, required: true },
  metaText: { type: String, default: "" },
  showMeta: { type: Boolean, default: false },
});

const emit = defineEmits(["toggle", "hover"]);
</script>

<style scoped>
.slot {
  padding: 8px 10px;
  border-radius: 8px;
  border: 1px solid var(--color-neutral-300);
  background: white;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.slot--available:hover {
  border-color: var(--color-primary);
  transform: translateY(-2px);
}
.slot--selected {
  background: var(--color-primary-400);
  color: white;
}
.slot--reserved {
  background: var(--color-disabled);
  color: var(--color-neutral-700);
}
.slot--disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.slot .time {
  font-weight: 600;
}
</style>
