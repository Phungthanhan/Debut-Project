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
            <div class="bg-white p-6 rounded-lg shadow-xl w-[500px] space-y-5 animate-in fade-in zoom-in duration-200">
                <div class="flex justify-between items-start">
                    <div>
                        <h3 class="text-lg font-bold text-gray-900">Phân quyền người dùng</h3>
                        <p class="text-sm text-gray-500">{{ selectedUser?.email }}</p>
                    </div>
                    <button @click="showRoleDialog = false"
                        class="text-gray-400 hover:text-red-500 text-xl font-bold">✕</button>
                </div>

                <div>
                    <label class="block text-sm font-medium mb-3 text-gray-700">Chọn Vai trò (Có thể chọn nhiều)</label>

                    <div class="grid grid-cols-1 gap-3 max-h-60 overflow-y-auto p-1">
                        <template v-for="role in adminStore.roles" :key="role.roleCode">
                            <label v-if="!['SUPER_ADMIN', 'OFFICE_ADMIN'].includes(role.roleCode)"
                                class="flex items-center p-3 border rounded-md cursor-pointer transition-colors hover:bg-blue-50"
                                :class="selectedRoles.includes(role.roleCode) ? 'border-blue-500 bg-blue-50' : 'border-gray-200'">

                                <input type="checkbox" :value="role.roleCode" v-model="selectedRoles"
                                    class="w-5 h-5 text-blue-600 rounded focus:ring-blue-500 border-gray-300">

                                <div class="ml-3">
                                    <span class="block text-sm font-medium text-gray-900">
                                        {{ role.roleName }}
                                    </span>
                                    <span class="block text-xs text-gray-500">
                                        Mã: {{ role.roleCode }}
                                    </span>
                                </div>
                            </label>
                        </template>
                    </div>
                </div>

                <div class="flex justify-end gap-2 pt-2 border-t">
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
import { useAdminStore } from '@/modules/user_management/admin.store';
import { useAppStore } from '@/stores/app.store';

import DataTable from '@/shared/components/base/BaseTable.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const adminStore = useAdminStore();
const appStore = useAppStore();
const router = useRouter();

const showRoleDialog = ref(false);
const selectedUser = ref<any>(null);

// Mảng chứa các role code được chọn
const selectedRoles = ref<string[]>([]);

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
        render: (status: string) => h('span', {
            class: status === 'active'
                ? 'inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-green-50 text-green-700 ring-1 ring-inset ring-green-600/20'
                : 'inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-red-50 text-red-700 ring-1 ring-inset ring-red-600/20'
        }, status)
    },
    {
        key: 'actions',
        label: 'Hành động',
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

    if (user.roles && Array.isArray(user.roles)) {
        selectedRoles.value = user.roles.map((r: any) => r.name || r);
    } else {
        selectedRoles.value = [];
    }

    showRoleDialog.value = true;
};

const handleAssignRole = async () => {
    if (!selectedUser.value) return;

    if (selectedRoles.value.length === 0) {
        appStore.notifyError('Vui lòng chọn ít nhất một vai trò');
        return;
    }

    try {
        await adminStore.assignRole(selectedUser.value.userId, selectedRoles.value);

        appStore.notifySuccess('Phân quyền thành công!');
        showRoleDialog.value = false;

        // Refresh lại bảng để thấy thay đổi
        await adminStore.fetchUsers();
    } catch (e) {
        appStore.notifyError('Lỗi khi phân quyền');
    }
};
</script>