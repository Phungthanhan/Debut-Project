import { defineStore } from 'pinia';
import { ElMessage, ElNotification } from 'element-plus'; // Import thư viện UI (Element Plus)

export const useAppStore = defineStore('app', {
  state: () => ({
    // --- 1. CONFIG UI (Sidebar, Theme) ---
    sidebar: {
      opened: true,
      withoutAnimation: false,
    },
    device: 'desktop',
    isDark: false,

    // --- 2. GLOBAL STATE (Dùng chung cho cả app) ---
    globalLoading: false, // Loading phủ toàn màn hình (Overlay)
  }),

  getters: {
    isCollapse: (state) => !state.sidebar.opened,
  },

  actions: {
    // --- UI Actions ---
    toggleSidebar() {
      this.sidebar.opened = !this.sidebar.opened;
    },
    closeSidebar(withoutAnimation: boolean) {
      this.sidebar.opened = false;
      this.sidebar.withoutAnimation = withoutAnimation;
    },
    toggleTheme() {
      this.isDark = !this.isDark;
      const html = document.documentElement;
      if (this.isDark) {
        html.classList.add('dark');
      } else {
        html.classList.remove('dark');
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
    // Gọi hàm này giúp bạn dễ dàng thay đổi thư viện UI sau này mà không sửa từng file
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
        duration: 5000, // Lỗi thì hiện lâu hơn chút
        showClose: true,
      });
    },
    
    // Dùng cho thông báo quan trọng (góc màn hình)
    notifyImportant(title: string, message: string) {
        ElNotification({
            title: title,
            message: message,
            type: 'success'
        });
    }
  }
});