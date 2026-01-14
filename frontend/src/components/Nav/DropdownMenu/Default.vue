<template>
  <div class="relative inline-block text-left">
    <button
      ref="btn"
      @click="toggle"
      :aria-expanded="open"
      aria-haspopup="menu"
      class="focus-ring transition-smooth px-3 py-1 rounded-md border bg-white"
    >
      <slot name="trigger"
        >Tùy chọn <span class="text-[var(--text-secondary)]">▾</span></slot
      >
    </button>

    <transition name="pop" appear>
      <div
        v-if="open"
        ref="panel"
        class="pop-in origin-top-right absolute mt-2 right-0 w-56 bg-white rounded-md shadow-sm z-50 overflow-auto max-h-64"
        role="menu"
      >
        <ul class="p-2">
          <li v-for="(it, i) in items" :key="i" class="mb-1 last:mb-0">
            <template v-if="it.type === 'item'">
              <button
                @click="select(it)"
                class="w-full text-left px-3 py-2 rounded-md hover:bg-[var(--bg-hover)] focus-ring"
              >
                <span v-if="it.icon" class="mr-2">{{ it.icon }}</span>
                {{ it.label }}
              </button>
            </template>
            <template v-else-if="it.type === 'separator'">
              <div
                class="border-t my-1 border-[var(--border-color)]"
                role="separator"
              ></div>
            </template>
            <template v-else-if="it.type === 'checkbox'">
              <label
                class="flex items-center gap-2 px-3 py-2 cursor-pointer hover:bg-[var(--bg-hover)]"
              >
                <input
                  type="checkbox"
                  v-model="it.checked"
                  @change="select(it)"
                />
                <span>{{ it.label }}</span>
              </label>
            </template>
          </li>
        </ul>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from "vue";
const props = defineProps({ items: { type: Array, default: () => [] } });
const emit = defineEmits(["select"]);
const open = ref(false);
const btn = ref(null);
const panel = ref(null);

function toggle() {
  open.value = !open.value;
}
function select(item) {
  emit("select", item);
  open.value = false;
}

function handleDoc(e) {
  if (!btn.value) return;
  if (
    !btn.value.contains(e.target) &&
    (!panel.value || !panel.value.contains(e.target))
  )
    open.value = false;
}

onMounted(() => document.addEventListener("click", handleDoc));
onBeforeUnmount(() => document.removeEventListener("click", handleDoc));
</script>

<style scoped>
.pop-enter-active,
.pop-leave-active {
  transition: all 0.18s cubic-bezier(0.2, 0.9, 0.2, 1);
}
.pop-enter-from {
  opacity: 0;
  transform: translateY(-8px) scale(0.98);
}
.pop-enter-to {
  opacity: 1;
  transform: translateY(0) scale(1);
}
.pop-leave-from {
  opacity: 1;
  transform: translateY(0) scale(1);
}
.pop-leave-to {
  opacity: 0;
  transform: translateY(-8px) scale(0.98);
}
</style>
