<template>
  <nav class="breadcrumb" aria-label="Breadcrumb">
    <ol class="crumbs" role="list">
      <li v-if="showHome" class="crumb">
        <button
          class="crumb-icon focus-ring"
          @click="$emit('navigate', '/')"
          aria-label="Trang chủ"
        >
          <IconHome />
        </button>
        <span class="sep">›</span>
      </li>

      <li
        v-for="(item, idx) in visibleItems"
        :key="idx"
        class="crumb"
        :aria-current="idx === lastIndex && !hasEllipsis ? 'page' : null"
      >
        <template v-if="idx === ellipsisIndex">
          <button
            class="crumb-ellipsis focus-ring"
            @click="expand = true"
            aria-label="Hiện đường dẫn đầy đủ"
          >
            …
          </button>
          <span class="sep">›</span>
        </template>

        <template v-else>
          <button
            class="crumb-btn"
            :disabled="idx === lastIndex"
            @click="$emit('navigate', item.href)"
            :class="{ active: idx === lastIndex }"
          >
            {{ item.label }}
          </button>
          <span v-if="idx !== lastIndex" class="sep">›</span>
        </template>
      </li>
    </ol>
  </nav>
</template>

<script setup>
import { ref, computed } from "vue";
import IconHome from "@/components/base/icons/IconHome.vue";

const props = defineProps({
  items: { type: Array, default: () => [{ label: "Trang chủ", href: "/" }] },
  showHome: { type: Boolean, default: true },
  collapseMiddle: { type: Boolean, default: true },
  maxVisible: { type: Number, default: 4 },
});

const expand = ref(false);
const lastIndex = computed(() => props.items.length - 1);
const hasEllipsis = computed(
  () =>
    props.collapseMiddle &&
    !expand.value &&
    props.items.length > props.maxVisible
);
const ellipsisIndex = computed(() => (hasEllipsis.value ? 1 : -1));

const visibleItems = computed(() => {
  if (!hasEllipsis.value) return props.items;
  const first = props.items[0];
  const beforeLast = props.items[props.items.length - 2];
  const last = props.items[props.items.length - 1];
  return [first, { label: "…", isEllipsis: true }, beforeLast, last];
});
</script>

<style scoped>
.crumbs {
  display: flex;
  align-items: center;
  gap: 12px;
  list-style: none;
  margin: 0;
  padding: 0;
  font-size: 14px;
  color: var(--text-secondary);
}
.crumb-btn {
  background: none;
  border: 0;
  padding: 6px 8px;
  border-radius: 8px;
  cursor: pointer;
  color: var(--text-secondary);
  transition: color 0.18s, background 0.18s;
}
.crumb-btn:hover {
  color: var(--color-primary);
  background: rgba(10, 110, 209, 0.06);
}
.crumb-btn.active {
  color: var(--color-primary);
  font-weight: 600;
  cursor: default;
}
.sep {
  color: var(--border-color);
  margin: 0 4px;
}
.crumb-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6px;
  border-radius: 8px;
  background: transparent;
  color: var(--color-primary);
}
.crumb-ellipsis {
  background: none;
  border: 0;
  cursor: pointer;
  padding: 6px 8px;
  border-radius: 8px;
  color: var(--text-secondary);
}
</style>
