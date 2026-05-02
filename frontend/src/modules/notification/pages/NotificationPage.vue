<script setup lang="ts">
import { onMounted } from 'vue';
import { useNotificationStore } from '@/modules/notification/stores/notification.store';
import { storeToRefs } from 'pinia';
import { useRouter } from 'vue-router';
import dayjs from 'dayjs';
// Bổ sung thêm icon Back (Quay lại) và Top (Thu gọn)
import { Bell, Delete, Reading, Back, Top } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus'; 
import { navigateFromNotification } from '@/modules/notification/utils/notificationMapper';

const router = useRouter();
const store = useNotificationStore();
const { notifications, loading, hasMore } = storeToRefs(store);

// Load dữ liệu khi vào trang
onMounted(() => {
  store.fetchNotifications(true);
});

// Xử lý quay lại trang trước
const goBack = () => {
  router.back();
};

// Xử lý click item (Action-Based Routing)
const handleItemClick = async (item: any) => {
  await store.markAsRead(item);
  
  let rawTarget = item.target_url || item.targetUrl || item.actionTarget || item.action_target;
  
  if (rawTarget) {
    // 🌟 TRƯỜNG HỢP 1: DỮ LIỆU MỚI (Là chuỗi JSON)
    if (rawTarget.startsWith('{') && rawTarget.endsWith('}')) {
      try {
        const parsedData = JSON.parse(rawTarget);
        navigateFromNotification(item.type, parsedData);
        return; // Dừng tại đây
      } catch (e) {
        console.error("Lỗi parse JSON notification", e);
      }
    }

    // 🌟 TRƯỜNG HỢP 2: DỮ LIỆU CŨ (Fallback)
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
};

// Xử lý mark all
const handleMarkAll = async () => {
    await store.markAllAsRead();
}

// Xử lý load more
const loadMore = () => {
    store.fetchNotifications(false);
}

// Xử lý thu gọn danh sách (Reset về trang 1)
const collapseList = () => {
    store.fetchNotifications(true);
    // Cuộn mượt mà lên đầu trang sau khi thu gọn
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

const formatTime = (time: string) => dayjs(time).format('HH:mm DD/MM/YYYY');

const handleDelete = async (item: any) => {
  try {
    await ElMessageBox.confirm(
      'Bạn có chắc chắn muốn xóa thông báo này không?',
      'Xác nhận xoá',
      {
        confirmButtonText: 'Xóa',
        cancelButtonText: 'Hủy',
        type: 'warning',
      }
    );

    await store.deleteNotification(item.id);
    ElMessage.success('Đã xóa thông báo');

  } catch (error) {
    if (error !== 'cancel') {
        console.error(error);
    }
  }
};
</script>

<template>
  <div class="notification-page-container">
    <div class="page-header flex justify-between items-center mb-6">
      <div class="flex items-center gap-4">
        <el-button @click="goBack" :icon="Back" circle class="hover:shadow-md transition-shadow" />
        <div>
          <h2 class="text-2xl font-bold text-gray-800">Thông báo</h2>
          <p class="text-gray-500 text-sm mt-1">Xem lại tất cả cập nhật từ hệ thống</p>
        </div>
      </div>
      <el-button type="primary" plain :icon="Reading" @click="handleMarkAll">
        Đánh dấu tất cả đã đọc
      </el-button>
    </div>

    <div class="bg-white rounded-xl shadow-sm min-h-[400px] border border-gray-100" v-loading="loading && notifications.length === 0">
        <el-empty v-if="notifications.length === 0 && !loading" description="Bạn chưa có thông báo nào" />

        <div class="divide-y divide-gray-100">
            <div 
                v-for="item in notifications" 
                :key="item.id"
                class="p-4 hover:bg-gray-50 cursor-pointer transition-colors flex gap-4 group relative" 
                :class="{ 'bg-blue-50/50': !item.is_read && !item.isRead }"
                @click="handleItemClick(item)"
            >
                <div class="flex-shrink-0">
                    <div class="w-10 h-10 rounded-full flex items-center justify-center"
                        :class="(!item.is_read && !item.isRead) ? 'bg-blue-100 text-blue-600' : 'bg-gray-100 text-gray-400'"
                    >
                        <el-icon :size="20"><Bell /></el-icon>
                    </div>
                </div>

                <div class="flex-grow pr-8"> 
                    <div class="flex justify-between items-start">
                        <h4 class="font-semibold text-gray-800 mb-1" :class="{ 'text-blue-700': !item.is_read && !item.isRead }">
                            {{ item.title }}
                        </h4>
                        <span class="text-xs text-gray-400 whitespace-nowrap ml-2">
                            {{ formatTime(item.created_at) }}
                        </span>
                    </div>
                    <p class="text-gray-600 text-sm line-clamp-2">{{ item.content }}</p>
                </div>
                
                <div class="flex-shrink-0 self-center" v-if="!item.is_read && !item.isRead">
                    <div class="w-2.5 h-2.5 bg-red-500 rounded-full"></div>
                </div>

                <div class="absolute right-2 top-1/2 -translate-y-1/2 opacity-0 group-hover:opacity-100 transition-opacity">
                    <el-button 
                        type="danger" 
                        circle 
                        :icon="Delete" 
                        size="small" 
                        @click.stop="handleDelete(item)" 
                    />
                </div>
            </div>
        </div>

        <div class="p-5 flex items-center justify-center gap-4 border-t border-gray-100 bg-gray-50/50 rounded-b-xl" v-if="notifications.length > 0">
            <el-button 
              v-if="hasMore" 
              :loading="loading" 
              @click="loadMore" 
              type="primary" 
              plain
              class="!rounded-lg"
            >
                Xem thêm thông báo cũ hơn
            </el-button>
            <span v-else class="text-gray-400 text-sm">Đã hiển thị hết thông báo</span>

            <el-button 
              v-if="notifications.length > 10" 
              @click="collapseList" 
              :icon="Top"
              class="!rounded-lg text-gray-500"
            >
                Thu gọn
            </el-button>
        </div>
    </div>
  </div>
</template>

<style scoped>
/* Optional: Bổ sung style nếu cần */
</style>