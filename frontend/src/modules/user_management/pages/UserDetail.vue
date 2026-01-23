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
          <BaseButton v-if="adminStore.userDetail.status === 'active'" variant="destructive"
            class="w-full justify-center" @click="toggleStatus('suspended')">
            🔒 Khóa tài khoản
          </BaseButton>

          <BaseButton v-else variant="default" class="w-full justify-center bg-green-600 hover:bg-green-700"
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

        <DataTable :data="adminStore.auditLogs" :columns="logColumns" :page-size="5" />
      </div>
    </div>

    <div v-if="showLogModal"
      class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm">
      <div class="bg-white rounded-lg shadow-xl w-full max-w-2xl overflow-hidden flex flex-col max-h-[90vh]">
        <div class="px-6 py-4 border-b flex justify-between items-center bg-gray-50">
          <h3 class="font-bold text-lg text-gray-800">Chi tiết thay đổi</h3>
          <button @click="showLogModal = false" class="text-gray-400 hover:text-red-500 text-xl font-bold">✕</button>
        </div>

        <div class="p-6 overflow-y-auto">
          <div v-if="selectedLog" class="space-y-4">
            <div class="grid grid-cols-2 gap-4 text-sm">
              <div>
                <span class="font-bold text-gray-500">Hành động:</span>
                <p class="font-mono text-blue-600">{{ selectedLog.action }}</p>
              </div>
              <div>
                <span class="font-bold text-gray-500">Thời gian:</span>
                <p>{{ new Date(selectedLog.createdAt).toLocaleString('vi-VN') }}</p>
              </div>
            </div>

            <div class="bg-gray-900 text-green-400 p-4 rounded-md font-mono text-xs overflow-x-auto">
              <pre>{{ formatJson(selectedLog.details) }}</pre>
            </div>
          </div>
        </div>

        <div class="px-6 py-4 bg-gray-50 flex justify-end border-t">
          <BaseButton variant="ghost" @click="showLogModal = false">Đóng</BaseButton>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { h, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { useAdminStore } from '@/modules/user_management/admin.store';
import { useAppStore } from '@/stores/app.store';
import DataTable from '@/shared/components/base/BaseTable.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const route = useRoute();
const adminStore = useAdminStore();
const appStore = useAppStore();

const userId = Number(route.params.id);

// --- State cho Modal Log ---
const showLogModal = ref(false);
const selectedLog = ref<any>(null);

// Hàm mở Modal
const openLogDetail = (row: any) => {
  selectedLog.value = row;
  showLogModal.value = true;
};

// Hàm format JSON để hiển thị đẹp trong Modal
const formatJson = (details: any) => {
  try {
    // Nếu details là string JSON thì parse ra trước
    const obj = typeof details === 'string' ? JSON.parse(details) : details;
    return JSON.stringify(obj, null, 2);
  } catch (e) {
    return details; // Nếu không phải JSON thì trả về nguyên gốc
  }
};

// --- Cấu hình cột cho bảng Log ---
const logColumns = [
  {
    key: 'createdAt',
    label: 'Thời gian',
    render: (date: string) => h('span', { class: 'text-sm text-gray-600' },
      date ? new Date(date).toLocaleString('vi-VN') : 'N/A')
  },
  {
    key: 'action',
    label: 'Hành động',
    render: (action: string) => h('span', {
      class: 'font-medium text-blue-700 bg-blue-50 px-3 py-1 rounded-full border border-blue-100 text-xs'
    }, action || 'Không rõ')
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
  if (!confirm(`Bạn có chắc muốn ${actionText} user này?`)) return;

  try {
    await adminStore.updateUserStatus(userId, newStatus);
    appStore.notifySuccess('Cập nhật trạng thái thành công');
  } catch (e) {
    appStore.notifyError('Cập nhật thất bại');
  }
};
</script>