import { defineStore } from 'pinia';

export const useAppStore = defineStore('app', {
  state: () => ({
    sidebar: {
      opened: true,
      withoutAnimation: false,
    },
    device: 'desktop',
    isDark: false, // Quản lý Dark mode
  }),

  getters: {
    isCollapse: (state) => !state.sidebar.opened,
  },

  actions: {
    toggleSidebar() {
      this.sidebar.opened = !this.sidebar.opened;
    },
    closeSidebar(withoutAnimation: boolean) {
      this.sidebar.opened = false;
      this.sidebar.withoutAnimation = withoutAnimation;
    },
    toggleTheme() {
      this.isDark = !this.isDark;
      // Logic add class 'dark' vào thẻ html để Tailwind/Element Plus nhận diện
      const html = document.documentElement;
      if (this.isDark) {
        html.classList.add('dark');
      } else {
        html.classList.remove('dark');
      }
    }
  }
});