<template>
  <div class="p-6" v-if="adminStore.currentUserDetail">
    <div class="bg-white shadow rounded-lg p-6 mb-6">
      <div class="flex justify-between items-center">
        <div>
          <h1 class="text-2xl font-bold text-gray-800">
            {{ adminStore.currentUserDetail.email }}
          </h1>
          <p class="text-gray-500">ID: {{ adminStore.currentUserDetail.userId }}</p>
        </div>
        <div class="space-x-2">
            <button 
                @click="toggleStatus"
                :class="isActive ? 'bg-red-500 hover:bg-red-600' : 'bg-green-500 hover:bg-green-600'"
                class="text-white px-4 py-2 rounded transition">
                {{ isActive ? 'Khóa Tài Khoản' : 'Mở Khóa' }}
            </button>
            
            <button 
                v-if="isOfficeAdmin"
                @click="adminStore.revokeOfficeAdmin(adminStore.currentUserDetail.userId)"
                class="bg-orange-500 hover:bg-orange-600 text-white px-4 py-2 rounded transition">
                Thu hồi quyền Admin
            </button>
        </div>
      </div>

      <div class="mt-4 flex gap-2">
        <span class="px-3 py-1 rounded-full text-sm font-semibold"
            :class="isActive ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'">
            {{ adminStore.currentUserDetail.status }}
        </span>
        <span v-for="role in adminStore.currentUserDetail.roles" :key="role" 
            class="px-3 py-1 bg-blue-100 text-blue-800 rounded-full text-sm font-semibold">
            {{ role }}
        </span>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div class="bg-white shadow rounded-lg p-6">
            <h2 class="text-xl font-bold mb-4">Phân Quyền (Assign Role)</h2>
            <div class="flex gap-2">
                <select v-model="selectedRole" class="border p-2 rounded w-full">
                    <option disabled value="">Chọn Role...</option>
                    <option v-for="role in adminStore.roles" :key="role.roleCode" :value="role.roleCode">
                        {{ role.roleCode }} - {{ role.roleName }}
                    </option>
                </select>
                <button 
                    @click="handleAssignRole"
                    class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded whitespace-nowrap">
                    Lưu Quyền
                </button>
            </div>
            <p class="text-sm text-gray-500 mt-2">*Lưu ý: Chỉ Super Admin mới có thể gán quyền.</p>
        </div>

        <div class="bg-white shadow rounded-lg p-6">
            <h2 class="text-xl font-bold mb-4">Lịch sử thay đổi (Audit Logs)</h2>
            <div class="overflow-y-auto max-h-64">
                <table class="w-full text-left">
                    <thead class="bg-gray-50 text-gray-600 text-sm uppercase">
                        <tr>
                            <th class="p-2">Hành động</th>
                            <th class="p-2">Bởi ai</th>
                            <th class="p-2">Thời gian</th>
                        </tr>
                    </thead>
                    <tbody class="divide-y">
                        <tr v-for="log in adminStore.auditLogs" :key="log.id" class="text-sm hover:bg-gray-50">
                            <td class="p-2">
                                <span class="font-medium">{{ log.action }}</span>
                                <div class="text-xs text-gray-500 truncate w-40">{{ log.details }}</div>
                            </td>
                            <td class="p-2">{{ log.modifiedBy }}</td>
                            <td class="p-2">{{ new Date(log.timestamp).toLocaleString() }}</td>
                        </tr>
                        <tr v-if="adminStore.auditLogs.length === 0">
                            <td colspan="3" class="p-4 text-center text-gray-400">Chưa có lịch sử nào</td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
  </div>
  
  <div v-else class="text-center p-10">
      Đang tải dữ liệu...
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue';
import { useRoute } from 'vue-router';
import { useAdminStore } from '@/modules/admin/admin.store';

const route = useRoute();
const adminStore = useAdminStore();
const selectedRole = ref('');

const userId = route.params.id; // Lấy ID từ URL

// Kiểm tra user có đang Active không
const isActive = computed(() => adminStore.currentUserDetail?.status === 'active' || adminStore.currentUserDetail?.status === 'ACTIVE');

// Kiểm tra user có phải Office Admin không (để hiện nút thu hồi)
const isOfficeAdmin = computed(() => adminStore.currentUserDetail?.roles.includes('OFFICE_ADMIN'));

onMounted(async () => {
    await adminStore.fetchUserDetail(userId);
    await adminStore.fetchAuditLogs(userId);
    await adminStore.fetchRoles(); // Load roles để hiện vào dropdown
});

const toggleStatus = () => {
    const newStatus = isActive.value ? 'BANNED' : 'ACTIVE';
    if(confirm(`Bạn có chắc muốn chuyển trạng thái sang ${newStatus}?`)) {
        adminStore.updateUserStatus(userId, newStatus);
    }
};

const handleAssignRole = () => {
    if(!selectedRole.value) return alert('Vui lòng chọn Role!');
    adminStore.assignRole(userId, selectedRole.value);
};
</script>