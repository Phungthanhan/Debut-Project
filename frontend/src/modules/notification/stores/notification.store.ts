import { defineStore } from 'pinia';
import notificationService from '@/modules/notification/services/notification.service';
import type { NotificationItem } from '../types/notification.types';
import { Client } from '@stomp/stompjs'; // 🔥 IMPORT STOMP
import SockJS from 'sockjs-client';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { ElNotification } from 'element-plus'; // Bắn popup góc màn hình

export const useNotificationStore = defineStore('notification', {
  state: () => ({
    notifications: [] as NotificationItem[],
    unreadCount: 0,
    totalItems: 0,
    loading: false,
    page: 1,
    limit: 10,
    hasMore: true,
    stompClient: null as Client | null, // Biến giữ kết nối
  }),

  actions: {
    // 1. Tải danh sách thông báo
    async fetchNotifications(isRefresh = false) {
      if (this.loading) return;

      if (isRefresh) {
        this.page = 1;
        this.notifications = [];
        this.hasMore = true;
      }

      if (!this.hasMore) return;

      this.loading = true;
      try {
        // Gọi qua Service
        const res: any = await notificationService.getAll({
          page: this.page,
          limit: this.limit
        });

        // --- XỬ LÝ DỮ LIỆU ---
        // Logic tìm data items tương tự như bạn đã làm để tránh lỗi cấu trúc
        let responseData: any = {};

        if (res?.data?.items) {
          // Trường hợp Backend bọc sâu: { data: { items: ... } }
          responseData = res.data;
        } else if (res?.result?.items) {
          // Trường hợp chuẩn ApiResponse: { result: { items: ... } }
          responseData = res.result;
        } else if (res?.items) {
          // Trường hợp trả thẳng: { items: ... }
          responseData = res;
        } else if (Array.isArray(res)) {
          // Trường hợp trả về mảng trực tiếp (ít gặp nhưng đề phòng)
          responseData = { items: res, unread_count: 0, total_items: res.length };
        }

        const newItems = responseData.items || [];

        // Map lại dữ liệu nếu cần thiết (đảm bảo snake_case cho UI)
        // Nếu backend trả về camelCase (isRead), ta map sang is_read cho thống nhất
        const mappedItems = newItems.map((item: any) => ({
          ...item,
          is_read: item.is_read ?? item.isRead ?? false,
          created_at: item.created_at ?? item.createdAt,
          target_url: item.target_url ?? item.targetUrl
        }));

        if (isRefresh) {
          this.notifications = mappedItems;
        } else {
          this.notifications = [...this.notifications, ...mappedItems];
        }

        // Cập nhật count
        this.unreadCount = responseData.unread_count ?? responseData.unreadCount ?? 0;
        this.totalItems = responseData.total_items ?? responseData.totalItems ?? 0;

        // Check hasMore
        if (this.notifications.length >= this.totalItems || newItems.length < this.limit) {
          this.hasMore = false;
        } else {
          this.page++;
        }

      } catch (error) {
        console.error('❌ Lỗi tải thông báo:', error);
        this.hasMore = false;
      } finally {
        this.loading = false;
      }
    },

    // 2. Đánh dấu đã đọc 1 cái
    async markAsRead(item: NotificationItem) {
      if (item.is_read) return;

      // Optimistic Update
      item.is_read = true;
      this.unreadCount = Math.max(0, this.unreadCount - 1);

      try {
        await notificationService.markAsRead(item.id);
      } catch (error) {
        console.error('❌ Lỗi đánh dấu đã đọc:', error);
        // Revert
        item.is_read = false;
        this.unreadCount++;
      }
    },

    // 3. Đánh dấu tất cả đã đọc
    async markAllAsRead() {
      if (this.unreadCount === 0) return;

      const prevCount = this.unreadCount;
      // Backup trạng thái cũ của từng item để lùi lại (revert) nếu Backend báo lỗi
      const prevStates = this.notifications.map(n => ({ id: n.id, is_read: n.is_read, isRead: n.isRead }));

      // Optimistic Update: Cập nhật UI ngay lập tức cho mượt
      this.unreadCount = 0;
      this.notifications.forEach(n => {
        n.is_read = true;
        n.isRead = true; // Set cả 2 định dạng để CSS trong template nhận diện
      });

      try {
        await notificationService.markAllRead();
      } catch (error) {
        console.error('❌ Lỗi Mark All Read:', error);
        // Nếu Backend lỗi, Rollback (lùi) lại toàn bộ trạng thái UI như cũ
        this.unreadCount = prevCount;
        this.notifications.forEach(n => {
          const oldState = prevStates.find(x => x.id === n.id);
          if (oldState) {
            n.is_read = oldState.is_read;
            n.isRead = oldState.isRead;
          }
        });
      }
    },

    // 4. Xóa thông báo
    async deleteNotification(id: number) {
      // Xóa UI trước
      const index = this.notifications.findIndex(n => n.id === id);
      if (index !== -1) {
        const item = this.notifications[index];
        // Nếu item chưa đọc mà bị xóa thì giảm count
        if (!item?.is_read) {
          this.unreadCount = Math.max(0, this.unreadCount - 1);
        }
        this.notifications.splice(index, 1);
        this.totalItems = Math.max(0, this.totalItems - 1);
      }

      try {
        await notificationService.delete(id);
      } catch (error) {
        console.error("Lỗi xóa thông báo:", error);
        // Load lại nếu lỗi để đồng bộ
        this.fetchNotifications(true);
      }
    },
    // 🔥 THÊM MỚI: HÀM KẾT NỐI WEBSOCKET
    connectWebSocket() {
      const authStore = useAuthStore();
      const token = authStore.accessToken;
      const userId = authStore.user?.id;

      if (!token || !userId || this.stompClient) return;

      this.stompClient = new Client({
        webSocketFactory: () => new SockJS('http://localhost:8080/ws-crm'), // URL Backend của dự án
        connectHeaders: {
          Authorization: `Bearer ${token}`
        },
        debug: (str) => { /* console.log(str); */ },
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000,
      });

      this.stompClient.onConnect = () => {
        console.log('✅ WebSocket Connected!');
        // Đăng ký nghe đúng cái loa của user này
        this.stompClient?.subscribe(`/topic/notifications/${userId}`, (message) => {
          if (message.body) {
            const newNotif = JSON.parse(message.body);
            
            // Xử lý khi có thông báo mới rơi xuống
            this.handleIncomingNotification(newNotif);
          }
        });
      };

      this.stompClient.onStompError = (frame) => {
        console.error('❌ Broker reported error: ' + frame.headers['message']);
      };

      this.stompClient.activate();
    },

    // Xử lý Data từ WebSocket
    handleIncomingNotification(newNotif: any) {
      // 1. Chèn lên đầu danh sách UI
      this.notifications.unshift(newNotif);
      
      // 2. Tăng số đếm ở quả chuông
      this.unreadCount++;
      this.totalItems++;

      // 3. Bắn cái Popup Toast ở góc màn hình cho nó "sang chảnh"
      ElNotification({
        title: newNotif.title,
        message: newNotif.content,
        type: 'info',
        position: 'bottom-right',
        duration: 5000,
      });
    },

    // Hàm ngắt kết nối (Gọi khi User Logout)
    disconnectWebSocket() {
      if (this.stompClient) {
        this.stompClient.deactivate();
        this.stompClient = null;
      }
    }
  }
  
});