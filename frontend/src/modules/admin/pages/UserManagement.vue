<template>
    <div class="p-6 space-y-6">
        <div class="flex justify-between items-center">
            <h1 class="text-2xl font-bold tracking-tight">Quản lý người dùng</h1>
            <BaseButton variant="outline" @click="adminStore.fetchUsers">
                Làm mới
            </BaseButton>
        </div>

        <div class="bg-white p-4 rounded-lg shadow-sm border">
            <DataTable :data="adminStore.users" :columns="columns" :page-size="10" />
        </div>

        <div v-if="showRoleDialog"
            class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 backdrop-blur-sm">
            <div class="bg-white p-6 rounded-lg shadow-xl w-96 space-y-4 animate-in fade-in zoom-in duration-200">
                <h3 class="text-lg font-bold">Phân quyền cho {{ selectedUser?.email }}</h3>
                <div class="mb-4">
                    <label class="block text-sm font-medium mb-2 text-gray-700">Chọn Vai trò mới</label>
                    <select v-model="selectedRole"
                        class="w-full border p-2 rounded-md focus:ring-2 focus:ring-indigo-500 outline-none">
                        <option disabled value="">-- Chọn Role --</option>

                        <template v-for="role in adminStore.roles" :key="role.roleCode">
                            <option v-if="!['SUPER_ADMIN', 'OFFICE_ADMIN'].includes(role.roleCode)"
                                :value="role.roleCode">
                                {{ role.roleName }} ({{ role.roleCode }})
                            </option>
                        </template>
                    </select>
                </div>

                <div class="flex justify-end gap-2 pt-2">
                    <BaseButton variant="ghost" @click="showRoleDialog = false">Hủy</BaseButton>
                    <BaseButton @click="handleAssignRole">Lưu thay đổi</BaseButton>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref, h, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAdminStore } from '@/modules/admin/admin.store';
import { useAppStore } from '@/stores/app.store';

import DataTable from '@/shared/components/base/BaseTable.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const adminStore = useAdminStore();
const appStore = useAppStore();
const router = useRouter();

const showRoleDialog = ref(false);
const selectedUser = ref<any>(null);
const selectedRole = ref('');

// --- CẤU HÌNH CỘT CHO DATATABLE ---
const columns = [
    { key: 'userId', label: 'ID', sortable: true },
    { key: 'email', label: 'Email', sortable: true, filterable: true },
    {
        key: 'roles',
        label: 'Vai trò',
        render: (roles: any[]) => h('div', { class: 'flex gap-1 flex-wrap' },
            roles.map(role => h('span', {
                class: 'px-2 py-0.5 bg-blue-50 text-blue-700 rounded text-xs font-medium border border-blue-100'
            }, role.name || role))
        )
    },
    {
        key: 'status',
        label: 'Trạng thái',
        // Render status với màu sắc
        render: (status: string) => h('span', {
            class: status === 'active'
                ? 'inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-green-50 text-green-700 ring-1 ring-inset ring-green-600/20'
                : 'inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-red-50 text-red-700 ring-1 ring-inset ring-red-600/20'
        }, status)
    },
    {
        key: 'actions',
        label: 'Hành động',
        // Render nút bấm
        render: (_: any, row: any) => h('div', { class: 'flex justify-end gap-2' }, [
            h(BaseButton, {
                variant: 'secondary',
                size: 'sm',
                onClick: () => openAssignRole(row)
            }, () => 'Phân quyền'),

            h(BaseButton, {
                variant: 'ghost',
                size: 'sm',
                onClick: () => router.push(`/admin/users/${row.userId}`)
            }, () => 'Chi tiết')
        ])
    }
];

onMounted(async () => {
    await Promise.all([
        adminStore.fetchRoles(),
        adminStore.fetchUsers()
    ]);
});

const openAssignRole = (user: any) => {
    selectedUser.value = user;
    selectedRole.value = '';
    showRoleDialog.value = true;
};

const handleAssignRole = async () => {
    if (!selectedRole.value || !selectedUser.value) return;

    try {
        await adminStore.assignRole(selectedUser.value.userId, selectedRole.value);
        appStore.notifySuccess('Phân quyền thành công!');
        showRoleDialog.value = false;
    } catch (e) {
        appStore.notifyError('Lỗi khi phân quyền');
    }
};
</script>