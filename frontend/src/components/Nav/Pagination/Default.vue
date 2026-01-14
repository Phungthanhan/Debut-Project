<template>
  <nav
    class="pagination"
    role="navigation"
    aria-label="Phân trang"
    @keydown.left.prevent="prev"
    @keydown.right.prevent="next"
    tabindex="0"
  >
    <button
      class="pg-btn"
      :disabled="current === 1"
      @click="go(1)"
      aria-label="Trang đầu"
    >
      ⏮
    </button>
    <button
      class="pg-btn"
      :disabled="current === 1"
      @click="prev"
      aria-label="Trang trước"
    >
      ‹
    </button>

    <template v-for="p in pagesToShow" :key="p.key">
      <button
        v-if="p.type === 'page'"
        class="pg-btn"
        :class="{ current: p.num === current }"
        @click="go(p.num)"
        :aria-current="p.num === current ? 'page' : null"
      >
        {{ p.num }}
      </button>
      <span v-else class="pg-ellipsis">…</span>
    </template>

    <button
      class="pg-btn"
      :disabled="current === total"
      @click="next"
      aria-label="Trang sau"
    >
      ›
    </button>
    <button
      class="pg-btn"
      :disabled="current === total"
      @click="go(total)"
      aria-label="Trang cuối"
    >
      ⏭
    </button>
  </nav>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({
  total: { type: Number, default: 10 },
  modelValue: { type: Number, default: 1 },
  siblingCount: { type: Number, default: 1 },
});
const emit = defineEmits(["update:modelValue", "change"]);

const current = computed({
  get: () => props.modelValue,
  set: (v) => {
    emit("update:modelValue", v);
    emit("change", v);
  },
});

function go(p) {
  if (p < 1) p = 1;
  if (p > props.total) p = props.total;
  current.value = p;
}
function prev() {
  go(current.value - 1);
}
function next() {
  go(current.value + 1);
}

const pagesToShow = computed(() => {
  const t = props.total;
  const cur = current.value;
  const s = props.siblingCount;
  const range = [];
  const pushPage = (n) => range.push({ type: "page", num: n, key: `p${n}` });
  if (t <= 7) {
    for (let i = 1; i <= t; i++) pushPage(i);
    return range;
  }
  pushPage(1);
  if (cur - s > 2) range.push({ type: "ellipsis", key: "le" });
  const start = Math.max(2, cur - s);
  const end = Math.min(t - 1, cur + s);
  for (let i = start; i <= end; i++) pushPage(i);
  if (cur + s < t - 1) range.push({ type: "ellipsis", key: "re" });
  pushPage(t);
  return range;
});
</script>

<style scoped>
.pagination {
  display: flex;
  gap: 8px;
  align-items: center;
}
.pg-btn {
  padding: 6px 10px;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  background: var(--bg-surface);
  cursor: pointer;
  transition: all 0.18s;
  color: var(--text-secondary);
}
.pg-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(2, 6, 23, 0.06);
}
.pg-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}
.pg-btn.current {
  background: var(--color-primary);
  color: #fff;
  border-color: var(--color-primary);
}
.pg-ellipsis {
  padding: 6px 8px;
  color: var(--text-secondary);
}
</style>
