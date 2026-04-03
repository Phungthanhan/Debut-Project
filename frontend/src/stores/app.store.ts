// frontend/src/stores/app.store.ts
import { defineStore } from 'pinia';
import { ElMessage, ElNotification } from 'element-plus';

export const useAppStore = defineStore('app', {
  state: () => ({
    // --- 1. CONFIG UI (Sidebar, Theme) ---
    sidebar: {
      // Khởi tạo trạng thái sidebar từ localStorage hoặc mặc định là mở
      opened: localStorage.getItem('sidebar_status') !== 'closed',
      withoutAnimation: false,
    },
    device: 'desktop',
    // Khởi tạo theme từ localStorage để tránh bị reset khi F5
    isDark: localStorage.getItem('theme') === 'dark',

    // --- 2. GLOBAL STATE (Dùng chung cho cả app) ---
    globalLoading: false, 
  }),

  getters: {
    isCollapse: (state) => !state.sidebar.opened,
  },

  actions: {
    // --- UI Actions ---
    toggleSidebar() {
      this.sidebar.opened = !this.sidebar.opened;
      // Lưu trạng thái sidebar
      localStorage.setItem('sidebar_status', this.sidebar.opened ? 'opened' : 'closed');
    },

    closeSidebar(withoutAnimation: boolean) {
      this.sidebar.opened = false;
      this.sidebar.withoutAnimation = withoutAnimation;
      localStorage.setItem('sidebar_status', 'closed');
    },

    // Hàm quan trọng nhất để điều khiển Dark Mode toàn cục
    toggleTheme() {
      this.isDark = !this.isDark;
      this.applyTheme();
    },

    // Tách riêng logic apply để có thể gọi từ main.ts khi khởi tạo app
    applyTheme() {
      const html = document.documentElement;
      if (this.isDark) {
        html.classList.add('dark');
        localStorage.setItem('theme', 'dark');
      } else {
        html.classList.remove('dark');
        localStorage.setItem('theme', 'light');
      }
    },

    // --- Global Loading Actions ---
    startLoading() {
      this.globalLoading = true;
    },

    stopLoading() {
      this.globalLoading = false;
    },

    // --- Notification Actions (Wrapper) ---
    notifySuccess(message: string) {
      ElMessage.success({
        message: message,
        duration: 3000,
        showClose: true,
      });
    },

    notifyError(message: string) {
      ElMessage.error({
        message: message,
        duration: 5000,
        showClose: true,
      });
    },

    notifyWarning(message: string) {
      ElMessage.warning({
        message: message,
        duration: 4000,
        showClose: true,
      });
    },
    
    notifyImportant(title: string, message: string) {
        ElNotification({
            title: title,
            message: message,
            type: 'success'
        });
    }
  }
});