<template>
  <div class="p-6 space-y-6">
    <div class="flex justify-between items-center">
      <h1 class="text-2xl font-bold tracking-tight">Quản lý Quản trị viên</h1>
      <BaseButton @click="showCreateModal = true" class="gap-2">
        <span>+</span> Thêm Office Admin
      </BaseButton>
    </div>

    <div class="bg-white p-4 rounded-lg shadow-sm border">
      <DataTable 
        :data="adminList" 
        :columns="columns" 
        :page-size="10" 
      />
    </div>

    <div v-if="showCreateModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 backdrop-blur-sm">
      <div class="bg-white p-6 rounded-lg shadow-xl w-96 space-y-4 animate-in fade-in zoom-in duration-200">
        <h3 class="text-lg font-bold">Tạo Office Admin Mới</h3>
        <p class="text-sm text-gray-500">Mật khẩu ngẫu nhiên sẽ được gửi về email này.</p>

        <div>
          <label class="block text-sm font-medium mb-2">Email Admin</label>
          <input 
            v-model="newAdminEmail" 
            type="email" 
            class="w-full border p-2 rounded-md focus:ring-2 focus:ring-indigo-500 outline-none"
            placeholder="admin@goalin.com"
            @keyup.enter="handleCreateAdmin"
          >
        </div>

        <div class="flex justify-end gap-2 pt-2">
          <BaseButton variant="ghost" @click="showCreateModal = false">Hủy</BaseButton>
          <BaseButton :disabled="isLoading" @click="handleCreateAdmin">
            {{ isLoading ? 'Đang xử lý...' : 'Xác nhận tạo' }}
          </BaseButton>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, h, watch } from 'vue'; 
import { useAdminStore } from '@/modules/admin/admin.store';
import { useAppStore } from '@/stores/app.store';
import DataTable from '@/shared/components/base/BaseTable.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const adminStore = useAdminStore();
const appStore = useAppStore();

const showCreateModal = ref(false);
const newAdminEmail = ref('');
const isLoading = ref(false);

watch(showCreateModal, (newVal) => {
  if (!newVal) {
    newAdminEmail.value = ''; 
  }
});

const adminList = computed(() => {
  return adminStore.users.filter((u: any) => 
    u.roles.some((r: any) => {
      const roleName = typeof r === 'string' ? r : r.name;
      return ['SUPER_ADMIN', 'OFFICE_ADMIN'].includes(roleName);
    })
  );
});

const columns = [
  { key: 'userId', label: 'ID', sortable: true },
  { key: 'email', label: 'Email', sortable: true, filterable: true },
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
    render: (status: string) => h('span', { class: status === 'active' ? 'text-green-600 font-bold' : 'text-red-600 font-bold' }, status)
  },
  { 
    key: 'actions', 
    label: 'Hành động', 
    render: (_: any, row: any) => {
      const isSuper = row.roles.some((r: any) => (r.name || r) === 'SUPER_ADMIN');
      if (isSuper) {
         return h('span', { class: 'text-gray-400 italic text-xs' }, 'Không thể thao tác');
      }
      return h(BaseButton, { 
        variant: 'destructive', 
        size: 'sm',
        class: 'bg-red-50 text-red-600 hover:bg-red-100 border-red-200 border',
        onClick: () => handleRevoke(row)
      }, () => 'Thu hồi quyền');
    }
  }
];

onMounted(() => {
  adminStore.fetchUsers();
});

const handleCreateAdmin = async () => {
  if (!newAdminEmail.value) return;
  isLoading.value = true;
  try {
    await adminStore.createOfficeAdmin(newAdminEmail.value);
    appStore.notifySuccess(`Đã gửi thông báo đến ${newAdminEmail.value}`);
    showCreateModal.value = false; // Khi dòng này chạy -> watch sẽ kích hoạt reset form
    await adminStore.fetchUsers(); 
  } catch (error) {
    appStore.notifyError('Tạo thất bại.');
  } finally {
    isLoading.value = false;
  }
};

const handleRevoke = async (user: any) => {
  if (!confirm(`Tước quyền Admin của ${user.email}?`)) return;
  try {
    await adminStore.revokeAdmin(user.userId);
    appStore.notifySuccess(`Đã thu hồi quyền.`);
    await adminStore.fetchUsers(); 
  } catch (error) {
    appStore.notifyError('Thu hồi quyền thất bại');
  }
};
</script>