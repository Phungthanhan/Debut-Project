<template>
  <div class="tabs-wrap" ref="tabsContainer">
    <div class="tabs hide-scrollbar" role="tablist" aria-label="Tabs">
      <button
        v-for="(t, i) in tabs"
        :key="t.key"
        :ref="(el) => (tabRefs[i] = el)"
        role="tab"
        class="tab-btn"
        :class="{ active: modelValue === i }"
        :aria-selected="modelValue === i"
        @click="$emit('update:modelValue', i)"
      >
        <span v-if="t.icon" class="tab-icon">{{ t.icon }}</span>
        {{ t.label }}
        <span
          v-if="t.badge"
          class="tab-badge"
          :class="t.badgeType || 'primary'"
          >{{ t.badge }}</span
        >
      </button>
    </div>

    <div
      v-if="indicator.width"
      class="underline-indicator"
      :style="{
        width: indicator.width + 'px',
        transform: 'translateX(' + indicator.left + 'px)',
        background:
          'linear-gradient(90deg, var(--color-primary), var(--color-primary-600))',
      }"
    ></div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from "vue";

const props = defineProps({
  tabs: { type: Array, required: true },
  modelValue: { type: Number, required: true },
});
const emit = defineEmits(["update:modelValue"]);

const tabRefs = [];
const tabsContainer = ref(null);
const indicator = ref({ left: 0, width: 0 });

function updateIndicator() {
  nextTick(() => {
    const idx = props.modelValue;
    const el = tabRefs[idx];
    const cont = tabsContainer.value;
    if (!el || !cont) {
      indicator.value = { left: 0, width: 0 };
      return;
    }
    const eRect = el.getBoundingClientRect();
    const cRect = cont.getBoundingClientRect();
    indicator.value.left = eRect.left - cRect.left + cont.scrollLeft;
    indicator.value.width = eRect.width;
    // ensure visible
    const scrollLeft = cont.scrollLeft;
    const rightVisible = indicator.value.left + indicator.value.width;
    if (indicator.value.left < scrollLeft)
      cont.scrollLeft = indicator.value.left - 12;
    if (rightVisible > scrollLeft + cont.clientWidth)
      cont.scrollLeft = rightVisible - cont.clientWidth + 12;
  });
}

onMounted(updateIndicator);
watch(() => props.modelValue, updateIndicator);
</script>

<style scoped>
.tabs-wrap {
  position: relative;
}
.tabs {
  display: flex;
  gap: 8px;
  padding-bottom: 10px;
  overflow: auto;
}
.tab-btn {
  background: none;
  border: 0;
  padding: 10px 14px;
  border-radius: 10px;
  cursor: pointer;
  color: var(--text-secondary);
  font-weight: 500;
  transition: all 0.18s;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.tab-btn:hover {
  color: var(--color-primary);
  background: rgba(10, 110, 209, 0.04);
}
.tab-btn.active {
  color: var(--color-primary);
  font-weight: 600;
}
.tab-icon {
  width: 18px;
  height: 18px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.tab-badge {
  margin-left: 6px;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}
.tab-badge.primary {
  background: #e5f6ff;
  color: var(--color-primary);
}
.underline-indicator {
  height: 3px;
  border-radius: 999px;
  position: absolute;
  bottom: 0;
  left: 0;
  transition: transform 0.35s cubic-bezier(0.4, 0, 0.2, 1),
    width 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 8px 20px rgba(10, 110, 209, 0.08);
}
.hide-scrollbar::-webkit-scrollbar {
  height: 6px;
}
.hide-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.06);
  border-radius: 999px;
}
</style>
