<template>
  <header class="w-full">
    <div
      class="container"
      style="
        height: 64px;
        display: flex;
        align-items: center;
        justify-content: space-between;
      "
    >
      <div style="display: flex; align-items: center; gap: 12px">
        <div
          style="font-weight: 700; color: var(--color-primary); font-size: 18px"
        >
          Goalin
        </div>

        <nav class="desktop-menu" role="navigation" aria-label="Main menu">
          <div
            v-for="(m, idx) in menu"
            :key="m.key"
            class="menu-item-wrapper"
            style="position: relative"
          >
            <button
              @click="$emit('select', m)"
              class="menu-item focus-ring transition-smooth"
            >
              <span class="menu-icon">{{ m.icon }}</span>
              <span class="menu-label">{{ m.label }}</span>
              <span v-if="m.children" class="menu-caret">▾</span>
              <span v-if="m.badge" class="menu-badge">{{ m.badge }}</span>
            </button>

            <div v-if="m.children" class="flyout">
              <div class="flyout-inner">
                <button
                  v-for="c in m.children"
                  :key="c.key"
                  @click="$emit('select', c)"
                  class="flyout-item"
                >
                  {{ c.label }}
                </button>
              </div>
            </div>
          </div>
        </nav>
      </div>

      <div style="display: flex; align-items: center; gap: 8px">
        <slot name="right" />
        <button
          class="mobile-toggle"
          @click="$emit('toggle-drawer')"
          aria-label="Mở menu"
        >
          ☰
        </button>
      </div>
    </div>
  </header>
</template>

<script setup>
const props = defineProps({ menu: { type: Array, default: () => [] } });
</script>

<style scoped>
.desktop-menu {
  display: flex;
  gap: 8px;
  align-items: center;
}
.menu-item {
  display: flex;
  gap: 8px;
  align-items: center;
  padding: 8px 12px;
  border-radius: 10px;
  background: transparent;
  border: 0;
  cursor: pointer;
  color: var(--text-secondary);
}
.menu-item:hover {
  background: rgba(10, 110, 209, 0.06);
  color: var(--color-primary);
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(2, 6, 23, 0.06);
}
.menu-badge {
  margin-left: 8px;
  padding: 2px 8px;
  background: var(--color-primary);
  color: white;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}
.flyout {
  position: absolute;
  top: 48px;
  left: 0;
  background: var(--bg-surface);
  border-radius: 8px;
  box-shadow: 0 12px 30px rgba(2, 6, 23, 0.08);
  padding: 8px;
  opacity: 0;
  transform: translateY(6px);
  transition: all 0.18s;
  pointer-events: none;
}
.menu-item-wrapper:hover .flyout {
  opacity: 1;
  transform: translateY(0);
  pointer-events: auto;
}
.flyout-item {
  display: block;
  padding: 8px 10px;
  width: 200px;
  text-align: left;
  border-radius: 6px;
  background: transparent;
  border: 0;
}
.flyout-item:hover {
  background: var(--bg-hover);
}
.mobile-toggle {
  display: none;
  padding: 8px;
  border-radius: 8px;
  background: transparent;
  border: 0;
}
@media (max-width: 1024px) {
  .desktop-menu {
    display: none;
  }
  .mobile-toggle {
    display: inline-flex;
  }
}
</style>
