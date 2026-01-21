<template>
  <div class="p-6 max-w-6xl mx-auto space-y-6">
    <div class="flex justify-between items-center">
      <div class="flex items-center gap-4">
        <BaseButton variant="outline" size="icon" @click="$router.push('/admin/users')">
          ←
        </BaseButton>
        <h1 class="text-2xl font-bold tracking-tight">Chi tiết người dùng</h1>
      </div>
    </div>

    <div v-if="adminStore.isLoading" class="flex justify-center py-10">
      <span class="loading loading-spinner text-primary">Đang tải...</span>
    </div>

    <div v-else-if="adminStore.userDetail" class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      
      <div class="lg:col-span-1 bg-white p-6 rounded-lg shadow-sm border space-y-6 h-fit">
        <div>
          <h2 class="text-lg font-semibold mb-4 text-gray-900">Thông tin chung</h2>
          
          <div class="space-y-4">
            <div class="p-3 bg-gray-50 rounded-md">
              <span class="text-xs text-gray-500 uppercase font-bold block mb-1">Email</span>
              <span class="font-medium text-gray-900 break-all">{{ adminStore.userDetail.email }}</span>
            </div>

            <div class="p-3 bg-gray-50 rounded-md">
              <span class="text-xs text-gray-500 uppercase font-bold block mb-1">Họ tên</span>
              <span class="font-medium text-gray-900">{{ adminStore.userDetail.fullName || 'Chưa cập nhật' }}</span>
            </div>

            <div class="flex gap-4">
              <div class="flex-1 p-3 bg-gray-50 rounded-md">
                <span class="text-xs text-gray-500 uppercase font-bold block mb-1">Trạng thái</span>
                <span :class="statusClass(adminStore.userDetail.status)">
                  {{ adminStore.userDetail.status }}
                </span>
              </div>
            </div>
            
            <div class="p-3 bg-gray-50 rounded-md">
              <span class="text-xs text-gray-500 uppercase font-bold block mb-2">Vai trò</span>
              <div class="flex flex-wrap gap-2">
                <span v-for="role in adminStore.userDetail.roles" :key="role" 
                      class="px-2 py-1 bg-indigo-100 text-indigo-700 text-xs font-bold rounded">
                  {{ role }}
                </span>
              </div>
            </div>
          </div>
        </div>

        <div class="pt-4 border-t space-y-3">
           <BaseButton 
             v-if="adminStore.userDetail.status === 'active'"
             variant="destructive" 
             class="w-full justify-center"
             @click="toggleStatus('suspended')">
             🔒 Khóa tài khoản
           </BaseButton>
           
           <BaseButton 
             v-else
             variant="default"
             class="w-full justify-center bg-green-600 hover:bg-green-700"
             @click="toggleStatus('active')">
             🔓 Mở khóa tài khoản
           </BaseButton>
        </div>
      </div>

      <div class="lg:col-span-2 bg-white p-6 rounded-lg shadow-sm border">
        <h2 class="text-lg font-semibold mb-4 text-gray-900 flex items-center gap-2">
          📜 Lịch sử hoạt động
          <span class="text-sm font-normal text-gray-500 ml-auto">
            (ID: {{ adminStore.userDetail.userId }})
          </span>
        </h2>
        
        <DataTable 
          :data="adminStore.auditLogs" 
          :columns="logColumns" 
          :page-size="5"
        />
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { h, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { useAdminStore } from '@/modules/admin/admin.store';
import { useAppStore } from '@/stores/app.store'; 
import DataTable from '@/shared/components/base/BaseTable.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const route = useRoute();
const adminStore = useAdminStore();
const appStore = useAppStore();

const userId = Number(route.params.id);

// --- Cấu hình cột cho bảng Log (SỬA LỖI TẠI ĐÂY) ---
const logColumns = [
  { 
    // 1. Sửa key ngày tháng: Backend thường trả về 'createdAt'
    key: 'createdAt', 
    label: 'Thời gian', 
    render: (date: string) => {
      // Nếu không có date thì hiện N/A, nếu có thì format lại
      if (!date) return h('span', { class: 'text-gray-400 italic' }, 'N/A');
      try {
        return h('span', new Date(date).toLocaleString('vi-VN'));
      } catch (e) {
        return h('span', { class: 'text-red-400' }, 'Lỗi ngày');
      }
    }
  },
  { 
    key: 'action', 
    label: 'Hành động',
    render: (action: string) => h('span', { class: 'font-mono text-xs font-bold text-blue-600' }, action || 'Unknown')
  },
  { 
    // 2. Sửa hiển thị người thực hiện
    key: 'performedByEmail', 
    label: 'Người thực hiện',
    render: (email: string, row: any) => h('div', {}, [
      // Ưu tiên hiển thị Email, nếu null thì hiện "System/Ẩn danh"
      h('div', { class: 'text-sm font-medium' }, email || 'System / Ẩn danh'),
      // Hiển thị ID, nếu null thì ẩn hoặc hiện dấu -
      h('div', { class: 'text-xs text-gray-400' }, row.performedBy ? `ID: ${row.performedBy}` : '')
    ])
  },
  { 
    key: 'details', 
    label: 'Chi tiết',
    render: (text: string) => h('span', { class: 'text-sm text-gray-600 italic' }, text || 'Không có mô tả')
  }
];
onMounted(async () => {
  if (userId) {
    await Promise.all([
      adminStore.fetchUserDetail(userId),
      adminStore.fetchAuditLogs(userId) 
    ]);
  }
});

const statusClass = (status: string) => {
  return status === 'active' 
    ? 'text-green-600 font-bold' 
    : 'text-red-600 font-bold';
};

const toggleStatus = async (newStatus: 'active' | 'suspended') => {
  const actionText = newStatus === 'suspended' ? 'khóa' : 'mở khóa';
  if(!confirm(`Bạn có chắc muốn ${actionText} user này?`)) return;
  
  try {
    await adminStore.updateUserStatus(userId, newStatus);
    appStore.notifySuccess('Cập nhật trạng thái thành công');
  } catch (e) {
    appStore.notifyError('Cập nhật thất bại');
  }
};
</script>