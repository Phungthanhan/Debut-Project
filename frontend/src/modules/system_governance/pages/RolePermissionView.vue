<template>
  <div class="role-page h-screen flex flex-col bg-gray-50">
    <div class="px-6 py-4 border-b bg-white shadow-sm">
      <h1 class="text-xl font-bold text-gray-800">Ma trận Phân quyền</h1>
      <p class="text-gray-500 text-xs">Cấu hình quyền hạn chi tiết cho từng vai trò trong hệ thống.</p>
    </div>

    <div class="flex flex-1 overflow-hidden p-6 gap-6">
      <div class="w-1/4 bg-white rounded-lg shadow-sm border overflow-y-auto">
        <div class="p-4 border-b font-bold text-gray-700 bg-gray-50">DANH SÁCH VAI TRÒ</div>
        <div class="p-2">
          <div
            v-for="role in store.roles"
            :key="role.id"
            @click="selectRole(role)"
            class="p-3 rounded-md cursor-pointer mb-1 transition-all flex items-center justify-between group"
            :class="selectedRoleId === role.id ? 'bg-blue-50 border-blue-200 text-blue-700 font-medium' : 'hover:bg-gray-50 text-gray-600'"
          >
            <div>
              <div class="text-sm">{{ role.name }}</div>
              <div class="text-[10px] text-gray-400 truncate max-w-[150px]">{{ role.description }}</div>
            </div>
            <el-icon v-if="selectedRoleId === role.id"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <div class="flex-1 bg-white rounded-lg shadow-sm border flex flex-col overflow-hidden">
        <div class="p-4 border-b flex justify-between items-center bg-gray-50">
          <div v-if="selectedRole">
            <span class="text-gray-500 text-sm">Đang chỉnh sửa: </span>
            <el-tag effect="dark" size="large">{{ selectedRole.name }}</el-tag>
          </div>
          <div v-else class="text-gray-400 italic">Vui lòng chọn một vai trò</div>
          
          <el-button 
            type="primary" 
            :loading="store.isLoading" 
            :disabled="!selectedRoleId"
            @click="savePermissions"
          >
            Lưu thay đổi
          </el-button>
        </div>

        <div class="flex-1 overflow-y-auto p-6" v-loading="loadingPerms">
          <template v-if="selectedRoleId">
            <div v-for="group in store.permissionGroups" :key="group.group" class="mb-6">
              <h3 class="text-sm font-bold text-gray-800 uppercase mb-3 border-b pb-1">
                {{ group.group }}
              </h3>
              <div class="grid grid-cols-2 gap-4">
                <div 
                  v-for="perm in group.permissions" 
                  :key="perm.id"
                  class="flex items-start p-3 border rounded hover:shadow-sm transition-all"
                  :class="perm.isAssigned ? 'bg-blue-50 border-blue-200' : 'bg-white'"
                >
                  <el-checkbox v-model="perm.isAssigned">
                    <span class="font-medium text-sm text-gray-700">{{ perm.name }}</span>
                    <div class="text-[10px] text-gray-400 font-mono mt-0.5">{{ perm.code }}</div>
                  </el-checkbox>
                </div>
              </div>
            </div>
          </template>
          
          <el-empty v-else description="Chọn vai trò bên trái để xem quyền hạn" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useAdminIamStore } from '@/modules/system_governance/stores/admin-iam.store';
import { ArrowRight } from "@element-plus/icons-vue";

const store = useAdminIamStore();
const selectedRoleId = ref<number | null>(null);
const selectedRole = ref<any>(null);
const loadingPerms = ref(false);

onMounted(() => {
  store.fetchRoles();
});

const selectRole = async (role: any) => {
  selectedRoleId.value = role.id;
  selectedRole.value = role;
  loadingPerms.value = true;
  await store.fetchPermissionsByRole(role.id);
  loadingPerms.value = false;
};

const savePermissions = async () => {
  if (!selectedRoleId.value) return;
  
  // Gom ID các quyền được chọn
  const ids: number[] = [];
  store.permissionGroups.forEach(g => {
    g.permissions.forEach(p => {
      if (p.isAssigned) ids.push(p.id);
    });
  });

  await store.updateRolePermissions(selectedRoleId.value, ids);
};
</script>