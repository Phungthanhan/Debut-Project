<template>
    <div class="p-6">
        <h1 class="text-2xl font-bold mb-6">Danh sách Vai trò & Quyền hạn</h1>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">

            <div v-for="role in adminStore.roles" :key="role.roleCode" class="bg-white border rounded shadow p-5">
                <div class="flex justify-between items-start mb-3">
                    <div>
                        <h3 class="text-lg font-bold text-gray-800">{{ role.roleName }}</h3>
                        <span class="text-xs font-mono text-gray-500 bg-gray-100 px-2 py-1 rounded">
                            {{ role.roleCode }}
                        </span>
                    </div>
                </div>

                <div class="border-t pt-3">
                    <p class="text-sm text-gray-600 mb-2 font-semibold">Danh sách quyền:</p>
                    <div class="flex flex-wrap gap-2">
                        <span v-for="perm in role.permissions" :key="perm.code"
                            class="px-2 py-1 bg-purple-50 text-purple-700 text-xs border border-purple-100 rounded">
                            {{ perm.code }}
                        </span>
                        <span v-if="!role.permissions || role.permissions.length === 0"
                            class="text-xs text-gray-400 italic">
                            Không có quyền cụ thể
                        </span>
                    </div>
                </div>
            </div>

        </div>
    </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { useAdminStore } from '@/modules/user_management/admin.store';

const adminStore = useAdminStore();

onMounted(async () => {
    // Hàm này bạn đã fix ở bước trước
    await adminStore.fetchRoles();
});
</script>