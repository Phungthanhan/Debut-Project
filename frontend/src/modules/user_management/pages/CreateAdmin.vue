<template>
  <div class="p-6 space-y-6">
    <div class="flex justify-between items-center">
      <h1 class="text-2xl font-bold tracking-tight">Quản lý Quản trị viên</h1>
      <BaseButton @click="showCreateModal = true" class="gap-2">
        <span>+</span> Thiết lập Office Admin mới
      </BaseButton>
    </div>

    <div class="bg-white p-4 rounded-lg shadow-sm border">
      <div class="mb-4 p-3 bg-blue-50 border border-blue-200 rounded-md text-sm text-blue-700">
        ℹ️ <strong>Lưu ý:</strong> Hệ thống chỉ cho phép 01 Office Admin hoạt động. Khi thêm Admin mới, Admin cũ sẽ tự động bị khóa.
      </div>
      <DataTable :data="adminList" :columns="columns" :page-size="10" />
    </div>

    <div v-if="showCreateModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 backdrop-blur-sm">
      <div class="bg-white p-6 rounded-lg shadow-xl w-96 space-y-4">
        <h3 class="text-lg font-bold">Thiết lập Admin mới</h3>
        <p class="text-sm text-gray-500">Người tiền nhiệm sẽ bị khóa tài khoản ngay khi bạn xác nhận.</p>

        <div>
          <label class="block text-sm font-medium mb-2">Email Admin mới</label>
          <input v-model="newAdminEmail" type="email" class="w-full border p-2 rounded-md outline-none focus:ring-2 focus:ring-primary" placeholder="admin@goalin.com">
        </div>

        <div class="flex justify-end gap-2 pt-2">
          <BaseButton variant="ghost" @click="showCreateModal = false">Hủy</BaseButton>
          <BaseButton :disabled="isLoading" @click="handleCreateAdmin">
            {{ isLoading ? 'Đang xử lý...' : 'Xác nhận hoán đổi' }}
          </BaseButton>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, h, watch } from 'vue'; 
import { useAdminStore } from '@/modules/user_management/admin.store';
import { useAppStore } from '@/stores/app.store';
import DataTable from '@/shared/components/base/BaseTable.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const adminStore = useAdminStore();
const appStore = useAppStore();
const showCreateModal = ref(false);
const newAdminEmail = ref('');
const isLoading = ref(false);

const adminList = computed(() => {
  return adminStore.users.filter((u: any) => 
    u.roles.some((r: any) => (r.name || r) === 'OFFICE_ADMIN' || (r.name || r) === 'SUPER_ADMIN')
  );
});

const columns = [
  { key: 'userId', label: 'ID' },
  { key: 'email', label: 'Email' },
  {
    key: 'roles',
    label: 'Vai trò',
    render: (roles: any[]) => h('div', { class: 'flex gap-1' },
      roles.map(r => h('span', { class: 'px-2 py-1 bg-purple-100 text-purple-800 rounded text-xs font-bold' }, r.name || r))
    )
  },
  { 
    key: 'status', 
    label: 'Trạng thái', 
    render: (status: string) => h('span', { 
      class: status === 'active' ? 'px-2 py-1 bg-green-100 text-green-700 rounded text-xs font-bold' : 'px-2 py-1 bg-red-100 text-red-700 rounded text-xs font-bold' 
    }, status === 'active' ? 'ĐANG HOẠT ĐỘNG' : 'ĐÃ BỊ KHÓA')
  },
  { 
    key: 'actions', 
    label: 'Ghi chú', 
    render: (_: any, row: any) => {
      if (row.status === 'active') return h('span', { class: 'text-blue-600 text-xs' }, '🌟 Admin hiện tại');
      return h('span', { class: 'text-gray-400 text-xs' }, 'Cựu Admin');
    }
  }
];

watch(showCreateModal, (newVal) => {
  if (!newVal) {
    newAdminEmail.value = '';
  }
});

onMounted(() => adminStore.fetchUsers());

const handleCreateAdmin = async () => {
  if (!newAdminEmail.value) return;
  isLoading.value = true;
  try {
    await adminStore.createOfficeAdmin(newAdminEmail.value);
    appStore.notifySuccess(`Hoán đổi Admin thành công!`);
    showCreateModal.value = false;
    await adminStore.fetchUsers(); 
  } catch (error) {
    appStore.notifyError('Thao tác thất bại.');
  } finally {
    isLoading.value = false;
  }
};
</script>