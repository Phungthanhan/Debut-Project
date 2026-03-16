<script setup lang="ts">
import { ref, onMounted, h, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElTag } from 'element-plus';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import DataTable from '@/shared/components/base/BaseTable.vue';

// Import Store
import { useAdminStore } from '@/modules/user_management/stores/admin.store';
import { storeToRefs } from 'pinia';
import { useAuthStore } from '@/modules/auth/stores/auth.store';

const authStore = useAuthStore();
const router = useRouter();
const adminStore = useAdminStore();
const { users, isLoading, roles } = storeToRefs(adminStore);

const showRoleDialog = ref(false);
const selectedUser = ref<any>(null);
const selectedRoles = ref<string[]>([]); // Sẽ chứa mảng các roleCode, vd: ["STUDENT", "INSTRUCTOR"]

// Columns
const columns = [
    {
        key: 'fullName', label: 'Họ tên', render: (val: string, row: any) => h('div', { class: 'flex items-center gap-2' }, [
            h('img', { src: row.avatar || `https://ui-avatars.com/api/?name=${val}`, class: 'w-8 h-8 rounded-full border border-gray-200' }),
            h('span', { class: 'font-medium text-gray-900' }, val || 'No Name')
        ])
    },
    { key: 'email', label: 'Email', sortable: true },
    {
        key: 'roles', label: 'Vai trò',
        render: (roles: any[]) => h('div', { class: 'flex gap-1 flex-wrap' },
            roles.map(r => h(ElTag, { size: 'small', type: 'info', effect: 'plain' }, () => r.name || r))
        )
    },
    {
        key: 'status', label: 'Trạng thái', width: '120px', align: 'center',
        render: (val: string) => {
            const statusStr = (val || '').toUpperCase();
            return h(ElTag, {
                type: statusStr === 'ACTIVE' ? 'success' : 'danger',
                effect: 'dark',
                class: 'uppercase font-bold text-[10px]'
            }, () => statusStr === 'ACTIVE' ? 'Active' : 'Locked')
        }
    },
    {
        key: 'actions', label: '', align: 'right',
        render: (_: any, row: any) => {
            const isSystemAdmin = row.roles?.some((r: any) => {
                const code = typeof r === 'string' ? r : (r.roleCode || r.name);
                return code === 'SUPER_ADMIN' || code === 'OFFICE_ADMIN';
            });

            const actionButtons = [];

            // 🛠️ Nút Phân Quyền yêu cầu có USER_UPDATE
            if (!isSystemAdmin && authStore.hasPermission('USER_UPDATE')) {
                actionButtons.push(
                    h(BaseButton, { size: 'sm', variant: 'outline', onClick: () => openAssignRole(row) }, () => 'Phân quyền')
                );
            }

            actionButtons.push(
                h(BaseButton, { size: 'sm', variant: 'ghost', onClick: () => router.push(`/admin/users/${row.userId || row.id}`) }, () => 'Chi tiết')
            );

            return h('div', { class: 'flex justify-end gap-2' }, actionButtons);
        }
    }
];

onMounted(async () => {
    await Promise.all([
        adminStore.fetchRoles(),
        adminStore.fetchUsers()
    ]);
});

const assignableRoles = computed(() => {
    return roles.value.filter((role: any) => {
        const roleCode = role.roleCode || role.name || role;
        return roleCode !== 'SUPER_ADMIN' && roleCode !== 'OFFICE_ADMIN';
    });
});

const openAssignRole = (user: any) => {
    selectedUser.value = user;
    selectedRoles.value = user.roles ? user.roles.map((r: any) => typeof r === 'string' ? r : (r.roleCode || r.name)) : [];
    showRoleDialog.value = true;
};

const handleAssignRole = async () => {
    if (!selectedUser.value) return;

    if (selectedRoles.value.length === 0) {
        ElMessage.warning('Vui lòng chọn ít nhất một vai trò cho người dùng');
        return;
    }
    const targetId = selectedUser.value.userId || selectedUser.value.id;
    const success = await adminStore.assignRole(targetId, selectedRoles.value);

    if (success) {
        showRoleDialog.value = false;
    }
};
</script>

<template>
    <div class="p-6 space-y-6">
        <div class="flex justify-between items-center">
            <h1 class="text-2xl font-bold tracking-tight text-gray-900">Quản lý người dùng</h1>
            <BaseButton variant="outline" @click="adminStore.fetchUsers" :loading="isLoading">
                🔄 Làm mới
            </BaseButton>
        </div>

        <div class="bg-white p-4 rounded-lg shadow-sm border border-gray-200">
            <DataTable :data="users" :columns="columns" :loading="isLoading" :page-size="10" />
        </div>

        <div v-if="showRoleDialog"
            class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 backdrop-blur-sm animate-in fade-in duration-200">
            <div class="bg-white p-6 rounded-lg shadow-xl w-[500px] flex flex-col max-h-[80vh]">
                <div class="flex justify-between items-start mb-4">
                    <div>
                        <h3 class="text-lg font-bold text-gray-900">Phân quyền người dùng</h3>
                        <p class="text-sm text-gray-500 mt-1">Tài khoản: <span class="font-medium text-blue-600">{{
                            selectedUser?.email }}</span></p>
                    </div>
                    <button @click="showRoleDialog = false"
                        class="text-gray-400 hover:text-red-500 text-xl font-bold transition-colors">✕</button>
                </div>

                <div class="flex-1 overflow-y-auto pr-2">
                    <label class="block text-sm font-medium mb-3 text-gray-700">Chọn Vai trò (Có thể chọn nhiều)</label>
                    <div class="space-y-3">
                        <label v-for="(role, index) in assignableRoles" :key="role.roleCode || index"
                            class="flex items-center gap-3 p-3 border rounded-lg hover:bg-blue-50 hover:border-blue-200 cursor-pointer transition-all"
                            :class="selectedRoles.includes(role.roleCode) ? 'bg-blue-50 border-blue-300 ring-1 ring-blue-300' : 'border-gray-200'">

                            <input type="checkbox" :value="role.roleCode" v-model="selectedRoles"
                                class="w-4 h-4 text-blue-600 rounded focus:ring-blue-500 cursor-pointer flex-shrink-0" />

                            <div class="flex-1">
                                <p class="font-bold text-gray-800 text-sm leading-tight">
                                    {{ role.roleName || role.roleCode || role }}
                                    <span class="text-xs font-normal text-gray-400 ml-1">({{ role.roleCode }})</span>
                                </p>
                                <p class="text-xs text-gray-500 mt-1">{{ role.description || 'Không có mô tả chi tiết'
                                    }}</p>
                            </div>
                        </label>
                    </div>
                </div>

                <div class="flex justify-end gap-3 mt-6 pt-4 border-t border-gray-100">
                    <BaseButton variant="ghost" @click="showRoleDialog = false">Hủy</BaseButton>
                    <BaseButton @click="handleAssignRole" class="!bg-blue-600 text-white shadow-md">Lưu thay đổi
                    </BaseButton>
                </div>
            </div>
        </div>
    </div>
</template>