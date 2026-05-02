<script setup lang="ts">
import { onMounted } from 'vue';
import { useNotificationStore } from '@/modules/notification/stores/notification.store';
import { storeToRefs } from 'pinia';
import { useRouter, useRoute } from 'vue-router';
import dayjs from 'dayjs';
import relativeTime from 'dayjs/plugin/relativeTime';
import 'dayjs/locale/vi';
import { Bell, Check, Delete } from '@element-plus/icons-vue';
import { navigateFromNotification } from '@/modules/notification/utils/notificationMapper';

dayjs.extend(relativeTime);
dayjs.locale('vi');

const route = useRoute();
const store = useNotificationStore();
const { notifications, loading, unreadCount } = storeToRefs(store);
const router = useRouter();

// 🌟 THÊM DÒNG NÀY: Định nghĩa sự kiện 'close' để gửi ra ngoài
const emit = defineEmits(['close']);

onMounted(() => {
  if (notifications.value.length === 0) {
    store.fetchNotifications(true);
  }
});

const handleItemClick = async (item: any) => {
  await store.markAsRead(item);
  
  // Lấy dữ liệu từ trường cũ hoặc mới
  let rawTarget = item.target_url || item.targetUrl || item.actionTarget || item.action_target;
  
  if (rawTarget) {
    // 🌟 TRƯỜNG HỢP 1: DỮ LIỆU MỚI (Là chuỗi JSON)
    if (rawTarget.startsWith('{') && rawTarget.endsWith('}')) {
      try {
        const parsedData = JSON.parse(rawTarget);
        // Nhờ file Mapper định tuyến
        navigateFromNotification(item.type, parsedData);
        emit('close'); 
        return; // Dừng tại đây
      } catch (e) {
        console.error("Lỗi parse JSON notification", e);
      }
    }

    // 🌟 TRƯỜNG HỢP 2: DỮ LIỆU CŨ (Fallback - Xử lý URL cứng trong DB)
    let url = rawTarget;
    if (url.startsWith('null')) url = url.replace(/^null/, ''); 
    
    if (!url.startsWith('http') && !url.startsWith('ACTION:') && !url.startsWith('/')) {
      url = '/' + url;
    }

    if (url.startsWith('ACTION:COURSE_DETAIL:')) {
      const courseId = url.split(':')[2];
      router.push({ name: 'AffiliateCourseDetail', params: { id: courseId } });
    } else if (url.startsWith('http')) {
      window.open(url, '_blank');
    } else {
      router.push(url);
    }
  }
  
  emit('close');
};

const formatTime = (time: string) => dayjs(time).fromNow();

const viewAll = () => {
    const pathSegments = route.path.split('/').filter(Boolean);
    const rootPrefix = pathSegments.length > 0 ? `/${pathSegments[0]}` : '/admin';
    router.push(`${rootPrefix}/notifications`);
    
    // 🌟 THÊM DÒNG NÀY: Ra lệnh đóng popup sau khi bấm "Xem tất cả"
    emit('close');
};
</script>

<template>
  <div class="notification-wrapper">
    <div class="popup-header">
      <h3 class="font-bold text-gray-800">Thông báo ({{ unreadCount }})</h3>
      </div>

    <div class="notification-list" v-loading="loading">
      <div v-if="notifications.length === 0 && !loading" class="empty-state">
        <el-empty description="Không có thông báo mới" :image-size="60" />
      </div>

      <div 
        v-for="item in notifications" 
        :key="item.id" 
        class="notification-item"
        :class="{ 'unread': !item.is_read }"
        @click="handleItemClick(item)"
      >
        <div class="icon-area">
           <div class="circle-icon bg-blue-100 text-blue-600">
              <el-icon><Bell /></el-icon>
           </div>
        </div>
        <div class="content-area">
          <p class="title">{{ item.title }}</p>
          <p class="desc">{{ item.content }}</p>
          <span class="time">{{ formatTime(item.created_at) }}</span>
        </div>
        <div v-if="!item.is_read" class="unread-dot"></div>
      </div>
    </div>
    
    <div class="popup-footer" v-if="notifications.length > 0">
      <el-button link type="primary" size="small" @click="viewAll">
          Xem tất cả
      </el-button>
    </div>
  </div>
</template>

<style scoped>
.notification-wrapper {
  width: 350px; 
}
.popup-header {
  padding: 12px 16px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.notification-list {
  max-height: 400px;
  overflow-y: auto;
}
.notification-item {
  display: flex;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.2s;
  position: relative;
  border-bottom: 1px solid #f5f7fa;
}
.notification-item:hover {
  background-color: #f9fafc;
}
.notification-item.unread {
  background-color: #f0f9ff; 
}
.icon-area {
  margin-right: 12px;
}
.circle-icon {
  width: 36px; height: 36px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
}
.content-area {
  flex: 1;
}
.title {
  font-weight: 600; font-size: 14px; margin-bottom: 2px;
  color: #303133;
}
.desc {
  font-size: 13px; color: #606266; margin-bottom: 4px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2; 
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.time {
  font-size: 11px; color: #909399;
}
.unread-dot {
  width: 8px; height: 8px;
  background-color: #f56c6c;
  border-radius: 50%;
  position: absolute;
  top: 15px; right: 10px;
}
.popup-footer {
  padding: 8px;
  text-align: center;
  border-top: 1px solid #eee;
}
</style>