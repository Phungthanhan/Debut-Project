<template>
  <aside :class="['sidebar', { collapsed }]">
    <!-- LOGO -->
    <div class="logo">
      <span v-if="!collapsed">🎓 Goalin</span>
      <span v-else>🎓</span>
    </div>

    <!-- MENU -->
    <nav class="menu">
      <button
        v-for="item in menu"
        :key="item.key"
        class="menu-item"
        :class="{ active: item.key === active }"
        @click="$emit('update:active', item.key)"
      >
        <component :is="item.icon" class="icon" />
        <span v-if="!collapsed">{{ item.label }}</span>
      </button>
    </nav>

    <!-- FOOTER -->
    <div class="footer">
      <button class="collapse-btn" @click="collapsed = !collapsed">
        <component :is="collapsed ? Expand : Fold" />
      </button>
    </div>
  </aside>
</template>

<script setup>
import { ref } from 'vue'
import { Fold, Expand } from '@element-plus/icons-vue'

defineProps({
  menu: Array,
  active: String
})

defineEmits(['update:active'])

const collapsed = ref(false)
</script>

<style scoped>
.sidebar {
  width: 240px;
  height: 100vh;
  background: linear-gradient(180deg, #ffffff, #f9fafb);
  border-right: 1px solid #E5E7EB;
  display: flex;
  flex-direction: column;
  transition: width .25s ease;
}

/* COLLAPSED */
.sidebar.collapsed {
  width: 72px;
}

/* LOGO */
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 18px;
  color: #0F62FE;
  border-bottom: 1px solid #E5E7EB;
}

/* MENU */
.menu {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 14px;
  background: transparent;
  border: none;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  cursor: pointer;
  transition: all .2s ease;
}

.menu-item:hover {
  background: rgba(15, 98, 254, 0.08);
  color: #0F62FE;
}

.menu-item.active {
  background: linear-gradient(90deg, #0F62FE, #4589FF);
  color: white;
  box-shadow: 0 8px 24px rgba(15, 98, 254, 0.35);
}

.icon {
  width: 20px;
  height: 20px;
}

/* FOOTER */
.footer {
  padding: 12px;
  border-top: 1px solid #E5E7EB;
}

.collapse-btn {
  width: 100%;
  height: 40px;
  border-radius: 12px;
  border: none;
  background: #F3F4F6;
  cursor: pointer;
  transition: all .2s ease;
}

.collapse-btn:hover {
  background: #E5E7EB;
}
</style>
