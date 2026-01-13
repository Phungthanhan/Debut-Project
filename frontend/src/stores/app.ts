// stores/app.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useAppStore = defineStore('app', () => {
  // Định nghĩa kiểu rõ ràng <boolean>
  const isCollapse = ref<boolean>(false);
  const isDark = ref<boolean>(false);

  function toggleSidebar() {
    isCollapse.value = !isCollapse.value;
  }

  function toggleTheme() {
    isDark.value = !isDark.value;
    const htmlEl = document.documentElement;
    if (isDark.value) {
      htmlEl.classList.add('dark');
    } else {
      htmlEl.classList.remove('dark');
    }
  }

  return { isCollapse, isDark, toggleSidebar, toggleTheme };
});