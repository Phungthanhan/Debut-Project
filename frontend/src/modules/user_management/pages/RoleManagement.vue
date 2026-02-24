<script setup lang="ts">
import { onMounted } from 'vue';
import { useAdminStore } from '@/modules/user_management/stores/admin.store';
import { storeToRefs } from 'pinia';

const adminStore = useAdminStore();
const { roles } = storeToRefs(adminStore);

onMounted(() => {
    adminStore.fetchRoles();
});
</script>

<template>
    <div class="p-6">
        <h1 class="text-2xl font-bold mb-6">Danh sách Vai trò & Quyền hạn</h1>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <div v-for="role in roles" :key="role.id"
                class="bg-white border rounded shadow p-5 hover:shadow-md transition">
                <div class="flex justify-between items-start mb-3">
                    <div>
                        <h3 class="text-lg font-bold text-gray-800">{{ role.name }}</h3>
                        <span class="text-xs font-mono text-gray-500 bg-gray-100 px-2 py-1 rounded">
                            ID: {{ role.id }}
                        </span>
                    </div>
                </div>
                <p class="text-sm text-gray-600">{{ role.description || 'Chưa có mô tả' }}</p>

                <div class="mt-4 pt-4 border-t">
                    <p class="text-xs font-bold text-gray-400 uppercase mb-2">Quyền hạn (Permissions)</p>
                    <div class="flex flex-wrap gap-2">
                        <span v-for="perm in role.permissions" :key="perm"
                            class="px-2 py-1 bg-purple-50 text-purple-700 text-xs border border-purple-100 rounded">
                            {{ perm }}
                        </span>
                        <span v-if="!role.permissions?.length" class="text-xs text-gray-400 italic">Mặc định</span>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>